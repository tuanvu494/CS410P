package edu.pdx.cs.joy.tuanvu;

import static edu.pdx.cs.joy.tuanvu.CreatePhoneBillActivity.isNotValidNumberFormat;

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
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import edu.pdx.cs.joy.ParserException;

public class EnterPhoneCallActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_enter_phone_call);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void returnToMenu(View view) {
        finish();
    }

    public void addPhoneCall(View view) {
        PhoneBill bill;

        EditText customerOperand = findViewById(R.id.customer);
        EditText callerOperand = findViewById(R.id.callerNumber);
        EditText calleeOperand = findViewById(R.id.calleeNumber);
        EditText startTimeOperand = findViewById(R.id.startTime);
        EditText endTimeOperand = findViewById(R.id.endTime);

        String customer = customerOperand.getText().toString();
        String caller = callerOperand.getText().toString();
        String callee = calleeOperand.getText().toString();
        String startTime = startTimeOperand.getText().toString();
        String endTime = endTimeOperand.getText().toString();

        if (isNotValidNumberFormat(caller)) {
            Toast.makeText(this, "Invalid caller number format. Format: ###-###-####", Toast.LENGTH_LONG).show();
            return;
        }
        if (isNotValidNumberFormat(callee)) {
            Toast.makeText(this, "Invalid callee number format. Format: ###-###-####", Toast.LENGTH_LONG).show();
            return;
        }
        if (isNotValidDateAndTime(startTime)) {
            Toast.makeText(this, "Invalid date and time format for start time. format: MM/dd/yyyy hh:mm a or M/d/yyyy h:mm a", Toast.LENGTH_LONG).show();
            return;
        }
        if (isNotValidDateAndTime(endTime)) {
            Toast.makeText(this, "Invalid date and time format for end time. format: MM/dd/yyyy hh:mm a or M/d/yyyy h:mm a", Toast.LENGTH_LONG).show();
            return;
        }

        try {
            File file = new File(getApplicationContext().getDataDir(), "phoneBill_" + customer + ".txt");
            FileReader reader = new FileReader(file);

            try (BufferedReader br = new BufferedReader(reader)) {
                TextParser parser = new TextParser(br);
                bill = parser.parse();
                bill.addPhoneCall(new PhoneCall(caller, callee, startTime, endTime));
            }
        } catch (IOException e) {
            Toast.makeText(this, "Phone bill does not exist", Toast.LENGTH_LONG).show();
            return;
        } catch (ParserException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Successfully added phone call", Toast.LENGTH_SHORT).show();
        try {
            writePhoneBillToStorage(bill);
        } catch (IOException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }

        Intent intent = new Intent(this, DisplayPhoneCallActivity.class);
        intent.putExtra("phoneBill", bill);
        startActivity(intent);

        finish();
    }

    static boolean isNotValidDateAndTime(String dateAndTime) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/uuuu h:mm a")
                    .withResolverStyle(ResolverStyle.STRICT);
            LocalDateTime.parse(dateAndTime, formatter);
            return false;
        } catch (DateTimeParseException e)
        {
            return true;
        }
    }

    private void writePhoneBillToStorage(PhoneBill bill) throws IOException {
        String file_name = "phoneBill_" + bill.getCustomer() + ".txt";
        File phoneBillFile = new File(this.getDataDir(), file_name);
        try (PrintWriter pw = new PrintWriter(new FileWriter(phoneBillFile), true)) {
            TextDumper dumper = new TextDumper(pw);
            dumper.dump(bill);
        }
    }
}