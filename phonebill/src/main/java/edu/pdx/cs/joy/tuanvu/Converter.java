package edu.pdx.cs.joy.tuanvu;

import edu.pdx.cs.joy.ParserException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;

public class Converter {
    private final File text_file;

    public Converter(File text_file) {
        this.text_file = text_file;
    }

    public void convertToDBFile(Connection connection) {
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
}
