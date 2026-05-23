package com.example.login_page;

public class CalendarEvent {

    public String title;
    public String date;     // yyyy-MM-dd
    public String type;     // Event / Deadline / Meeting

    public CalendarEvent() {
    }

    public CalendarEvent(String title,
                         String date,
                         String type) {

        this.title = title;
        this.date = date;
        this.type = type;
    }
}