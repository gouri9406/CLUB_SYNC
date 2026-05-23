package com.example.login_page;

import java.util.List;

public class Event {
    String name;
    int progress;
    int color;
    List<String> teams;

    public Event(String name, int progress, int color, List<String> teams) {
        this.name = name;
        this.progress = progress;
        this.color = color;
        this.teams = teams;
    }
}
