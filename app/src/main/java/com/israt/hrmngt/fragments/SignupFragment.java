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
import com.google.firebase.database.FirebaseDatabase;
import com.israt.hrmngt.R;
import com.israt.hrmngt.entity.User;

public class SignupFragment extends Fragment {

    private TextInputEditText etEmail, etPassword;
    private Button btnSignup;
    private TextView tvGoToLogin;
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup, container, false);

        mAuth = FirebaseAuth.getInstance();

        etEmail = view.findViewById(R.id.etSignupEmail);
        etPassword = view.findViewById(R.id.etSignupPassword);
        btnSignup = view.findViewById(R.id.btnSignup);
        tvGoToLogin = view.findViewById(R.id.tvGoToLogin);

        btnSignup.setOnClickListener(v -> signupUser());
        tvGoToLogin.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.action_signupFragment_to_loginFragment));

        return view;
    }

    private void signupUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.length() < 6) {
            Toast.makeText(getContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String uid = mAuth.getUid();
                        String name = email.split("@")[0];
                        
                        // 🟢 Default role set to "Employee" (Capital E)
                        User newUser = new User(uid, name, email, "Employee");

                        FirebaseDatabase.getInstance().getReference("users")
                                .child(uid)
                                .setValue(newUser)
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {
                                        Toast.makeText(getContext(), "Registration Successful", Toast.LENGTH_SHORT).show();
                                        // Redirect to Employee Dashboard by default
                                        Navigation.findNavController(getView()).navigate(R.id.action_signupFragment_to_nav_dashboard);
                                    }
                                });
                    } else {
                        Toast.makeText(getContext(), "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}