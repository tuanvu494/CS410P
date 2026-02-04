package edu.pdx.cs.joy.tuanvu;

import com.google.common.annotations.VisibleForTesting;
import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.PhoneBillParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.logging.Logger;

/**
 * A skeletal implementation of the <code>TextParser</code> class for Project 2.
 */
public class TextParser implements PhoneBillParser<PhoneBill> {
  private final Reader reader;

  public TextParser(Reader reader) {
    this.reader = reader;
  }

  /**
   * Check if the time format is correct
   *
   * @param dateAndTime
   *            the command line input as <code>String</code>
   *
   * @return a <code>boolean</code> on whether the format is correct
   */
  public boolean isValidDateAndTime(String dateAndTime) {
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
  public boolean isValidNumberFormat(String number)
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

  @Override
  public PhoneBill parse() throws ParserException {
    PhoneBill bill;
    String caller = "";
    String callee = "";
    String startDate = "";
    String startTime = "";
    String endDate = "";
    String endTime = "";
    String phonecall;

    try (
      BufferedReader br = new BufferedReader(this.reader)
    ) {

      String customer = br.readLine();

      if (customer == null) {
        throw new ParserException("Missing customer");
      }
      bill = new PhoneBill(customer);
      while((phonecall = br.readLine()) != null){
        String[] args = phonecall.split(" ");
        for (int i = 0; i < args.length; i++) {
          switch (i){
            case 0:
              if (isValidNumberFormat(args[i])) {
                caller = args[i];
              }
              else {
                  throw new ParserException("Invalid number format for caller. format: ###-###-####");
              }
              break;
            case 1:
              if (isValidNumberFormat(args[i])) {
                callee = args[i];
              }
              else {
                  throw new ParserException("Invalid number format for callee. format: ###-###-####");
              }
              break;
            case 2:
              startDate = args[i];
              break;
            case 3:
              startTime = args[i];
              if (!isValidDateAndTime(startDate + " " + startTime)) {
                  throw new ParserException("Invalid date and time format for start time. format: MM/dd/yyyy HH:mm or M/d/yyyy H:mm");
              }
              break;
            case 4:
              endDate = args[i];
              break;
            case 5:
              endTime = args[i];
              if (!isValidDateAndTime(endDate + " " + endTime)) {
                  throw new ParserException("Invalid date and time format for end time. format: MM/dd/yyyy HH:mm or M/d/yyyy H:mm");
              }
              break;
          }
        }

        PhoneCall call = new PhoneCall(caller, callee, startDate + startTime, endDate + endTime);
        bill.addPhoneCall(call);
      }
      closeStream(br);
      return bill;

    } catch (IOException e) {
      throw new ParserException("While parsing phone bill text", e);
    }
  }
}
