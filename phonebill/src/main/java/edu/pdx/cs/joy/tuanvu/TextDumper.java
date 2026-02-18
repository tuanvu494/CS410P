package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * A skeletal implementation of the <code>TextDumper</code> class for Project 2.
 */
public class TextDumper implements PhoneBillDumper<PhoneBill> {
  private final Writer writer;

  public TextDumper(Writer writer) {
    this.writer = writer;
  }

  @Override
  public void dump(PhoneBill bill) {
    Collection<PhoneCall> buffer = bill.getPhoneCalls();
    List<PhoneCall> calls = new ArrayList<>(buffer);
    try (
      PrintWriter pw = new PrintWriter(this.writer)
    ) {
      pw.println(bill.getCustomer());
        for (PhoneCall phoneCall : calls) {
            pw.println(phoneCall.returnFormatedAll());
        }

      pw.flush();
    }
  }
}

