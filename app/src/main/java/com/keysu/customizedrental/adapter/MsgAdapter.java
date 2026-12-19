package com.keysu.customizedrental.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.entity.Msg;

import java.util.ArrayList;
import java.util.List;

public class MsgAdapter extends RecyclerView.Adapter<MsgAdapter.ViewHolder> {

    private final List<Msg> msgs = new ArrayList<>();
    private final int landlordAvatarRes;

    public MsgAdapter(int landlordAvatarRes) {
        this.landlordAvatarRes = landlordAvatarRes;
    }

    public void submitList(List<Msg> list) {
        msgs.clear();
        if (list != null) {
            msgs.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.fragment_msg_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Msg msg = msgs.get(position);
        if (msg.getType() == Msg.type_received) {
            holder.leftLayout.setVisibility(View.VISIBLE);
            holder.ivLandlordAvatar.setVisibility(View.VISIBLE);
            holder.ivLandlordAvatar.setImageResource(landlordAvatarRes);
            holder.leftMsg.setText(msg.getContent());

            holder.rightLayout.setVisibility(View.GONE);
            holder.headLayout.setVisibility(View.GONE);
        } else {
            holder.rightLayout.setVisibility(View.VISIBLE);
            holder.headLayout.setVisibility(View.VISIBLE);
            holder.rightMsg.setText(msg.getContent());

            holder.leftLayout.setVisibility(View.GONE);
            holder.ivLandlordAvatar.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return msgs.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView leftMsg;
        final TextView rightMsg;
        final LinearLayout leftLayout;
        final LinearLayout rightLayout;
        final RelativeLayout headLayout;
        final ImageView ivLandlordAvatar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            leftMsg = itemView.findViewById(R.id.left_msg);
            rightMsg = itemView.findViewById(R.id.right_msg);
            leftLayout = itemView.findViewById(R.id.left_layout);
            rightLayout = itemView.findViewById(R.id.right_layout);
            headLayout = itemView.findViewById(R.id.head_layout);
            ivLandlordAvatar = itemView.findViewById(R.id.iv_landlord_avatar);
        }
    }
}