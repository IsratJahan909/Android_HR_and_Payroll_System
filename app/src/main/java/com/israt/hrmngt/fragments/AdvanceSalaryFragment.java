package com.israt.hrmngt.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.israt.hrmngt.R;
import com.israt.hrmngt.adapters.AdvanceSalaryAdapter;
import com.israt.hrmngt.models.AdvanceSalary;
import java.util.ArrayList;
import java.util.List;

public class AdvanceSalaryFragment extends Fragment {
    private RecyclerView rv;
    private AdvanceSalaryAdapter adapter;
    private List<AdvanceSalary> list;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_placeholder, container, false); // Apni notun layout toiri korle ekhane change korben
        
        // Dynamic UI creation for simple listing
        View rootView = inflater.inflate(R.layout.fragment_employee_list, container, false); // Reusing employee list layout for consistency
        db = FirebaseFirestore.getInstance();
        list = new ArrayList<>();
        rv = rootView.findViewById(R.id.rvEmployees); // Reusing ID from reused layout
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AdvanceSalaryAdapter(list);
        rv.setAdapter(adapter);

        rootView.findViewById(R.id.fabAddEmployee).setOnClickListener(view -> addSampleData());

        loadData();
        return rootView;
    }

    private void loadData() {
        db.collection("advance_salary").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                list.clear();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    list.add(doc.toObject(AdvanceSalary.class));
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void addSampleData() {
        String id = String.valueOf(System.currentTimeMillis());
        AdvanceSalary s = new AdvanceSalary(id, "emp01", "John Doe", 500.0, "2024-03-20", "Pending");
        db.collection("advance_salary").document(id).set(s).addOnSuccessListener(aVoid -> loadData());
    }
}