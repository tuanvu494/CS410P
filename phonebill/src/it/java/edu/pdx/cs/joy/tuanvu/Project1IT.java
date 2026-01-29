package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.InvokeMainTestCase;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the functionality in the {@link Project1} main class.
 */
class Project1IT extends InvokeMainTestCase {

    /**
     * Invokes the main method of {@link Project1} with the given arguments.
     */
   private MainMethodResult invokeMain(String... args) {
      return invokeMain( Project1.class, args );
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
}