package edu.pdx.cs.joy.tuanvu;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class HelpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_help);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        printHelp();
    }

    private void printHelp() {
        TextView helpField = findViewById(R.id.help);
        helpField.setText("This is a readme help menu:\n\n");
        helpField.append("Create Phone Bill button: create a phone bill with a customer name, a caller's number, a callee's number, a start time and a end time for the call\n");
        helpField.append("Phone number must be in this format: ###-###-####\n");
        helpField.append("Start and end time must be in this format: M/d/yyyy hh:mm AM/PM\n\n");
        helpField.append("Enter Phone Call button: add a phone call to a already exist phone bill\n");
        helpField.append("Rule is the same as in Create Phone Bill\n");
        helpField.append("Phone bill must be already existed for this method to work\n\n");
        helpField.append("Search button: search for an already existed phone bill\n");
        helpField.append("If only customer's name is added then the entire phone bill is printed\n");
        helpField.append("Otherwise only print the phone in between the given start and end time\n");
        helpField.append("Start and end time must be in format and both must be stated when attempting to search in between times\n\n");
        helpField.append("Write to TextFile: same as Create Phone Bill but a text file with the phone bill will also be created\n\n");
        helpField.append("Help button: print this message");
    }
}