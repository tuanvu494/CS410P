package edu.pdx.cs.joy.tuanvu;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import static edu.pdx.cs.joy.tuanvu.Project2.*;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * A unit test for code in the <code>Project1</code> class.  This is different
 * from <code>Project1IT</code> which is an integration test (and can capture data)
 * written to {@link System#out} and the like.
 */
class Project1Test {

  @Test
  void readmeCanBeReadAsResource() throws IOException {
    try (
      InputStream readme = Project2.class.getResourceAsStream("README.txt")
    ) {
      assertThat(readme, not(nullValue()));
      BufferedReader reader = new BufferedReader(new InputStreamReader(readme));
      String line = reader.readLine();
      assertThat(line, containsString("This is a README file!"));
    }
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
  void testClosingFileReader() throws IOException {
    BufferedReader br_fail = Mockito.mock(BufferedReader.class);
    BufferedReader br_normal = Mockito.mock(BufferedReader.class);
    Mockito.doThrow(new IOException()).when(br_fail).close();
    closeStream((BufferedReader) null);
    closeStream(br_normal);
    verify(br_normal, times(1)).close();
    closeStream(br_fail);
    verify(br_fail).close();
  }
}
