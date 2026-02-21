package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.ParserException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

public class PrettyPrinterTest {
    @Test
    void phoneBillOwnerIsDumpedInPrettyFormat() {
        String customer = "Test Phone Bill";
        PhoneBill bill = new PhoneBill(customer);
        PhoneCall test = new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
        bill.addPhoneCall(test);

        StringWriter sw = new StringWriter();
        PrettyPrinter pretty = new PrettyPrinter(sw);
        pretty.dump(bill);

        String text = sw.toString();
        assertThat(text, containsString("Customer's name: "));
        assertThat(text, containsString(customer));
        assertThat(text, containsString("List of call made by the customer:"));
        assertThat(text, containsString("000-000-0000"));
        assertThat(text, containsString("7/15/26, 10:39 AM"));
        assertThat(text, containsString("6/2/26, 1:03 PM"));
    }
}
