package com.keysu.customizedrental.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.keysu.customizedrental.Config;
import com.keysu.customizedrental.R;
import com.keysu.customizedrental.activity.ConditionSelectActivity;
import com.keysu.customizedrental.activity.MapSearchHouseActivity;
import com.keysu.customizedrental.activity.SelectActivity;
import com.keysu.customizedrental.adapter.MainImageAdapter;
import com.keysu.customizedrental.databinding.FragmentMainBinding;
import com.keysu.customizedrental.entity.MainImageData;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.transformer.AlphaPageTransformer;
import com.youth.banner.util.BannerUtils;
import com.zaaach.citypicker.CityPicker;
import com.zaaach.citypicker.adapter.OnPickListener;
import com.zaaach.citypicker.model.City;
import com.zaaach.citypicker.model.HotCity;
import com.zaaach.citypicker.model.LocatedCity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 首页
 */
public class MainFragment extends Fragment implements View.OnClickListener {

    private FragmentMainBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMainBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupListeners();
        setupTvBanner();
        setupImageBanner();
    }

    private void setupListeners() {
        binding.rlConditionSelect.setOnClickListener(this);
        binding.rlMapSelect.setOnClickListener(this);
        binding.tvCity.setOnClickListener(this);
    }

    private void setupTvBanner() {
        List<String> keywords = Arrays.asList(
                "地铁三号线", "地铁四号线", "地铁六号线", "地铁十三号线",
                "地铁二十一号线", "地铁广佛线", "科学城", "大学城",
                "萝岗", "增城", "花都", "广州南站", "广州东站",
                "低涌", "大沙地", "猎德", "珠村"
        );
        binding.tvSelect.setDatas(keywords);
        binding.tvSelect.setItemOnClickListener((data, position) -> {
            Intent i = new Intent(requireContext(), SelectActivity.class);
            i.putExtra("selectEtData", data);
            startActivity(i);
        });
    }

    private void setupImageBanner() {
        List<MainImageData> list = new ArrayList<>();
        list.add(new MainImageData("https://img-blog.csdnimg.cn/20200524220705330.png", "精选房源", 1));
        list.add(new MainImageData("https://img-blog.csdnimg.cn/20200524220705336.png", "品质好房", 1));

        MainImageAdapter mainImageAdapter = new MainImageAdapter(list);
        binding.banner.setAdapter(mainImageAdapter)
                .setCurrentItem(1, false)
                .addBannerLifecycleObserver(getViewLifecycleOwner())
                .setBannerRound(BannerUtils.dp2px(5))
                .addPageTransformer(new AlphaPageTransformer())
                .setIndicator(new CircleIndicator(Config.CONTEXT));
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.rl_condition_select) {
            startActivity(new Intent(requireContext(), ConditionSelectActivity.class));
        } else if (id == R.id.rl_map_select) {
            startActivity(new Intent(requireContext(), MapSearchHouseActivity.class));
        } else if (id == R.id.tv_city) {
            List<HotCity> hotCities = new ArrayList<>();
            hotCities.add(new HotCity("北京", "北京", "101010100"));
            hotCities.add(new HotCity("上海", "上海", "101020100"));
            hotCities.add(new HotCity("广州", "广东", "101280101"));
            hotCities.add(new HotCity("深圳", "广东", "101280601"));
            hotCities.add(new HotCity("杭州", "浙江", "101210101"));

            int animStyle = com.zaaach.citypicker.R.style.DefaultCityPickerAnimation;
            CityPicker.from(MainFragment.this)
                    .enableAnimation(true)
                    .setAnimationStyle(animStyle)
                    .setLocatedCity(new LocatedCity("广州", "广东", "101280101"))
                    .setHotCities(hotCities)
                    .setOnPickListener(new OnPickListener() {
                        @Override
                        public void onPick(int position, City data) {
                            if (binding != null && data != null) {
                                binding.tvCity.setText(data.getName());
                                Toast.makeText(requireContext(), data.getName(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onCancel() {
                            Toast.makeText(requireContext(), "取消选择", Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onLocate() {
                        }
                    })
                    .show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            binding.tvSelect.startViewAnimator();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (binding != null) {
            binding.tvSelect.stopViewAnimator();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (binding != null) {
            binding.banner.destroy();
            binding = null;
        }
    }
}
