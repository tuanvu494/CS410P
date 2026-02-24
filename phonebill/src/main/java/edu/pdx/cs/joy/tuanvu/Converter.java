package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.jdbc.H2DatabaseHelper;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Converter {
    public static void convertToDBFile(Connection connection, File text_file) {
        PhoneBill bill;
        JDBCDumper dumper = new JDBCDumper(connection);
        try {
            PhoneBillDAO.createCustomerTable(connection);
            PhoneBillDAO.createPhoneCallTable(connection);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(text_file))) {
            TextParser parser = new TextParser(reader);
            bill = parser.parse();
        } catch (IOException e) {
            throw new RuntimeException("Provided text file does not exist");
        } catch (ParserException e) {
            throw new RuntimeException("Unable to parse text file. Make sure the file content match their respective format\n" +
                    "Error from the parser: " + e.getMessage());
        }

        dumper.dump(bill);
    }

    public static void main(String[] args) {
        String url = "";
        if(args.length < 2) {
            System.err.println("Missing argument");
            System.err.println("java-cp target/phonebill-1.0.0.jar edu.pdx.cs.joy.<login-id>.Converter args (in this order: textFile dbFile)");
            return;
        }

        if (!args[1].contains("jdbc:")) {
            url = "jdbc:h2:./" + args[1];
        } else {
            url = args[1];
        }
        try (Connection connection = DriverManager.getConnection(url)) {
            Path file = Paths.get(args[0]);
            convertToDBFile(connection, file.toFile());
        } catch (SQLException e) {
            System.err.println("Unable to create a connection to the data base");
            return;
        } catch (RuntimeException e) {
            System.err.println(e.getMessage());
            return;
        }

        try {
            String test = args[3];
            System.err.println("Excess argument(s):");
            for (int i = 3; i < args.length; i++) {
                System.err.println(args[i]);
            }
        } catch (ArrayIndexOutOfBoundsException ignored) {}
    }
}
