
package com.example.clinicpatientregister;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Map;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    public interface OnPatientClickListener {
        void onPatientClick(Map<String, Object> patient);
    }

    private final ArrayList<Map<String, Object>> patients;
    private final OnPatientClickListener listener;

    public PatientAdapter(
            ArrayList<Map<String, Object>> patients,
            OnPatientClickListener listener) {
        this.patients = patients;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_patient, parent, false);

        return new PatientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PatientViewHolder holder, int position) {

        Map<String, Object> patient = patients.get(position);

        String id = String.valueOf(patient.get("patientId"));
        String name = String.valueOf(patient.get("fullName"));
        String gender = String.valueOf(patient.get("gender"));
        String age = String.valueOf(patient.get("age"));
        String phone = String.valueOf(patient.get("phone"));
        String ward = String.valueOf(patient.get("ward"));
        String admitted = String.valueOf(patient.get("admitted"));

        holder.txtPatientDetails.setText(
                "Patient ID: " + id +
                        "\nName: " + name +
                        "\nGender: " + gender +
                        "\nAge: " + age +
                        "\nPhone: " + phone +
                        "\nWard: " + ward +
                        "\nAdmitted: " + admitted
        );

        holder.itemView.setOnClickListener(v ->
                listener.onPatientClick(patient));
    }

    @Override
    public int getItemCount() {
        return patients.size();
    }

    static class PatientViewHolder extends RecyclerView.ViewHolder {

        TextView txtPatientDetails;

        PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            txtPatientDetails = itemView.findViewById(
                    R.id.txtPatientDetails);
        }
    }
}
