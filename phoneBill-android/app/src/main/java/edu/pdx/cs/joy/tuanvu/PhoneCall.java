package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.AbstractPhoneCall;
import org.jspecify.annotations.NonNull;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.FormatStyle;

/**
 * This class crate a phone call a customer has made
 *
 * @author Tuan Vu
 */
public class PhoneCall extends AbstractPhoneCall implements Comparable<PhoneCall> {
    private String caller; //The caller's number
    private String callee; //The callee's number
    private LocalDateTime start; //Time that the call begin
    private LocalDateTime end; //Time that the call end
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/uuuu h:mm a");

    /**
     * PhoneCall's parameter constructor
     *
     * @param caller
     *              the input caller as <code>String</code>
     * @param callee
     *              the input callee as <code>String</code>
     * @param start
     *              the input start time as <code>String</code>
     * @param end
     *              the input end time as <code>String</code>
     */
    public PhoneCall(String caller, String callee, String start, String end) {
        super();
        this.caller = caller;
        this.callee = callee;

        if(this.caller == null || this.caller.isEmpty())
            try {
                throw new RuntimeException("Require caller's number");
            } catch (RuntimeException e)
            {
                System.err.println(e.getMessage());
                return;
            }

        if(this.callee == null || this.callee.isEmpty())
            try {
                throw new RuntimeException("Require callee's number");
            } catch (RuntimeException e)
            {
                System.err.println(e.getMessage());
            }

        try {
            this.start = LocalDateTime.parse(start, formatter);
        } catch (DateTimeParseException e) {
            System.err.println("Unable to parse start time");
            System.err.println("Start time is empty or not in the right format");
            return;
        }

        try {
            this.end = LocalDateTime.parse(end, formatter);
        } catch (DateTimeParseException e) {
            System.err.println("Unable to parse end time");
            System.err.println("End time is empty or not in the right format");
            return;
        }

        if (this.start.isAfter(this.end)) {
            throw new IllegalArgumentException("Invalid argument. Start time cannot be after end time");
        }
    }
    /**
     * PhoneCall's default constructor
     *
     */
    public PhoneCall() {

    }

    /**
     * return the caller's number
     *
     * @return caller's number as <code>String</code>
     */
    @Override
    public String getCaller() {
        //throw new UnsupportedOperationException("This method is not implemented yet");
        return this.caller;
    }

    /**
     * return the callee's number
     *
     * @return callee's number as <code>String</code>
     */
    @Override
    public String getCallee() {
        //return "This method is not implemented yet";
        return this.callee;
    }

    /**
     * return the start time of the call
     *
     * @return the start time of the call as <code>String</code>
     */
    @Override
    public String getBeginTimeString() {
        //throw new UnsupportedOperationException("This method is not implemented yet");
        return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).format(start);
    }

    /**
     * return the time the call end
     *
     * @return the end time of the call as <code>String</code>
     */
    @Override
    public String getEndTimeString() {
        //throw new UnsupportedOperationException("This method is not implemented yet");
        return DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).format(end);
    }

    /**
     * return the start time the call end
     *
     * @return the start time of the call as <code>LocalDateTime</code>
     */
    public LocalDateTime getStartAsLocalDateTime() {
        return this.start;
    }

    /**
     * return the end time the call end
     *
     * @return the end time of the call as <code>LocalDateTime</code>
     */
    public LocalDateTime getEndAsLocalDateTime() {
        return this.end;
    }

    @Override
    public int compareTo(@NonNull PhoneCall o) {
        return this.start.compareTo(o.start);
    }

    /**
     * return the duration of the call in minutes
     *
     * @return the duration as <code>long</code>
     */
    public long getDurationInMinutes() {
        Duration duration = Duration.between(this.start, this.end);
        return duration.abs().toMinutes();
    }

    /**
     * return the phone call like the command for file reading
     *
     * @return the phone call input as <code>String</code>
     */
    public String returnFormatedAll() {

        String start_time = this.start.format(formatter);
        String end_time = this.end.format(formatter);

        return this.caller + " " + this.callee + " " + start_time + " " + end_time;
    }
}
