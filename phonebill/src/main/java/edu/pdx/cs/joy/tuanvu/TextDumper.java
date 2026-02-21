package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * A skeletal implementation of the <code>TextDumper</code> class for Project 2.
 */
public class TextDumper implements PhoneBillDumper<PhoneBill>{
  private final Writer writer;
  private boolean appending = false;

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
        if (!appending) {
            pw.println(bill.getCustomer());
        }
        for (PhoneCall phoneCall : calls) {
            pw.println(phoneCall.returnFormatedAll());
        }

      pw.flush();
    }
  }

  public void checkCustomer(String textFileName, String cmdName) throws IOException {
      if (!textFileName.equals(cmdName)) {
        throw new IllegalArgumentException("Customer name does not match the customer name in text file");
      }
    appending = true;
  }
}

