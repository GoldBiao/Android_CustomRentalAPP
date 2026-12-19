package com.keysu.customizedrental.view;

import android.content.Context;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;

import com.keysu.customizedrental.R;
import com.lxj.xpopup.impl.PartShadowPopupView;

public class ConditionSelectItemView extends PartShadowPopupView {

    private final String[] area = {
            "全部区域", "越秀区", "荔湾区", "海珠区", "天河区",
            "白云区", "黄埔区", "番禺区", "花都区", "南沙区", "增城区", "从化区"
    };

    private String cityArea;

    public void setCityArea(String cityArea) {
        this.cityArea = cityArea;
    }

    public String getCityArea() {
        return cityArea;
    }

    public ConditionSelectItemView(@NonNull Context context) {
        super(context);
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.layout_condition_select_item_view;
    }

    @Override
    protected void onCreate() {
        super.onCreate();
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_list_item_1, area);
        ListView cityListView = findViewById(R.id.city_listview);
        cityListView.setAdapter(arrayAdapter);
        cityListView.setOnItemClickListener((parent, view, position, id) -> {
            setCityArea(area[position]);
            dismiss();
        });
    }

    @Override
    protected void onShow() {
        super.onShow();
        Log.d("ConditionSelectItemView", "onShow");
    }

    @Override
    protected void onDismiss() {
        super.onDismiss();
        Log.d("ConditionSelectItemView", "onDismiss");
    }
}
