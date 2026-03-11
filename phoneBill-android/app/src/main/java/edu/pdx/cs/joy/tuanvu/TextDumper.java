package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    public void dumpBetween(PhoneBill bill, String startTime, String endTime) {
        try (
                PrintWriter pw = new PrintWriter(this.writer)
        ){
            pw.println(bill.getCustomer());
            for (PhoneCall phoneCall : bill.getPhoneCalls()) {
                try {
                    if(phoneCall.getStartAsLocalDateTime().isBefore(convertToLocalDateTime(startTime))) {
                        continue;
                    }
                    if(phoneCall.getStartAsLocalDateTime().isAfter(convertToLocalDateTime(endTime))) {
                        break;
                    }
                } catch (DateTimeParseException e) {
                    System.err.println("Given time string is in incorrect format. Format: M/d/uuuu h:mm a");
                    return;
                }
                pw.println(phoneCall.returnFormatedAll());
            }

            pw.flush();
        }
    }

    private LocalDateTime convertToLocalDateTime(String timeString) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/uuuu h:mm a");
        return LocalDateTime.parse(timeString, formatter);
    }
}
