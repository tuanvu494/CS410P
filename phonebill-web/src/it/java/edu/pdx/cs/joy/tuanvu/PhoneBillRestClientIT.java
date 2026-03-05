package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.web.HttpRequestHelper.RestException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer.MethodName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.IOException;
import java.net.HttpURLConnection;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Integration test that tests the REST calls made by {@link PhoneBillRestClient}
 */
@TestMethodOrder(MethodName.class)
class PhoneBillRestClientIT {
  private static final String HOSTNAME = "localhost";
  private static final String PORT = System.getProperty("http.port", "8080");

  private PhoneBillRestClient newPhoneBillRestClient() {
    int port = Integer.parseInt(PORT);
    return new PhoneBillRestClient(HOSTNAME, port);
  }

  @Test
  void test0RemoveAllPhoneBill() throws IOException {
    PhoneBillRestClient client = newPhoneBillRestClient();
    client.removeAllPhoneBill();
  }

  @Test
  void test2CreatePhoneCall() throws IOException, ParserException {
    PhoneBillRestClient client = newPhoneBillRestClient();
    String customerName = "CUSTOMER";
    String callerNumber = "123-456-7890";
    String calleeNumber = "000-000-0000";
    String startTime = "06/2/2026 1:03 PM";
    String endTime = "7/15/2026 10:39 AM";
    PhoneCall phoneCall = new PhoneCall(callerNumber, calleeNumber, startTime, endTime);
    client.addPhoneCall(customerName, phoneCall);

    PhoneBill phoneBill = client.getPhoneBill(customerName);
    assertThat(phoneBill.getCustomer(), equalTo(customerName));
    assertThat(phoneBill.getPhoneCalls().size(), equalTo(1));
    assertThat(phoneBill.getPhoneCalls().iterator().next().getCaller(), equalTo(callerNumber));
  }

  @Test
  void test3ReturnARangeOfPhoneCall() throws IOException, ParserException {
    PhoneBillRestClient client = newPhoneBillRestClient();
    String customerName = "test";
    String callerNumber = "123-456-7890";
    String calleeNumber = "000-000-0000";
    String startTime = "06/2/2026 1:03 PM";
    String endTime = "7/15/2026 10:39 AM";
    PhoneCall phoneCall = new PhoneCall(callerNumber, calleeNumber, startTime, endTime);
    client.addPhoneCall(customerName, phoneCall);

    PhoneBill phoneBill = client.getPhoneBill(customerName, startTime, endTime);
    assertThat(phoneBill.getCustomer(), equalTo(customerName));
    assertThat(phoneBill.getPhoneCalls().size(), equalTo(1));
    assertThat(phoneBill.getPhoneCalls().iterator().next().getCaller(), equalTo(callerNumber));
  }

}
