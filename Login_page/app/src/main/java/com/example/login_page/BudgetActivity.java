package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {
    private static final int REQ_CODE_LOG = 101;
    private static final int TOTAL_BUDGET = 25000;
    
    LinearLayout listContainer, more_btn, home_btn, event_btn, task_btn;
    ImageView btnBack, bellIcon;
    public static List<BudgetModel> budgetList; // Changed to public to allow access from Approvals
    private TextView tvApprovedCount, tvPendingCount, tvTotalCount;
    private TextView tvOverviewAmount, tvOverviewUsed, tvOverviewLeft, tvBudgetSubtitle;
    private TextView tvReviewSubtitle, tvReviewCountBadge;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        NotificationActivity.ensureDataInitialized();

        listContainer = findViewById(R.id.listContainer);
        tvApprovedCount = findViewById(R.id.tvApprovedCount);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        
        tvOverviewAmount = findViewById(R.id.tvOverviewAmount);
        tvOverviewUsed = findViewById(R.id.tvOverviewUsed);
        tvOverviewLeft = findViewById(R.id.tvOverviewLeft);
        tvBudgetSubtitle = findViewById(R.id.tvBudgetSubtitle);

        tvReviewSubtitle = findViewById(R.id.tvReviewSubtitle);
        tvReviewCountBadge = findViewById(R.id.tvReviewCountBadge);
        
        progressBar = findViewById(R.id.progressBar);

        btnBack = findViewById(R.id.btnBack);
        bellIcon = findViewById(R.id.bellIcon);
        more_btn = findViewById(R.id.more_btn);
        event_btn = findViewById(R.id.event_btn);
        task_btn = findViewById(R.id.task_btn);
        home_btn = findViewById(R.id.home_btn);

        // Update Subtitle with current Month and Year
        if (tvBudgetSubtitle != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
            tvBudgetSubtitle.setText(sdf.format(new Date()) + " · All Clubs");
        }

        ensureDataInitialized();
        renderList("All");

        // FILTER BUTTONS
        findViewById(R.id.statApproved).setOnClickListener(v -> renderList("approved"));
        findViewById(R.id.statPending).setOnClickListener(v -> renderList("pending"));
        findViewById(R.id.statTotal).setOnClickListener(v -> renderList("All"));

        // LOG EXPENSE
        findViewById(R.id.btnLogExpense).setOnClickListener(v -> {
            Intent intent = new Intent(BudgetActivity.this, BillPassingAdvisoryActivity.class);
            startActivityForResult(intent, REQ_CODE_LOG);
        });

        // REVIEW & SIGN
        findViewById(R.id.btnReviewSign).setOnClickListener(v -> {
            Intent intent = new Intent(BudgetActivity.this, BudgetApprovalsActivity.class);
            startActivity(intent);
        });

        home_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, Home_Activity.class));
            finish();
        });

        event_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, EventsActivity.class));
            finish();
        });

        task_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, TasksActivity.class));
            finish();
        });

        more_btn.setOnClickListener(v -> {
            startActivity(new Intent(this, More_Activity.class));
            finish();
        });

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (bellIcon != null) {
            bellIcon.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        NotificationActivity.updateBellIcon(bellIcon);
        renderList("All"); // Refresh on resume
    }

    public static void ensureDataInitialized() {
        if (budgetList == null) {
            budgetList = new ArrayList<>();
            budgetList.add(new BudgetModel("Main Auditorium Booking", "$1200", "Feb 28, 2026", "Venue", "approved"));
            budgetList.add(new BudgetModel("Catering - Day 1", "$350", "Mar 01, 2026", "Catering", "approved"));
            budgetList.add(new BudgetModel("Facebook/Instagram Ads", "$250", "Mar 02, 2026", "Marketing", "approved"));
            budgetList.add(new BudgetModel("Stage Decorations", "$400", "Mar 03, 2026", "Decorations", "pending"));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CODE_LOG && resultCode == RESULT_OK && data != null) {
            String title = data.getStringExtra("title");
            String amount = data.getStringExtra("amount");
            String date = data.getStringExtra("date");
            budgetList.add(0, new BudgetModel(title, "$" + amount, date, "Expense", "pending"));
            renderList("All");
        }
    }

    private void renderList(String filter) {
        listContainer.removeAllViews();
        int approvedCount = 0, pendingCount = 0;
        int totalApprovedAmount = 0;

        for (BudgetModel budget : budgetList) {
            int amountValue = 0;
            try {
                amountValue = Integer.parseInt(budget.amount.replace("$", "").replace(",", ""));
            } catch (Exception e) {}

            if (budget.status.equalsIgnoreCase("approved")) {
                approvedCount++;
                totalApprovedAmount += amountValue;
            } else if (budget.status.equalsIgnoreCase("pending")) {
                pendingCount++;
            }

            if (filter.equals("All") || budget.status.equalsIgnoreCase(filter)) {
                addCard(budget);
            }
        }

        tvApprovedCount.setText(approvedCount + "\nApproved");
        tvPendingCount.setText(pendingCount + "\nPending");
        tvTotalCount.setText(budgetList.size() + "\nTotal");

        // Update Review Section counts dynamically
        if (tvReviewSubtitle != null) {
            tvReviewSubtitle.setText(pendingCount + " proposals awaiting your approval");
        }
        if (tvReviewCountBadge != null) {
            tvReviewCountBadge.setText(String.valueOf(pendingCount));
            tvReviewCountBadge.setVisibility(pendingCount > 0 ? View.VISIBLE : View.GONE);
        }

        // Update Overview
        int left = TOTAL_BUDGET - totalApprovedAmount;
        if (tvOverviewAmount != null) tvOverviewAmount.setText("$" + String.format("%,d", totalApprovedAmount));
        if (tvOverviewUsed != null) tvOverviewUsed.setText("$" + String.format("%,d", totalApprovedAmount) + "\nUsed");
        if (tvOverviewLeft != null) tvOverviewLeft.setText("$" + String.format("%,d", left) + "\nLeft");
        
        if (progressBar != null) {
            int progress = (int) ((totalApprovedAmount / (float) TOTAL_BUDGET) * 100);
            progressBar.setProgress(progress);
        }
    }

    private void addCard(BudgetModel budget) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_budget, listContainer, false);
        ((TextView) card.findViewById(R.id.tvTitle)).setText(budget.title);
        ((TextView) card.findViewById(R.id.tvAmount)).setText(budget.amount);
        ((TextView) card.findViewById(R.id.tvSubTitle)).setText(budget.subTitle);
        ((TextView) card.findViewById(R.id.tvTag)).setText(budget.tag);
        
        TextView status = card.findViewById(R.id.tvStatus);
        status.setText(budget.status);
        if (budget.status.equalsIgnoreCase("pending")) {
            status.setBackgroundResource(R.drawable.stat_bg_yellow);
        } else if (budget.status.equalsIgnoreCase("rejected")) {
            status.setBackgroundResource(R.drawable.stat_bg_orange);
        } else {
            status.setBackgroundResource(R.drawable.stat_bg_green);
        }
        listContainer.addView(card);
    }

    public static String getBudgetUsedFormatted() {
        ensureDataInitialized();
        int totalApprovedAmount = 0;
        for (BudgetModel budget : budgetList) {
            if (budget.status.equalsIgnoreCase("approved")) {
                try {
                    totalApprovedAmount += Integer.parseInt(budget.amount.replace("$", "").replace(",", ""));
                } catch (Exception e) {}
            }
        }
        if (totalApprovedAmount >= 1000) {
            return "$" + String.format("%.1fk", totalApprovedAmount / 1000.0);
        }
        return "$" + totalApprovedAmount;
    }

    public static int getPendingApprovalsCount() {
        ensureDataInitialized();
        int count = 0;
        for (BudgetModel budget : budgetList) {
            if ("pending".equalsIgnoreCase(budget.status)) {
                count++;
            }
        }
        return count;
    }
}
