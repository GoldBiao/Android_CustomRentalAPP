package com.keysu.customizedrental.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.adapter.MainPagerAdapter;
import com.keysu.customizedrental.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initView();
    }

    private void initView() {
        binding.viewPager.setAdapter(new MainPagerAdapter(this));
        binding.viewPager.setOffscreenPageLimit(2);

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                binding.viewPager.setCurrentItem(0, false);
                return true;
            } else if (itemId == R.id.nav_message) {
                binding.viewPager.setCurrentItem(1, false);
                return true;
            } else if (itemId == R.id.nav_me) {
                binding.viewPager.setCurrentItem(2, false);
                return true;
            }
            return false;
        });

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                switch (position) {
                    case 0:
                        binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
                        break;
                    case 1:
                        binding.bottomNavigation.setSelectedItemId(R.id.nav_message);
                        break;
                    case 2:
                        binding.bottomNavigation.setSelectedItemId(R.id.nav_me);
                        break;
                }
            }
        });
    }
}
