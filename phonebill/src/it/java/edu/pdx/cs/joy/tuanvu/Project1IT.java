package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.InvokeMainTestCase;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the functionality in the {@link Project2} main class.
 */
class Project1IT extends InvokeMainTestCase {

    /**
     * Invokes the main method of {@link Project2} with the given arguments.
     */
   private MainMethodResult invokeMain(String... args) {
      return invokeMain( Project2.class, args );
   }

  /**
   * Tests that invoking the main method with no arguments issues an error
   */
  @Test
  void testNoCommandLineArguments() {
      MainMethodResult result = invokeMain();
      MainMethodResult result2 = invokeMain("");
      assertThat(result.getTextWrittenToStandardError(), containsString("Missing phone bill information"));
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
      assertThat(result1.getTextWrittenToStandardError(), containsString("Require the date and time the call start"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Invalid date and time format for start time"));
  }

  @Test
  void testErrorHandlingEndTime()
  {
      MainMethodResult result1 = invokeMain("name", "000-000-0000", "000-000-0000", "06/2/2026", "1:03");
      MainMethodResult result2 = invokeMain("name", "000-000-0000", "000-000-0000", "7/15/2026", "10:39", "06/2/2026", "1:3");
      assertThat(result1.getTextWrittenToStandardError(), containsString("Require the date and time the call end"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Invalid date and time format for end time"));
  }

  @Test
  void testPrintOption()
  {
      MainMethodResult result1 = invokeMain("name", "000-000-0000", "000-000-0000", "7/15/2026", "10:39", "06/2/2026", "1:03", "-print");
      MainMethodResult result2 = invokeMain("-print", "name", "000-000-0000", "000-000-0000", "7/15/2026", "10:39", "06/2/2026", "1:03");
      assertThat(result1.getTextWrittenToStandardOut(), containsString("Phone call from"));
      assertThat(result2.getTextWrittenToStandardOut(), containsString("Phone call from"));
  }

  @Test
  void testTextFileInput(@TempDir File tempDir)
  {
      File textFile = new File(tempDir, "test.txt");
      textFile.deleteOnExit();
      MainMethodResult result1 = invokeMain("-textFile", "CS410P/phonebill/test/valid-phonebill.txt");
      assertThat(result1.getTextWrittenToStandardError(), containsString(""));
      MainMethodResult result2 = invokeMain("-textFile", "CS410P/phonebill/test/empty-phonebill.txt");
      assertThat(result2.getTextWrittenToStandardError(), containsString(""));
      MainMethodResult result3 = invokeMain("-textFile", "test.txt");
      assertThat(result3.getTextWrittenToStandardError(), containsString(""));
  }

  @Test
  void testDumperForNonExistFile()
  {
      MainMethodResult result1 = invokeMain("-textFile", "CS410P/phonebill/test/out.txt");
      assertThat(result1.getTextWrittenToStandardError(), containsString("File not found, creating file"));
      assertThat(result1.getTextWrittenToStandardError(), containsString("Require customer name"));
  }
  @Test
  void testFileParser(@TempDir File tempDir) throws IOException
  {
      File textFile_success = new File(tempDir, "success.txt");
      textFile_success.deleteOnExit();
      File textFile_fail = new File(tempDir, "fail.txt");
      textFile_fail.deleteOnExit();
      FileWriter writer_fail = getFileWriter(textFile_success, textFile_fail);
      writer_fail.flush();
      writer_fail.close();

      MainMethodResult result1 = invokeMain("-textFile", "success.txt");
      MainMethodResult result2 = invokeMain("-textFile", "fail.txt");
      assertThat(result1.getTextWrittenToStandardOut(), containsString("Data in file are parsed"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Invalid date and time format for end time"));
  }

    private static @NonNull FileWriter getFileWriter(File textFile_success, File textFile_fail) throws IOException {
        String data_success = "000-000-0000 000-000-0000 06/2/2026 1:03 7/15/2026 10:39";
        String data_fail = "000-000-0000 000-000-0000 06/2/2026 1:03 7/15/2026 10:9";

        FileWriter writer_success = new FileWriter(textFile_success);
        writer_success.write("name\n");
        writer_success.write(data_success);
        writer_success.flush();
        writer_success.close();

        FileWriter writer_fail = new FileWriter(textFile_fail);
        writer_fail.write("name\n");
        writer_fail.write(data_fail);
        return writer_fail;
    }
}