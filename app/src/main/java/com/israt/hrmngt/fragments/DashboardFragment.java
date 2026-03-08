package com.israt.hrmngt.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.israt.hrmngt.R;
import com.israt.hrmngt.models.Employee;

/**
 * Dashboard shows summary of HR data.
 * Fetches data from Firebase Firestore.
 */
public class DashboardFragment extends Fragment {

    private TextView tvTotalEmployees, tvTotalPayroll, tvTotalDepartments;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        tvTotalEmployees = view.findViewById(R.id.tvTotalEmployees);
        tvTotalPayroll = view.findViewById(R.id.tvTotalPayroll);
        tvTotalDepartments = view.findViewById(R.id.tvTotalDepartments);

        loadDashboardData();

        return view;
    }

    private void loadDashboardData() {
        // Fetch employees to calculate totals and payroll
        db.collection("employees").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                int count = 0;
                double totalSalary = 0;
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Employee employee = document.toObject(Employee.class);
                    count++;
                    totalSalary += employee.getSalary();
                }
                tvTotalEmployees.setText(String.valueOf(count));
                tvTotalPayroll.setText("$" + String.format("%.2f", totalSalary));
            }
        });

        // Fetch departments to calculate total count
        db.collection("departments").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                int deptCount = task.getResult().size();
                tvTotalDepartments.setText(String.valueOf(deptCount));
            }
        });
    }
}