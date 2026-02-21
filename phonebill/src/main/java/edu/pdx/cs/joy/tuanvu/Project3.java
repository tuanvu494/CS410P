package edu.pdx.cs.joy.tuanvu;

import com.google.common.annotations.VisibleForTesting;
import edu.pdx.cs.joy.ParserException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Collection;
import java.util.Objects;
import java.util.logging.Logger;

/**
 * The main class for the Phone Bill Project
 */
public class Project3 {

  /**
   * Check if the time format is correct
   *
   * @param dateAndTime
   *            the command line input as <code>String</code>
   *
   * @return a <code>boolean</code> on whether the format is correct
   */
  @VisibleForTesting
  static boolean isValidDateAndTime(String dateAndTime) {
    try {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/uuuu h:mm a")
              .withResolverStyle(ResolverStyle.STRICT);
      LocalDateTime.parse(dateAndTime, formatter);
      return true;
    } catch (DateTimeParseException e)
    {
      return false;
    }
  }

  /**
   * Check if the phone number format is correct
   *
   * @param number
   *            the command line input as <code>String</code>
   *
   * @return a <code>boolean</code> on whether the format is correct
   */
  @VisibleForTesting
  public static boolean isValidNumberFormat(String number)
  {
    return number.matches("\\d{3}-\\d{3}-\\d{4}");
  }

  /**
   * For closing open reader files
   * credit: Koans AboutFileIO.java by David Whitlock
   *
   * @param br
   *              the input caller as <code>BufferReader</code>
   */
  @VisibleForTesting
  public static void closeStream(BufferedReader br)  {
    if (br != null) {
      try {
        br.close();
      } catch (IOException e) {
        Logger.getAnonymousLogger().severe("Unable to close reader.");
      }
    }
  }

  /**
   * For closing open writer files
   *
   * @param br
   *              the input caller as <code>BufferReader</code>
   */
    @VisibleForTesting
    public static void closeStream(BufferedWriter br)  {
        if (br != null) {
            try {
                br.close();
            } catch (IOException e) {
                Logger.getAnonymousLogger().severe("Unable to close reader.");
            }
        }
    }

  /**
   * The main method for executing code
   *
   * @param args
   *            the command line input as <code>String[]</code>
   */
  public static void main(String[] args) {
    String caller_number = ""; //Buffer for caller's number
    String callee_number = ""; //Buffer for callee's number
    String customer_name = ""; //Buffer for customer's name
    String textFile_customer_name = ""; //  Buffer for customer's name in the text file
    StringBuilder start_time = new StringBuilder(); //Buffer for call's start time
    StringBuilder end_time = new StringBuilder(); //Buffer for call's end time
    PhoneBill customer = null; // The customer that made the call
    PhoneCall call = null; // The call made by the customer
    boolean print = false; // for the print option
    String line; // buffer the read in line for the README file
    BufferedReader readme_reader = null; // For reading the readme file content
    BufferedReader textFile_reader = null; // For reading the text file
    BufferedWriter textFile_writer = null; // For writing to the text file
    int curr = 0; // current position of parser
    boolean textFileMode = false; // check if there is a text file to parse or dump
    boolean printer = false; // check if there is a file to write to
    File new_file = null; // the new file in case the file does not exist or when dumping on the same file
    boolean prettyFileMode = false; // check if there is a file to pretty dump
    PrettyPrinter prettyPrinter = null; // For pretty printing
    BufferedWriter pretty = null; // also for pretty printing
    boolean dbMode = false; // check if there is a database file
    String url = "";

    // Refer to one of Dave's classes so that we can be sure it is on the classpath
    if (args.length > 0) {
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("-README") || args[i].equals("-print") || args[i].equals("-textFile") || args[i].equals("-pretty") || args[i].equals("-dbFile")){
                switch (args[i]) {
                    case "-README" -> {
                        try (InputStream readme = Project3.class.getResourceAsStream("README.txt")) {
                            if (readme != null) {
                                readme_reader = new BufferedReader(new InputStreamReader(readme));
                                while ((line = readme_reader.readLine()) != null) {
                                    System.out.println(line);
                                }
                                return;
                            }
                        } catch (IOException e) {
                            System.err.println("File not found");
                        } finally {
                            closeStream(readme_reader);
                        }
                    }
                    case "-print" -> {
                        print = true;
                        continue;
                    }
                    case "-textFile" -> {
                        textFileMode = true;
                        continue;
                    }
                    case "-pretty" -> {
                        prettyFileMode = true;
                        continue;
                    }
                    default -> {
                        dbMode = true;
                        continue;
                    }
                }
            }

            if (textFileMode && dbMode) {
                System.err.println("Invalid action. You can not use -textFile and -dbFile at the same time");
                return;
            }

            if (textFileMode && !printer)
            {
                try {
                    if (i + 1 < args.length) {
                        new_file = new File(args[i]);
                        Path file = Paths.get(args[i]);
                        textFile_reader = Files.newBufferedReader(file);
                        textFile_customer_name = textFile_reader.readLine();
                        textFile_writer = Files.newBufferedWriter(file);
                        printer = true;
                        continue;
                    }
                    Path file = Paths.get(args[i]);
                    textFile_reader = Files.newBufferedReader(file);
                    TextParser parser = new TextParser(textFile_reader);
                    customer = parser.parse();
                    System.out.println("Data in file are parsed");
                    TextDumper dumper = new TextDumper(new OutputStreamWriter(System.out));
                    dumper.dump(customer);
                    closeStream(textFile_reader);
                } catch (IOException e) {
                    System.err.println("File not found, creating file");
                    new_file = new File(args[i]);
                    printer = true;
                    continue;
                } catch (ParserException e) {
                    if (e.getMessage().equals("Missing customer")) {
                        printer = true;
                        continue;
                    }
                    System.err.println(e.getMessage());
                    closeStream(textFile_reader);
                    return;
                } catch (InvalidPathException e) {
                    System.err.println("Invalid Path: " + args[i]);
                    return;
                }
                return;
            }

            if (prettyFileMode && !printer) {
                try {
                    if (args[i].equals("-")) {
                        pretty = new BufferedWriter(new OutputStreamWriter(System.out));
                        prettyPrinter = new PrettyPrinter(pretty);
                        printer = true;
                        continue;
                    }
                    Path file = Paths.get(args[i]);
                    pretty = Files.newBufferedWriter(file);
                    prettyPrinter = new PrettyPrinter(pretty);
                    printer = true;
                    continue;
                } catch (IOException e) {
                    System.err.println("File not found, creating file");
                    new_file = new File(args[i]);
                    printer = true;
                    continue;
                } catch (InvalidPathException e) {
                    System.err.println("Invalid Path: " + args[i]);
                    return;
                }
            }

            if(dbMode && !printer) {
                try (Connection connection = DriverManager.getConnection(args[i])) {
                    url = args[i];
                    JDBCLoader parser = new JDBCLoader(connection);
                    customer = parser.parse();
                    TextDumper dumper = new TextDumper(new OutputStreamWriter(System.out));
                    dumper.dump(customer);
                    return;
                } catch (SQLException e) {
                    Path file = null;
                    try {
                        file = Paths.get(args[i]);
                    } catch (Exception ex) {
                        System.err.println(e.getMessage());
                        return;
                    }
                    if (Files.exists(file)) {
                        Converter converter = new Converter(file.toFile());
                        Connection connection;
                        try {
                            connection = DriverManager.getConnection("jdbc:h2:mem:new");
                            PhoneBillDAO.createCustomerTable(connection);
                            PhoneBillDAO.createPhoneCallTable(connection);
                            converter.convertToDBFile(connection);
                            JDBCLoader parser = new JDBCLoader(connection);
                            customer = parser.parse();
                            TextDumper dumper = new TextDumper(new OutputStreamWriter(System.out));
                            dumper.dump(customer);
                            return;
                        } catch (SQLException ex) {
                            System.err.println("Unable to create a db file. It is not your fault");
                            return;
                        }
                    }
                    System.err.println("Unable to access database file. File may not exist");
                    return;
                } catch (RuntimeException e) {
                    if(e.getMessage().equals("Missing customer's name")) {
                        printer = true;
                        continue;
                    }
                    System.err.println(e.getMessage());
                    return;
                }
            }

            if (customer_name.isEmpty()) {
                customer_name = args[i];
                customer = new PhoneBill(customer_name);
                continue;
            }

            switch (curr) {
                case 0:
                    if (isValidNumberFormat(args[i])) {
                        caller_number = args[i];
                    } else {
                        try {
                            throw new RuntimeException("Invalid number format for caller");
                        } catch (RuntimeException e) {
                            System.err.println(e.getMessage() + ". format: ###-###-####");
                            return;
                        }
                    }
                    break;
                case 1:
                    if (isValidNumberFormat(args[i])) {
                        callee_number = args[i];
                    } else {
                        try {
                            throw new RuntimeException("Invalid number format for callee");
                        } catch (RuntimeException e) {
                            System.err.println(e.getMessage() + ". format: ###-###-####");
                            return;
                        }
                    }
                    break;
                case 2:
                    start_time = new StringBuilder(args[i]);
                    break;
                case 3:
                    start_time.append(" ").append(args[i]);
                    break;
                case 4:
                    start_time.append(" ").append(args[i]);
                    if (!isValidDateAndTime(start_time.toString())) {
                        try {
                            throw new RuntimeException("Invalid date and time format for start time");
                        } catch (RuntimeException e) {
                            System.err.println(e.getMessage() + ". format: MM/dd/yyyy hh:mm a or M/d/yyyy h:mm a");
                            return;
                        }
                    }
                    break;
                case 5:
                    end_time = new StringBuilder(args[i]);
                    break;
                case 6:
                    end_time.append(" ").append(args[i]);
                    break;
                case 7:
                    end_time.append(" ").append(args[i]);
                    if (!isValidDateAndTime(end_time.toString())) {
                        try {
                            throw new RuntimeException("Invalid date and time format for end time");
                        } catch (RuntimeException e) {
                            System.err.println(e.getMessage() + ". format: MM/dd/yyyy hh:mm a or M/d/yyyy h:mm a");
                            return;
                        }
                    }
                    break;
            }
            curr++;
            if(curr >= 8) {
                curr = 0;
                try {
                    call = new PhoneCall(caller_number, callee_number, start_time.toString(), end_time.toString());
                } catch (IllegalArgumentException e) {
                    System.err.println(e.getMessage());
                    return;
                }
                customer.addPhoneCall(call);
            }
        }

        //This is mostly for testing and is very unlikely to execute in a normal run
        if (call == null && customer != null) {
            call = new PhoneCall(caller_number, callee_number, start_time.toString(), end_time.toString());
            customer.addPhoneCall(call);
        }

        if (print)
        {
            Collection<PhoneCall> buffer = Objects.requireNonNull(customer).getPhoneCalls();
            for (PhoneCall calls : buffer) {
                System.out.println(calls);
            }
        }

        if (textFileMode && printer) {
            if (textFile_reader != null) {
                try {
                    TextDumper dumper = new TextDumper(textFile_writer);
                    dumper.checkCustomer(textFile_customer_name, customer_name);
                    dumper.dump(Objects.requireNonNull(customer));
                    closeStream(textFile_reader);
                    closeStream(textFile_writer);
                } catch (IOException e) {
                    System.err.println("Unable to create text file dumper: " + e.getMessage());
                    return;
                } catch (IllegalArgumentException e) {
                    System.err.println(e.getMessage());
                    return;
                }
            } else {
                try (FileWriter wr = new FileWriter(Objects.requireNonNull(new_file))){
                    TextDumper dumper = new TextDumper(wr);
                    dumper.dump(Objects.requireNonNull(customer));
                } catch (IOException e) {
                    System.err.println("Unable to create text file dumper: " + e.getMessage());
                    return;
                } catch (NullPointerException e) {
                    System.err.println("There is nothing else on the command line. To load data, you need at least a phone call on the command line");
                    return;
                }
            }
        }

        if (prettyFileMode && printer) {
            if(prettyPrinter == null) {
                try (FileWriter wr = new FileWriter(Objects.requireNonNull(new_file))){
                    prettyPrinter = new PrettyPrinter(wr);
                } catch (IOException e) {
                    System.err.println("Unable to create pretty printer: " + e.getMessage());
                    return;
                }
            }
            try {
                prettyPrinter.dump(Objects.requireNonNull(customer));
            } catch (NullPointerException e) {
                System.err.println("There is nothing else on the command line. To load data, you need at least a phone call on the command line");
                return;
            }
            closeStream(pretty);
        }

        if (dbMode && printer) {
            try (Connection connection = DriverManager.getConnection(url)){
                PhoneBillDAO.createCustomerTable(connection);
                PhoneBillDAO.createPhoneCallTable(connection);
                JDBCDumper dumper = new JDBCDumper(connection);
                dumper.dump(Objects.requireNonNull(customer));
                TextDumper textDumper = new TextDumper(new OutputStreamWriter(System.out));
                textDumper.dump(customer);
            } catch (NullPointerException e) {
                System.err.println("There is nothing else on the command line. To load data, you need at least a phone call on the command line");
                System.err.println("It could also because of a null connection. Then it is not your fault");
            } catch (RuntimeException e) {
                System.err.println(e.getMessage());
            } catch (SQLException e) {
                System.err.println("It is a null connection. Then it is not your fault");
            }
        }
    }
    else {
      System.err.println("Missing phone bill information");
      System.err.println("usage: java-jar target/phonebill-1.0.0.jar [options] <args>");
    }
  }

}