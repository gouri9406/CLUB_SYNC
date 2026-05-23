package com.example.login_page;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class Add_task_activity extends AppCompatActivity {

    private EditText etTaskTitle, etDeadline, etDescription, etChecklistItem;
    private Spinner spinnerTeam, spinnerEvent;
    private ChipGroup chipGroupMembers;
    private LinearLayout checklistItemsContainer;
    private Button btnAddChecklistItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // Initialize Views
        etTaskTitle = findViewById(R.id.et_task_title);
        etDeadline = findViewById(R.id.et_deadline);
        etDescription = findViewById(R.id.et_description);
        spinnerTeam = findViewById(R.id.spinner_team);
        spinnerEvent = findViewById(R.id.spinner_event);
        chipGroupMembers = findViewById(R.id.chip_group_members);
        
        etChecklistItem = findViewById(R.id.et_checklist_item);
        btnAddChecklistItem = findViewById(R.id.btn_add_checklist_item);
        checklistItemsContainer = findViewById(R.id.checklist_items_container);

        setupSpinners();
        setupDeadlinePicker();
        setupMembers();
        setupChecklistLogic();

        findViewById(R.id.btn_close).setOnClickListener(v -> finish());
        
        findViewById(R.id.btn_add_task).setOnClickListener(v -> {
            String title = etTaskTitle.getText().toString();
            String category = spinnerTeam.getSelectedItem().toString();
            String deadline = etDeadline.getText().toString();
            String description = etDescription.getText().toString();
            
            if (title.isEmpty()) {
                etTaskTitle.setError("Title required");
                return;
            }
            if (deadline.isEmpty()) {
                etDeadline.setError("Deadline required");
                return;
            }

            List<String> selectedMembers = new ArrayList<>();
            for (int i = 0; i < chipGroupMembers.getChildCount(); i++) {
                Chip chip = (Chip) chipGroupMembers.getChildAt(i);
                if (chip.isChecked()) {
                    selectedMembers.add(chip.getText().toString().substring(0, 1).toUpperCase());
                }
            }

            int checklistCount = checklistItemsContainer.getChildCount();

            Task newTask = new Task(title, category, deadline, 0, checklistCount, selectedMembers, "To Do");
            if (!description.isEmpty()) {
                newTask.description = description;
            }
            
            // Collect checklist items
            newTask.checklistItems = new ArrayList<>();
            for (int i = 0; i < checklistItemsContainer.getChildCount(); i++) {
                TextView tv = (TextView) checklistItemsContainer.getChildAt(i);
                String itemText = tv.getText().toString().replace("• ", "");
                newTask.checklistItems.add(itemText);
            }
            
            Intent resultIntent = new Intent();
            resultIntent.putExtra("NEW_TASK", newTask);
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }

    private void setupSpinners() {
        String[] teams = {"Design", "Development", "Marketing", "Content"};
        ArrayAdapter<String> teamAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, teams);
        spinnerTeam.setAdapter(teamAdapter);

        // Fetch dynamic events from EventsActivity
        EventsActivity.ensureDataInitialized();
        List<String> eventNames = new ArrayList<>();
        for (EventsActivity.EventItem event : EventsActivity.allEvents) {
            eventNames.add(event.name);
        }
        
        if (eventNames.isEmpty()) {
            eventNames.add("No Events Available");
        }

        ArrayAdapter<String> eventAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, eventNames);
        spinnerEvent.setAdapter(eventAdapter);
    }

    private void setupDeadlinePicker() {
        etDeadline.setOnClickListener(v -> {
            final Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year1, monthOfYear, dayOfMonth) -> {
                        String date = String.format(Locale.getDefault(), "%s %d", 
                                getMonthName(monthOfYear), dayOfMonth);
                        etDeadline.setText(date);
                    }, year, month, day);
            datePickerDialog.show();
        });
    }

    private String getMonthName(int month) {
        String[] monthNames = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        return monthNames[month];
    }

    private void setupMembers() {
        List<MemberModel> members = MembersActivity.getMemberList();
        chipGroupMembers.removeAllViews();
        
        int darkGreen = ContextCompat.getColor(this, R.color.stat_dark_green);
        int white = ContextCompat.getColor(this, R.color.white);

        for (MemberModel member : members) {
            Chip chip = new Chip(this);
            chip.setText(member.name);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.white);
            chip.setChipStrokeColorResource(R.color.black);
            chip.setChipStrokeWidth(4f);
            
            chip.setChipBackgroundColor(ColorStateList.valueOf(white));

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    chip.setChipBackgroundColor(ColorStateList.valueOf(darkGreen));
                } else {
                    chip.setChipBackgroundColor(ColorStateList.valueOf(white));
                }
            });

            chipGroupMembers.addView(chip);
        }
    }

    private void setupChecklistLogic() {
        btnAddChecklistItem.setOnClickListener(v -> {
            String itemText = etChecklistItem.getText().toString().trim();
            if (!itemText.isEmpty()) {
                addChecklistItem(itemText);
                etChecklistItem.setText("");
            } else {
                Toast.makeText(this, "Enter an item", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addChecklistItem(String text) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dpToPx(8));
        tv.setLayoutParams(params);
        tv.setText("• " + text);
        tv.setTextColor(ContextCompat.getColor(this, R.color.black));
        tv.setBackgroundResource(R.drawable.input_bg_with_shadow);
        tv.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
        tv.setTextSize(14);
        
        tv.setOnClickListener(v -> checklistItemsContainer.removeView(tv));

        checklistItemsContainer.addView(tv);
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
