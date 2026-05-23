package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SignupStep1Activity extends AppCompatActivity {
    EditText etName, etEmail, etUniversityId, etPassword, etConfirmPassword;

    ImageView ivTogglePassword;
    boolean isPasswordVisible=false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup_step1);
        etName=findViewById(R.id.etName);
        etEmail=findViewById(R.id.etEmail);
        etUniversityId=findViewById(R.id.etUniversityId);
        etPassword=findViewById(R.id.etPassword);
        etConfirmPassword=findViewById(R.id.etConfirmPassword);
        ivTogglePassword=findViewById(R.id.ivTogglePassword);

        findViewById(R.id.tvBackToLogin).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            String name = etName.getText().toString();
            String email = etEmail.getText().toString();
            String uniId = etUniversityId.getText().toString();
            String password = etPassword.getText().toString();
            String ConfirmPassword = etConfirmPassword.getText().toString();

            if (name.isEmpty() || email.isEmpty() || uniId.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!password.equals(ConfirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, SignupStep2Activity.class);
            intent.putExtra("name", name);
            intent.putExtra("email", email);
            intent.putExtra("uniId", uniId);
            intent.putExtra("password", password);
            startActivity(intent);
        });

        ivTogglePassword.setOnClickListener(v -> {

            if (isPasswordVisible) {
                // Hide password
                etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                );
                ivTogglePassword.setImageResource(R.drawable.ic_eye_close); // your closed eye

            } else {
                // Show password
                etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                );
                ivTogglePassword.setImageResource(R.drawable.ic_eye_open); // your open eye
            }

            // Move cursor to end
            etPassword.setSelection(etPassword.getText().length());

            isPasswordVisible = !isPasswordVisible;
        });
    }
}
