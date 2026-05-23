package com.example.login_page;

public class MemberModel {
    public String name;
    public String role;
    public String team;
    public String initials;
    public String status; // active, away, inactive
    public String tasks;

    public MemberModel(String name, String role, String team, String initials, String status, String tasks) {
        this.name = name;
        this.role = role;
        this.team = team;
        this.initials = initials;
        this.status = status;
        this.tasks = tasks;
    }
}