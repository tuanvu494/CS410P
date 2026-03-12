package edu.pdx.cs.joy.tuanvu;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CreatePhoneBillActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_phone_bill);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private static boolean isNotValidNumberFormat(String number)
    {
        return !number.matches("\\d{3}-\\d{3}-\\d{4}");
    }

    public void returnToMenu(View view) {
        finish();
    }

    public void addPhoneBill(View view) {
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

        Toast.makeText(this, "Successfully added phone bill", Toast.LENGTH_SHORT).show();
    }
}