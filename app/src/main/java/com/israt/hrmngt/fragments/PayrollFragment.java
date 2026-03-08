package com.israt.hrmngt.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.israt.hrmngt.R;
import com.israt.hrmngt.adapters.PayrollAdapter;
import com.israt.hrmngt.models.Employee;
import com.israt.hrmngt.models.Payroll;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PayrollFragment extends Fragment {

    private TextView tvPayrollAmount;
    private Button btnProcessPayroll;
    private RecyclerView rvPayroll;
    private PayrollAdapter adapter;
    private List<Payroll> payrollList;
    private FirebaseFirestore db;
    private double currentMonthTotal = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_payroll, container, false);

        db = FirebaseFirestore.getInstance();
        payrollList = new ArrayList<>();
        
        tvPayrollAmount = view.findViewById(R.id.tvPayrollAmount);
        btnProcessPayroll = view.findViewById(R.id.btnProcessPayroll);
        rvPayroll = view.findViewById(R.id.rvPayroll);

        adapter = new PayrollAdapter(payrollList);
        rvPayroll.setAdapter(adapter);

        calculateCurrentMonthPayroll();
        loadProcessedPayrolls();

        btnProcessPayroll.setOnClickListener(v -> processPayroll());

        return view;
    }

    private void calculateCurrentMonthPayroll() {
        db.collection("employees").get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                currentMonthTotal = 0;
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Employee emp = document.toObject(Employee.class);
                    currentMonthTotal += emp.getSalary();
                }
                tvPayrollAmount.setText("$" + String.format("%.2f", currentMonthTotal));
            }
        });
    }

    private void loadProcessedPayrolls() {
        db.collection("payrolls").addSnapshotListener((value, error) -> {
            if (value != null) {
                payrollList.clear();
                for (QueryDocumentSnapshot doc : value) {
                    payrollList.add(doc.toObject(Payroll.class));
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void processPayroll() {
        if (currentMonthTotal <= 0) {
            Toast.makeText(getContext(), "No employees to process", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentMonth = new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(new Date());
        String paymentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        db.collection("employees").get().addOnSuccessListener(queryDocumentSnapshots -> {
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                Employee emp = doc.toObject(Employee.class);
                
                String payrollId = db.collection("payrolls").document().getId();
                Payroll p = new Payroll(
                        payrollId,
                        emp.getId(),
                        emp.getName(),
                        emp.getSalary(),
                        0, // allowance
                        0, // deduction
                        emp.getSalary(),
                        paymentDate,
                        currentMonth
                );

                db.collection("payrolls").document(payrollId).set(p);
            }
            Toast.makeText(getContext(), "Payroll processed for " + currentMonth, Toast.LENGTH_LONG).show();
        });
    }
}