package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;


public class MainActivity extends AppCompatActivity {
    LinearLayout signInBtn;
    EditText password;
    EditText email;

    TextView Signup;
    boolean isPasswordVisible = false;


    private FirebaseAuth mAuth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mAuth = FirebaseAuth.getInstance();

        signInBtn = findViewById(R.id.signInBtn);
        Signup=findViewById(R.id.Signup);
        password = findViewById(R.id.password);
        email = findViewById(R.id.email);
        ImageView togglePassword = findViewById(R.id.togglePassword);



        signInBtn.setOnTouchListener((v, event) -> {

            switch (event.getAction()) {

                case MotionEvent.ACTION_DOWN:
                    v.animate()
                            .translationX(6f)
                            .translationY(6f)
                            .setDuration(80)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .translationX(0f)
                            .translationY(0f)
                            .setDuration(120)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                    break;
            }

            return false;
        });

        togglePassword.setOnClickListener(v -> {

            if (isPasswordVisible) {
                // Hide password
                password.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                );
                togglePassword.setImageResource(R.drawable.ic_eye_close); // your closed eye

            } else {
                // Show password
                password.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                );
                togglePassword.setImageResource(R.drawable.ic_eye_open); // your open eye
            }

            // Move cursor to end
            password.setSelection(password.getText().length());

            isPasswordVisible = !isPasswordVisible;
        });

        // 🟢 CLICK ACTION (what happens after press)
        signInBtn.setOnClickListener(v -> {
            Toast.makeText(MainActivity.this, "Sign In Clicked", Toast.LENGTH_SHORT).show();

            String userEmail = email.getText().toString().trim();
            String userPassword = password.getText().toString().trim();

            if (userEmail.isEmpty()) {
                email.setError("Email required");
                return;
            }

            // ✅ Domain check
            if (!userEmail.endsWith("@bmu.edu.in")) {
                email.setError("Use college email (@bmu.edu.in)");
                return;
            }

            if (userPassword.isEmpty()) {
                password.setError("Password required");
                return;
            }
            // 👉 You can replace this with:
            mAuth.signInWithEmailAndPassword(userEmail, userPassword)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {

                            Toast.makeText(MainActivity.this, "Login Successful", Toast.LENGTH_SHORT).show();

                            startActivity(new Intent(MainActivity.this, Home_Activity.class));
                            finish();

                        } else {

                            Toast.makeText(MainActivity.this,
                                    "Login Failed: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });

        });

        Signup.setOnClickListener(v -> {
            startActivity(new Intent(this, SignupStep1Activity.class));
        });
    }
    @Override
    protected void onStart() {
        super.onStart();

        if (mAuth.getCurrentUser() != null) {

            startActivity(new Intent(
                    MainActivity.this,
                    Home_Activity.class
            ));

            finish();
        }
    }
}