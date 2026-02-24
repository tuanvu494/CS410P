package edu.pdx.cs.joy.tuanvu;

import com.google.common.annotations.VisibleForTesting;
import edu.pdx.cs.joy.ParserException;

import java.io.*;
import java.nio.file.*;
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
public class Project4 {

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
    boolean pretty_print = false; // check if it is needed to pretty print
    File new_file = null; // the new file in case the file does not exist or when dumping on the same file
    boolean prettyFileMode = false; // check if there is a file to pretty dump
    PrettyPrinter prettyPrinter = null; // For pretty printing
    BufferedWriter pretty = null; // also for pretty printing
    boolean dbMode = false; // check if there is a database file
    String url = "";
    boolean file_fail = false;

    // Refer to one of Dave's classes so that we can be sure it is on the classpath
    if (args.length > 0) {
        outer:
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("-README") || args[i].equals("-print") || args[i].equals("-textFile") || args[i].equals("-pretty") || args[i].equals("-dbFile")){
                switch (args[i]) {
                    case "-README" -> {
                        try (InputStream readme = Project4.class.getResourceAsStream("README.txt")) {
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
                    Path file = Paths.get(args[i]);
                    textFile_reader = Files.newBufferedReader(file);
                    TextParser parser = new TextParser(textFile_reader);
                    if (i + 1 < args.length) {
                        new_file = new File(args[i]);
                        textFile_customer_name = textFile_reader.readLine();
                        customer = parser.resortingFile(textFile_reader, textFile_customer_name);
                        textFile_writer = Files.newBufferedWriter(file);
                        printer = true;
                        continue;
                    }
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

            if (prettyFileMode && !pretty_print) {
                try {
                    if (args[i].equals("-")) {
                        pretty = new BufferedWriter(new OutputStreamWriter(System.out));
                        prettyPrinter = new PrettyPrinter(pretty);
                        pretty_print = true;
                        continue;
                    }
                    Path file = Paths.get(args[i]);
                    pretty = Files.newBufferedWriter(file);
                    prettyPrinter = new PrettyPrinter(pretty);
                    pretty_print = true;
                    continue;
                } catch (IOException e) {
                    System.err.println("File not found, creating file");
                    new_file = new File(args[i]);
                    pretty_print = true;
                    continue;
                } catch (InvalidPathException e) {
                    System.err.println("Invalid Path: " + args[i]);
                    return;
                }
            }

            if(dbMode && !printer) {
                if (!args[i].contains("jdbc:")) {
                    url = "jdbc:h2:./" + args[1];
                } else {
                    url = args[i];
                }
                try (Connection connection = DriverManager.getConnection(url)) {
                    JDBCLoader parser = new JDBCLoader(connection);
                    customer = parser.parse();
                    if (i + 1 < args.length) {
                        printer = true;
                        continue;
                    }
                    TextDumper dumper = new TextDumper(new OutputStreamWriter(System.out));
                    dumper.dump(customer);
                    return;
                } catch (SQLException e) {
                    System.err.println("Unable to connect to database. Connection could be null");
                    return;
                } catch (RuntimeException e) {
                    if(e.getMessage().equals("Database is empty") || e.getMessage().equals("No customer")) {
                        printer = true;
                        continue;
                    }
                    System.err.println(e.getMessage());
                    return;
                }
            }

            if (customer_name.isEmpty()) {
                customer_name = args[i];
                if(textFileMode && !textFile_customer_name.equals(customer_name) && !textFile_customer_name.isEmpty()) {
                    System.err.println("Invalid argument. Given customer's name does not match customer's name within specify text file");
                    TextDumper dumper = new TextDumper(textFile_writer);
                    dumper.dump(customer);
                    if(prettyPrinter != null) {
                        prettyPrinter.dump(customer);
                    }
                    return;
                }
                if (customer == null) {
                    try {
                        customer = new PhoneBill(customer_name);
                    } catch (RuntimeException e) {
                        System.err.println(e.getMessage());
                        return;
                    }
                }
                continue;
            }

            switch (curr) {
                case 0:
                    if (isValidNumberFormat(args[i])) {
                        caller_number = args[i];
                    } else {
                        System.err.println("Invalid number format for caller. format: ###-###-####");
                        if(printer || pretty_print) {
                            file_fail = true;
                            break outer;
                        }
                        return;
                    }
                    break;
                case 1:
                    if (isValidNumberFormat(args[i])) {
                        callee_number = args[i];
                    } else {
                        System.err.println("Invalid number format for callee. format: ###-###-####");
                        if(printer || pretty_print) {
                            file_fail = true;
                            break outer;
                        }
                        return;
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
                        System.err.println("Invalid date and time format for start time. format: MM/dd/yyyy hh:mm a or M/d/yyyy h:mm a");
                        if(printer || pretty_print) {
                            file_fail = true;
                            break outer;
                        }
                        return;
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
                        System.err.println("Invalid date and time format for end time. format: MM/dd/yyyy hh:mm a or M/d/yyyy h:mm a");
                        if(printer || pretty_print) {
                            file_fail = true;
                            break outer;
                        }
                        return;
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

        if(file_fail) {
            if (customer == null) {
                return;
            } else {
                if(dbMode) {
                    try (Connection connection = DriverManager.getConnection(url)) {
                        JDBCDumper dumper = new JDBCDumper(connection);
                        dumper.dump(customer);
                        return;
                    } catch (SQLException e) {
                        System.err.println("Failure to fail-safe");
                        System.err.println(e.getMessage());
                    }
                }
                TextDumper dumper = new TextDumper(textFile_writer);
                dumper.dump(customer);
                if(prettyPrinter != null) {
                    prettyPrinter.dump(customer);
                }
                return;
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
                    dumper.dump(Objects.requireNonNull(customer));
                    if (pretty_print) {
                        prettyPrinter.dump(Objects.requireNonNull(customer));
                    }
                    closeStream(textFile_reader);
                    closeStream(textFile_writer);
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

        if (prettyFileMode && pretty_print) {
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
                if (prettyPrinter == null) {
                    TextDumper textDumper = new TextDumper(new OutputStreamWriter(System.out));
                    textDumper.dump(customer);
                } else {
                    prettyPrinter.dump(customer);
                    closeStream(pretty);
                }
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