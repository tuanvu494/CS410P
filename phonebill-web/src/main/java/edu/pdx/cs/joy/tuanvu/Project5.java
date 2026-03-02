package edu.pdx.cs.joy.tuanvu;

import com.google.common.annotations.VisibleForTesting;
import edu.pdx.cs.joy.ParserException;

import java.io.IOException;
import java.io.PrintStream;
import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Map;

/**
 * The main class that parses the command line and communicates with the
 * Phone Bill server using REST.
 */
public class Project5 {

    public static final String MISSING_ARGS = "Missing command line arguments";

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

    public static void main(String... args) {
        String hostName = null;
        String portString = null;
        String customerName = null;
        String callerNumber = null;
        String calleeNumber = null;
        StringBuilder startTime = null;
        StringBuilder endTime = null;

        for (int i = 0; i < args.length; i++) {
            switch (i) {
                case 0:
                    hostName = args[i];
                    break;
                case 1:
                    portString = args[i];
                    break;
                case 2:
                    customerName = args[i];
                    break;
                case 3:
                    if (isValidNumberFormat(args[i])) {
                        callerNumber = args[i];
                    } else {
                        error("Invalid number format for caller. format: ###-###-####");
                        return;
                    }
                    break;
                case 4:
                    if (isValidNumberFormat(args[i])) {
                        calleeNumber = args[i];
                    } else {
                        error("Invalid number format for callee. format: ###-###-####");
                        return;
                    }
                    break;
                case 5:
                    startTime = new StringBuilder(args[i]);
                    break;
                case 6:
                    startTime.append(" ").append(args[i]);
                    break;
                case 7:
                    startTime.append(" ").append(args[i]);
                    if (!isValidDateAndTime(startTime.toString())) {
                        error("Invalid date and time format for start time. format: MM/dd/yyyy hh:mm a or M/d/yyyy h:mm a");
                        return;
                    }
                    break;
                case 8:
                    endTime = new StringBuilder(args[i]);
                    break;
                case 9:
                    endTime.append(" ").append(args[i]);
                    break;
                case 10:
                    endTime.append(" ").append(args[i]);
                    if (!isValidDateAndTime(endTime.toString())) {
                        error("Invalid date and time format for start time. format: MM/dd/yyyy hh:mm a or M/d/yyyy h:mm a");
                        return;
                    }
                    break;
                default:
                    error("Extra argument" + args[i]);
            }
        }

        if (hostName == null) {
            usage( MISSING_ARGS );
            return;

        } else if ( portString == null) {
            usage( "Missing port" );
            return;
        }

        int port;
        try {
            port = Integer.parseInt( portString );
            
        } catch (NumberFormatException ex) {
            usage("Port \"" + portString + "\" must be an integer");
            return;
        }

        PhoneBillRestClient client = new PhoneBillRestClient(hostName, port);

        String message;
        try {
            if (customerName == null) {
                usage("Missing customer's name");
                return;

            } else if (callerNumber == null) {
                // Print Phone Bill
                PhoneBill phoneBill = client.getPhoneBill(customerName);
                StringWriter sw = new StringWriter();
                PrettyPrinter pretty = new PrettyPrinter(sw);
                pretty.dump(phoneBill);
                message = sw.toString();

            } else {
                // Post the word/definition pair
                client.addPhoneCall(customerName, new PhoneCall(callerNumber, calleeNumber, startTime.toString(), endTime.toString()));
                message = Messages.definedWordAs(customerName, callerNumber);
            }

        } catch (IOException | ParserException ex ) {
            error("While contacting server: " + ex.getMessage());
            return;
        }

        System.out.println(message);
    }

    private static void error( String message )
    {
        PrintStream err = System.err;
        err.println("** " + message);
    }

    /**
     * Prints usage information for this program and exits
     * @param message An error message to print
     */
    private static void usage( String message )
    {
        PrintStream err = System.err;
        err.println("** " + message);
        err.println();
        err.println("usage: java Project4 host port [customer's name] [caller's number] [callee's number] [start time for the phone call] [end time for the phone call]");
        err.println("  host                     Host of web server");
        err.println("  port                     Port of web server");
        err.println("  customer's name          name of the customer");
        err.println("  caller's number          number of the person that made the call");
        err.println("  callee's number          number of the person that receive the call");
        err.println("  start time               the time the call was made");
        err.println("  end time                 the time the call end");
        err.println();
        err.println("This simple program posts a phone bill of a customer");
        err.println("to the server.");
        err.println("If only the customer's name was specify, their phone bill");
        err.println("is printed.");
        err.println("If no customer's name was specify, all phone bill will be printed");
        err.println();
    }
}