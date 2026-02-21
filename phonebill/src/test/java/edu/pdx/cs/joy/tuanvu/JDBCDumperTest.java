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

public class JDBCDumperTest {
    private Connection connection;
    private PhoneBillDAO dao;

    @BeforeEach
    public void setUp() throws SQLException {
        // Create an in-memory H2 database
        connection = DriverManager.getConnection("jdbc:h2:mem:phonebill_test");

        // Create the phone_bills table
        PhoneBillDAO.createCustomerTable(connection);

        // Create the phone call table
        PhoneBillDAO.createPhoneCallTable(connection);

        // Create the DAO
        dao = new PhoneBillDAO(connection);
    }

    @AfterEach
    public void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void canWriteADBFile() throws SQLException {
        String customer = "Test Phone Bill";
        PhoneBill bill = new PhoneBill(customer);
        PhoneCall test = new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
        bill.addPhoneCall(test);

        JDBCDumper dumper = new JDBCDumper(connection);
        dumper.dump(bill);

        String getCustomer = dao.getCustomer();
        assertThat(getCustomer, equalTo(customer));

        int id = dao.getCustomerId(connection, customer);
        Collection<PhoneCall> buffer = dao.getPhoneCall(id);
        List<PhoneCall> calls = new ArrayList<>(buffer);
        assertThat(calls.getFirst(), equalTo(calls.getFirst()));
    }

    @Test
    void throwExceptionWhenNoTable() {
        Connection fail = null;
        String customer = "Test Phone Bill";
        PhoneBill bill = new PhoneBill(customer);
        PhoneCall test = new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
        bill.addPhoneCall(test);

        JDBCDumper dumper = new JDBCDumper(fail);
        assertThrows(RuntimeException.class, () -> dumper.dump(bill));
    }
}
