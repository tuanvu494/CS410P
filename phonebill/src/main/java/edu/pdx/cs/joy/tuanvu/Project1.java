package edu.pdx.cs.joy.tuanvu;

import com.google.common.annotations.VisibleForTesting;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.logging.Logger;

/**
 * The main class for the Phone Bill Project
 */
public class Project1 {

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
    BufferedReader br = null; // For reading the file content
    int curr = 0; // current position of parser

    // Refer to one of Dave's classes so that we can be sure it is on the classpath
    for (String arg : args) {
      if (arg.equals("-README"))
      {
        try
        {
          try (InputStream readme = Project1.class.getResourceAsStream("README.txt"))
          {
            if (readme != null)
            {
              br = new BufferedReader(new InputStreamReader(readme));
              while ((line = br.readLine()) != null)
              {
                System.out.println(line);
              }
              return;
            }
          }
        } catch (IOException e)
        {
          System.err.println("File not found");
        } finally
        {
          closeStream(br);
        }
      }

      if (arg.equals("-print"))
      {
        print = true;
      }
    }

    if (args.length > 0) {
        for (String arg : args) {
            if (arg.equals("-README") || arg.equals("-print"))
                continue;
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
    }
    else {
      System.err.println("Missing phone bill information");
    }
  }

}