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
import com.israt.hrmngt.adapters.AttendanceAdapter;
import com.israt.hrmngt.models.Attendance;
import java.util.ArrayList;
import java.util.List;

public class AttendanceFragment extends Fragment {
    private RecyclerView rv;
    private AttendanceAdapter adapter;
    private List<Attendance> list;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_attendance, container, false);
        db = FirebaseFirestore.getInstance();
        list = new ArrayList<>();
        rv = v.findViewById(R.id.rvAttendance);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AttendanceAdapter(list);
        rv.setAdapter(adapter);

        v.findViewById(R.id.fabMarkAtt).setOnClickListener(view -> addSampleData());

        loadData();
        return v;
    }

    private void loadData() {
        db.collection("attendance").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                list.clear();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    list.add(doc.toObject(Attendance.class));
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void addSampleData() {
        String id = String.valueOf(System.currentTimeMillis());
        Attendance a = new Attendance(id, "emp01", "2024-03-20", "09:00 AM", "05:00 PM", "Present");
        db.collection("attendance").document(id).set(a).addOnSuccessListener(aVoid -> loadData());
    }
}