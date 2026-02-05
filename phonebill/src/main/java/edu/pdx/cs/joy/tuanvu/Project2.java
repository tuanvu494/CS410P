package edu.pdx.cs.joy.tuanvu;

import com.google.common.annotations.VisibleForTesting;
import edu.pdx.cs.joy.ParserException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.logging.Logger;

/**
 * The main class for the Phone Bill Project
 */
public class Project2 {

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
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/uuuu H:mm")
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
   * For closing open files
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
   * The main method for executing code
   *
   * @param args
   *            the command line input as <code>String[]</code>
   */
  public static void main(String[] args) {
    String caller_number = ""; //Buffer for caller's number
    String callee_number = ""; //Buffer for callee's number
    String customer_name = ""; //Buffer for customer's name
    StringBuilder start_time = new StringBuilder(); //Buffer for call's start time
    StringBuilder end_time = new StringBuilder(); //Buffer for call's end time
    PhoneBill customer; // The customer that made the call
    PhoneCall call; // The call made by the customer
    boolean print = false; // for the print option
    String line; // buffer the read in line for the README file
    BufferedReader readme_reader = null; // For reading the readme file content
    BufferedReader textFile_reader = null; // For reading the text file
    int curr = 0; // current position of parser
    boolean textFileMode = false; // check if there is a text file to parse or dump
    boolean dumper_mode = false; // determine whether if the dumper should be use
    File new_file = null; // the new file in case the file does not exist

    // Refer to one of Dave's classes so that we can be sure it is on the classpath
    if (args.length > 0) {
        for (String arg : args) {
            if (arg.equals("-README") || arg.equals("-print") || arg.equals("-textFile")){
                if (arg.equals("-README"))
                {
                    try (InputStream readme = Project2.class.getResourceAsStream("README.txt"))
                    {
                        if (readme != null)
                        {
                            readme_reader = new BufferedReader(new InputStreamReader(readme));
                            while ((line = readme_reader.readLine()) != null)
                            {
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
                else if (arg.equals("-print")) {
                    print = true;
                    continue;
                }
                else {
                    textFileMode = true;
                    continue;
                }
            }

            if (textFileMode && !dumper_mode)
            {
                try {
                    Path file = Paths.get(arg);
                    textFile_reader = Files.newBufferedReader(file);
                    TextParser parser = new TextParser(textFile_reader);
                    customer = parser.parse();
                    System.out.println("Data in file are parsed");
                    TextDumper dumper = new TextDumper(new OutputStreamWriter(System.out));
                    dumper.dump(customer);
                } catch (IOException e) {
                    System.err.println("File not found, creating file");
                    new_file = new File(arg);
                    dumper_mode = true;
                    continue;
                } catch (ParserException e) {
                    if (e.getMessage().equals("Missing customer")) {
                        dumper_mode = true;
                        continue;
                    }
                    System.err.println(e.getMessage());
                    return;
                }
                break;
            }

            switch (curr) {
                case 0:
                    customer_name = arg;
                    break;
                case 1:
                    if (isValidNumberFormat(arg)) {
                        caller_number = arg;
                    } else {
                        try {
                            throw new RuntimeException("Invalid number format for caller");
                        } catch (RuntimeException e) {
                            System.err.println(e.getMessage() + ". format: ###-###-####");
                            return;
                        }
                    }
                    break;
                case 2:
                    if (isValidNumberFormat(arg)) {
                        callee_number = arg;
                    } else {
                        try {
                            throw new RuntimeException("Invalid number format for callee");
                        } catch (RuntimeException e) {
                            System.err.println(e.getMessage() + ". format: ###-###-####");
                            return;
                        }
                    }
                    break;
                case 3:
                    start_time = new StringBuilder(arg);
                    break;
                case 4:
                    start_time.append(" ").append(arg);
                    ;
                    if (!isValidDateAndTime(start_time.toString())) {
                        try {
                            throw new RuntimeException("Invalid date and time format for start time");
                        } catch (RuntimeException e) {
                            System.err.println(e.getMessage() + ". format: MM/dd/yyyy HH:mm or M/d/yyyy H:mm");
                            return;
                        }
                    }
                    break;
                case 5:
                    end_time = new StringBuilder(arg);
                    break;
                case 6:
                    end_time.append(" ").append(arg);
                    if (!isValidDateAndTime(end_time.toString())) {
                        try {
                            throw new RuntimeException("Invalid date and time format for end time");
                        } catch (RuntimeException e) {
                            System.err.println(e.getMessage() + ". format: MM/dd/yyyy HH:mm or M/d/yyyy H:mm");
                            return;
                        }
                    }
                    break;
            }
            curr++;
        }
        customer = new PhoneBill(customer_name);
        call = new PhoneCall(caller_number, callee_number, start_time.toString(), end_time.toString());
        customer.addPhoneCall(call);
        if (print)
        {
          System.out.println(call.toString());
        }

        if (textFileMode && dumper_mode) {
            try {
                assert new_file != null;
                TextDumper dumper = new TextDumper(new FileWriter(new_file));
                dumper.dump(customer);
            } catch (IOException e) {
                System.err.println("Something went wrong: " + e.getMessage());
            }
        }
    }
    else {
      System.err.println("Missing phone bill information");
    }
  }

}