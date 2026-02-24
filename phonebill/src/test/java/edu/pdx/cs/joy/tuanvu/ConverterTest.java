package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.InvokeMainTestCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.mockito.Mockito.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

public class ConverterTest extends InvokeMainTestCase {
    private Connection connection;
    private  PhoneBillDAO dao;

    private MainMethodResult invokeMain(String... args) {
        return invokeMain( Converter.class, args );
    }

    private String readFile(Path path)
    {
        try (BufferedReader br = Files.newBufferedReader(path)) {
            String customer = br.readLine();
            String phoneCall = br.readLine();
            return customer + " " + phoneCall;
        } catch (IOException e) {
            System.err.println("Unable to read file");
            return "";
        }
    }

    @BeforeEach
    public void setUp() throws SQLException {
        // Create an in-memory H2 database
        connection = DriverManager.getConnection("jdbc:h2:mem:phonebill_test");

        // Create the phone_bills table
        PhoneBillDAO.createCustomerTable(connection);

        // Create the phone call table
        PhoneBillDAO.createPhoneCallTable(connection);

        dao = new PhoneBillDAO(connection);
    }

    @AfterEach
    public void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void canInvokeConverterMain() {
        String[] arguments = {"test_value"};
        Converter.main(arguments);
    }

    @Test
    void canConvertFiles(@TempDir File tempDir) throws IOException, SQLException {
        Path test = tempDir.toPath().resolve("test.txt");
        String data = "name\n000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM";
        Files.writeString(test, data);

        assertTrue(Files.exists(test));

        String out1 = readFile(test);
        assertThat(out1, containsString("name"));
        assertThat(out1, containsString("000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/15/2026 10:39 AM"));

        MainMethodResult result = invokeMain(test.toString(), "jdbc:h2:mem:phonebill_test");
        assertThat(result.getTextWrittenToStandardError(), not(containsString("Provided text file does not exist")));
        assertThat(result.getTextWrittenToStandardError(), not(containsString("Unable to parse text file. Make sure the file content match their respective format")));

        String DBName = dao.getCustomer();
        assertThat(DBName, equalTo("name"));

        int id = dao.getCustomerId(connection, "name");
        Collection<PhoneCall> buffer = dao.getPhoneCall(id);
        List<PhoneCall> calls = new ArrayList<>(buffer);
        assertThat(calls.getFirst(), equalTo(calls.getFirst()));
    }

    @Test
    void throwExceptionWhenErrorOccur(@TempDir File tempDir) throws IOException {
        Path test = tempDir.toPath().resolve("test.txt");
        String data = "name\n000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/zz/2026 10:39 AM";
        Files.writeString(test, data);

        assertTrue(Files.exists(test));

        String out1 = readFile(test);
        assertThat(out1, containsString("name"));
        assertThat(out1, containsString("000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/zz/2026 10:39 AM"));

        MainMethodResult result1 = invokeMain("not_exist.txt", "jdbc:h2:mem:phonebill_test");
        assertThat(result1.getTextWrittenToStandardError(), containsString("Provided text file does not exist"));
        MainMethodResult result2 = invokeMain(test.toString(), "jdbc:h2:mem:phonebill_test");
        assertThat(result2.getTextWrittenToStandardError(), containsString("Unable to parse text file. Make sure the file content match their respective format"));
        assertThat(result2.getTextWrittenToStandardError(), containsString("Error from the parser: "));
    }

    @Test
    void canRunWhenDBFileIsNotInFormat(@TempDir File tempDir) throws IOException, SQLException {
        Path test = tempDir.toPath().resolve("test.txt");
        String data = "name\n000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/zz/2026 10:39 AM";
        Files.writeString(test, data);

        assertTrue(Files.exists(test));

        String out1 = readFile(test);
        assertThat(out1, containsString("name"));
        assertThat(out1, containsString("000-000-0000 000-000-0000 06/2/2026 1:03 PM 7/zz/2026 10:39 AM"));
        invokeMain("test.txt", "file-db");

        Path db = Paths.get("file-db.mv.db");
        Files.deleteIfExists(db);
    }
}
