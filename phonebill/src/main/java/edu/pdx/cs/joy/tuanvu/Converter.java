package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.ParserException;
import edu.pdx.cs.joy.jdbc.H2DatabaseHelper;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;

public class Converter {
    public static void convertToDBFile(Connection connection, File text_file) {
        PhoneBill bill;
        JDBCDumper dumper = new JDBCDumper(connection);

        try (BufferedReader reader = new BufferedReader(new FileReader(text_file))) {
            TextParser parser = new TextParser(reader);
            bill = parser.parse();
        } catch (IOException e) {
            throw new RuntimeException("Provided text file does not exist");
        } catch (ParserException e) {
            throw  new RuntimeException("Unable to parse text file. Make sure the file content match their respective format");
        }

        dumper.dump(bill);
    }

    public static void main(String[] args) {
        if(args.length < 2) {
            System.err.println("java-cp target/phonebill-1.0.0.jar edu.pdx.cs.joy.<login-id>.Converter args (in this order: textFile dbFile)");
            return;
        }

        try (Connection connection = H2DatabaseHelper.createFileBasedConnection(new File(args[1]))) {
            convertToDBFile(connection, new File(args[0]));
        } catch (SQLException e) {
            System.err.println("Unable to create a connection to the data base");
        }
    }
}
