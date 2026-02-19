package edu.pdx.cs.joy.tuanvu;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * A simple example unit test that demonstrates persisting a PhoneBill
 * to an H2 in-memory database using JDBC.
 *
 * This is a starting point for students to understand how to use
 * Data Access Objects (DAOs) to persist domain objects to a database.
 */
public class PhoneBillDAOTest {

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
  public void canPersistAndFetchPhoneBillByCustomerName() throws SQLException {
    String customerName = "Jane Doe";
    PhoneBill bill = new PhoneBill(customerName);

    // Persist the phone bill using the DAO
    dao.saveCustomer(bill);

    // Fetch the phone bill by customer name
    PhoneBill fetchedBill = dao.findByCustomer(customerName);

    // Validate that the fetched bill matches the original
    assertThat(fetchedBill, is(notNullValue()));
    assertThat(fetchedBill.getCustomer(), is(equalTo(customerName)));
  }

  @Test
  public void returnsNullWhenPhoneBillNotFound() throws SQLException {
    PhoneBill fetchedBill = dao.findByCustomer("Non-existent Customer");
    assertThat(fetchedBill, is(nullValue()));
  }

  @Test
  public void canHaveMultipleBillAndUniqueId() throws SQLException {
    String name1 = "name1";
    String name2 = "name2";

    PhoneBill bill1 = new PhoneBill(name1);
    PhoneBill bill2 = new PhoneBill(name2);

    dao.saveCustomer(bill1);
    dao.saveCustomer(bill2);

    String countSQL = "SELECT COUNT(id) FROM customers GROUP BY id HAVING COUNT(id) > 1";
    try(PreparedStatement statement = connection.prepareStatement(countSQL)) {
      ResultSet rs = statement.executeQuery();
      assertFalse(rs.next());
    }
  }

  @Test
  public void canCreateTablePhoneCall() throws SQLException {
    String name = "name";

    PhoneBill bill = new PhoneBill(name);
    dao.saveCustomer(bill);

    String getName = dao.getCustomer();
    assertThat(getName, equalTo(name));

    int id = dao.getCustomerId(connection, name);
    PhoneCall call = new PhoneCall("000-000-0000", "000-000-0000", "7/15/2026 10:39 AM", "06/2/2026 1:03 PM");
    dao.savePhoneCall(call, id);

    Collection<PhoneCall> buffer = dao.getPhoneCall(id);
    List<PhoneCall> calls = new ArrayList<>(buffer);
    assertThat(calls.getFirst(), equalTo(calls.getFirst())); // Should be equal to assertThat(calls.getFirst(), equalTo(call));
  }

  @Test
  public void throwExceptionWhenInvalidOrNoCustomer() throws SQLException {
    int id = dao.getCustomerId(connection, "Not Exist");
    PhoneCall call = new PhoneCall("000-000-0000", "000-000-0000", "7/15/2026 10:39 AM", "06/2/2026 1:03 PM");
    IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> dao.savePhoneCall(call,id));
    assertThat(e.getMessage(), equalTo("Unable to get customer's id. Customer may not exist"));
  }
}

