package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class TaskProgreesActivity extends AppCompatActivity {

    private TextView tvTaskTitle, tvTagTeam, tvDeadline, tvStatus, tvTeam, tvAssignees, tvProgressPercent, tvDescription;
    private SeekBar seekBarProgress;
    private Button btnInProgress, btnDone;
    private LinearLayout checklistContainer;
    private Task currentTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_progrees);

        // Initialize Views
        tvTaskTitle = findViewById(R.id.tvTaskTitle);
        tvTagTeam = findViewById(R.id.tvTagTeam);
        tvDeadline = findViewById(R.id.tvDeadline);
        tvStatus = findViewById(R.id.tvStatus);
        tvTeam = findViewById(R.id.tvTeam);
        tvAssignees = findViewById(R.id.tvAssignees);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        tvDescription = findViewById(R.id.tvDescription);
        seekBarProgress = findViewById(R.id.seekBarProgress);
        btnInProgress = findViewById(R.id.btnInProgress);
        btnDone = findViewById(R.id.btnDone);
        checklistContainer = findViewById(R.id.checklistContainer);

        // Get Task Data
        currentTask = (Task) getIntent().getSerializableExtra("TASK_DATA");

        if (currentTask != null) {
            populateData();
        }

        setupListeners();
    }

    private void populateData() {
        tvTaskTitle.setText(currentTask.title);
        tvTagTeam.setText(currentTask.category + " Team");
        tvDeadline.setText("Due " + currentTask.dueDate);
        tvStatus.setText(currentTask.status);
        tvTeam.setText(currentTask.category);
        tvDescription.setText(currentTask.description);
        
        if (currentTask.assignees != null && !currentTask.assignees.isEmpty()) {
            tvAssignees.setText(String.join(", ", currentTask.assignees));
        } else {
            tvAssignees.setText("None");
        }

        seekBarProgress.setProgress(currentTask.progress);
        tvProgressPercent.setText(currentTask.progress + "%");

        setupChecklist();
    }

    private void setupChecklist() {
        checklistContainer.removeAllViews();
        if (currentTask.checklistItems != null) {
            for (String item : currentTask.checklistItems) {
                CheckBox cb = new CheckBox(this);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(56));
                params.setMargins(0, 0, 0, dpToPx(8));
                cb.setLayoutParams(params);
                cb.setText(item);
                cb.setBackgroundResource(R.drawable.input_bg_with_shadow);
                cb.setPadding(dpToPx(16), 0, 0, 0);
                cb.setButtonTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.black)));
                cb.setTextColor(getResources().getColor(R.color.black));
                
                // For demo, we don't save checkbox state in Task, but we update progress
                cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    updateProgressFromChecklist();
                });
                
                checklistContainer.addView(cb);
            }
        }
    }

    private void updateProgressFromChecklist() {
        int total = checklistContainer.getChildCount();
        if (total == 0) return;
        
        int checked = 0;
        for (int i = 0; i < total; i++) {
            if (((CheckBox) checklistContainer.getChildAt(i)).isChecked()) {
                checked++;
            }
        }
        int progress = (checked * 100) / total;
        updateProgressUI(progress);
    }

    private void updateProgressUI(int progress) {
        seekBarProgress.setProgress(progress);
        tvProgressPercent.setText(progress + "%");
        currentTask.progress = progress;
        
        if (progress == 100) {
            currentTask.status = "Done";
        } else if (progress > 0) {
            currentTask.status = "In Progress";
        } else {
            currentTask.status = "To Do";
        }
        tvStatus.setText(currentTask.status);
    }

    private void setupListeners() {
        findViewById(R.id.btn_close).setOnClickListener(v -> finishWithResult());
        findViewById(R.id.view_dismiss).setOnClickListener(v -> finishWithResult());

        seekBarProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    updateProgressUI(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnInProgress.setOnClickListener(v -> {
            updateProgressUI(Math.max(10, currentTask.progress));
            Toast.makeText(this, "Status updated to In Progress", Toast.LENGTH_SHORT).show();
        });

        btnDone.setOnClickListener(v -> {
            updateProgressUI(100);
            Toast.makeText(this, "Status updated to Done", Toast.LENGTH_SHORT).show();
        });
    }

    private void finishWithResult() {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("UPDATED_TASK", currentTask);
        // Also send back the original title or an ID if we had one, to identify which task to update
        resultIntent.putExtra("TASK_TITLE", currentTask.title); 
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    @Override
    public void onBackPressed() {
        finishWithResult();
        super.onBackPressed();
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
