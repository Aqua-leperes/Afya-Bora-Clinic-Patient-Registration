
package com.example.clinicpatientregister;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText edtPatientId, edtFullName, edtAge, edtPhone;
    private RadioGroup radioGender;
    private Spinner spinnerWard;
    private Switch switchAdmitted;
    private RecyclerView recyclerPatients;

    private FirebaseFirestore db;
    private PatientAdapter adapter;
    private ArrayList<Map<String, Object>> patientList;
    private ListenerRegistration patientListener;

    private final String[] wards = {
            "Select Ward",
            "Outpatient",
            "Maternity",
            "Paediatrics",
            "Surgical"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();

        edtPatientId = findViewById(R.id.edtPatientId);
        edtFullName = findViewById(R.id.edtFullName);
        edtAge = findViewById(R.id.edtAge);
        edtPhone = findViewById(R.id.edtPhone);

        radioGender = findViewById(R.id.radioGender);
        spinnerWard = findViewById(R.id.spinnerWard);
        switchAdmitted = findViewById(R.id.switchAdmitted);

        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnSearch = findViewById(R.id.btnSearch);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        recyclerPatients = findViewById(R.id.recyclerPatients);

        ArrayAdapter<String> wardAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                wards
        );

        wardAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerWard.setAdapter(wardAdapter);

        patientList = new ArrayList<>();

        recyclerPatients.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new PatientAdapter(patientList, patient -> {
            fillForm(patient);
        });

        recyclerPatients.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> addPatient());
        btnSearch.setOnClickListener(v -> searchPatient());
        btnUpdate.setOnClickListener(v -> updatePatient());
        btnDelete.setOnClickListener(v -> confirmDelete());

        listenForPatients();

        if (getIntent().getBooleanExtra("open_search", false)) {
            edtPatientId.requestFocus();
        }
    }

    private boolean validatePatientId(String id) {
        if (!id.matches("P\\d{4}")) {
            edtPatientId.setError("Use format P0001");
            edtPatientId.requestFocus();
            return false;
        }
        return true;
    }

    private boolean validatePhone(String phone) {
        if (!phone.matches("(07|01)\\d{8}")) {
            edtPhone.setError("Enter 10 digits starting with 07 or 01");
            edtPhone.requestFocus();
            return false;
        }
        return true;
    }

    private boolean validateWard() {
        if (spinnerWard.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a ward",
                    Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private String getGender() {
        int selectedId = radioGender.getCheckedRadioButtonId();

        if (selectedId == R.id.radioFemale) {
            return "Female";
        } else if (selectedId == R.id.radioMale) {
            return "Male";
        }

        return "";
    }

    private boolean validateForm() {
        String id = edtPatientId.getText().toString().trim();
        String name = edtFullName.getText().toString().trim();
        String ageText = edtAge.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        if (!validatePatientId(id)) return false;

        if (name.length() < 3) {
            edtFullName.setError("Name must have at least 3 characters");
            edtFullName.requestFocus();
            return false;
        }

        if (getGender().isEmpty()) {
            Toast.makeText(this, "Please select gender",
                    Toast.LENGTH_SHORT).show();
            return false;
        }

        if (ageText.isEmpty()) {
            edtAge.setError("Enter age");
            edtAge.requestFocus();
            return false;
        }

        try {
            int age = Integer.parseInt(ageText);
            if (age < 0 || age > 120) {
                edtAge.setError("Age must be between 0 and 120");
                edtAge.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            edtAge.setError("Enter a valid age");
            return false;
        }

        if (!validatePhone(phone)) return false;
        if (!validateWard()) return false;

        return true;
    }

    private Map<String, Object> getPatientData() {
        Map<String, Object> patient = new HashMap<>();

        patient.put("patientId",
                edtPatientId.getText().toString().trim());

        patient.put("fullName",
                edtFullName.getText().toString().trim());

        patient.put("gender", getGender());

        patient.put("age", Integer.parseInt(
                edtAge.getText().toString().trim()
        ));

        patient.put("phone",
                edtPhone.getText().toString().trim());

        patient.put("ward",
                spinnerWard.getSelectedItem().toString());

        patient.put("admitted", switchAdmitted.isChecked());

        return patient;
    }

    private void addPatient() {
        if (!validateForm()) return;

        String id = edtPatientId.getText().toString().trim();

        db.collection("patients").document(id).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        edtPatientId.setError("Patient ID already exists");
                        Toast.makeText(this,
                                "This patient ID is already registered",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        db.collection("patients").document(id)
                                .set(getPatientData())
                                .addOnSuccessListener(unused -> {
                                    Toast.makeText(this,
                                            "Patient registered successfully",
                                            Toast.LENGTH_SHORT).show();
                                    clearForm();
                                })
                                .addOnFailureListener(this::showError);
                    }
                })
                .addOnFailureListener(this::showError);
    }

    private void listenForPatients() {
        patientListener = db.collection("patients")
                .addSnapshotListener((snapshots, error) -> {

                    if (error != null) {
                        showError(error);
                        return;
                    }

                    if (snapshots == null) return;

                    patientList.clear();

                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snapshots.getDocuments()) {

                        Map<String, Object> patient = doc.getData();

                        if (patient != null) {
                            patient.put("patientId", doc.getId());
                            patientList.add(patient);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    private void searchPatient() {
        String id = edtPatientId.getText().toString().trim();

        if (!validatePatientId(id)) return;

        db.collection("patients").document(id).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        Map<String, Object> patient = document.getData();

                        if (patient != null) {
                            patient.put("patientId", document.getId());
                            fillForm(patient);
                            Toast.makeText(this,
                                    "Patient found",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this,
                                "Patient not found",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(this::showError);
    }

    private void fillForm(Map<String, Object> patient) {
        edtPatientId.setText(String.valueOf(patient.get("patientId")));
        edtFullName.setText(String.valueOf(patient.get("fullName")));
        edtAge.setText(String.valueOf(patient.get("age")));
        edtPhone.setText(String.valueOf(patient.get("phone")));

        String gender = String.valueOf(patient.get("gender"));

        if (gender.equals("Female")) {
            radioGender.check(R.id.radioFemale);
        } else if (gender.equals("Male")) {
            radioGender.check(R.id.radioMale);
        } else {
            radioGender.clearCheck();
        }

        String ward = String.valueOf(patient.get("ward"));

        for (int i = 0; i < wards.length; i++) {
            if (wards[i].equals(ward)) {
                spinnerWard.setSelection(i);
                break;
            }
        }

        Object admitted = patient.get("admitted");
        switchAdmitted.setChecked(
                admitted instanceof Boolean && (Boolean) admitted
        );
    }

    private void updatePatient() {
        String id = edtPatientId.getText().toString().trim();

        if (!validatePatientId(id)) return;

        String phone = edtPhone.getText().toString().trim();

        if (!validatePhone(phone)) return;
        if (!validateWard()) return;

        Map<String, Object> updates = new HashMap<>();
        updates.put("phone", phone);
        updates.put("ward", spinnerWard.getSelectedItem().toString());
        updates.put("admitted", switchAdmitted.isChecked());

        db.collection("patients").document(id)
                .get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        Toast.makeText(this,
                                "Patient not found",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    db.collection("patients").document(id)
                            .update(updates)
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(this,
                                            "Patient updated successfully",
                                            Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(this::showError);
                })
                .addOnFailureListener(this::showError);
    }

    private void confirmDelete() {
        String id = edtPatientId.getText().toString().trim();

        if (!validatePatientId(id)) return;

        new AlertDialog.Builder(this)
                .setTitle("Delete Patient")
                .setMessage("Are you sure you want to delete patient " + id + "?")
                .setPositiveButton("Delete", (dialog, which) ->
                        deletePatient(id))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deletePatient(String id) {
        db.collection("patients").document(id).get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        Toast.makeText(this,
                                "Patient not found",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    db.collection("patients").document(id)
                            .delete()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(this,
                                        "Patient deleted successfully",
                                        Toast.LENGTH_SHORT).show();
                                clearForm();
                            })
                            .addOnFailureListener(this::showError);
                })
                .addOnFailureListener(this::showError);
    }

    private void clearForm() {
        edtPatientId.setText("");
        edtFullName.setText("");
        edtAge.setText("");
        edtPhone.setText("");
        radioGender.clearCheck();
        spinnerWard.setSelection(0);
        switchAdmitted.setChecked(false);
    }

    private void showError(Exception e) {
        Log.e("FIRESTORE_ERROR", "Firestore operation failed", e);

        Toast.makeText(this,
                "Error: " + e.getMessage(),
                Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (patientListener != null) {
            patientListener.remove();
        }
    }
}
