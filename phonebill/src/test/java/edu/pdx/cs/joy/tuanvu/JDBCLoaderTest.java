package edu.pdx.cs.joy.tuanvu;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class JDBCLoaderTest {
    private Connection connection;
    private PhoneBillDAO dao;

    @AfterEach
    public void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void canParseDBAndReturnData() throws SQLException {
        // Create an in-memory H2 database
        connection = DriverManager.getConnection("jdbc:h2:mem:phonebill_test");

        // Create the phone_bills table
        PhoneBillDAO.createCustomerTable(connection);

        // Create the phone call table
        PhoneBillDAO.createPhoneCallTable(connection);

        // Create the DAO
        dao = new PhoneBillDAO(connection);

        String customer = "Test Phone Bill";
        PhoneBill bill = new PhoneBill(customer);
        PhoneCall test = new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
        bill.addPhoneCall(test);

        JDBCDumper dumper = new JDBCDumper(connection);
        dumper.dump(bill);

        JDBCLoader loader = new JDBCLoader(connection);
        PhoneBill getBill = loader.parse();
        assertEquals(bill.getCustomer(), getBill.getCustomer());

        int id = dao.getCustomerId(connection, customer);
        Collection<PhoneCall> buffer = dao.getPhoneCall(id);
        List<PhoneCall> calls = new ArrayList<>(buffer);
        assertThat(calls.getFirst(), equalTo(calls.getFirst()));
    }

    @Test
    void throwExceptionWhenNoTable() throws SQLException {
        connection = DriverManager.getConnection("jdbc:h2:mem:phonebill_test");
        PhoneBillDAO.createCustomerTable(connection);
        dao = new PhoneBillDAO(connection);

        JDBCLoader loader = new JDBCLoader(connection);

        RuntimeException e = assertThrows(RuntimeException.class, loader::parse);
        assertThat(e.getMessage(), equalTo("Missing customer's name"));

        dao.saveCustomer(new PhoneBill("test"));
        RuntimeException ex = assertThrows(RuntimeException.class, loader::parse);
        assertThat(ex.getMessage(), equalTo("Unable to save phone call to data base. PhoneCalls table could have not been created"));
    }
}
