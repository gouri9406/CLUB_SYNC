package com.example.login_page;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MembersActivity extends AppCompatActivity {
    private LinearLayout membersContainer;
    private static List<MemberModel> memberList; // Static to persist and allow Home access
    private EditText etSearch;
    private ImageView bellIcon;
    private String currentTeamFilter = "All";
    private String currentStatusFilter = "";

    private String[] tagNames = {"All", "Executive", "Design", "Marketing", "Logistics", "Finance", "Advisory"};
    private int[] tagIds = {R.id.tagAll, R.id.tagExecutive, R.id.tagDesign, R.id.tagMarketing, R.id.tagLogistics, R.id.tagFinance, R.id.tagAdvisory};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_members);

        NotificationActivity.ensureDataInitialized();
        membersContainer = findViewById(R.id.membersContainer);
        etSearch = findViewById(R.id.etSearch);
        bellIcon = findViewById(R.id.bellIcon);

        ensureDataInitialized();
        renderFilteredList("");

        // Set up Tag listeners
        for (int i = 0; i < tagIds.length; i++) {
            final String tag = tagNames[i];
            View tagView = findViewById(tagIds[i]);
            if (tagView != null) {
                tagView.setOnClickListener(v -> {
                    currentTeamFilter = tag;
                    currentStatusFilter = "";
                    updateTagStyles(tag);
                    renderFilteredList(etSearch != null ? etSearch.getText().toString() : "");
                });
            }
        }

        // Stats listeners
        View statActive = findViewById(R.id.statActive);
        if (statActive != null) {
            statActive.setOnClickListener(v -> {
                currentStatusFilter = "active";
                currentTeamFilter = "All";
                updateTagStyles("None");
                renderFilteredList(etSearch != null ? etSearch.getText().toString() : "");
            });
        }
        
        View statAway = findViewById(R.id.statAway);
        if (statAway != null) {
            statAway.setOnClickListener(v -> {
                currentStatusFilter = "away";
                currentTeamFilter = "All";
                updateTagStyles("None");
                renderFilteredList(etSearch != null ? etSearch.getText().toString() : "");
            });
        }

        View statInactive = findViewById(R.id.statInactive);
        if (statInactive != null) {
            statInactive.setOnClickListener(v -> {
                currentStatusFilter = "inactive";
                currentTeamFilter = "All";
                updateTagStyles("None");
                renderFilteredList(etSearch != null ? etSearch.getText().toString() : "");
            });
        }

        // Search Listener
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    renderFilteredList(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        // Header/Footer Navigation
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        View budgetbtn = findViewById(R.id.budgetbtn);
        if (budgetbtn != null) {
            budgetbtn.setOnClickListener(v -> {
                startActivity(new Intent(this, BudgetActivity.class));
                finish();
            });
        }
        View home_btn = findViewById(R.id.home_btn);
        if (home_btn != null) {
            home_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, Home_Activity.class));
                finish();
            });
        }
        View event_btn = findViewById(R.id.event_btn);
        if (event_btn != null) {
            event_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, EventsActivity.class));
                finish();
            });
        }
        View tasks_btn = findViewById(R.id.tasks_btn);
        if (tasks_btn != null) {
            tasks_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, TasksActivity.class));
                finish();
            });
        }
        LinearLayout more_btn = findViewById(R.id.more_btn);
        if (more_btn != null) {
            more_btn.setOnClickListener(v -> {
                startActivity(new Intent(this, More_Activity.class));
                finish();
            });
        }

        if (bellIcon != null) {
            bellIcon.setOnClickListener(v -> startActivity(new Intent(this, NotificationActivity.class)));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        NotificationActivity.updateBellIcon(bellIcon);
    }

    public static void ensureDataInitialized() {
        if (memberList != null) return;
        memberList = new ArrayList<>();
        memberList.add(new MemberModel("Jatin Kumar Yadav", "President", "Executive", "JA", "active", "8 tasks"));
        memberList.add(new MemberModel("Krishna Goel", "Vice President", "Executive", "KG", "active", "6 tasks"));
        memberList.add(new MemberModel("Ishita Pareek", "Team Lead", "Design", "IP", "active", "5 tasks"));
        memberList.add(new MemberModel("Kanak Vijay", "Design Team", "Design", "KV", "active", "6 tasks"));
        memberList.add(new MemberModel("Gouri Bindal", "Team Lead", "Marketing", "GB", "active", "7 tasks"));
        memberList.add(new MemberModel("Jai Pasricha", "Marketing Team", "Marketing", "JP", "away", "3 tasks"));
        memberList.add(new MemberModel("Yug Saini", "Logistics Team", "Logistics", "YS", "active", "5 tasks"));
        memberList.add(new MemberModel("Nikhil Sir", "Volunteer", "Logistics", "NS", "active", "2 tasks"));
        memberList.add(new MemberModel("Aurobindo Sir", "Finance Team", "Finance", "AS", "active", "4 tasks"));
        memberList.add(new MemberModel("Himank Swami", "Member", "Advisory", "HS", "inactive", "1 tasks"));
    }

    public static List<MemberModel> getMemberList() {
        ensureDataInitialized();
        return memberList;
    }

    public static int getTotalMembersCount() {
        ensureDataInitialized();
        return memberList.size();
    }

    private void renderFilteredList(String query) {
        if (membersContainer == null) return;
        membersContainer.removeAllViews();
        String lowerQuery = query.toLowerCase().trim();

        for (MemberModel member : memberList) {
            boolean matchesSearch = member.name.toLowerCase().contains(lowerQuery);
            boolean matchesTeam = currentTeamFilter.equals("All") || member.team.equalsIgnoreCase(currentTeamFilter);
            boolean matchesStatus = currentStatusFilter.isEmpty() || member.status.equalsIgnoreCase(currentStatusFilter);

            if (matchesSearch && matchesTeam && matchesStatus) {
                addMemberCard(member);
            }
        }
    }

    private void addMemberCard(MemberModel member) {
        if (membersContainer == null) return;
        View card = LayoutInflater.from(this).inflate(R.layout.item_member_2, membersContainer, false);
        ((TextView) card.findViewById(R.id.tvName)).setText(member.name);
        ((TextView) card.findViewById(R.id.tvRole)).setText(member.role);
        ((TextView) card.findViewById(R.id.tvTeamTag)).setText(member.team);
        ((TextView) card.findViewById(R.id.tvInitials)).setText(member.initials);
        ((TextView) card.findViewById(R.id.tvTaskCount)).setText(" ☑ " + member.tasks);

        View indicator = card.findViewById(R.id.vStatusIndicator);
        if (indicator != null) {
            if (member.status.equals("active")) indicator.setBackgroundResource(R.drawable.stat_bg_green);
            else if (member.status.equals("away")) indicator.setBackgroundResource(R.drawable.stat_bg_orange);
            else indicator.setBackgroundResource(R.drawable.stat_bg_white);
        }

        membersContainer.addView(card);
    }

    private void updateTagStyles(String selectedTag) {
        for (int i = 0; i < tagIds.length; i++) {
            TextView tv = findViewById(tagIds[i]);
            if (tv != null) {
                if (tagNames[i].equals(selectedTag)) {
                    tv.setBackgroundResource(R.drawable.stat_bg_yellow);
                } else {
                    tv.setBackgroundResource(R.drawable.stat_bg_white);
                }
            }
        }
    }
}
