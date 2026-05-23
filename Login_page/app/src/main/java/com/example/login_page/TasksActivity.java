package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TasksActivity extends AppCompatActivity {

    LinearLayout home_btn, event_btn, budget_btn, more_btn, back_btn;
    LinearLayout filterToDo, filterInProgress, filterDone, btnNewTask;
    TextView tvTotalTasks, tvToDoCount, tvInProgressCount, tvDoneCount;
    ImageView bellIcon;
    RecyclerView rvTasks;
    TaskAdapter taskAdapter;
    List<Task> allTasks = new ArrayList<>();
    String currentFilter = "To Do";

    private final ActivityResultLauncher<Intent> addTaskLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Task newTask = (Task) result.getData().getSerializableExtra("NEW_TASK");
                    if (newTask != null) {
                        allTasks.add(0, newTask);
                        updateCounts();
                        applyFilter(currentFilter);
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> taskProgressLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Task updatedTask = (Task) result.getData().getSerializableExtra("UPDATED_TASK");
                    String originalTitle = result.getData().getStringExtra("TASK_TITLE");
                    if (updatedTask != null && originalTitle != null) {
                        for (int i = 0; i < allTasks.size(); i++) {
                            if (allTasks.get(i).title.equals(originalTitle)) {
                                allTasks.set(i, updatedTask);
                                break;
                            }
                        }
                        updateCounts();
                        applyFilter(currentFilter);
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        NotificationActivity.ensureDataInitialized();

        // Footer Navigation
        home_btn = findViewById(R.id.home_btn);
        event_btn = findViewById(R.id.event_btn);
        budget_btn = findViewById(R.id.budget_btn);
        more_btn = findViewById(R.id.more_btn);

        back_btn = findViewById(R.id.back_btn);
        back_btn.setOnClickListener(v -> {
            finish();
        });
        home_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, Home_Activity.class));
            finish();
        });
        event_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, EventsActivity.class));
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

        // Initialize Views
        tvTotalTasks = findViewById(R.id.tvTotalTasks);
        tvToDoCount = findViewById(R.id.tvToDoCount);
        tvInProgressCount = findViewById(R.id.tvInProgressCount);
        tvDoneCount = findViewById(R.id.tvDoneCount);
        rvTasks = findViewById(R.id.rvTasks);
        filterToDo = findViewById(R.id.filterToDo);
        filterInProgress = findViewById(R.id.filterInProgress);
        filterDone = findViewById(R.id.filterDone);
        btnNewTask = findViewById(R.id.btnNewTask);
        bellIcon = findViewById(R.id.bellIcon);

        if (bellIcon != null) {
            bellIcon.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }

        // Setup RecyclerView
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        taskAdapter = new TaskAdapter(new ArrayList<>(), task -> {
            Intent intent = new Intent(TasksActivity.this, TaskProgreesActivity.class);
            intent.putExtra("TASK_DATA", task);
            taskProgressLauncher.launch(intent);
        });
        rvTasks.setAdapter(taskAdapter);

        // Load Sample Data
        loadSampleTasks();
        updateCounts();
        applyFilter("To Do");

        // Filter Logic
        filterToDo.setOnClickListener(v -> applyFilter("To Do"));
        filterInProgress.setOnClickListener(v -> applyFilter("In Progress"));
        filterDone.setOnClickListener(v -> applyFilter("Done"));

        btnNewTask.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, Add_task_activity.class);
            addTaskLauncher.launch(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        NotificationActivity.updateBellIcon(bellIcon);
    }

    private void loadSampleTasks() {
        allTasks.add(new Task("Design event poster", "Design", "Mar 10", 2, 3, Arrays.asList("Z", "P"), "To Do"));
        allTasks.add(new Task("Book main auditorium", "Logistics", "Mar 8", 1, 3, Arrays.asList("E"), "To Do"));
        allTasks.add(new Task("Volunteer briefing doc", "Operations", "Mar 11", 0, 3, Arrays.asList("M"), "To Do"));
        allTasks.add(new Task("Photography coordination", "Design", "Mar 13", 0, 3, Arrays.asList("Z"), "To Do"));
        
        allTasks.add(new Task("Website Update", "Tech", "Mar 15", 5, 2, Arrays.asList("A", "B"), "In Progress"));
        allTasks.add(new Task("Sponsorship Email", "Marketing", "Mar 12", 3, 5, Arrays.asList("S"), "In Progress"));
        
        allTasks.add(new Task("Budget Approval", "Finance", "Mar 5", 10, 1, Arrays.asList("F"), "Done"));
    }

    private void applyFilter(String status) {
        currentFilter = status;
        resetFilterBackgrounds();
        
        List<Task> filteredList = new ArrayList<>();
        for (Task task : allTasks) {
            if (task.status.equals(status)) {
                filteredList.add(task);
            }
        }
        
        taskAdapter.updateList(filteredList);

        if (status.equals("To Do")) {
            filterToDo.setBackgroundResource(R.drawable.stat_bg_yellow);
            tvToDoCount.setBackgroundResource(R.drawable.stat_bg_white);
        } else if (status.equals("In Progress")) {
            filterInProgress.setBackgroundResource(R.drawable.stat_bg_yellow);
            tvInProgressCount.setBackgroundResource(R.drawable.stat_bg_white);
        } else if (status.equals("Done")) {
            filterDone.setBackgroundResource(R.drawable.stat_bg_yellow);
            tvDoneCount.setBackgroundResource(R.drawable.stat_bg_white);
        }
    }

    private void resetFilterBackgrounds() {
        filterToDo.setBackgroundResource(R.drawable.stat_bg_white);
        filterInProgress.setBackgroundResource(R.drawable.stat_bg_white);
        filterDone.setBackgroundResource(R.drawable.stat_bg_white);
        
        tvToDoCount.setBackgroundResource(R.drawable.stat_bg_grey);
        tvInProgressCount.setBackgroundResource(R.drawable.stat_bg_grey);
        tvDoneCount.setBackgroundResource(R.drawable.stat_bg_grey);
    }

    private void updateCounts() {
        int todo = 0, inProgress = 0, done = 0;
        for (Task task : allTasks) {
            if (task.status.equals("To Do")) todo++;
            else if (task.status.equals("In Progress")) inProgress++;
            else if (task.status.equals("Done")) done++;
        }
        
        tvToDoCount.setText(String.valueOf(todo));
        tvInProgressCount.setText(String.valueOf(inProgress));
        tvDoneCount.setText(String.valueOf(done));
        
        tvTotalTasks.setText((todo + inProgress + done) + " tasks total");
    }
}
