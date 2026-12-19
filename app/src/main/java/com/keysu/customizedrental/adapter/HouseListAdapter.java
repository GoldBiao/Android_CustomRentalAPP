package com.keysu.customizedrental.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.entity.HouseList;
import com.keysu.customizedrental.view.OnItemClickListener;

import java.util.ArrayList;
import java.util.List;

public class HouseListAdapter extends RecyclerView.Adapter<HouseListAdapter.ViewHolder> {

    private final List<HouseList> mHouseLists = new ArrayList<>();
    private OnItemClickListener mClickListener;

    public HouseListAdapter(List<HouseList> houseLists) {
        if (houseLists != null) {
            mHouseLists.addAll(houseLists);
        }
    }

    public void submitList(List<HouseList> houseLists) {
        mHouseLists.clear();
        if (houseLists != null) {
            mHouseLists.addAll(houseLists);
        }
        notifyDataSetChanged();
    }

    public HouseList getItem(int position) {
        if (position >= 0 && position < mHouseLists.size()) {
            return mHouseLists.get(position);
        }
        return null;
    }

    static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        final ImageView ivHouseHead;
        final TextView tvHouseAddress;
        final TextView tvHouseAcreage;
        final TextView tvHouseIntro;
        final TextView tvRentalYears;
        final TextView tvPrice;
        final TextView tvIsAgency;
        private final OnItemClickListener mListener;

        ViewHolder(@NonNull View view, OnItemClickListener listener) {
            super(view);
            mListener = listener;
            ivHouseHead = view.findViewById(R.id.iv_house_head);
            tvHouseAddress = view.findViewById(R.id.tv_house_address);
            tvHouseAcreage = view.findViewById(R.id.tv_house_acreage);
            tvHouseIntro = view.findViewById(R.id.tv_house_intro);
            tvRentalYears = view.findViewById(R.id.tv_rental_years);
            tvPrice = view.findViewById(R.id.tv_price);
            tvIsAgency = view.findViewById(R.id.tv_is_agency);
            view.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            int pos = getBindingAdapterPosition();
            if (mListener != null && pos != RecyclerView.NO_POSITION) {
                mListener.onItemClick(v, pos);
            }
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.house_list_item, parent, false);
        return new ViewHolder(view, mClickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HouseList houseList = mHouseLists.get(position);
        holder.ivHouseHead.setImageResource(houseList.getHeadImage());
        holder.tvHouseAddress.setText(houseList.getHouseAddress());
        holder.tvHouseAcreage.setText(houseList.getHouseAcreage());
        holder.tvHouseIntro.setText(houseList.getHouseIntro());
        holder.tvRentalYears.setText(houseList.getRentalYears());
        holder.tvPrice.setText(String.valueOf((int) houseList.getPrice()));
        holder.tvIsAgency.setText(houseList.getIsAgency() ? "是" : "否");
    }

    @Override
    public int getItemCount() {
        return mHouseLists.size();
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.mClickListener = listener;
    }
}
