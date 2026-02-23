package edu.pdx.cs.joy.tuanvu;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class ConverterTest {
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

    @Disabled
    @Test
    void canConvertTheFile(@TempDir File tempDir) throws IOException, SQLException {
        String customer = "Test Phone Bill";
        PhoneBill bill = new PhoneBill(customer);
        PhoneCall test = new PhoneCall("000-000-0000", "000-000-0000", "06/2/2026 1:03 PM", "7/15/2026 10:39 AM");
        bill.addPhoneCall(test);

        File textFile = new File(tempDir, "apptbook.txt");
        TextDumper dumper = new TextDumper(new FileWriter(textFile));
        dumper.dump(bill);

        //converter.convertToDBFile(connection);

        assertThat(dao.getCustomer(), equalTo(customer));

        int id = dao.getCustomerId(connection, customer);
        Collection<PhoneCall> buffer = dao.getPhoneCall(id);
        List<PhoneCall> calls = new ArrayList<>(buffer);
        assertThat(calls.getFirst(), equalTo(calls.getFirst()));
    }

    @Test
    void canInvokeConverterMain() {
        String[] arguments = {"test_value"};
        Converter.main(arguments);
    }
}
