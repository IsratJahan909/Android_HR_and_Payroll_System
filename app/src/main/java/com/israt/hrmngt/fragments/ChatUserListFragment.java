package com.israt.hrmngt.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.israt.hrmngt.R;
import com.israt.hrmngt.entity.User;
import com.israt.hrmngt.ui.ChatActivity;

import java.util.ArrayList;

/**
 * Fragment to display list of users for chatting.
 * Integrated into the HR Management Drawer.
 */
public class ChatUserListFragment extends Fragment {

    private ListView listUsers;
    private ArrayList<User> users = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private String currentUid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_user_list, container, false);

        listUsers = view.findViewById(R.id.listUsers);
        currentUid = FirebaseAuth.getInstance().getUid();

        adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, new ArrayList<>());
        listUsers.setAdapter(adapter);

        loadUsers();

        listUsers.setOnItemClickListener((parent, v, position, id) -> {
            User selectedUser = users.get(position);
            Intent in = new Intent(getActivity(), ChatActivity.class);
            in.putExtra("uid", selectedUser.uid);
            in.putExtra("name", selectedUser.name != null ? selectedUser.name : selectedUser.email);
            startActivity(in);
        });

        return view;
    }

    private void loadUsers() {
        FirebaseDatabase.getInstance().getReference("users")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        users.clear();
                        adapter.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            User u = ds.getValue(User.class);
                            if (u != null && !u.uid.equals(currentUid)) {
                                users.add(u);
                                adapter.add(u.name != null ? u.name : u.email);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(getContext(), "Failed to load users", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}