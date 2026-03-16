package edu.pdx.cs.joy.tuanvu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

import edu.pdx.cs.joy.ParserException;

public class SearchActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void search(View view) {
        PhoneBill bill;

        EditText customerOperand = findViewById(R.id.customer);
        EditText startTimeOperand = findViewById(R.id.startTime);
        EditText endTimeOperand = findViewById(R.id.endTime);

        String customer = customerOperand.getText().toString();
        String startTime = startTimeOperand.getText().toString();
        String endTime = endTimeOperand.getText().toString();

        try {
            File file = new File(getApplicationContext().getDataDir(), "phoneBill_" + customer + ".txt");
            FileReader reader = new FileReader(file);

            try (BufferedReader br = new BufferedReader(reader)) {
                TextParser parser = new TextParser(br);
                bill = parser.parse();
            }
        } catch (IOException e) {
            Toast.makeText(this, "Phone bill does not exist", Toast.LENGTH_LONG).show();
            return;
        } catch (ParserException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        StringWriter sw = new StringWriter();
        TextDumper dumper = new TextDumper(sw);

        if (!startTime.isEmpty() && !endTime.isEmpty()) {
            dumper.dumpBetween(bill, startTime, endTime);
            TextParser parser = new TextParser(new StringReader(sw.toString()));
            try {
                bill = parser.parse();
            } catch (ParserException | RuntimeException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
                return;
            }
        } else if (startTime.isEmpty() && endTime.isEmpty()) {
            Toast.makeText(this, "Getting all phone call", Toast.LENGTH_LONG).show();
        } else if (startTime.isEmpty()) {
            Toast.makeText(this, "Start time is missing", Toast.LENGTH_LONG).show();
            return;
        } else {
            Toast.makeText(this, "End time is missing", Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(this, PrintActivity.class);
        intent.putExtra("phoneBill", bill);
        startActivity(intent);

        finish();
    }

    public void returnToMenu(View view) {
        finish();
    }
}