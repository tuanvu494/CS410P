package edu.pdx.cs.joy.tuanvu;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the {@link PhoneCall} class.
 *
 * You'll need to update these unit tests as you build out your program.
 */
public class PhoneCallTest {

  @Test
  void forProject1ItIsOkayIfGetBeginTimeReturnsNull() {
    PhoneCall call = new PhoneCall();
    assertThat(call.getBeginTime(), is(nullValue()));
  }

  @Test
  void testingForGetCallerAndGetCallee(){
    try {
      PhoneCall test = new PhoneCall("some","one", "num", "num");
      assertEquals("some",  test.getCaller());
      assertEquals("one",  test.getCallee());
    } catch (DateTimeParseException ignored) {

    }
  }

  @Test
  void testingForGetCustomer()
  {
    PhoneBill test = new PhoneBill("someone");
    assertEquals("someone", test.getCustomer());
  }

  @Test
  void testingForListOfPhoneCallReturn()
  {
      try {
          PhoneBill test = new PhoneBill("someone");
          PhoneCall testCall = new PhoneCall("some", "one", "num", "num");
          test.addPhoneCall(testCall);
          List<PhoneCall> testList = new ArrayList<>(test.getPhoneCalls());
          assertTrue(testList.contains(testCall));
      } catch (DateTimeParseException ignored) {

      }
  }

  @Test
  void testGetStartTimeAndGetEndTime()
  {
    PhoneCall testCall = new PhoneCall("some", "one", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
    assertEquals("6/2/26, 1:03 PM", testCall.getBeginTimeString());
    assertEquals("7/15/26, 10:39 AM", testCall.getEndTimeString());
  }

  @Test
  void getStartAndEndTimeAsLocalDateTime() {
      PhoneCall testCall = new PhoneCall("some", "one", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/uuuu h:mm a");

      LocalDateTime testStart = LocalDateTime.parse("06/2/2026 1:03 PM", formatter);
      LocalDateTime testEnd = LocalDateTime.parse("7/15/2026 10:39 AM", formatter);

      assertEquals(testStart, testCall.getStartAsLocalDateTime());
      assertEquals(testEnd, testCall.getEndAsLocalDateTime());
  }

  @Test
  void testCompareTo()
  {
      PhoneCall testCall1 = new PhoneCall("some", "one", "7/15/2026 10:39 AM", "08/2/2026 1:03 PM");
      PhoneCall testCall2 = new PhoneCall("some", "one", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
      assertEquals(1, testCall1.compareTo(testCall2));
      assertEquals(-1, testCall2.compareTo(testCall1));
      assertEquals(0, testCall1.compareTo(testCall1));
  }

  @Test
  void testSortWithDifferentStartTime()
  {
      PhoneBill test = new PhoneBill("someone");
      PhoneCall testCall1 = new PhoneCall("some", "one", "7/15/2026 10:39 AM", "08/2/2026 1:03 PM");
      PhoneCall testCall2 = new PhoneCall("some", "one", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
      test.addPhoneCall(testCall1);
      test.addPhoneCall(testCall2);
      Collection<PhoneCall> buffer = test.getPhoneCalls();
      List<PhoneCall> calls = new ArrayList<>(buffer);

      assertThat(calls.getFirst(), equalTo(testCall2));
  }

  @Test
  void testGetMinutes()
  {
      PhoneCall testCall1 = new PhoneCall("some", "one", "06/2/2026 10:39 AM", "06/2/2026 10:49 AM");
      assertEquals(10L, testCall1.getDurationInMinutes());
  }

  @Test
  void throwExceptionWhenStartIsAfterEnd() {
      IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new PhoneCall("some", "one", "7/15/2026 10:39 AM", "06/2/2026 1:03 PM"));
      assertThat(e.getMessage(), containsString("Invalid argument. Start time cannot be after end time"));
  }

  @Test
  void testSortWithSameStartTime() {
      PhoneBill test = new PhoneBill("someone");
      PhoneCall testCall1 = new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
      PhoneCall testCall2 = new PhoneCall("111-111-1111", "111-111-1111", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
      test.addPhoneCall(testCall1);
      test.addPhoneCall(testCall2);
      Collection<PhoneCall> buffer = test.getPhoneCalls();
      List<PhoneCall> calls = new ArrayList<>(buffer);

      assertThat(calls.getFirst(), equalTo(testCall1));
  }
}
