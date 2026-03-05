package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.InvokeMainTestCase;
import edu.pdx.cs.joy.UncaughtExceptionInMain;
import edu.pdx.cs.joy.web.HttpRequestHelper.RestException;
import org.hamcrest.CoreMatchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.IOException;
import java.net.HttpURLConnection;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.MethodOrderer.MethodName;

/**
 * Tests the {@link Project5} class by invoking its main method with various arguments
 */
@TestMethodOrder(MethodName.class)
class Project5IT extends InvokeMainTestCase {
    private static final String HOSTNAME = "localhost";
    private static final String PORT = System.getProperty("http.port", "8080");

    @Test
    void test0RemoveAllPhoneBills() throws IOException {
      PhoneBillRestClient client = new PhoneBillRestClient(HOSTNAME, Integer.parseInt(PORT));
      client.removeAllPhoneBill();
    }

    @Test
    void test1NoCommandLineArguments() {
        MainMethodResult result = invokeMain( Project5.class );
        assertThat(result.getTextWrittenToStandardError(), containsString(Project5.MISSING_ARGS));
    }

    @Test
    void testReadMe()
    {
        MainMethodResult result = invokeMain(Project5.class, "-README");
        assertThat(result.getTextWrittenToStandardOut(), CoreMatchers.containsString("This is a README file!"));
    }

    @Test
    void testPrintOption()
    {
        MainMethodResult result1 = invokeMain(Project5.class,HOSTNAME, PORT, "name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM", "-print");
        MainMethodResult result2 = invokeMain(Project5.class,HOSTNAME, PORT, "-print", "test", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
        assertThat(result1.getTextWrittenToStandardOut(), CoreMatchers.containsString("Phone call from"));
        assertThat(result2.getTextWrittenToStandardOut(), CoreMatchers.containsString("Phone call from"));
    }

    @Test
    void testSearchWithOnlyCustomerName() throws IOException {
        PhoneBillRestClient client = new PhoneBillRestClient(HOSTNAME, Integer.parseInt(PORT));

        client.addPhoneCall("Test", new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM"));

        MainMethodResult result = invokeMain(Project5.class, HOSTNAME, PORT, "-search", "Test");
        assertThat(result.getTextWrittenToStandardOut(), containsString("Test"));
        assertThat(result.getTextWrittenToStandardOut(), containsString("6/2/26, 1:03 PM"));
    }

    @Test
    void testSearchWithStartAndEndTime() throws IOException {
        PhoneBillRestClient client = new PhoneBillRestClient(HOSTNAME, Integer.parseInt(PORT));

        client.addPhoneCall("Test1", new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM"));
        client.addPhoneCall("Test1", new PhoneCall("000-000-0000", "000-000-0000", "08/2/2026 1:03 PM", "9/15/2026 10:39 AM"));

        MainMethodResult result = invokeMain(Project5.class, HOSTNAME, PORT, "-search", "Test1", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
        assertThat(result.getTextWrittenToStandardOut(), containsString("Test"));
        assertThat(result.getTextWrittenToStandardOut(), containsString("6/2/26, 1:03 PM"));
        assertThat(result.getTextWrittenToStandardError(), not(containsString("8/2/26, 1:03 PM")));
    }
}