package com.keysu.customizedrental.view;

import android.content.Context;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;

import com.keysu.customizedrental.R;
import com.lxj.xpopup.impl.PartShadowPopupView;

public class HouseAcreageItemView extends PartShadowPopupView {

    private final String[] acreage = {
            "不限面积", "50m²以下", "50-80m²", "80-100m²", "100m²以上"
    };

    private String houseAcreage;

    public void setHouseAcreage(String houseAcreage) {
        this.houseAcreage = houseAcreage;
    }

    public String getHouseAcreage() {
        return houseAcreage;
    }

    public HouseAcreageItemView(@NonNull Context context) {
        super(context);
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.layout_acreage_select_item_view;
    }

    @Override
    protected void onCreate() {
        super.onCreate();
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_list_item_1, acreage);
        ListView acreageListView = findViewById(R.id.acreage_listview);
        acreageListView.setAdapter(arrayAdapter);
        acreageListView.setOnItemClickListener((parent, view, position, id) -> {
            setHouseAcreage(acreage[position]);
            dismiss();
        });
    }

    @Override
    protected void onShow() {
        super.onShow();
        Log.d("HouseAcreageItemView", "onShow");
    }

    @Override
    protected void onDismiss() {
        super.onDismiss();
        Log.d("HouseAcreageItemView", "onDismiss");
    }
}
