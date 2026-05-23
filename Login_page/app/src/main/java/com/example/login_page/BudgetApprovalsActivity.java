package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class BudgetApprovalsActivity extends AppCompatActivity {
    private LinearLayout approvalsContainer;
    private ImageView btnBack, bellIcon;
    private LinearLayout home_btn, event_btn, task_btn, budget_btn, more_btn;
    private String userRole = "Member"; // Default

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget_approvals);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        approvalsContainer = findViewById(R.id.approvalsContainer);
        btnBack = findViewById(R.id.btnBack);
        bellIcon = findViewById(R.id.bellIcon);

        home_btn = findViewById(R.id.home_btn);
        event_btn = findViewById(R.id.event_btn);
        task_btn = findViewById(R.id.task_btn);
        budget_btn = findViewById(R.id.budget_btn);
        more_btn = findViewById(R.id.more_btn);

        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        if (tvHeaderTitle != null) {
            tvHeaderTitle.setText("Approvals");
        }

        setupNavigation();
        loadUserRoleAndRender();
    }

    private void loadUserRoleAndRender() {
        if (mAuth.getCurrentUser() == null) {
            renderApprovals();
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();
        mDatabase.child("Users").child(uid).child("role").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    userRole = snapshot.getValue(String.class);
                }
                renderApprovals();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                renderApprovals();
            }
        });
    }

    private void renderApprovals() {
        approvalsContainer.removeAllViews();
        BudgetActivity.ensureDataInitialized();

        boolean isPresident = "President".equalsIgnoreCase(userRole);

        // Add section title
        TextView title = new TextView(this);
        title.setText("Budget Requests");
        title.setTextSize(18);
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setPadding(0, 0, 0, 24);
        title.setTextColor(ContextCompat.getColor(this, R.color.black));
        approvalsContainer.addView(title);

        if (BudgetActivity.budgetList != null) {
            for (BudgetModel budget : BudgetActivity.budgetList) {
                if ("pending".equalsIgnoreCase(budget.status)) {
                    addApprovalCard(budget, isPresident);
                }
            }
        }
    }

    private void addApprovalCard(BudgetModel budget, boolean isPresident) {
        View card = LayoutInflater.from(this).inflate(R.layout.item_budget_approval, approvalsContainer, false);
        
        TextView tvTitle = card.findViewById(R.id.tvTitle);
        TextView tvAmount = card.findViewById(R.id.tvAmount);
        TextView tvSubTitle = card.findViewById(R.id.tvSubTitle);
        TextView tvTag = card.findViewById(R.id.tvTag);
        TextView tvStatusBadge = card.findViewById(R.id.tvStatusBadge);
        LinearLayout layoutPresidentActions = card.findViewById(R.id.layoutPresidentActions);
        View btnApprove = card.findViewById(R.id.btnApprove);
        View btnReject = card.findViewById(R.id.btnReject);

        tvTitle.setText(budget.title);
        tvAmount.setText(budget.amount);
        tvSubTitle.setText(budget.subTitle);
        tvTag.setText(budget.tag);

        if (isPresident) {
            layoutPresidentActions.setVisibility(View.VISIBLE);
            tvStatusBadge.setVisibility(View.GONE);

            btnApprove.setOnClickListener(v -> {
                budget.status = "approved";
                layoutPresidentActions.setVisibility(View.GONE);
                tvStatusBadge.setText("✓ Approved");
                tvStatusBadge.setBackgroundResource(R.drawable.stat_bg_green);
                tvStatusBadge.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Budget Approved", Toast.LENGTH_SHORT).show();
            });

            btnReject.setOnClickListener(v -> {
                budget.status = "rejected";
                layoutPresidentActions.setVisibility(View.GONE);
                tvStatusBadge.setText("✕ Rejected");
                tvStatusBadge.setBackgroundResource(R.drawable.stat_bg_orange);
                tvStatusBadge.setVisibility(View.VISIBLE);
                Toast.makeText(this, "Budget Rejected", Toast.LENGTH_SHORT).show();
            });
        } else {
            layoutPresidentActions.setVisibility(View.GONE);
            tvStatusBadge.setVisibility(View.VISIBLE);
            tvStatusBadge.setText("PENDING REVIEW");
            tvStatusBadge.setBackgroundResource(R.drawable.stat_bg_yellow);
        }

        approvalsContainer.addView(card);
    }

    private void setupNavigation() {
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        if (bellIcon != null) bellIcon.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));

        if (home_btn != null) {
            home_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, Home_Activity.class));
                finish();
            });
        }
        if (event_btn != null) {
            event_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, EventsActivity.class));
                finish();
            });
        }
        if (task_btn != null) {
            task_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, TasksActivity.class));
                finish();
            });
        }
        if (budget_btn != null) {
            budget_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, BudgetActivity.class));
                finish();
            });
        }
        if (more_btn != null) {
            more_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, More_Activity.class));
                finish();
            });
        }
    }
}
