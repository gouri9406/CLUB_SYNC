package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormatSymbols;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class CalendarActivity extends AppCompatActivity {

    RecyclerView calendarRecycler, upcomingRecycler;
    TextView monthText;
    ImageView prevBtn, nextBtn, back, bellIcon;

    LinearLayout home_btn, more_btn, event_btn, budget_btn, task_btn;
    public static int currentMonth;
    public static int currentYear;

    ArrayList<CalendarEvent> eventList;

    GestureDetector detector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        NotificationActivity.ensureDataInitialized();

        calendarRecycler = findViewById(R.id.calendarRecycler);
        upcomingRecycler = findViewById(R.id.upcomingRecycler);
        upcomingRecycler.setLayoutManager(
                new LinearLayoutManager(this)
        );
        monthText = findViewById(R.id.monthText);
        prevBtn = findViewById(R.id.prevBtn);
        nextBtn = findViewById(R.id.nextBtn);
        back = findViewById(R.id.back);
        home_btn = findViewById(R.id.home_btn);
        event_btn=findViewById(R.id.event_btn);
        budget_btn=findViewById(R.id.budget_btn);
        more_btn = findViewById(R.id.more_btn);
        task_btn = findViewById(R.id.task_btn);
        bellIcon = findViewById(R.id.bellIcon);

        calendarRecycler.setLayoutManager(
                new GridLayoutManager(this, 7));

        Calendar cal = Calendar.getInstance();
        currentMonth = cal.get(Calendar.MONTH);
        currentYear = cal.get(Calendar.YEAR);

        loadCalendar();

        prevBtn.setOnClickListener(v -> previousMonth());
        nextBtn.setOnClickListener(v -> nextMonth());

        // Swipe left/right month change
        detector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {

                    @Override
                    public boolean onFling(MotionEvent e1,
                                           MotionEvent e2,
                                           float velocityX,
                                           float velocityY) {

                        float diff = e2.getX() - e1.getX();

                        if (Math.abs(diff) > 120) {

                            if (diff > 0)
                                previousMonth();
                            else
                                nextMonth();

                            return true;
                        }

                        return false;
                    }
                });

        calendarRecycler.setOnTouchListener((v, e) -> {
            detector.onTouchEvent(e);
            return false;
        });

        back.setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
        home_btn.setOnClickListener(v -> {
            Intent intent = new Intent(CalendarActivity.this, Home_Activity.class);
            startActivity(intent);
            finish();
        });
        event_btn.setOnClickListener(v -> {
            Intent intent = new Intent(CalendarActivity.this, EventsActivity.class);
            startActivity(intent);
            finish();
        });
        task_btn.setOnClickListener(v -> {
            Intent intent = new Intent(CalendarActivity.this, TasksActivity.class);
            startActivity(intent);
            finish();
        });
        budget_btn.setOnClickListener(v -> {
            Intent intent = new Intent(CalendarActivity.this, BudgetActivity.class);
            startActivity(intent);
            finish();
        });
        more_btn.setOnClickListener(v -> {
            Intent intent = new Intent(CalendarActivity.this, More_Activity.class);
            startActivity(intent);
            finish();
        });

        if (bellIcon != null) {
            bellIcon.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        NotificationActivity.updateBellIcon(bellIcon);
    }

    private void previousMonth() {

        currentMonth--;

        if (currentMonth < 0) {
            currentMonth = 11;
            currentYear--;
        }

        loadCalendar();
    }

    private void nextMonth() {

        currentMonth++;

        if (currentMonth > 11) {
            currentMonth = 0;
            currentYear++;
        }

        loadCalendar();
    }

    public void loadCalendar() {

        eventList = CalendarStorage.getEvents(this);

        String month =
                new DateFormatSymbols().getMonths()[currentMonth];

        monthText.setText(month + " " + currentYear);

        ArrayList<String> days = new ArrayList<>();

        Calendar c = Calendar.getInstance();
        c.set(currentYear, currentMonth, 1);

        int firstDay = c.get(Calendar.DAY_OF_WEEK) - 1;
        int maxDay = c.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < firstDay; i++)
            days.add("");

        for (int i = 1; i <= maxDay; i++)
            days.add(String.valueOf(i));

        while (days.size() < 42)
            days.add("");

        CalendarAdapter adapter =
                new CalendarAdapter(
                        this,
                        days,
                        eventList,
                        this::loadCalendar
                );

        calendarRecycler.setAdapter(adapter);

        loadUpcomingEvents();
    }
    private void loadUpcomingEvents() {

        ArrayList<CalendarEvent> upcoming = new ArrayList<>();

        for (CalendarEvent e : eventList) {

            if (e.date.compareTo(getTodayDate()) >= 0) {
                upcoming.add(e);
            }
        }

        // Sort nearest first
        Collections.sort(upcoming,
                (a, b) -> a.date.compareTo(b.date));

        DeadlineAdapter adapter =
                new DeadlineAdapter(upcoming);

        upcomingRecycler.setAdapter(adapter);
    }
    private String getTodayDate() {

        SimpleDateFormat sdf =
                new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        return sdf.format(new Date());
    }
}
