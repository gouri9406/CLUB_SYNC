package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class activity_settings extends AppCompatActivity {

    private ImageView bellIcon;
    private LinearLayout back_btn, home_btn, event_btn, tasks_btn, budget_btn, more_btn;
    private EditText etFullName, etEmail, etUniID, etPhone, etPassword;
    private TextView tvInitials;
    private LinearLayout btnSaveChanges;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Handle window insets for edge-to-edge display
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Bind UI Elements
        back_btn = findViewById(R.id.back_btn);
        bellIcon = findViewById(R.id.bellIcon);
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etUniID = findViewById(R.id.etUniID);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        tvInitials = findViewById(R.id.tvInitials);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);

        // Footer Navigation Bindings
        home_btn = findViewById(R.id.home_btn);
        event_btn = findViewById(R.id.event_btn);
        tasks_btn = findViewById(R.id.tasks_btn);
        budget_btn = findViewById(R.id.budget_btn);
        more_btn = findViewById(R.id.more_btn);

        loadUserData();

        // Navigation Listeners
        if (back_btn != null) {
            back_btn.setOnClickListener(v -> finish());
        }
        
        if (bellIcon != null) {
            bellIcon.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }

        btnSaveChanges.setOnClickListener(v -> saveChanges());

        // Footer Navigation Listeners
        home_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, Home_Activity.class));
            finish();
        });
        event_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, EventsActivity.class));
            finish();
        });
        tasks_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, TasksActivity.class));
            finish();
        });
        budget_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, BudgetActivity.class));
            finish();
        });
        more_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, More_Activity.class));
            finish();
        });

        // "Change Photo" placeholder action
        findViewById(R.id.btnChangePhoto).setOnClickListener(v -> 
            Toast.makeText(this, "Photo upload functionality is coming soon!", Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update notification bell state
        NotificationActivity.updateBellIcon(bellIcon);
    }

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String uid = user.getUid();
        mDatabase.child("Users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String uniId = snapshot.child("universityId").getValue(String.class);
                    String phone = snapshot.child("phone").getValue(String.class);

                    if (name != null) {
                        etFullName.setText(name);
                        tvInitials.setText(getInitials(name));
                    }
                    if (email != null) etEmail.setText(email);
                    if (uniId != null) etUniID.setText(uniId);
                    if (phone != null) etPhone.setText(phone);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(activity_settings.this, "Error loading profile data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveChanges() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String newName = etFullName.getText().toString().trim();
        String newEmail = etEmail.getText().toString().trim();
        String newUniId = etUniID.getText().toString().trim();
        String newPhone = etPhone.getText().toString().trim();
        String newPassword = etPassword.getText().toString().trim();

        if (newName.isEmpty() || newEmail.isEmpty()) {
            Toast.makeText(this, "Name and Email are required", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Saving changes...", Toast.LENGTH_SHORT).show();

        // 1. Update Realtime Database (for profile info)
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", newName);
        updates.put("email", newEmail);
        updates.put("universityId", newUniId);
        updates.put("phone", newPhone);

        mDatabase.child("Users").child(user.getUid()).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    // 2. Update Firebase Auth Credentials if necessary
                    performAuthUpdates(user, newEmail, newPassword);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(activity_settings.this, "Database update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void performAuthUpdates(FirebaseUser user, String newEmail, String newPassword) {
        // Handle Email Update in Firebase Auth
        if (!newEmail.equalsIgnoreCase(user.getEmail())) {
            user.updateEmail(newEmail).addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Toast.makeText(activity_settings.this, "Auth Email update failed. Sensitive changes may require recent login.", Toast.LENGTH_LONG).show();
                }
            });
        }

        // Handle Password Update in Firebase Auth
        if (!newPassword.isEmpty()) {
            user.updatePassword(newPassword).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(activity_settings.this, "Password changed successfully!", Toast.LENGTH_SHORT).show();
                    etPassword.setText(""); // clear the field
                } else {
                    Toast.makeText(activity_settings.this, "Password update failed. You may need to re-login for this sensitive action.", Toast.LENGTH_LONG).show();
                }
            });
        }

        Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show();
        tvInitials.setText(getInitials(etFullName.getText().toString()));
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "??";
        String[] parts = name.split(" ");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        }
        return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
    }
}
