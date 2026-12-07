
package com.example.clinicpatientregister;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Button btnRegister = findViewById(R.id.btnRegister);
        Button btnViewPatients = findViewById(R.id.btnViewPatients);
        Button btnSearchPatient = findViewById(R.id.btnSearchPatient);

        btnRegister.setOnClickListener(v ->
                openPatientScreen(false));

        btnViewPatients.setOnClickListener(v ->
                openPatientScreen(false));

        btnSearchPatient.setOnClickListener(v ->
                openPatientScreen(true));
    }

    private void openPatientScreen(boolean search) {
        Intent intent = new Intent(
                DashboardActivity.this,
                MainActivity.class
        );

        intent.putExtra("open_search", search);
        startActivity(intent);
    }
}
