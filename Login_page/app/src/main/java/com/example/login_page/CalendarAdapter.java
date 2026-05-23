package com.example.login_page;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;

public class CalendarAdapter
        extends RecyclerView.Adapter<CalendarAdapter.Holder> {

    Context context;
    ArrayList<String> days;
    ArrayList<CalendarEvent> events;
    Runnable refresh;

    public CalendarAdapter(Context context,
                           ArrayList<String> days,
                           ArrayList<CalendarEvent> events,
                           Runnable refresh) {
        this.context = context;
        this.days = days;
        this.events = events;
        this.refresh = refresh;
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_calendar_day, parent, false);

        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(Holder h, int position) {

        String day = days.get(position);

        h.dayText.setText(day);
        h.dayTag.setVisibility(View.GONE);

        // reset background
        h.dayText.setBackground(null);
        h.dayText.setTextColor(Color.BLACK);

        if (day.equals("")) return;
        if (day == null || day.trim().isEmpty() || !day.matches("\\d+")) {
            return; // skip non-numeric days
        }

        int dayInt = Integer.parseInt(day);

        // TODAY BLACK CIRCLE
        Calendar now = Calendar.getInstance();

        if (dayInt == now.get(Calendar.DAY_OF_MONTH)
                && CalendarActivity.currentMonth == now.get(Calendar.MONTH)
                && CalendarActivity.currentYear == now.get(Calendar.YEAR)) {

            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(Color.BLACK);

            h.dayText.setBackground(circle);
            h.dayText.setTextColor(Color.WHITE);
        }

        // show first event tag if exists
        for (CalendarEvent e : events) {

            if (sameDate(e.date, dayInt)) {

                h.dayTag.setVisibility(View.VISIBLE);
                h.dayTag.setText(e.title);

                if (e.type.equals("Event"))
                    h.dayTag.setBackgroundResource(R.drawable.pill_yellow);
                else if (e.type.equals("Deadline"))
                    h.dayTag.setBackgroundResource(R.drawable.stat_bg_red);
                else
                    h.dayTag.setBackgroundResource(R.drawable.pill_blue);

                break;
            }
        }

        h.itemView.setOnClickListener(v -> openDay(dayInt));
    }

    private boolean sameDate(String fullDate, int day) {

        try {
            String[] p = fullDate.split("-");
            if (p.length != 3) return false;

            int y = Integer.parseInt(p[0]);
            int m = Integer.parseInt(p[1]) - 1;
            int d = Integer.parseInt(p[2]);

            return y == CalendarActivity.currentYear &&
                    m == CalendarActivity.currentMonth &&
                    d == day;
        } catch (NumberFormatException e) {
            // Log and skip invalid date strings
            return false;
        }
    }

    private void openDay(int day) {

        ArrayList<CalendarEvent> dayEvents = new ArrayList<>();

        for (CalendarEvent e : events) {
            if (sameDate(e.date, day)) dayEvents.add(e);
        }

        if (dayEvents.size() == 0) {

            String fullDate =
                    CalendarActivity.currentYear + "-"
                            + String.format("%02d",
                            CalendarActivity.currentMonth + 1)
                            + "-"
                            + String.format("%02d", day);

            AddEventBottomSheet.show(context, fullDate, refresh);

        } else {

            showManageDialog(dayEvents);
        }
    }

    private void showManageDialog(ArrayList<CalendarEvent> list) {

        String[] names = new String[list.size() + 1];

        for (int i = 0; i < list.size(); i++) {
            names[i] = list.get(i).title + " (" + list.get(i).type + ")";
        }

        names[list.size()] = "+ Add New";

        new AlertDialog.Builder(context)
                .setTitle("Manage Day")
                .setItems(names, (d, which) -> {

                    if (which == list.size()) {

                        AddEventBottomSheet.show(
                                context,
                                list.get(0).date,
                                refresh
                        );

                    } else {

                        showDeleteDialog(list.get(which));
                    }

                })
                .show();
    }

    private void showDeleteDialog(CalendarEvent event) {

        new AlertDialog.Builder(context)
                .setTitle(event.title)
                .setMessage("Delete this item?")
                .setPositiveButton("Delete", (d, w) -> {

                    CalendarStorage.deleteEvent(context, event);
                    refresh.run();

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        TextView dayText, dayTag;

        public Holder(View itemView) {
            super(itemView);

            dayText = itemView.findViewById(R.id.dayText);
            dayTag = itemView.findViewById(R.id.dayTag);
        }
    }
}