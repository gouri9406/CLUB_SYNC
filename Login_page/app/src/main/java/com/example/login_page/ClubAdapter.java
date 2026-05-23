package com.example.login_page;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ClubAdapter extends RecyclerView.Adapter<ClubAdapter.ClubViewHolder> {

    private List<Club> clubList;
    private List<Club> fullList;

    public ClubAdapter(List<Club> clubList) {
        this.clubList = clubList;
        this.fullList =new java.util.ArrayList<>(clubList);
    }

    public void filter(String text) {
        clubList.clear();
        if (text.isEmpty()) {
            clubList.addAll(fullList);
        } else {
            String query = text.toLowerCase().trim();
            for (Club club : fullList) {
                if (club.getName().toLowerCase().contains(query)) {
                    clubList.add(club);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ClubViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_club, parent, false);
        return new ClubViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ClubViewHolder holder, int position) {
        Club club = clubList.get(position);

        holder.tvClubName.setText(club.getName());
        holder.tvMembers.setText(club.getMembers());
        holder.tvClubIcon.setText(club.getIcon());

        if (club.isSelected()) {
            holder.itemView.setBackgroundResource(R.drawable.stat_bg_green);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.stat_bg_white);
        }

        // 2. Handle the click to toggle selection
        holder.itemView.setOnClickListener(v -> {
            if (!club.isSelected()) {
                // FIRST: Unselect everything else in the list
                for (int i = 0; i < clubList.size(); i++) {
                    if (clubList.get(i).isSelected()) {
                        clubList.get(i).setSelected(false);
                        notifyItemChanged(i); // Refresh the old item to turn it white
                    }
                }
                // THEN: Select the current one
                club.setSelected(true);
                notifyItemChanged(position); // Refresh current item to turn it green
            } else {
                // OPTIONAL: Allow user to unselect if they click the same item again
                club.setSelected(false);
                notifyItemChanged(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return clubList.size();
    }

    static class ClubViewHolder extends RecyclerView.ViewHolder {

        TextView tvClubName, tvMembers, tvClubIcon;

        public ClubViewHolder(@NonNull View itemView) {
            super(itemView);
            tvClubName = itemView.findViewById(R.id.tvClubName);
            tvMembers = itemView.findViewById(R.id.tvMembers);
            tvClubIcon = itemView.findViewById(R.id.tvClubIcon);
        }
    }
}