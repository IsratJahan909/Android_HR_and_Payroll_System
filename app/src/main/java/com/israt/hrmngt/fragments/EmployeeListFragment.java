package com.israt.hrmngt.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.israt.hrmngt.R;
import com.israt.hrmngt.adapters.EmployeeAdapter;
import com.israt.hrmngt.models.Employee;

import java.util.ArrayList;
import java.util.List;

public class EmployeeListFragment extends Fragment implements EmployeeAdapter.OnEmployeeClickListener {

    private RecyclerView rvEmployees;
    private EmployeeAdapter adapter;
    private List<Employee> employeeList;
    private FirebaseFirestore db;
    private ListenerRegistration listenerRegistration; // To manage real-time listener

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_employee_list, container, false);

        db = FirebaseFirestore.getInstance();
        employeeList = new ArrayList<>();
        rvEmployees = view.findViewById(R.id.rvEmployees);
        rvEmployees.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new EmployeeAdapter(employeeList, this);
        rvEmployees.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddEmployee);
        fab.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_nav_employees_to_addEmployeeFragment);
        });

        startListeningEmployees();
        return view;
    }

    private void startListeningEmployees() {
        // addSnapshotListener auto-refreshes the list when data changes in Firestore
        listenerRegistration = db.collection("employees").addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(getContext(), "Error listening for updates: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            if (value != null) {
                employeeList.clear();
                for (QueryDocumentSnapshot document : value) {
                    Employee emp = document.toObject(Employee.class);
                    emp.setId(document.getId());
                    employeeList.add(emp);
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Remove listener when fragment is destroyed to save resources
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }

    @Override
    public void onEmployeeClick(Employee employee) {
        Toast.makeText(getContext(), "Long press for options", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onEmployeeLongClick(Employee employee) {
        String[] options = {"View Details", "Edit Employee", "Delete Employee"};
        
        new AlertDialog.Builder(getContext())
                .setTitle("Options for " + employee.getName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // View
                            showViewDialog(employee);
                            break;
                        case 1: // Edit
                            Bundle bundle = new Bundle();
                            bundle.putString("employeeId", employee.getId());
                            Navigation.findNavController(getView()).navigate(R.id.action_nav_employees_to_addEmployeeFragment, bundle);
                            break;
                        case 2: // Delete
                            deleteEmployee(employee);
                            break;
                    }
                }).show();
    }

    private void showViewDialog(Employee employee) {
        new AlertDialog.Builder(getContext())
                .setTitle("Employee Details")
                .setMessage("Name: " + employee.getName() +
                        "\nPosition: " + employee.getPosition() +
                        "\nDepartment: " + employee.getDepartment() +
                        "\nSalary: $" + String.format("%.2f", employee.getSalary()) +
                        "\nJoining Date: " + employee.getJoiningDate())
                .setPositiveButton("Close", null)
                .show();
    }

    private void deleteEmployee(Employee employee) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Employee")
                .setMessage("Are you sure you want to delete this employee?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.collection("employees").document(employee.getId()).delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Employee deleted successfully!", Toast.LENGTH_SHORT).show();
                                // Manual reload is no longer needed due to SnapshotListener
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "Failed to delete employee: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}