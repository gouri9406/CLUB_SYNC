package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class SignupStep3Activity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private FirebaseDatabase database;
    private Spinner spinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup_step3);

        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();

        // Retrieve data passed from previous steps
        String name = getIntent().getStringExtra("name");
        String email = getIntent().getStringExtra("email");
        String uniId = getIntent().getStringExtra("uniId");
        String password = getIntent().getStringExtra("password");
        String club = getIntent().getStringExtra("selectedClub");

        spinner = findViewById(R.id.spinnerRole);
        View btnBack = findViewById(R.id.btnBack);
        View btnComplete = findViewById(R.id.btnNext);

        // Setup Spinner
        if (spinner != null) {
            ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                    this,
                    R.array.club_roles,
                    android.R.layout.simple_spinner_item
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
        }

        // Fix: Back Button Logic
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                // Return to SignupStep2
                finish();
            });
        }

        // Fix: Complete Button Logic with direct navigation to MainActivity
        if (btnComplete != null) {
            btnComplete.setOnClickListener(v -> {
                if (spinner != null && spinner.getSelectedItemPosition() == 0) {
                    Toast.makeText(this, "Please select your role", Toast.LENGTH_SHORT).show();
                    return;
                }
                String role = (spinner != null) ? spinner.getSelectedItem().toString() : "";
                registerUser(email, password, name, uniId, club, role);
            });
        }
    }

    private void registerUser(String email, String password, String name, String uniId, String club, String role) {
        if (email == null || password == null) {
            Toast.makeText(this, "Registration details are missing!", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Registering account...", Toast.LENGTH_SHORT).show();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful() && mAuth.getCurrentUser() != null) {
                        saveProfile(mAuth.getCurrentUser().getUid(), name, email, uniId, club, role);
                    } else {
                        // Check if account already exists
                        if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                            // Account exists, try to sign in then save data
                            mAuth.signInWithEmailAndPassword(email, password)
                                    .addOnSuccessListener(authResult -> {
                                        saveProfile(authResult.getUser().getUid(), name, email, uniId, club, role);
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(this, "Auth Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    });
                        } else {
                            String errorMsg = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                            Toast.makeText(this, "Signup Failed: " + errorMsg, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void saveProfile(String uid, String name, String email, String uniId, String club, String role) {
        HashMap<String, Object> userMap = new HashMap<>();
        userMap.put("name", name);
        userMap.put("email", email);
        userMap.put("universityId", uniId);
        userMap.put("club", club);
        userMap.put("role", role);

        database.getReference("Users").child(uid).setValue(userMap)
                .addOnCompleteListener(dbTask -> {
                    if (dbTask.isSuccessful()) {
                        Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        // This will show exactly WHY the database failed (e.g., Permission Denied)
                        String errorMsg = dbTask.getException() != null ? dbTask.getException().getMessage() : "Database write failed";
                        Toast.makeText(this, "Database Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
    }
}