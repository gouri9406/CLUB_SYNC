package com.example.login_page;

import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.ViewHolder> {

    List<Member> memberList;

    public TeamAdapter(List<Member> memberList) {
        this.memberList = memberList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView initials, name;

        public ViewHolder(View view) {
            super(view);
            initials = view.findViewById(R.id.memberInitials);
            name = view.findViewById(R.id.memberName);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_member, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Member member = memberList.get(position);

        holder.name.setText(member.name);
        holder.initials.setText(member.initials);

        // 🔥 Dynamic color circle
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(member.color);
        bg.setCornerRadius(100);
        bg.setStroke(3, 0xFF000000);

        holder.initials.setBackground(bg);
    }

    @Override
    public int getItemCount() {
        return memberList.size();
    }
}