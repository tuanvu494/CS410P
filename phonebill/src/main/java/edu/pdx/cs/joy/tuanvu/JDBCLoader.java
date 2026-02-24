package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.PhoneBillParser;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class JDBCLoader implements PhoneBillParser<PhoneBill> {
    private final Connection connection;

    public JDBCLoader(Connection connection) {
        this.connection = connection;
    }


    @Override
    public PhoneBill parse() throws RuntimeException {
        PhoneBill bill;
        PhoneBillDAO dao = new PhoneBillDAO(connection);
        String name;
        int id;
        Collection<PhoneCall> buffer;

        try {
            name = dao.getCustomer();
        } catch (SQLException e) {
            throw new RuntimeException("Database is empty");
        }

        if (name == null || name.isEmpty()) {
            throw new RuntimeException("No customer");
        }

        bill = new PhoneBill(name);

        try {
            id = dao.getCustomerId(connection, name);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to get customer's id. Customer table may not exist");
        }

        try {
            buffer = dao.getPhoneCall(id);
        } catch (SQLException e) {
            throw new RuntimeException("Unable to save phone call to data base. PhoneCalls table could have not been created");
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e);
        }
        List<PhoneCall> calls = new ArrayList<>(buffer);

        for (PhoneCall call : calls) {
            bill.addPhoneCall(call);
        }

        return bill;
    }
}
