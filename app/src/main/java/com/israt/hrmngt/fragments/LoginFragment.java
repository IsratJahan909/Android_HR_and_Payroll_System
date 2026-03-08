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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.FirebaseDatabase;
import com.israt.hrmngt.R;
import com.israt.hrmngt.entity.User;

public class LoginFragment extends Fragment {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvGoToSignup;
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        mAuth = FirebaseAuth.getInstance();
        
        // If already logged in, check role and redirect
        if (mAuth.getCurrentUser() != null) {
            checkUserRoleAndRedirect(mAuth.getUid());
        }

        etEmail = view.findViewById(R.id.etLoginEmail);
        etPassword = view.findViewById(R.id.etLoginPassword);
        btnLogin = view.findViewById(R.id.btnLogin);
        tvGoToSignup = view.findViewById(R.id.tvGoToSignup);

        btnLogin.setOnClickListener(v -> loginUser());
        tvGoToSignup.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_loginFragment_to_signupFragment));

        return view;
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(getContext(), "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        checkUserRoleAndRedirect(mAuth.getUid());
                    } else {
                        Toast.makeText(getContext(), "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkUserRoleAndRedirect(String uid) {
        FirebaseDatabase.getInstance().getReference("users").child(uid).get()
                .addOnSuccessListener(dataSnapshot -> {
                    if (dataSnapshot.exists()) {
                        User user = dataSnapshot.getValue(User.class);
                        if (user != null && "Admin".equals(user.role)) {
                            Navigation.findNavController(getActivity(), R.id.nav_host_fragment).navigate(R.id.nav_dashboard);
                        } else {
                            Navigation.findNavController(getActivity(), R.id.nav_host_fragment).navigate(R.id.employeeDashboardFragment);
                        }
                    } else {
                        // Fallback if no role found
                        Navigation.findNavController(getActivity(), R.id.nav_host_fragment).navigate(R.id.employeeDashboardFragment);
                    }
                });
    }
}