package com.israt.hrmngt.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.israt.hrmngt.R;
import com.israt.hrmngt.models.Employee;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class AddEmployeeFragment extends Fragment {

    private TextInputEditText etName, etPosition, etDepartment, etSalary, etJoiningDate;
    private ImageView ivProfilePreview;
    private Button btnSave;
    private FirebaseFirestore db;
    private String localImagePath = ""; 
    private String employeeId = null; // To check if we are editing

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_employee, container, false);

        db = FirebaseFirestore.getInstance();

        etName = view.findViewById(R.id.etName);
        etPosition = view.findViewById(R.id.etPosition);
        etDepartment = view.findViewById(R.id.etDepartment);
        etSalary = view.findViewById(R.id.etSalary);
        etJoiningDate = view.findViewById(R.id.etJoiningDate);
        ivProfilePreview = view.findViewById(R.id.ivProfilePreview);
        btnSave = view.findViewById(R.id.btnSaveEmployee);

        if (getArguments() != null && getArguments().containsKey("employeeId")) {
            employeeId = getArguments().getString("employeeId");
            loadEmployeeData(employeeId);
            btnSave.setText("Update Employee");
        }

        ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            localImagePath = saveImageToInternalStorage(imageUri);
                            ivProfilePreview.setImageURI(Uri.parse(localImagePath));
                        } catch (IOException e) {
                            Toast.makeText(getContext(), "Failed to save image locally", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        view.findViewById(R.id.cardProfileImage).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        btnSave.setOnClickListener(v -> saveEmployee());

        return view;
    }

    private void loadEmployeeData(String id) {
        db.collection("employees").document(id).get().addOnSuccessListener(documentSnapshot -> {
            Employee emp = documentSnapshot.toObject(Employee.class);
            if (emp != null) {
                etName.setText(emp.getName());
                etPosition.setText(emp.getPosition());
                etDepartment.setText(emp.getDepartment());
                etSalary.setText(String.valueOf(emp.getSalary()));
                etJoiningDate.setText(emp.getJoiningDate());
                localImagePath = emp.getProfileImagePath();
                
                if (localImagePath != null && !localImagePath.isEmpty()) {
                    File imgFile = new File(localImagePath);
                    if (imgFile.exists()) {
                        Glide.with(this).load(imgFile).into(ivProfilePreview);
                    }
                }
            }
        }).addOnFailureListener(e -> {
            Toast.makeText(getContext(), "Failed to load employee data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private String saveImageToInternalStorage(Uri uri) throws IOException {
        InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
        File directory = new File(getContext().getFilesDir(), "profile_images");
        if (!directory.exists()) directory.mkdirs();

        File file = new File(directory, System.currentTimeMillis() + ".jpg");
        FileOutputStream outputStream = new FileOutputStream(file);

        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
        }

        outputStream.close();
        inputStream.close();
        return file.getAbsolutePath();
    }

    private void saveEmployee() {
        String name = etName.getText().toString().trim();
        String position = etPosition.getText().toString().trim();
        String dept = etDepartment.getText().toString().trim();
        String salaryStr = etSalary.getText().toString().trim();
        String date = etJoiningDate.getText().toString().trim();

        if (name.isEmpty() || salaryStr.isEmpty()) {
            Toast.makeText(getContext(), "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        double salary = Double.parseDouble(salaryStr);
        String id = (employeeId != null) ? employeeId : db.collection("employees").document().getId();

        Employee employee = new Employee(id, name, position, dept, salary, date, localImagePath);

        db.collection("employees").document(id).set(employee)
                .addOnSuccessListener(aVoid -> {
                    String message = (employeeId != null) ? "Employee updated successfully!" : "Employee saved successfully!";
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(getView()).navigateUp();
                })
                .addOnFailureListener(e -> {
                    String action = (employeeId != null) ? "update" : "save";
                    Toast.makeText(getContext(), "Failed to " + action + " employee: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}