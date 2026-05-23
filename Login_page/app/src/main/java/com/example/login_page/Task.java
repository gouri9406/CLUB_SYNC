package com.example.login_page;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Task implements Serializable {
    public String title;
    public String category;
    public String description;
    public String dueDate;
    public int commentCount;
    public int checklistCount;
    public List<String> assignees;
    public String status; // "To Do", "In Progress", "Done"
    public int progress;
    public List<String> checklistItems;

    public Task(String title, String category, String dueDate, int commentCount, int checklistCount, List<String> assignees, String status) {
        this.title = title;
        this.category = category;
        this.dueDate = dueDate;
        this.commentCount = commentCount;
        this.checklistCount = checklistCount;
        this.assignees = assignees;
        this.status = status;
        this.description = "Task details for " + title;
        this.progress = (status.equals("Done")) ? 100 : 0;
        this.checklistItems = new ArrayList<>();
        // Default checklist items for demo
        this.checklistItems.add("Draft concept");
        this.checklistItems.add("Get approval");
        this.checklistItems.add("Final export");
    }
}
