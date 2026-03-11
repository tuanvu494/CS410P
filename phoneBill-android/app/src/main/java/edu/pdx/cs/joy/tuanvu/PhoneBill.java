package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.AbstractPhoneBill;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * This class record how many call a customer has made and to charge the bill
 *
 * @author Tuan Vu
 */

public class PhoneBill extends AbstractPhoneBill<PhoneCall> {
    private final String customer; //The customer's name
    private final List<PhoneCall> calllist = new ArrayList<>(); //The list of phone call the customer has made
    /**
     * Set the customer's name
     *
     * @param customer
     *                the input customer as <code>String</code>
     */
    public PhoneBill(String customer) {
        this.customer = customer;
        if(this.customer == null || this.customer.isEmpty())
            try
            {
                throw new RuntimeException("Require customer name");
            } catch (RuntimeException e)
            {
                System.err.println(e.getMessage());
            }
    }

    /**
     * return the customer's name
     *
     * @return customer's name as <code>String</code>
     */
    @Override
    public String getCustomer() {
        return this.customer;
    }

    /**
     * Add the new phone call to the list of calls by the customer
     *
     * @param call
     *            the input customer as <code>Phone</code>
     */
    @Override
    public void addPhoneCall(PhoneCall call) {
        //throw new UnsupportedOperationException("This method is not implemented yet");
        calllist.add(call);
        calllist.sort(Comparator.comparing(PhoneCall::getStartAsLocalDateTime).thenComparing(PhoneCall::getCaller));
    }

    /**
     * return the list of phone call made by the customer
     *
     * @return a list of phone call
     */
    @Override
    public Collection<PhoneCall> getPhoneCalls() {
        //throw new UnsupportedOperationException("This method is not implemented yet");
        return List.copyOf(calllist);
    }
}
