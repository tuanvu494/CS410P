package edu.pdx.cs.joy.tuanvu;

import com.google.common.annotations.VisibleForTesting;
import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class PrettyPrinter implements PhoneBillDumper<PhoneBill> {
    private final Writer writer;

    @VisibleForTesting
    static String formatWordCount(int count )
    {
        return String.format( "Dictionary on server contains %d words", count );
    }

    @VisibleForTesting
    static String formatDictionaryEntry(String word, String definition )
    {
        return String.format("  %s -> %s", word, definition);
    }


    public PrettyPrinter(Writer writer) {
        this.writer = writer;
    }

    @Override
    public void dump(PhoneBill phoneBill) {
        Collection<PhoneCall> buffer = phoneBill.getPhoneCalls();
        List<PhoneCall> calls = new ArrayList<>(buffer);
        try (
                PrintWriter pw = new PrintWriter(this.writer)
        ) {
            pw.println("Customer's name: " + phoneBill.getCustomer());
            pw.println("List of call made by the customer:");
            for (PhoneCall phoneCall : calls) {
                long duration = phoneCall.getDurationInMinutes();
                String hardStart = phoneCall.getBeginTimeString();
                String hardEnd = phoneCall.getEndTimeString();
                String normal_start = hardStart.replace(' ', ' ');
                String normal_end = hardEnd.replace(' ', ' ');
                pw.println("Phone call made by the number " + phoneCall.getCaller() + " to number " + phoneCall.getCallee()
                        + " from " + normal_start + " to " + normal_end
                        + " in " + duration + " minutes");
            }
            pw.flush();
        }
    }
}
