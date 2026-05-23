package com.example.login_page;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import java.util.ArrayList;
import java.util.List;

public class EventsActivity extends AppCompatActivity {

    private String currentFilter = "all";
    static List<EventItem> allEvents = new ArrayList<>();
    private ImageView bellIcon;

    public static class EventItem {
        String name, description, date, location, club, status;
        int members, progressPercent;
        List<String> tags;
        Uri imageUri;
        int imageBg;

        public EventItem(String name, String description, String date,
                         String location, String club, String status,
                         int members, int progressPercent,
                         List<String> tags, Uri imageUri, int imageBg) {
            this.name            = name;
            this.description     = description;
            this.date            = date;
            this.location        = location;
            this.club            = club;
            this.status          = status;
            this.members         = members;
            this.progressPercent = progressPercent;
            this.tags            = tags;
            this.imageUri        = imageUri;
            this.imageBg         = imageBg;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_events);

        ensureDataInitialized();
        NotificationActivity.ensureDataInitialized();

        bellIcon = findViewById(R.id.bellIconEvents);
        if (bellIcon != null) {
            bellIcon.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }

        setupFilters();
        setupCreateButton();
        setupNavigation();
        renderEvents(currentFilter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        NotificationActivity.updateBellIcon(bellIcon);
    }

    public static void ensureDataInitialized() {
        if (!allEvents.isEmpty()) return;
        
        List<String> tags1 = new ArrayList<>();
        tags1.add("Design"); tags1.add("Logistics"); tags1.add("Marketing");

        List<String> tags2 = new ArrayList<>();
        tags2.add("Sound"); tags2.add("Curation");

        List<String> tags3 = new ArrayList<>();
        tags3.add("Curation"); tags3.add("Design"); tags3.add("Logistics");

        allEvents.add(new EventItem(
                "TechFest 2026",
                "Annual technology festival featuring hackathons,...",
                "March 15, 2026", "Main Auditorium", "Tech Club",
                "active", 148, 65, tags1,
                null,
                R.drawable.stat_bg_darkblue
        ));

        allEvents.add(new EventItem(
                "Music Fest Spring",
                "A vibrant outdoor music festival celebrating talent from...",
                "April 10, 2026", "Open Ground", "Music Society",
                "active", 200, 40, tags2,
                null,
                R.drawable.event_bg_music
        ));

        allEvents.add(new EventItem(
                "Art Exhibition",
                "A semester-long art showcase displaying student work...",
                "April 5, 2026", "Gallery Hall", "Art Club",
                "upcoming", 85, 25, tags3,
                null,
                R.drawable.event_bg_art
        ));
    }

    public static int getActiveEventsCount() {
        ensureDataInitialized();
        int count = 0;
        for (EventItem event : allEvents) {
            if ("active".equalsIgnoreCase(event.status)) {
                count++;
            }
        }
        return count;
    }

    private void setupFilters() {
        TextView filterAll      = findViewById(R.id.filterAll);
        TextView filterActive   = findViewById(R.id.filterActive);
        TextView filterUpcoming = findViewById(R.id.filterUpcoming);

        filterAll.setOnClickListener(v -> {
            currentFilter = "all";
            setFilterState(filterAll, filterActive, filterUpcoming, "all");
            renderEvents("all");
        });
        filterActive.setOnClickListener(v -> {
            currentFilter = "active";
            setFilterState(filterAll, filterActive, filterUpcoming, "active");
            renderEvents("active");
        });
        filterUpcoming.setOnClickListener(v -> {
            currentFilter = "upcoming";
            setFilterState(filterAll, filterActive, filterUpcoming, "upcoming");
            renderEvents("upcoming");
        });
    }

    private void setFilterState(TextView all, TextView active, TextView upcoming, String selected) {
        all.setBackgroundResource(R.drawable.filter_inactive);
        all.setTextColor(getColor(R.color.black));
        active.setBackgroundResource(R.drawable.filter_inactive);
        active.setTextColor(getColor(R.color.black));
        upcoming.setBackgroundResource(R.drawable.filter_upcoming);
        upcoming.setTextColor(getColor(R.color.black));

        switch (selected) {
            case "all":
                all.setBackgroundResource(R.drawable.filter_active);
                all.setTextColor(getColor(R.color.white));
                break;
            case "active":
                active.setBackgroundResource(R.drawable.filter_active);
                active.setTextColor(getColor(R.color.white));
                break;
            case "upcoming":
                upcoming.setBackgroundResource(R.drawable.filter_active);
                upcoming.setTextColor(getColor(R.color.white));
                break;
        }
    }

    private void renderEvents(String filter) {
        LinearLayout container = findViewById(R.id.eventsContainer);
        container.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        boolean anyFound = false;

        for (EventItem event : allEvents) {
            boolean show = filter.equals("all")
                    || (filter.equals("active")   && event.status.equals("active"))
                    || (filter.equals("upcoming") && event.status.equals("upcoming"));

            if (!show) continue;
            anyFound = true;

            View cardView = inflater.inflate(R.layout.item_event_card, container, false);

            ImageView eventImage = cardView.findViewById(R.id.eventImage);
            if (event.imageUri != null) {
                eventImage.setImageURI(event.imageUri);
                eventImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            } else if (event.imageBg != 0) {
                eventImage.setImageDrawable(null);
                eventImage.setBackgroundResource(event.imageBg);
            } else {
                eventImage.setBackgroundResource(R.drawable.event_bg_default);
            }

            ((TextView) cardView.findViewById(R.id.eventNameOnImage)).setText(event.name);
            ((TextView) cardView.findViewById(R.id.eventName)).setText(event.name);
            ((TextView) cardView.findViewById(R.id.eventDescription)).setText(event.description);
            ((TextView) cardView.findViewById(R.id.eventDate)).setText("📅 " + event.date);
            ((TextView) cardView.findViewById(R.id.eventLocation)).setText("📍 " + event.location);
            ((TextView) cardView.findViewById(R.id.eventMembers)).setText("👥 " + event.members);
            ((TextView) cardView.findViewById(R.id.eventProgress)).setText(event.progressPercent + "%");

            View progressFill = cardView.findViewById(R.id.progressFill);
            progressFill.post(() -> {
                View parent = (View) progressFill.getParent();
                int totalWidth = parent.getWidth();
                int fillWidth  = (int)(totalWidth * event.progressPercent / 100.0);
                FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) progressFill.getLayoutParams();
                params.width = fillWidth;
                progressFill.setLayoutParams(params);
            });

            TextView tvStatus = cardView.findViewById(R.id.eventStatusBadge);
            if (event.status.equals("active")) {
                tvStatus.setText("● Active");
                tvStatus.setBackgroundResource(R.drawable.stat_bg_red);
            } else {
                tvStatus.setText("● Upcoming");
                tvStatus.setBackgroundResource(R.drawable.stat_bg_blue);
            }

            ((TextView) cardView.findViewById(R.id.eventClubBadge)).setText(event.club);

            LinearLayout tagsContainer = cardView.findViewById(R.id.tagsContainer);
            tagsContainer.removeAllViews();
            for (String tag : event.tags) {
                TextView tagView = new TextView(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.setMarginEnd(8);
                tagView.setLayoutParams(lp);
                tagView.setText(tag);
                tagView.setTextSize(12f);
                tagView.setTextColor(getColor(R.color.black));
                tagView.setPadding(20, 12, 20, 12);
                tagView.setBackgroundResource(R.drawable.stat_bg_yellow);
                tagView.setTypeface(ResourcesCompat.getFont(this, R.font.space_grotesk_bold));
                tagsContainer.addView(tagView);
            }

            container.addView(cardView);
        }

        if (!anyFound) {
            TextView empty = new TextView(this);
            empty.setText("No " + filter + " events found.");
            empty.setTextSize(15f);
            empty.setTextColor(getColor(R.color.navigation_color_grey));
            empty.setPadding(0, 40, 0, 0);
            container.addView(empty);
        }

        updateStatCounts();
    }

    private void updateStatCounts() {
        int total = allEvents.size();
        int active = 0, upcoming = 0;
        for (EventItem e : allEvents) {
            if (e.status.equals("active")) active++;
            else if (e.status.equals("upcoming")) upcoming++;
        }
        try {
            TextView tvTotal    = findViewById(R.id.statTotal);
            TextView tvActive   = findViewById(R.id.statActive);
            TextView tvUpcoming = findViewById(R.id.statUpcoming);
            if (tvTotal    != null) tvTotal.setText(String.valueOf(total));
            if (tvActive   != null) tvActive.setText(String.valueOf(active));
            if (tvUpcoming != null) tvUpcoming.setText(String.valueOf(upcoming));
        } catch (Exception ignored) {}
    }

    private void setupCreateButton() {
        LinearLayout btnCreate = findViewById(R.id.btnCreateEvent);
        btnCreate.setOnClickListener(v -> {
            CreateEventBottomSheet sheet = new CreateEventBottomSheet();
            sheet.setOnEventCreatedListener(newEvent -> {
                allEvents.add(newEvent);
                renderEvents(currentFilter);
            });
            sheet.show(getSupportFragmentManager(), "CreateEvent");
        });
    }

    private void setupNavigation() {
        findViewById(R.id.back_btn).setOnClickListener(v -> {
            finish();
        });
        findViewById(R.id.home_btn).setOnClickListener(v -> {
            startActivity(new Intent(this, Home_Activity.class));
            finish();
        });
        findViewById(R.id.task_btn).setOnClickListener(v -> {
            startActivity(new Intent(this, TasksActivity.class));
            finish();
        });
        findViewById(R.id.budget_btn).setOnClickListener(v -> {
            startActivity(new Intent(this, BudgetActivity.class));
            finish();
        });
        View more_btn = findViewById(R.id.more_btn);
        if (more_btn != null) {
            more_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, More_Activity.class));
                finish();
            });
        }
    }
}