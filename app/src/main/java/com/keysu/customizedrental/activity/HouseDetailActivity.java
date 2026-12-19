package com.keysu.customizedrental.activity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.databinding.ActivityHouseDetailBinding;
import com.keysu.customizedrental.entity.HouseList;
import com.keysu.customizedrental.utils.ToastUtil;
import com.keysu.customizedrental.viewmodel.HouseViewModel;
import com.kongzue.dialog.v3.BottomMenu;

public class HouseDetailActivity extends AppCompatActivity {

    public static final String EXTRA_HOUSE = "extra_house";

    private ActivityHouseDetailBinding binding;
    private HouseViewModel houseViewModel;
    private HouseList currentHouse;
    private boolean isFavorite = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHouseDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        houseViewModel = new ViewModelProvider(this).get(HouseViewModel.class);
        currentHouse = (HouseList) getIntent().getSerializableExtra(EXTRA_HOUSE);
        if (currentHouse == null) {
            currentHouse = new HouseList(
                    R.mipmap.h1, "白云区泰村镇", "55m²",
                    "卡顿大酒店，陈田花园，精装一室一厅", "2年", 1600, false
            );
        }

        setupToolbar();
        bindHouseData();
        observeFavoriteState();
        setupActions();
    }

    private void setupToolbar() {
        binding.detailToolbar.setNavigationOnClickListener(v -> finish());
    }

    private void bindHouseData() {
        binding.ivDetailCover.setImageResource(currentHouse.getHeadImage());
        binding.tvDetailPrice.setText("¥" + (int) currentHouse.getPrice() + "/月");
        binding.tvDetailAddress.setText(currentHouse.getHouseAddress());
        binding.tvDetailAcreage.setText(currentHouse.getHouseAcreage());
        binding.tvDetailRentalYears.setText(currentHouse.getRentalYears());
        binding.tvDetailIntro.setText(currentHouse.getHouseIntro());
        binding.tvDetailAgency.setText(currentHouse.getIsAgency() ? "中介房源" : "房东直租");
    }

    private void observeFavoriteState() {
        houseViewModel.observeIsFavorite(currentHouse.getHouseAddress()).observe(this, fav -> {
            isFavorite = Boolean.TRUE.equals(fav);
            binding.btnFavorite.setText(isFavorite ? "已收藏" : "收藏房源");
        });
    }

    private void setupActions() {
        binding.btnFavorite.setOnClickListener(v -> {
            houseViewModel.toggleFavorite(currentHouse);
            ToastUtil.show(isFavorite ? "已取消收藏" : "已加入收藏");
        });

        binding.btnNavigate.setOnClickListener(v -> showNavigationMenu());

        binding.btnContactLandlord.setOnClickListener(v -> {
            int landlordId = Math.abs(currentHouse.getHouseAddress().hashCode()) % 6 + 1;
            Intent intent = new Intent(this, ItemDetailActivity.class);
            intent.putExtra("who", "房东" + landlordId);
            intent.putExtra("whose", landlordId);
            startActivity(intent);
        });
    }

    private void showNavigationMenu() {
        BottomMenu.show(this, new String[]{"公交路线", "驾车路线", "步行路线", "骑行路线"},
                (text, index) -> {
                    switch (index) {
                        case 0:
                            openBaiduNavigation(currentHouse.getHouseAddress(), "transit", true);
                            break;
                        case 1:
                            openBaiduNavigation(currentHouse.getHouseAddress(), "driving", false);
                            break;
                        case 2:
                            openBaiduNavigation(currentHouse.getHouseAddress(), "walking", false);
                            break;
                        case 3:
                            openBaiduNavigation(currentHouse.getHouseAddress(), "riding", false);
                            break;
                    }
                });
    }

    private void openBaiduNavigation(String destination, String mode, boolean isTransit) {
        StringBuilder uriBuilder = new StringBuilder("baidumap://map/direction?")
                .append("destination=").append(Uri.encode(destination))
                .append("&coord_type=bd09ll")
                .append("&mode=").append(mode);
        if (isTransit) {
            uriBuilder.append("&sy=0&index=0&target=1");
        }
        uriBuilder.append("&src=andr.customizedrental.app");

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriBuilder.toString()));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            ToastUtil.show("未检测到百度地图客户端，请先安装百度地图");
        }
    }
}
