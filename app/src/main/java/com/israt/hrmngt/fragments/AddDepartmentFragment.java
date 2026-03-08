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
import androidx.navigation.Navigation;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.israt.hrmngt.R;
import com.israt.hrmngt.models.Department;

public class AddDepartmentFragment extends Fragment {

    private TextInputEditText etName, etDesc;
    private TextView tvTitle;
    private Button btnSave;
    private FirebaseFirestore db;
    private String departmentId = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_department, container, false);

        db = FirebaseFirestore.getInstance();
        tvTitle = view.findViewById(R.id.tvDeptTitle);
        etName = view.findViewById(R.id.etDeptName);
        etDesc = view.findViewById(R.id.etDeptDesc);
        btnSave = view.findViewById(R.id.btnSaveDept);

        if (getArguments() != null && getArguments().containsKey("departmentId")) {
            departmentId = getArguments().getString("departmentId");
            loadDeptDetails(departmentId);
            tvTitle.setText("Edit Department");
            btnSave.setText("Update Department");
        }

        btnSave.setOnClickListener(v -> saveDepartment());

        return view;
    }

    private void loadDeptDetails(String id) {
        db.collection("departments").document(id).get().addOnSuccessListener(doc -> {
            Department d = doc.toObject(Department.class);
            if (d != null) {
                etName.setText(d.getName());
                etDesc.setText(d.getDescription());
            }
        });
    }

    private void saveDepartment() {
        String name = etName.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(getContext(), "Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = (departmentId == null) ? db.collection("departments").document().getId() : departmentId;
        Department d = new Department(id, name, desc);

        db.collection("departments").document(id).set(d).addOnSuccessListener(aVoid -> {
            Toast.makeText(getContext(), "Department Saved!", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(getView()).navigateUp();
        });
    }
}