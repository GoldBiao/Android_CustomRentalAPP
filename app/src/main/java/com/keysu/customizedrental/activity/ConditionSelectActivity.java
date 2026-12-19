package com.keysu.customizedrental.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.adapter.HouseListAdapter;
import com.keysu.customizedrental.entity.HouseList;
import com.keysu.customizedrental.utils.ToastUtil;
import com.keysu.customizedrental.view.ConditionSelectItemView;
import com.keysu.customizedrental.view.HouseAcreageItemView;
import com.keysu.customizedrental.viewmodel.HouseViewModel;
import com.kongzue.dialog.util.DialogSettings;
import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.core.BasePopupView;
import com.lxj.xpopup.interfaces.SimpleCallback;

import java.util.ArrayList;

// 条件找房界面
public class ConditionSelectActivity extends AppCompatActivity implements View.OnClickListener {

    public static final String EXTRA_KEYWORD = "extra_keyword";

    private TextView tvCityArea;
    private TextView tvHouseAcreage;
    private ImageView ivBack;
    private Toolbar toolbar;

    private ConditionSelectItemView conditionSelectItemView;
    private HouseAcreageItemView houseAcreageItemView;

    private HouseViewModel houseViewModel;
    private HouseListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_condition_select);

        houseViewModel = new ViewModelProvider(this).get(HouseViewModel.class);
        initView();
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        String keyword = getIntent().getStringExtra(EXTRA_KEYWORD);
        if (!TextUtils.isEmpty(keyword)) {
            houseViewModel.setKeywordFilter(keyword);
        }

        houseViewModel.getFilteredHouses().observe(this, houses -> {
            adapter.submitList(houses);
            if (houses == null || houses.isEmpty()) {
                ToastUtil.show("当前筛选条件下暂无房源");
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.setting) {
            startActivity(new Intent(ConditionSelectActivity.this, MapSearchHouseActivity.class));
            finish();
        } else if (itemId == R.id.home_page) {
            finish();
        }
        return true;
    }

    private void initView() {
        toolbar = findViewById(R.id.toolbartitle);
        toolbar.setNavigationOnClickListener(view -> finish());

        tvCityArea = findViewById(R.id.tv_area);
        tvHouseAcreage = findViewById(R.id.tv_acreage);
        ivBack = findViewById(R.id.iv_back);
        ivBack.setOnClickListener(this);

        DialogSettings.style = DialogSettings.STYLE.STYLE_IOS;
        findViewById(R.id.rl_area).setOnClickListener(this);
        findViewById(R.id.rl_acreage).setOnClickListener(this);

        RecyclerView recyclerView = findViewById(R.id.house_list_recyclerview);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HouseListAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener((view, position) -> {
            HouseList house = adapter.getItem(position);
            if (house != null) {
                Intent intent = new Intent(ConditionSelectActivity.this, HouseDetailActivity.class);
                intent.putExtra(HouseDetailActivity.EXTRA_HOUSE, house);
                startActivity(intent);
            }
        });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.rl_area) {
            showCityAreaItem(v);
        } else if (id == R.id.rl_acreage) {
            showAcreageItem(v);
        } else if (id == R.id.iv_back) {
            finish();
        }
    }

    // 房屋面积选择
    private void showAcreageItem(final View v) {
        if (houseAcreageItemView == null) {
            houseAcreageItemView = (HouseAcreageItemView) new XPopup.Builder(ConditionSelectActivity.this)
                    .atView(v)
                    .maxHeight(600)
                    .setPopupCallback(new SimpleCallback() {
                        @Override
                        public void onDismiss(BasePopupView popupView) {
                            String selected = houseAcreageItemView.getHouseAcreage();
                            if (!TextUtils.isEmpty(selected)) {
                                tvHouseAcreage.setText(selected);
                                houseViewModel.setAcreageFilter(selected);
                            }
                        }
                    })
                    .asCustom(new HouseAcreageItemView(ConditionSelectActivity.this));
        }
        houseAcreageItemView.show();
    }

    // 区域选择
    public void showCityAreaItem(final View v) {
        if (conditionSelectItemView == null) {
            conditionSelectItemView = (ConditionSelectItemView) new XPopup.Builder(ConditionSelectActivity.this)
                    .atView(v)
                    .maxHeight(600)
                    .setPopupCallback(new SimpleCallback() {
                        @Override
                        public void onDismiss(BasePopupView popupView) {
                            String selected = conditionSelectItemView.getCityArea();
                            if (!TextUtils.isEmpty(selected)) {
                                tvCityArea.setText(selected);
                                houseViewModel.setAreaFilter(selected);
                            }
                        }
                    })
                    .asCustom(new ConditionSelectItemView(ConditionSelectActivity.this));
        }
        conditionSelectItemView.show();
    }
}
