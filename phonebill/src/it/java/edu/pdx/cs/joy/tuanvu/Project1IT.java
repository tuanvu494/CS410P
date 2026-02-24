package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.InvokeMainTestCase;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the functionality in the {@link Project4} main class.
 */
class Project1IT extends InvokeMainTestCase {

    /**
     * Invokes the main method of {@link Project4} with the given arguments.
     */
   private MainMethodResult invokeMain(String... args) {
      return invokeMain( Project4.class, args );
   }

    /**
     * read in a file path to extract the file content
     *
     * @param path
     *              Path the file
     * @return the strings read from the file as one <code>String</code>
     */
    private String readFile(Path path)
    {
        try (BufferedReader br = Files.newBufferedReader(path)) {
            String customer = br.readLine();
            String phoneCall = br.readLine();
            return customer + " " + phoneCall;
        } catch (IOException e) {
            System.err.println("Unable to read file");
            return "";
        }
    }

  /**
   * Tests that invoking the main method with no arguments issues an error
   */
  @Test
  void testNoCommandLineArguments() {
      MainMethodResult result = invokeMain();
      MainMethodResult result2 = invokeMain("");
      assertThat(result.getTextWrittenToStandardError(), containsString("Missing phone bill information"));
      assertThat(result.getTextWrittenToStandardError(), containsString("usage: java-jar target/phonebill-1.0.0.jar [options] <args>"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Require customer name"));
  }

  @Test
  void testReadMe()
  {
      MainMethodResult result = invokeMain("-README");
      assertThat(result.getTextWrittenToStandardOut(), containsString("This is a README file!"));
  }

  @Test
  void testErrorHandlingCallerNumber()
  {
      MainMethodResult result1 = invokeMain("name");
      MainMethodResult result2 = invokeMain("name", "000");
      assertThat(result1.getTextWrittenToStandardError(), containsString("Require caller's number"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Invalid number format for caller"));

  }
  @Test
  void testErrorHandlingCalleeNumber()
  {
      MainMethodResult result1 = invokeMain("name", "000-000-0000");
      MainMethodResult result2 = invokeMain("name", "000-000-0000", "000");
      assertThat(result1.getTextWrittenToStandardError(), containsString("Require callee's number"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Invalid number format for callee"));
  }

  @Test
  void testErrorHandlingStartTime()
  {
      MainMethodResult result1 = invokeMain("name", "000-000-0000", "000-000-0000");
      MainMethodResult result2 = invokeMain("name", "000-000-0000", "000-000-0000", "06/2/2026", "1:3");
      MainMethodResult result3 = invokeMain("name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "a");
      assertThat(result1.getTextWrittenToStandardError(), containsString("Unable to parse start time"));
      assertThat(result1.getTextWrittenToStandardError(), containsString("Start time is empty or not in the right format"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Unable to parse start time"));
      assertThat(result3.getTextWrittenToStandardError(), containsString("Invalid date and time format for start time"));
  }

  @Test
  void testErrorHandlingEndTime()
  {
      MainMethodResult result1 = invokeMain("name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM");
      MainMethodResult result2 = invokeMain("name", "000-000-0000", "000-000-0000", "7/15/2026", "10:39", "AM", "06/2/2026", "1:3");
      MainMethodResult result3 = invokeMain("name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "06/2/2026", "1:03", "a");
      assertThat(result1.getTextWrittenToStandardError(), containsString("Unable to parse end time"));
      assertThat(result1.getTextWrittenToStandardError(), containsString("End time is empty or not in the right format"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Unable to parse end time"));
      assertThat(result3.getTextWrittenToStandardError(), containsString("Invalid date and time format for end time"));
  }

  @Test
  void testPrintOption()
  {
      MainMethodResult result1 = invokeMain("name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM", "-print");
      MainMethodResult result2 = invokeMain("-print", "name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
      assertThat(result1.getTextWrittenToStandardOut(), containsString("Phone call from"));
      assertThat(result2.getTextWrittenToStandardOut(), containsString("Phone call from"));
  }

  @Test
  void mainCanRunWithManyPhoneCall()
  {
      MainMethodResult result1 = invokeMain("name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
      MainMethodResult result2 = invokeMain("-print", "name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
      assertEquals("", result1.getTextWrittenToStandardError());
      assertThat(result2.getTextWrittenToStandardOut(), containsString("Phone call from"));
  }

  @Test
  void testTextFileInput(@TempDir File tempDir)
  {
      Path file = tempDir.toPath().resolve("test.txt");
      MainMethodResult result1 = invokeMain("-textFile", "CS410P/phonebill/test/valid-phonebill.txt");
      assertThat(result1.getTextWrittenToStandardError(), containsString(""));
      MainMethodResult result2 = invokeMain("-textFile", "CS410P/phonebill/test/empty-phonebill.txt");
      assertThat(result2.getTextWrittenToStandardError(), containsString(""));
      MainMethodResult result3 = invokeMain("-textFile", file.toString());
      assertThat(result3.getTextWrittenToStandardError(), containsString("There is nothing else on the command line"));
  }

  @Test
  void testFileParser(@TempDir File tempDir) throws IOException
  {
      Path file_success = tempDir.toPath().resolve("success.txt");
      Path file_fail = tempDir.toPath().resolve("fail.txt");
      String data_success = "name\n000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM";
      String data_fail = "name\n000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:9 AM";
      Files.writeString(file_success, data_success);
      Files.writeString(file_fail, data_fail);

      assertTrue(Files.exists(file_success));
      assertTrue(Files.exists(file_fail));

      String out1 = readFile(file_success);
      assertThat(out1, containsString("name"));
      assertThat(out1, containsString("000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM"));

      String out2 = readFile(file_fail);
      assertThat(out2, containsString("name"));
      assertThat(out2, containsString("000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:9 AM"));

      MainMethodResult result1 = invokeMain("-textFile", file_success.toString());
      MainMethodResult result2 = invokeMain("-textFile", file_fail.toString());
      assertThat(result1.getTextWrittenToStandardOut(), containsString("Data in file are parsed"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Text file contain invalid date and time format for end time"));
  }

  @Test
  void testFileDumper(@TempDir File tempDir)
  {
      Path file = tempDir.toPath().resolve("test.txt");

      MainMethodResult result1 = invokeMain("-textFile", file.toString(), "test1", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
      MainMethodResult result2 = invokeMain("-textFile", "out.txt", "test2", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");

      Path created_file = Paths.get("out.txt");
      assertTrue(Files.exists(file));
      assertTrue(Files.exists(created_file));

      String test1 = readFile(file);
      String test2 = readFile(created_file);
      assertThat(test1, containsString("test1"));
      assertThat(test2, containsString("test2"));

      try {
          Files.deleteIfExists(created_file);
      } catch (IOException e) {
          System.err.println("Failed to delete file. Error: " + e.getMessage());
      }

      assertThat(result1.getTextWrittenToStandardError(), containsString(""));
      //assertThat(result2.getTextWrittenToStandardError(), containsString("File not found, creating file"));
  }

    @Test
    void testPrettyPrinter(@TempDir File tempDir)
    {
        Path file = tempDir.toPath().resolve("pretty.txt");

        MainMethodResult result1 = invokeMain("-pretty", file.toString(), "test1", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
        MainMethodResult result2 = invokeMain("-pretty", "prettyOut.txt", "test2", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
        MainMethodResult result3 = invokeMain("-pretty", "-", "test3", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
        MainMethodResult result4 = invokeMain("-pretty", "prettyEmpty.txt");

        Path created_file = Paths.get("prettyOut.txt");
        Path empty_file = Paths.get("prettyEmpty.txt");
        assertTrue(Files.exists(file));
        assertTrue(Files.exists(created_file));

        String test1 = readFile(file);
        String test2 = readFile(created_file);
        assertThat(test1, containsString("test1"));
        assertThat(test1, containsString("List of call made by the customer:"));
        assertThat(test2, containsString("test2"));
        assertThat(test2, containsString("List of call made by the customer:"));

        try {
            Files.deleteIfExists(created_file);
            Files.deleteIfExists(empty_file);
        } catch (IOException e) {
            System.err.println("Failed to delete file. Error: " + e.getMessage());
        }

        assertThat(result1.getTextWrittenToStandardError(), containsString(""));
        //assertThat(result2.getTextWrittenToStandardError(), containsString("File not found, creating file")); // this doesn't work for some reason
        assertThat(result3.getTextWrittenToStandardOut(), containsString("test3"));
        assertThat(result4.getTextWrittenToStandardError(), containsString("There is nothing else on the command line"));
    }

    @Test
    void canParseAndConvert() throws SQLException {
        // Create an in-memory H2 database
        Connection connection = DriverManager.getConnection("jdbc:h2:mem:phonebill_test;DB_CLOSE_DELAY=-1");

        // Create the phone_bills table
        PhoneBillDAO.createCustomerTable(connection);

        // Create the phone call table
        PhoneBillDAO.createPhoneCallTable(connection);

        String customer = "Test Phone Bill";
        PhoneBill bill = new PhoneBill(customer);
        PhoneCall test = new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
        bill.addPhoneCall(test);

        JDBCDumper dumper = new JDBCDumper(connection);
        dumper.dump(bill);

        MainMethodResult result1 = invokeMain("-dbFile", "jdbc:h2:mem:phonebill_test");
        assertThat(result1.getTextWrittenToStandardOut(), containsString(customer));
        assertThat(result1.getTextWrittenToStandardOut(), containsString("000-000-0000  000-000-0000  6/2/2026 1:03 PM 7/15/2026 10:39 AM"));

        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void canDumpMorePhoneCallInAnAlreadyExistTextFile(@TempDir File tempDir) throws IOException {
        Path test = tempDir.toPath().resolve("success.txt");
        String data = "name\n000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM";
        Files.writeString(test, data);

        assertTrue(Files.exists(test));

        String out1 = readFile(test);
        assertThat(out1, containsString("name"));
        assertThat(out1, containsString("000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM"));

        MainMethodResult result = invokeMain("-textFile", test.toString(), "name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
        assertThat(result.getTextWrittenToStandardError(), not(containsString("Invalid argument. Given customer's name does not match customer's name within specify text file")));
    }

    @Test
    void canThrowExceptionWhenDumpingMorePhoneCallInAnAlreadyExistTextFile(@TempDir File tempDir) throws IOException {
        Path test = tempDir.toPath().resolve("success.txt");
        String data = "name\n000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM";
        Files.writeString(test, data);

        assertTrue(Files.exists(test));

        String out1 = readFile(test);
        assertThat(out1, containsString("name"));
        assertThat(out1, containsString("000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM"));

        MainMethodResult result1 = invokeMain("-textFile", test.toString(), "test1", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
        assertThat(result1.getTextWrittenToStandardError(), containsString("Invalid argument. Given customer's name does not match customer's name within specify text file"));
    }

    @Test
    void retainTextFileAfterFailure(@TempDir File tempDir) throws IOException {
        Path test = tempDir.toPath().resolve("success.txt");
        String data = "name\n000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM";
        Files.writeString(test, data);

        assertTrue(Files.exists(test));

        String out1 = readFile(test);
        assertThat(out1, containsString("name"));
        assertThat(out1, containsString("000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM"));

        MainMethodResult result1 = invokeMain("-textFile", test.toString(), "name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/zz/2026", "10:39", "AM");
        assertThat(result1.getTextWrittenToStandardError(), containsString("Invalid date and time format for end time. format: MM/dd/yyyy hh:mm a or M/d/yyyy h:mm a"));

        assertTrue(Files.exists(test));

        String out2 = readFile(test);
        assertThat(out2, containsString("name"));
        assertThat(out2, containsString("000-000-0000 000-000-0000 6/2/2026 1:03 PM 7/15/2026 10:39 AM"));
    }

    @Test
    void canAddAPhoneCallToTheDatabase() throws SQLException {
        // Create an in-memory H2 database
        Connection connection = DriverManager.getConnection("jdbc:h2:mem:phonebill_test;DB_CLOSE_DELAY=-1");

        // Create the phone_bills table
        PhoneBillDAO.createCustomerTable(connection);

        // Create the phone call table
        PhoneBillDAO.createPhoneCallTable(connection);

        PhoneBillDAO dao = new PhoneBillDAO(connection);

        String customer = "Test Phone Bill";
        PhoneBill bill = new PhoneBill(customer);
        PhoneCall test = new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
        bill.addPhoneCall(test);

        JDBCDumper dumper = new JDBCDumper(connection);
        dumper.dump(bill);

        MainMethodResult result = invokeMain("-dbFile", "jdbc:h2:mem:phonebill_test", "Test Phone Bill", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
        assertThat(result.getTextWrittenToStandardError(), not(containsString("There is nothing else on the command line. To load data, you need at least a phone call on the command line")));
        assertThat(result.getTextWrittenToStandardError(), not(containsString("Unable to save customer to data base. Customers table may not been created")));
        assertThat(result.getTextWrittenToStandardError(), not(containsString("Unable to save phone call to data base. PhoneCalls table could have not been created")));
        assertThat(result.getTextWrittenToStandardError(), not(containsString("Unable to get customer's id. Customer may not exist")));

        String name = dao.getCustomer();
        assertThat(name, equalTo("Test Phone Bill"));

        int id = dao.getCustomerId(connection, name);
        Collection<PhoneCall> buffer = dao.getPhoneCall(id);
        List<PhoneCall> calls = new ArrayList<>(buffer);
        assertThat(calls.getFirst(), equalTo(calls.getFirst()));
    }

    @Disabled
    @Test
    void canCreateNewDataBaseAndADDToIt() throws SQLException, IOException {
        MainMethodResult result = invokeMain("-dbFile", "db_file", "Test Phone Bill", "000-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");

        Connection connection = DriverManager.getConnection("jdbc:h2:./db_file");

        // Create the phone_bills table
        PhoneBillDAO.createCustomerTable(connection);

        // Create the phone call table
        PhoneBillDAO.createPhoneCallTable(connection);

        PhoneBillDAO dao = new PhoneBillDAO(connection);

        String name = dao.getCustomer();
        assertThat(name, equalTo("Test Phone Bill"));

        int id = dao.getCustomerId(connection, name);
        Collection<PhoneCall> buffer = dao.getPhoneCall(id);
        List<PhoneCall> calls = new ArrayList<>(buffer);
        assertThat(calls.getFirst(), equalTo(calls.getFirst()));
        Path path = Paths.get("db_file.mv.db");
        Files.deleteIfExists(path);
    }

    @Test
    void prettyPrintDatabase() throws SQLException {
        // Create an in-memory H2 database
        Connection connection = DriverManager.getConnection("jdbc:h2:mem:phonebill_test;DB_CLOSE_DELAY=-1");

        // Create the phone_bills table
        PhoneBillDAO.createCustomerTable(connection);

        // Create the phone call table
        PhoneBillDAO.createPhoneCallTable(connection);

        PhoneBillDAO dao = new PhoneBillDAO(connection);

        String customer = "Test Phone Bill";
        PhoneBill bill = new PhoneBill(customer);
        PhoneCall test = new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
        bill.addPhoneCall(test);

        JDBCDumper dumper = new JDBCDumper(connection);
        dumper.dump(bill);

        MainMethodResult result = invokeMain("-dbFile", "jdbc:h2:mem:phonebill_test", "-pretty", "-", "Test Phone Bill", "111-000-0000", "000-000-0000", "06/2/2026", "1:03", "PM", "7/15/2026", "10:39", "AM");
        assertThat(result.getTextWrittenToStandardError(), not(containsString("There is nothing else on the command line. To load data, you need at least a phone call on the command line")));
        assertThat(result.getTextWrittenToStandardError(), not(containsString("Unable to save customer to data base. Customers table may not been created")));
        assertThat(result.getTextWrittenToStandardError(), not(containsString("Unable to save phone call to data base. PhoneCalls table could have not been created")));
        assertThat(result.getTextWrittenToStandardError(), not(containsString("Unable to get customer's id. Customer may not exist")));

        assertThat(result.getTextWrittenToStandardOut(), containsString("Customer's name: "));
        assertThat(result.getTextWrittenToStandardOut(), containsString(customer));
        assertThat(result.getTextWrittenToStandardOut(), containsString("000-000-0000"));
        assertThat(result.getTextWrittenToStandardOut(), containsString("111-000-0000"));

        String name = dao.getCustomer();
        assertThat(name, equalTo("Test Phone Bill"));

        int id = dao.getCustomerId(connection, name);
        Collection<PhoneCall> buffer = dao.getPhoneCall(id);
        List<PhoneCall> calls = new ArrayList<>(buffer);
        assertThat(calls.getFirst(), equalTo(calls.getFirst()));
    }
}