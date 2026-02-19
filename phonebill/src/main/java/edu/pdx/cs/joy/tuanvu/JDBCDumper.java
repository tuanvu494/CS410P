package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.PhoneBillDumper;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class JDBCDumper implements PhoneBillDumper<PhoneBill> {
    private final Connection connection;

    public JDBCDumper(Connection connection) {
        this.connection = connection;
    }


    @Override
    public void dump(PhoneBill bill) throws RuntimeException{
        Collection<PhoneCall> buffer = bill.getPhoneCalls();
        List<PhoneCall> calls = new ArrayList<>(buffer);
        PhoneBillDAO dao = new PhoneBillDAO(connection);
        int customer_id;

        try {
            dao.saveCustomer(bill);
            customer_id = dao.getCustomerId(connection, bill.getCustomer());
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save customer to data base. Customers table may not been created");
        }

        try {
            for (PhoneCall call : calls) {
                dao.savePhoneCall(call, customer_id);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save phone call to data base. PhoneCalls table could have not been created");
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e);
        }
    }
}
