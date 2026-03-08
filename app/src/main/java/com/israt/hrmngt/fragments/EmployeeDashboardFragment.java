package com.israt.hrmngt.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.israt.hrmngt.R;
import com.israt.hrmngt.models.Attendance;
import com.israt.hrmngt.models.Employee;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EmployeeDashboardFragment extends Fragment {

    private TextView tvName, tvPos, tvDept, tvSalary, tvJoinDate, tvStatus, tvTodayDate;
    private ImageView ivProfile;
    private Button btnCheckIn, btnCheckOut;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentUid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_employee_dashboard, container, false);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        currentUid = mAuth.getUid();

        tvName = view.findViewById(R.id.tvEmpDashboardName);
        tvPos = view.findViewById(R.id.tvEmpDashboardPos);
        tvDept = view.findViewById(R.id.tvEmpDetailDept);
        tvSalary = view.findViewById(R.id.tvEmpDetailSalary);
        tvJoinDate = view.findViewById(R.id.tvEmpDetailJoinDate);
        tvStatus = view.findViewById(R.id.tvAttendanceStatus);
        tvTodayDate = view.findViewById(R.id.tvTodayDate);
        ivProfile = view.findViewById(R.id.ivEmpProfile);
        btnCheckIn = view.findViewById(R.id.btnCheckIn);
        btnCheckOut = view.findViewById(R.id.btnCheckOut);

        String today = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(new Date());
        tvTodayDate.setText("Today: " + today);

        loadEmployeeData();

        btnCheckIn.setOnClickListener(v -> markAttendance("Present (In)"));
        btnCheckOut.setOnClickListener(v -> markAttendance("Completed (Out)"));

        return view;
    }

    private void loadEmployeeData() {
        db.collection("employees").document(currentUid).get().addOnSuccessListener(doc -> {
            Employee emp = doc.toObject(Employee.class);
            if (emp != null) {
                tvName.setText(emp.getName());
                tvPos.setText(emp.getPosition());
                tvDept.setText("Department: " + emp.getDepartment());
                tvSalary.setText("Salary: $" + String.format("%.2f", emp.getSalary()));
                tvJoinDate.setText("Joined: " + emp.getJoiningDate());

                if (emp.getProfileImagePath() != null && !emp.getProfileImagePath().isEmpty()) {
                    File file = new File(emp.getProfileImagePath());
                    if (file.exists()) Glide.with(this).load(file).into(ivProfile);
                }
            }
        });
    }

    private void markAttendance(String status) {
        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());
        
        Attendance att = new Attendance(currentUid + "_" + date, currentUid, date, time, time, status);
        
        db.collection("attendance").document(currentUid + "_" + date).set(att)
                .addOnSuccessListener(aVoid -> {
                    tvStatus.setText("Status: " + status + " at " + time);
                    Toast.makeText(getContext(), "Attendance Marked!", Toast.LENGTH_SHORT).show();
                });
    }
}