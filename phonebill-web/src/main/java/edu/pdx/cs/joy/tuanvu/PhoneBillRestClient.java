package edu.pdx.cs.joy.tuanvu;

import com.google.common.annotations.VisibleForTesting;
import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.web.HttpRequestHelper;
import edu.pdx.cs.joy.web.HttpRequestHelper.Response;
import edu.pdx.cs.joy.web.HttpRequestHelper.RestException;

import java.io.IOException;
import java.io.StringReader;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static java.net.HttpURLConnection.HTTP_OK;

/**
 * A helper class for accessing the rest client.  Note that this class provides
 * an example of how to make gets and posts to a URL.  You'll need to change it
 * to do something other than just send dictionary entries.
 */
public class PhoneBillRestClient {

    private static final String WEB_APP = "phonebill";
    private static final String SERVLET = "calls";

  private final HttpRequestHelper http;


    /**
     * Creates a client to the Phone Bil REST service running on the given host and port
     * @param hostName The name of the host
     * @param port The port
     */
    public PhoneBillRestClient( String hostName, int port )
    {
      this(new HttpRequestHelper(String.format("http://%s:%d/%s/%s", hostName, port, WEB_APP, SERVLET)));
    }

  @VisibleForTesting
  PhoneBillRestClient(HttpRequestHelper http) {
    this.http = http;
  }

  /** get all the customer's PhoneBill
   * @param customerName The name of the customer
   * @throws IOException when the server is not on
   * @throws ParserException when the parser fail to parse the content
   */
  public PhoneBill getPhoneBill(String customerName) throws IOException, ParserException {
    Response response = http.get(Map.of(PhoneBillServlet.CUSTOMER_PARAMETER, customerName));
    throwExceptionIfNotOkayHttpStatus(response);
    String content = response.getContent();

    TextParser parser = new TextParser(new StringReader(content));
    return parser.parse();
  }

  /** get all the customer's PhoneBill
   * @param customerName The name of the customer
   * @param startTime the time to begin returning phone bills
   * @param endTime the time to stop returning phone bills
   * @throws IOException when the server is not on
   * @throws ParserException when the parser fail to parse the content
   */
  public PhoneBill getPhoneBill(String customerName, String startTime, String endTime) throws IOException, ParserException {
    Response response = http.get(Map.of(PhoneBillServlet.CUSTOMER_PARAMETER, customerName,
            PhoneBillServlet.START_TIME_PARAMETER, startTime,
            PhoneBillServlet.END_TIME_PARAMETER, endTime));

    throwExceptionIfNotOkayHttpStatus(response);
    String content = response.getContent();

    TextParser parser = new TextParser(new StringReader(content));
    return parser.parse();
  }

    public void addPhoneCall(String customerName, PhoneCall phoneCall) throws IOException {
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/uuuu h:mm a");
      String startTime = phoneCall.getStartAsLocalDateTime().format(formatter);
      String endTime = phoneCall.getEndAsLocalDateTime().format(formatter);

      Response response = http.post(Map.of(PhoneBillServlet.CUSTOMER_PARAMETER, customerName,
              PhoneBillServlet.CALLER_NUMBER_PARAMETER, phoneCall.getCaller(),
              PhoneBillServlet.CALLEE_NUMBER_PARAMETER, phoneCall.getCallee(),
              PhoneBillServlet.START_TIME_PARAMETER, startTime,
              PhoneBillServlet.END_TIME_PARAMETER, endTime));
      throwExceptionIfNotOkayHttpStatus(response);
    }

  public void removeAllPhoneBill() throws IOException {
      Response response = http.delete(Map.of());
      throwExceptionIfNotOkayHttpStatus(response);
    }

    private void throwExceptionIfNotOkayHttpStatus(Response response) {
      int code = response.getHttpStatusCode();
      if (code != HTTP_OK) {
        String message = response.getContent();
        throw new RestException(code, message);
      }
    }

}
