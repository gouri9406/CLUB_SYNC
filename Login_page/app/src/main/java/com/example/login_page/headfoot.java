package com.example.login_page;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class headfoot extends AppCompatActivity {

    ImageView bellIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_headfoot);

        // 🔥 FIX: correct ID connect
        bellIcon = findViewById(R.id.bellIcon);

        int notificationCount = 3;

        updateBell(notificationCount);
    }

    private void updateBell(int count) {

        bellIcon.animate().alpha(0f).setDuration(150).withEndAction(() -> {

            if (count > 0) {
                bellIcon.setImageResource(R.drawable.ic_bell_red);
            } else {
                bellIcon.setImageResource(R.drawable.ic_bell_green);
            }

            bellIcon.animate().alpha(1f).setDuration(150);
        });
    }
}