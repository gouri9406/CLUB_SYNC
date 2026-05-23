package com.example.login_page;

import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class Event_Adapter extends RecyclerView.Adapter<Event_Adapter.ViewHolder> {

    List<EventsActivity.EventItem> eventList;

    public Event_Adapter(List<EventsActivity.EventItem> eventList) {
        this.eventList = eventList;
    }

    public void updateList(List<EventsActivity.EventItem> newList) {
        this.eventList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, percent;
        ProgressBar progressBar;
        LinearLayout tagContainer;

        public ViewHolder(View view) {
            super(view);
            title = view.findViewById(R.id.eventTitle);
            percent = view.findViewById(R.id.eventPercent);
            progressBar = view.findViewById(R.id.eventProgress);
            tagContainer = view.findViewById(R.id.tagContainer);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EventsActivity.EventItem event = eventList.get(position);

        holder.title.setText(event.name);
        holder.percent.setText(event.progressPercent + "%");
        holder.progressBar.setProgress(event.progressPercent);

        // 🔥 Dynamic progress color - using a default for home if imageBg is a drawable
        GradientDrawable drawable = new GradientDrawable();
        // Map some default colors or use imageBg if it's meant to be a color
        int color = 0xFFF48FB1; // Default pink
        if (event.name.contains("Music")) color = 0xFFB2FF59;
        if (event.name.contains("Tech")) color = 0xFFFFA726;
        
        drawable.setColor(color);
        drawable.setCornerRadius(20);
        holder.progressBar.setProgressDrawable(drawable);

        // 🔥 Dynamic tags
        holder.tagContainer.removeAllViews();

        if (event.tags != null) {
            for (String tagText : event.tags) {
                TextView tag = new TextView(holder.itemView.getContext());
                tag.setText(tagText);
                tag.setPadding(24, 10, 24, 10);
                tag.setTextSize(14);
                tag.setTypeface(null, android.graphics.Typeface.BOLD);

                GradientDrawable bg = new GradientDrawable();
                bg.setColor(0xFFB39DDB);
                bg.setCornerRadius(30);
                bg.setStroke(2, 0xFF000000);

                tag.setBackground(bg);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);

                params.setMargins(0, 0, 12, 0);
                tag.setLayoutParams(params);

                holder.tagContainer.addView(tag);
            }
        }
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }
}
