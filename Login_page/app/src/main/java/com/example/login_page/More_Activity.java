package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class More_Activity extends AppCompatActivity {

    ImageView closeBtn, bellIcon;
    LinearLayout calendarBtn, membersBtn, notiBtn, activityBtn, settingsBtn, signOutBtn;
    TextView tvUserName, tvUserClub, tvUserInitials, tvUserRoleDisplay;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_more);

        NotificationActivity.ensureDataInitialized();

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        getWindow().setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT
        );

        // Bind Views
        closeBtn = findViewById(R.id.closeBtn);
        bellIcon = findViewById(R.id.bellIcon);
        calendarBtn = findViewById(R.id.calendarBtn);
        membersBtn = findViewById(R.id.membersBtn);
        notiBtn = findViewById(R.id.notiBtn);
        activityBtn = findViewById(R.id.activityBtn);
        settingsBtn = findViewById(R.id.settingsBtn);
        signOutBtn = findViewById(R.id.signOutBtn);
        
        tvUserName = findViewById(R.id.tvUserName);
        tvUserClub = findViewById(R.id.tvUserClub);
        tvUserInitials = findViewById(R.id.tvUserInitials);
        tvUserRoleDisplay = findViewById(R.id.tvUserRoleDisplay);

        loadUserData();

        closeBtn.setOnClickListener(v -> finish());

        if (bellIcon != null) {
            bellIcon.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }

        calendarBtn.setOnClickListener(v -> startActivity(new Intent(this, CalendarActivity.class)));
        membersBtn.setOnClickListener(v -> startActivity(new Intent(this, MembersActivity.class)));
        activityBtn.setOnClickListener(v -> startActivity(new Intent(this, EventsActivity.class)));
        notiBtn.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        settingsBtn.setOnClickListener(v -> startActivity(new Intent(this, activity_settings.class)));

        signOutBtn.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(this, "Logged Out", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        setFinishOnTouchOutside(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        NotificationActivity.updateBellIcon(bellIcon);
    }

    private void loadUserData() {
        if (mAuth.getCurrentUser() == null) return;

        String uid = mAuth.getCurrentUser().getUid();
        mDatabase.child("Users").child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String club = snapshot.child("club").getValue(String.class);
                    String role = snapshot.child("role").getValue(String.class);

                    if (name != null) {
                        tvUserName.setText(name);
                        tvUserInitials.setText(getInitials(name));
                    }
                    if (club != null) tvUserClub.setText(club);
                    if (role != null) tvUserRoleDisplay.setText(role);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(More_Activity.this, "Error loading profile", Toast.LENGTH_SHORT).show();
            }
        });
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
