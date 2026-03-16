package edu.pdx.cs.joy.tuanvu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DisplayPhoneCallActivity extends AppCompatActivity {

    private PhoneBill bill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_display_phone_call);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bill = getIntent().getSerializableExtra("phoneBill", PhoneBill.class);
    }

    public void returnToMenu(View view) {
        finish();
    }

    public void print(View view) {
        Intent intent = new Intent(this, PrintActivity.class);
        intent.putExtra("phoneBill", bill);
        startActivity(intent);
        finish();
    }
}