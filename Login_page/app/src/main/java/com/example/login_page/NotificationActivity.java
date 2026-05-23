package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import java.util.ArrayList;
import java.util.List;

public class NotificationActivity extends AppCompatActivity {

    private LinearLayout notificationContainer, btnMarkAllRead;
    private TextView tvUnreadInfo;
    private ImageView bellIcon;
    public static List<NotificationItem> notifications = new ArrayList<>();

    public static class NotificationItem {
        String title, message, time, type;
        boolean isRead;

        public NotificationItem(String title, String message, String time, String type, boolean isRead) {
            this.title = title;
            this.message = message;
            this.time = time;
            this.type = type;
            this.isRead = isRead;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification);

        ensureDataInitialized();

        // Initialize Views
        notificationContainer = findViewById(R.id.notificationContainer);
        tvUnreadInfo = findViewById(R.id.tvUnreadInfo);
        btnMarkAllRead = findViewById(R.id.btnMarkAllRead);
        bellIcon = findViewById(R.id.bellIcon);

        setupNavigation();
        renderNotifications();

        btnMarkAllRead.setOnClickListener(v -> {
            for (NotificationItem item : notifications) {
                item.isRead = true;
            }
            renderNotifications();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBellIcon(bellIcon);
    }

    public static void ensureDataInitialized() {
        if (!notifications.isEmpty()) return;
        notifications.add(new NotificationItem("Missed Deadline", "Stage Setup task deadline passed. Due March 5.", "2 hours ago", "warning", false));
        notifications.add(new NotificationItem("New Task Assigned", "Marcus assigned \"Design event poster\" to you.", "4 hours ago", "info", false));
        notifications.add(new NotificationItem("Task Completed", "Registration portal setup marked as complete.", "6 hours ago", "success", false));
        notifications.add(new NotificationItem("Budget Alert", "TechFest marketing budget is 85% utilized.", "1 day ago", "error", true));
        notifications.add(new NotificationItem("New Announcement", "President: \"All team leads meeting on March 10 at 3PM\"", "1 day ago", "info", true));
    }

    public static boolean hasUnreadNotifications() {
        ensureDataInitialized();
        for (NotificationItem item : notifications) {
            if (!item.isRead) return true;
        }
        return false;
    }

    public static void updateBellIcon(ImageView bellIcon) {
        if (bellIcon == null) return;
        if (hasUnreadNotifications()) {
            bellIcon.setImageResource(R.drawable.ic_bell_red);
        } else {
            bellIcon.setImageResource(R.drawable.ic_bell_green);
        }
    }

    private void renderNotifications() {
        notificationContainer.removeAllViews();
        int unreadCount = 0;

        for (NotificationItem item : notifications) {
            if (!item.isRead) unreadCount++;
            notificationContainer.addView(createNotificationView(item));
        }

        if (tvUnreadInfo != null) {
            tvUnreadInfo.setText(unreadCount + " unread 🔔");
        }
        updateBellIcon(bellIcon);
    }

    private View createNotificationView(NotificationItem item) {
        LinearLayout card = new LinearLayout(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dpToPx(16));
        card.setLayoutParams(cardParams);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        // Background logic
        if (item.isRead) {
            card.setBackgroundResource(R.drawable.stat_bg_white);
        } else {
            switch (item.type) {
                case "warning": card.setBackgroundResource(R.drawable.stat_bg_orange); break;
                case "info": card.setBackgroundResource(R.drawable.stat_bg_blue); break;
                case "success": card.setBackgroundResource(R.drawable.stat_bg_green); break;
                default: card.setBackgroundResource(R.drawable.stat_bg_white);
            }
        }

        // Icon
        ImageView icon = new ImageView(this);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dpToPx(40), dpToPx(40));
        iconParams.setMargins(0, 0, dpToPx(12), 0);
        icon.setLayoutParams(iconParams);
        
        // Use generic icons based on type
        int iconRes = R.drawable.ic_bell_red;
        if (item.type.equals("success")) iconRes = R.drawable.ic_tasks;
        if (item.type.equals("info")) iconRes = R.drawable.ic_events;
        icon.setImageResource(iconRes);
        card.addView(icon);

        // Text Content
        LinearLayout textLayout = new LinearLayout(this);
        textLayout.setOrientation(LinearLayout.VERTICAL);
        textLayout.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        // Header (Title + Badge)
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(android.view.Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText(item.title);
        title.setTextSize(16);
        title.setTypeface(ResourcesCompat.getFont(this, R.font.space_grotesk_bold));
        title.setTextColor(ContextCompat.getColor(this, R.color.black));
        header.addView(title);

        TextView badge = new TextView(this);
        badge.setText(item.type);
        badge.setTextSize(10);
        badge.setPadding(dpToPx(8), dpToPx(2), dpToPx(8), dpToPx(2));
        badge.setBackgroundResource(R.drawable.stat_bg_white);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        badgeParams.setMargins(dpToPx(8), 0, 0, 0);
        badge.setLayoutParams(badgeParams);
        badge.setTextColor(ContextCompat.getColor(this, R.color.black));
        header.addView(badge);

        textLayout.addView(header);

        // Message
        TextView message = new TextView(this);
        message.setText(item.message);
        message.setTextSize(14);
        message.setTextColor(ContextCompat.getColor(this, R.color.black));
        message.setAlpha(0.8f);
        message.setPadding(0, dpToPx(4), 0, 0);
        textLayout.addView(message);

        // Time
        TextView time = new TextView(this);
        time.setText(item.time);
        time.setTextSize(12);
        time.setTextColor(ContextCompat.getColor(this, R.color.black));
        time.setAlpha(0.6f);
        time.setPadding(0, dpToPx(4), 0, 0);
        textLayout.addView(time);

        card.addView(textLayout);

        // Mark as read button (check circle)
        if (!item.isRead) {
            LinearLayout checkBtn = new LinearLayout(this);
            checkBtn.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(32), dpToPx(32)));
            checkBtn.setBackgroundResource(R.drawable.stat_bg_white);
            checkBtn.setGravity(android.view.Gravity.CENTER);
            ImageView checkImg = new ImageView(this);
            checkImg.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(16), dpToPx(16)));
            checkImg.setImageResource(R.drawable.ic_back); // Placeholder for check
            checkImg.setRotation(180);
            checkBtn.addView(checkImg);
            
            checkBtn.setOnClickListener(v -> {
                item.isRead = true;
                renderNotifications();
            });
            card.addView(checkBtn);
        }

        return card;
    }

    private void setupNavigation() {
        findViewById(R.id.back_btn).setOnClickListener(v -> finish());
        
        findViewById(R.id.home_btn).setOnClickListener(v -> {
            startActivity(new Intent(this, Home_Activity.class));
            finish();
        });
        findViewById(R.id.event_btn).setOnClickListener(v -> {
            startActivity(new Intent(this, EventsActivity.class));
            finish();
        });
        findViewById(R.id.tasks_btn).setOnClickListener(v -> {
            startActivity(new Intent(this, TasksActivity.class));
            finish();
        });
        findViewById(R.id.budget_btn).setOnClickListener(v -> {
            startActivity(new Intent(this, BudgetActivity.class));
            finish();
        });
        findViewById(R.id.more_btn).setOnClickListener(v -> {
            startActivity(new Intent(this, More_Activity.class));
            finish();
        });
        
        if (bellIcon != null) {
            bellIcon.setOnClickListener(v -> {
                // Already here, but just in case
                renderNotifications();
            });
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
