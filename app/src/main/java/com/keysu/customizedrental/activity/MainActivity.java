package com.keysu.customizedrental.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import android.os.Bundle;
import android.util.Log;

import com.keysu.customizedrental.adapter.MyFragmentPagerAdapter;
import com.keysu.customizedrental.databinding.ActivityMainBinding;
import com.keysu.customizedrental.fragment.MainFragment;
import com.keysu.customizedrental.fragment.MeFragment;
import com.keysu.customizedrental.fragment.MessageFragment;
import com.keysu.customizedrental.view.TabGroupView;
import com.keysu.customizedrental.view.TabView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TabGroupView.OnItemClickListener {

    private static final String TAG = "MainActivity";

    private final List<Fragment> mFragments = new ArrayList<>();
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initFragments();
        initView();
    }

    private void initView() {
        binding.groupTabLayout.setOnItemClickListener(this);
        binding.groupTabLayout.setHasNew(1, true);
        binding.viewPager.setAdapter(new MyFragmentPagerAdapter(getSupportFragmentManager(), mFragments));
        binding.viewPager.setOffscreenPageLimit(3);
        binding.viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                binding.groupTabLayout.onScrolling(position, positionOffset);
            }

            @Override
            public void onPageSelected(int position) {
                binding.groupTabLayout.setCurrentItem(position);
                binding.groupTabLayout.setHasNew(position, false);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    private void initFragments() {
        mFragments.add(new MainFragment());
        mFragments.add(new MessageFragment());
        mFragments.add(new MeFragment());
    }

    @Override
    public void onClick(TabView tabLayout, int position) {
        binding.viewPager.setCurrentItem(position, false);
        binding.groupTabLayout.setHasNew(position, false);
    }

    @Override
    protected void onStop() {
        Log.d(TAG, "onStop: ");
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: ");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: ");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: ");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Log.d(TAG, "onBackPressed: ");
    }
}
