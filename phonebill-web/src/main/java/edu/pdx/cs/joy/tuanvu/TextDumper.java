package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.util.Map;

public class TextDumper implements PhoneBillDumper<PhoneBill> {
  private final Writer writer;

  public TextDumper(Writer writer) {
    this.writer = writer;
  }

  @Override
  public void dump(PhoneBill bill) {
    try (
            PrintWriter pw = new PrintWriter(this.writer)
    ){
      pw.println(bill.getCustomer());
      bill.getPhoneCalls().forEach(phoneCall -> pw.println(phoneCall.returnFormatedAll()));

      pw.flush();
    }
  }
}
