package edu.pdx.cs.joy.tuanvu;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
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
    PhoneCall test = new PhoneCall("some","one", "num", "num");
    assertEquals("some",  test.getCaller());
    assertEquals("one",  test.getCallee());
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
    PhoneBill test = new PhoneBill("someone");
    PhoneCall testCall = new PhoneCall("some", "one", "num", "num");
    test.addPhoneCall(testCall);
    List<PhoneCall> testList = new ArrayList<>(test.getPhoneCalls());
    assertTrue(testList.contains(testCall));
  }
}
