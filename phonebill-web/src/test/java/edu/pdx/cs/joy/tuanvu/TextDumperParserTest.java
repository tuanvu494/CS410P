package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.ParserException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TextDumperParserTest {

  @Test
  void emptyPhoneBillCanBeDumpedAndParsed() throws ParserException, IOException {
    String customerName = "Test Customer";
    PhoneBill phoneBill = new PhoneBill(customerName);
    PhoneBill read = dumpAndParse(phoneBill);
    assertThat(read.getCustomer(), equalTo(customerName));
  }

  private PhoneBill dumpAndParse(PhoneBill bill) throws ParserException{
    StringWriter sw = new StringWriter();
    TextDumper dumper = new TextDumper(sw);
    dumper.dump(bill);

    String text = sw.toString();

    TextParser parser = new TextParser(new StringReader(text));
    return parser.parse();
  }

  @Test
  void phoneBillWithOnePhoneCallCanBeDumpAndParse() throws ParserException {
    String customerName = "Test Customer";
    String callerNumber = "123-456-7890";
    String calleeNumber = "000-000-0000";
    String startTime = "06/2/2026 1:03 PM";
    String endTime = "7/15/2026 10:39 AM";
    PhoneBill phoneBill = new PhoneBill(customerName);
    phoneBill.addPhoneCall(new PhoneCall(callerNumber, calleeNumber, startTime, endTime));

    PhoneBill read = dumpAndParse(phoneBill);

    assertThat(read.getCustomer(), equalTo(customerName));
    assertThat(read.getPhoneCalls().size(), equalTo(1));
    assertThat(read.getPhoneCalls().iterator().next().getCaller(), equalTo(callerNumber));
    assertThat(read.getPhoneCalls().iterator().next().getCallee(), equalTo(calleeNumber));
  }

  @Test
  void phoneBillsAreCorrectlyDumpWhenGivenStartAndEndTime() {
    PhoneBill phoneBill = new PhoneBill("test");
    phoneBill.addPhoneCall(new PhoneCall("123-456-7890", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM"));
    phoneBill.addPhoneCall(new PhoneCall("223-456-7890", "100-000-0000", "07/2/2026 1:03 PM", "8/15/2026 10:39 AM"));
    phoneBill.addPhoneCall(new PhoneCall("323-456-7890", "200-000-0000", "08/2/2026 1:03 PM", "9/15/2026 10:39 AM"));
    phoneBill.addPhoneCall(new PhoneCall("423-456-7890", "300-000-0000", "09/2/2026 1:03 PM", "10/15/2026 10:39 AM"));

    StringWriter sw = new StringWriter();
    TextDumper dumper = new TextDumper(sw);
    dumper.dumpBetween(phoneBill, "07/2/2026 1:03 PM", "9/15/2026 10:39 AM");
    String text = sw.toString();

    assertThat(text, containsString("7/2/2026 1:03 PM"));
    assertThat(text, containsString("9/15/2026 10:39 AM"));
  }
}
