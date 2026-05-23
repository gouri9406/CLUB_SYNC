package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Home_Activity extends AppCompatActivity {

    ImageView bellIcon;
    ParticipationGraphView graph;
    LinearLayout budget_btn, home_members, home_budget, event_btn, more_btn, activity_btn, approval_btn, task_btn;
    TextView viewAllMembers, tvGoodMorning, tvClubDate, tvUserRoleHeader, tvNewEvent;
    TextView tvHomeActiveEvents, tvHomeMembersCount, tvHomePendingApprovals, tvHomeBudgetUsed;

    List<Float> data = new ArrayList<>();
    List<String> labels = new ArrayList<>();
    
    Event_Adapter eventAdapter;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Bind UI Elements
        bellIcon = findViewById(R.id.bellIcon);
        more_btn = findViewById(R.id.more_btn);
        event_btn = findViewById(R.id.event_btn);
        task_btn = findViewById(R.id.task_btn);
        budget_btn = findViewById(R.id.budget_btn);
        home_members = findViewById(R.id.home_members);
        activity_btn = findViewById(R.id.activity_Btn);
        home_budget = findViewById(R.id.home_budget);
        approval_btn = findViewById(R.id.approval_btn);
        viewAllMembers = findViewById(R.id.viewAllMembers);
        tvNewEvent = findViewById(R.id.new_event);

        tvGoodMorning = findViewById(R.id.good_mornin);
        tvClubDate = findViewById(R.id.march_2026_);
        tvUserRoleHeader = findViewById(R.id.userRole);
        
        // Bind Stat TextViews
        tvHomeActiveEvents = findViewById(R.id.tvHomeActiveEvents);
        tvHomeMembersCount = findViewById(R.id.tvHomeMembersCount);
        tvHomePendingApprovals = findViewById(R.id.tvHomePendingApprovals);
        tvHomeBudgetUsed = findViewById(R.id.tvHomeBudgetUsed);

        EventsActivity.ensureDataInitialized();
        NotificationActivity.ensureDataInitialized();
        loadUserData();
        updateHomeStats();

        // Navigation Listeners
        budget_btn.setOnClickListener(v -> startActivity(new Intent(this, BudgetActivity.class)));
        event_btn.setOnClickListener(v -> startActivity(new Intent(this, EventsActivity.class)));
        activity_btn.setOnClickListener(v -> startActivity(new Intent(this, EventsActivity.class)));
        task_btn.setOnClickListener(v -> startActivity(new Intent(this, TasksActivity.class)));
        home_members.setOnClickListener(v -> startActivity(new Intent(this, MembersActivity.class)));
        viewAllMembers.setOnClickListener(v -> startActivity(new Intent(this, MembersActivity.class)));
        home_budget.setOnClickListener(v -> startActivity(new Intent(this, BudgetActivity.class)));
        approval_btn.setOnClickListener(v -> startActivity(new Intent(this, BudgetActivity.class)));
        more_btn.setOnClickListener(v -> startActivity(new Intent(this, More_Activity.class)));

        if (tvNewEvent != null) {
            tvNewEvent.setOnClickListener(v -> {
                CreateEventBottomSheet bottomSheet = new CreateEventBottomSheet();
                bottomSheet.setOnEventCreatedListener(newEvent -> {
                    EventsActivity.allEvents.add(0, newEvent);
                    if (eventAdapter != null) {
                        eventAdapter.updateList(EventsActivity.allEvents);
                    }
                    updateHomeStats();
                });
                bottomSheet.show(getSupportFragmentManager(), "CreateEventBottomSheet");
            });
        }
        
        if (bellIcon != null) {
            bellIcon.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }

        setupRecyclerViews();
        setupGraph();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateHomeStats();
        NotificationActivity.updateBellIcon(bellIcon);
        if (eventAdapter != null) {
            eventAdapter.updateList(EventsActivity.allEvents);
        }
    }

    private void updateHomeStats() {
        if (tvHomeActiveEvents != null) {
            tvHomeActiveEvents.setText(String.valueOf(EventsActivity.getActiveEventsCount()));
        }
        if (tvHomeMembersCount != null) {
            tvHomeMembersCount.setText(String.valueOf(MembersActivity.getTotalMembersCount()));
        }
        if (tvHomePendingApprovals != null) {
            int pending = BudgetActivity.getPendingApprovalsCount();
            tvHomePendingApprovals.setText(pending > 0 ? "+" + pending : "0");
        }
        if (tvHomeBudgetUsed != null) {
            tvHomeBudgetUsed.setText(BudgetActivity.getBudgetUsedFormatted());
        }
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

                    if (name != null) tvGoodMorning.setText("Hello " + name + " 👋");
                    
                    SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
                    String currentDate = sdf.format(new Date());
                    if (club != null) tvClubDate.setText(currentDate + " · " + club);

                    if (role != null) tvUserRoleHeader.setText(role);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Home_Activity.this, "Failed to load user data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupRecyclerViews() {
        RecyclerView eventsRecycler = findViewById(R.id.eventsRecycler);
        eventsRecycler.setLayoutManager(new LinearLayoutManager(this));
        eventsRecycler.setNestedScrollingEnabled(false);
        eventAdapter = new Event_Adapter(EventsActivity.allEvents);
        eventsRecycler.setAdapter(eventAdapter);

        RecyclerView deadlineRecycler = findViewById(R.id.deadlineRecycler);
        ArrayList<CalendarEvent> tasks = new ArrayList<>();
        tasks.add(new CalendarEvent("Poster Deadline", "2026-04-30", "Deadline"));
        tasks.add(new CalendarEvent("Sponsor Deadline", "2026-04-29", "Deadline"));
        deadlineRecycler.setLayoutManager(new LinearLayoutManager(this));
        deadlineRecycler.setNestedScrollingEnabled(false);
        deadlineRecycler.setAdapter(new DeadlineAdapter(tasks));

        RecyclerView teamRecycler = findViewById(R.id.teamRecycler);
        List<Member> members = new ArrayList<>();
        members.add(new Member("Jatin", "JA", 0xFFFF6B6B));
        members.add(new Member("Krishna", "KR", 0xFFC6FF4D));
        members.add(new Member("Kanak", "KA", 0xFF81D4FA));
        teamRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        teamRecycler.setAdapter(new TeamAdapter(members));
    }

    private void setupGraph() {
        graph = findViewById(R.id.graphView);
        TextView addBtn = findViewById(R.id.addDataBtn);
        data.clear(); labels.clear();
        data.add(10f); data.add(15f); data.add(8f); data.add(12f); data.add(22f);
        labels.add("Oct"); labels.add("Nov"); labels.add("Dec"); labels.add("Jan"); labels.add("Feb");
        graph.setData(data, labels.toArray(new String[0]));
        addBtn.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_data, null);
        Spinner monthSpinner = view.findViewById(R.id.monthSpinner);
        EditText studentInput = view.findViewById(R.id.studentInput);
        Button addBtn = view.findViewById(R.id.addBtn);
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        monthSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months));
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        dialog.setContentView(view);
        dialog.show();
        studentInput.requestFocus();
        addBtn.setOnClickListener(v -> {
            String month = monthSpinner.getSelectedItem().toString();
            String input = studentInput.getText().toString();
            if (input.isEmpty()) { studentInput.setError("Enter value"); return; }
            updateGraph(month, Float.parseFloat(input));
            dialog.dismiss();
        });
    }

    private void updateGraph(String month, float students) {
        if (labels.isEmpty()) {
            labels.add(month); data.add(students);
        } else {
            String lastMonth = labels.get(labels.size() - 1);
            if (lastMonth.equals(month)) {
                data.set(data.size() - 1, data.get(data.size() - 1) + students);
            } else {
                labels.add(month); data.add(students);
            }
        }
        graph.setData(data, labels.toArray(new String[0]));
    }
}
