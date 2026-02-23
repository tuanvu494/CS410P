package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.ParserException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static edu.pdx.cs.joy.tuanvu.Project3.isValidDateAndTime;
import static edu.pdx.cs.joy.tuanvu.Project3.isValidNumberFormat;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class TextParserTest {

  @Test
  void validTextFileCanBeParsed() throws ParserException {
    InputStream resource = getClass().getResourceAsStream("valid-phonebill.txt");
    assertThat(resource, notNullValue());

    TextParser parser = new TextParser(new InputStreamReader(resource));
    PhoneBill bill = parser.parse();
    assertThat(bill.getCustomer(), equalTo("Test Phone Bill"));
  }

  @Test
  void invalidTextFileThrowsParserException() {
    InputStream resource = getClass().getResourceAsStream("empty-phonebill.txt");
    assertThat(resource, notNullValue());

    TextParser parser = new TextParser(new InputStreamReader(resource));
    assertThrows(ParserException.class, parser::parse);
  }

  @Test
  void testNumberValidation()
  {
    assertTrue(isValidNumberFormat("000-000-0000"));
    assertFalse(isValidNumberFormat("000-000-00-00"));
    assertFalse(isValidNumberFormat("000"));
  }

  @Test
  void testDateTimeValidation()
  {
    assertTrue(isValidDateAndTime("7/15/2026 10:39 AM"));
    assertTrue(isValidDateAndTime("06/2/2026 1:03 PM"));
    assertFalse(isValidDateAndTime("2/2026 1:03"));
    assertFalse(isValidDateAndTime("06/2/2026 1"));
    assertFalse(isValidDateAndTime("7/15/2026 10:39"));
    assertFalse(isValidDateAndTime("06/2/2026 1:03 P"));
  }

  @Test
  void parserErrorHandlingCaller(@TempDir File tempDir) throws IOException {
    File textFile = new File(tempDir, "test.txt");
    textFile.deleteOnExit();
    String data = "000";
    FileWriter fw = new FileWriter(textFile);
    fw.write("name\n");
    fw.write(data);
    fw.flush();
    fw.close();

    TextParser parser = new TextParser(new FileReader(textFile));
    ParserException e = assertThrows(ParserException.class, parser::parse);
    assertThat(e.getMessage(), containsString("Text file contain invalid number format for caller"));
  }

  @Test
  void parserErrorHandlingCallee(@TempDir File tempDir) throws IOException {
    File textFile = new File(tempDir, "test.txt");
    textFile.deleteOnExit();
    String data = "000-000-0000 000";
    FileWriter fw = new FileWriter(textFile);
    fw.write("name\n");
    fw.write(data);
    fw.flush();
    fw.close();

    TextParser parser = new TextParser(new FileReader(textFile));
    ParserException e = assertThrows(ParserException.class, parser::parse);
    assertThat(e.getMessage(), containsString("Text file contain invalid number format for callee"));
  }

  @Test
  void parserErrorHandlingStartDateAndTime(@TempDir File tempDir) throws IOException {
    File textFile = new File(tempDir, "test.txt");
    textFile.deleteOnExit();
    String data = "000-000-0000 000-000-0000 06/2/2026 1:03 a";
    FileWriter fw = new FileWriter(textFile);
    fw.write("name\n");
    fw.write(data);
    fw.flush();
    fw.close();

    TextParser parser = new TextParser(new FileReader(textFile));
    ParserException e = assertThrows(ParserException.class, parser::parse);
    assertThat(e.getMessage(), containsString("Text file contain invalid date and time format for start time"));
  }

  @Test
  void parserErrorHandlingEndDateAndTime(@TempDir File tempDir) throws IOException {
    File textFile = new File(tempDir, "test.txt");
    textFile.deleteOnExit();
    String data = "000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:9 a";
    FileWriter fw = new FileWriter(textFile);
    fw.write("name\n");
    fw.write(data);
    fw.flush();
    fw.close();

    TextParser parser = new TextParser(new FileReader(textFile));
    ParserException e = assertThrows(ParserException.class, parser::parse);
    assertThat(e.getMessage(), containsString("Text file contain invalid date and time format for end time"));
  }

  @Test
  void canGetNewSortPhoneList(@TempDir File tempDir) throws IOException {
    File textFile = new File(tempDir, "test.txt");
    textFile.deleteOnExit();
    String data = "name\n000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM";
    FileWriter fw = new FileWriter(textFile);
    fw.write(data);
    fw.write("\n000-000-0000 000-000-0000 07/2/2026 1:03 PM 8/15/2026 10:39 AM");
    fw.flush();
    fw.close();

    PhoneBill bill;
    try (BufferedReader reader = new BufferedReader(new FileReader(textFile))) {
      TextParser parser = new TextParser(reader);
      String name = reader.readLine();
      bill = parser.resortingFile(reader, name);
      bill.addPhoneCall(new PhoneCall("111-111-1111", "111-111-1111", "04/2/2026 1:03 PM", "5/15/2026 10:39 AM"));
    }

    Collection<PhoneCall> buffer = bill.getPhoneCalls();
    List<PhoneCall> calls = new ArrayList<>(buffer);

    assertThat(calls.getFirst().toString(), containsString("111-111-1111"));
    assertThat(calls.get(1).toString(), containsString("6/2/26, 1:03 PM"));
    assertThat(calls.get(2).toString(), containsString("7/2/26, 1:03 PM"));
  }
}
