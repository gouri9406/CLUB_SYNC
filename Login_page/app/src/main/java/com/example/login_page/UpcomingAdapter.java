package com.example.login_page;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class UpcomingAdapter
        extends RecyclerView.Adapter<UpcomingAdapter.Holder> {

    ArrayList<CalendarEvent> list;

    public UpcomingAdapter(ArrayList<CalendarEvent> list) {
        this.list = list;
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_upcoming_event,
                        parent,
                        false);

        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(Holder h, int i) {

        CalendarEvent e = list.get(i);

        h.upTitle.setText(e.title);
        h.upType.setText(e.type.toLowerCase());

        String[] parts = e.date.split("-");
        h.dateBadge.setText("MAR\n" + parts[2]);

        if (e.type.equals("Event")) {
            h.dateBadge.setBackgroundResource(R.drawable.pill_yellow);
            h.upType.setBackgroundResource(R.drawable.pill_yellow);
        } else if (e.type.equals("Deadline")) {
            h.dateBadge.setBackgroundResource(R.drawable.pill_red);
            h.upType.setBackgroundResource(R.drawable.pill_red);
        } else {
            h.dateBadge.setBackgroundResource(R.drawable.pill_blue);
            h.upType.setBackgroundResource(R.drawable.pill_blue);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        TextView dateBadge, upTitle, upType;

        public Holder(View v) {
            super(v);

            dateBadge = v.findViewById(R.id.dateBadge);
            upTitle = v.findViewById(R.id.upTitle);
            upType = v.findViewById(R.id.upType);
        }
    }
}