package com.example.login_page;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class DeadlineAdapter
        extends RecyclerView.Adapter<DeadlineAdapter.ViewHolder> {

    List<CalendarEvent> eventList;

    public DeadlineAdapter(List<CalendarEvent> eventList) {
        this.eventList = eventList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView title, date, days;
        LinearLayout container;

        public ViewHolder(View view) {
            super(view);

            title = view.findViewById(R.id.taskTitle);
            date = view.findViewById(R.id.taskDate);
            days = view.findViewById(R.id.daysLeft);
            container = view.findViewById(R.id.deadlineContainer);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_deadline, parent, false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        CalendarEvent event = eventList.get(position);

        holder.title.setText(event.title);
        holder.date.setText(event.date);

        // Days Left
        try {
            SimpleDateFormat sdf =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            Date today = new Date();
            Date eventDate = sdf.parse(event.date);

            long diff =
                    eventDate.getTime() - today.getTime();

            int daysLeft =
                    (int) TimeUnit.MILLISECONDS.toDays(diff);

            if (daysLeft <= 0)
                holder.days.setText("Today");
            else if (daysLeft == 1)
                holder.days.setText("Tomorrow");
            else
                holder.days.setText(daysLeft + "d left");

        } catch (Exception e) {
            holder.days.setText("");
        }

        // COLOR BY TYPE
        String type = event.type.toLowerCase().trim();

        if (type.equals("deadline")) {
            holder.container.setBackgroundResource(
                    R.drawable.stat_bg_pink
            );

        } else if (type.equals("meeting")) {
            holder.container.setBackgroundResource(
                    R.drawable.stat_bg_blue
            );

        } else {
            // Event
            holder.container.setBackgroundResource(
                    R.drawable.stat_bg_yellow
            );
        }

        // Margin
        RecyclerView.LayoutParams params =
                (RecyclerView.LayoutParams)
                        holder.container.getLayoutParams();

        params.setMargins(8, 0, 8, 12);
        holder.container.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }
}