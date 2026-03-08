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
import com.israt.hrmngt.adapters.DepartmentAdapter;
import com.israt.hrmngt.models.Department;

import java.util.ArrayList;
import java.util.List;

public class DepartmentFragment extends Fragment implements DepartmentAdapter.OnDepartmentClickListener {

    private RecyclerView rv;
    private DepartmentAdapter adapter;
    private List<Department> list;
    private FirebaseFirestore db;
    private ListenerRegistration listenerRegistration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_department, container, false);

        db = FirebaseFirestore.getInstance();
        list = new ArrayList<>();
        rv = view.findViewById(R.id.rvDepartments);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DepartmentAdapter(list, this);
        rv.setAdapter(adapter);

        FloatingActionButton fab = view.findViewById(R.id.fabAddDept);
        fab.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_nav_departments_to_addDepartmentFragment);
        });

        startListeningDepartments();
        return view;
    }

    private void startListeningDepartments() {
        listenerRegistration = db.collection("departments").addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            if (value != null) {
                list.clear();
                for (QueryDocumentSnapshot doc : value) {
                    Department d = doc.toObject(Department.class);
                    d.setId(doc.getId());
                    list.add(d);
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
        }
    }

    @Override
    public void onDepartmentClick(Department department) {
        Toast.makeText(getContext(), "Long press for options", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDepartmentLongClick(Department department) {
        String[] options = {"View Details", "Edit Department", "Delete Department"};
        
        new AlertDialog.Builder(getContext())
                .setTitle("Options for " + department.getName())
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // View
                            showViewDialog(department);
                            break;
                        case 1: // Edit
                            Bundle bundle = new Bundle();
                            bundle.putString("departmentId", department.getId());
                            Navigation.findNavController(getView()).navigate(R.id.action_nav_departments_to_addDepartmentFragment, bundle);
                            break;
                        case 2: // Delete
                            deleteDept(department);
                            break;
                    }
                }).show();
    }

    private void showViewDialog(Department d) {
        new AlertDialog.Builder(getContext())
                .setTitle("Department Details")
                .setMessage("Name: " + d.getName() + "\nDescription: " + d.getDescription())
                .setPositiveButton("Close", null)
                .show();
    }

    private void deleteDept(Department d) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Department")
                .setMessage("Are you sure?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.collection("departments").document(d.getId()).delete().addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Department deleted successfully!", Toast.LENGTH_SHORT).show();
                    }).addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}