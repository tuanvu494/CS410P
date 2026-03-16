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

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class TextFileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_text_file);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void returnToMenu(View view) {
        finish();
    }

    public void addPhoneCallTextFile(View view) {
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

        try {
            bill = new PhoneBill(customer);
        } catch (RuntimeException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        try {
            bill.addPhoneCall(new PhoneCall(caller, callee, startTime, endTime));
        } catch (RuntimeException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Successfully added phone bill to a text file", Toast.LENGTH_SHORT).show();
        try {
            writePhoneBillToStorage(bill);
        } catch (IOException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }

        finish();
    }

    private void writePhoneBillToStorage(PhoneBill bill) throws IOException {
        String file_name = "phoneBill_" + bill.getCustomer() + ".txt";
        File text_file = new File(this.getFilesDir(), file_name);
        File phoneBillFile = new File(this.getDataDir(), file_name);
        try (PrintWriter pw = new PrintWriter(new FileWriter(phoneBillFile), true)) {
            TextDumper dumper = new TextDumper(pw);
            dumper.dump(bill);
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(text_file), true)) {
            TextDumper dumper = new TextDumper(pw);
            dumper.dump(bill);
        }
    }
}