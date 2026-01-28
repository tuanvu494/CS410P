package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.AbstractPhoneCall;

/**
 * This class crate a phone call a customer has made
 *
 * @author Tuan Vu
 */
public class PhoneCall extends AbstractPhoneCall {
  private String caller; //The caller's number
  private String callee; //The callee's number
  private String start; //Time that the call begin
  private String end; //Time that the call end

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
        this.start = start;
        this.end = end;
        if(this.caller == null || this.caller.isEmpty())
          try {
            throw new RuntimeException("Require caller's number");
          } catch (RuntimeException e)
            {
              System.err.println(e.getMessage());
              System.exit(1);
            }
        if(this.callee == null || this.callee.isEmpty())
          try {
            throw new RuntimeException("Require callee's number");
          } catch (RuntimeException e)
            {
              System.err.println(e.getMessage());
              System.exit(1);
            }
      if(this.start == null || this.start.isEmpty())
        try {
          throw new RuntimeException("Require the date and time the call start");
        } catch (RuntimeException e)
        {
          System.err.println(e.getMessage());
          System.exit(1);
        }
      if(this.end == null || this.end.isEmpty())
        try {
          throw new RuntimeException("Require the date and time the call end");
        } catch (RuntimeException e)
        {
          System.err.println(e.getMessage());
          System.exit(1);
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
    return this.start;
  }

  /**
   * return the end time the call end
   *
   * @return the end time of the call as <code>String</code>
   */
  @Override
  public String getEndTimeString() {
    //throw new UnsupportedOperationException("This method is not implemented yet");
    return this.end;
  }
}
