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
      assertThat(result.getTextWrittenToStandardError(), containsString("Missing phone bill information"));
  }

  @Test
  void testReadMe()
  {
      MainMethodResult result = invokeMain("-README");
      assertThat(result.getTextWrittenToStandardOut(), containsString("This is a README file!"));
  }
/*
  @Test
  void testErrorHandlingCallerNumber()
  {
      MainMethodResult result1 = invokeMain("name");
      MainMethodResult result2 = invokeMain("name", "000");
      MainMethodResult result3 = invokeMain("name", "000-000-0000");
      assertThat(result1.getTextWrittenToStandardError(), containsString("Invalid number format for caller"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Invalid number format for caller"));
      assertThat(result3.getTextWrittenToStandardError(), containsString(""));
  }
  @Test
  void testErrorHandlingCalleeNumber()
  {
      MainMethodResult result1 = invokeMain("name", "000-000-0000");
      MainMethodResult result2 = invokeMain("name", "000-000-0000", "000");
      MainMethodResult result3 = invokeMain("name", "000-000-0000", "000-000-0000");
      assertThat(result1.getTextWrittenToStandardError(), containsString("Invalid number format for callee"));
      assertThat(result2.getTextWrittenToStandardError(), containsString("Invalid number format for callee"));
      assertThat(result3.getTextWrittenToStandardError(), containsString(""));
  }

  @Test
  void testErrorHandlingStartTime()
  {

  }

  @Test
  void testErrorHandlingEndTime()
  {

  }

  @Test
  void testPrintOption()
  {

  }*/
}