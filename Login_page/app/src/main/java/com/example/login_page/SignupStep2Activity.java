package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SignupStep2Activity extends AppCompatActivity {
    List<Club> clubList;
    EditText etSearchClubs;
    ClubAdapter adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup_step2);
        String name = getIntent().getStringExtra("name");
        String email = getIntent().getStringExtra("email");
        String uniId = getIntent().getStringExtra("uniId");
        String password = getIntent().getStringExtra("password");
        // In SignupStep2Activity.java onCreate
        etSearchClubs = findViewById(R.id.etSearchClubs);
        RecyclerView rvClubs = findViewById(R.id.rvClubs);
        clubList = new ArrayList<>(); // Fill this with your club data
        clubList.add(new Club("ACM", "200+ Members", "💻"));
        clubList.add(new Club("SATA", "50+ Members", "💻"));
        clubList.add(new Club("Music Society", "70+ Members", "🎸"));
        clubList.add(new Club("Art Club", "150+ Members", "🎨"));
        clubList.add(new Club("Science Club", "300+ Members", "🔬"));

        adapter = new ClubAdapter(clubList);
        rvClubs.setAdapter(adapter);
        rvClubs.setLayoutManager(new LinearLayoutManager(this));

        etSearchClubs.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Tell the adapter to filter based on text 's'
                adapter.filter(s.toString());
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        findViewById(R.id.btnNext).setOnClickListener(v -> {
            // 1.  Store name of selected club
            String selectedClub = "";

            // 2. Loop through your list (the one you gave to the adapter)
            for (Club club : clubList) {
                if (club.isSelected()) {
                    selectedClub = club.getName();
                    break;
                }
            }
            if (selectedClub.isEmpty()) {
                Toast.makeText(this, "Please select one club", Toast.LENGTH_SHORT).show();
                return;
            }

            // 3. Pass everything to the next screen
            Intent intent = new Intent(this, SignupStep3Activity.class);
            intent.putExtra("name", name);
            intent.putExtra("email", email);
            intent.putExtra("uniId", uniId);
            intent.putExtra("password", password);
            intent.putExtra("selectedClub", selectedClub); // Add this line
            startActivity(intent);


        });
        if (findViewById(R.id.btnBack) != null) {
            findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        }
    }
}
