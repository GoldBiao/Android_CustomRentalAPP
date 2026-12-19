package com.keysu.customizedrental.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.keysu.customizedrental.adapter.HouseListAdapter;
import com.keysu.customizedrental.data.local.FavoriteHouseEntity;
import com.keysu.customizedrental.databinding.ActivityFavoritesBinding;
import com.keysu.customizedrental.entity.HouseList;
import com.keysu.customizedrental.viewmodel.HouseViewModel;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private ActivityFavoritesBinding binding;
    private HouseViewModel houseViewModel;
    private HouseListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFavoritesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.favoritesToolbar.setNavigationOnClickListener(v -> finish());

        houseViewModel = new ViewModelProvider(this).get(HouseViewModel.class);
        adapter = new HouseListAdapter(new ArrayList<>());
        adapter.setOnItemClickListener((view, position) -> {
            HouseList house = adapter.getItem(position);
            if (house != null) {
                Intent intent = new Intent(this, HouseDetailActivity.class);
                intent.putExtra(HouseDetailActivity.EXTRA_HOUSE, house);
                startActivity(intent);
            }
        });

        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        binding.rvFavorites.setAdapter(adapter);

        houseViewModel.observeFavorites().observe(this, entities -> {
            List<HouseList> houses = new ArrayList<>();
            if (entities != null) {
                for (FavoriteHouseEntity entity : entities) {
                    houses.add(entity.toHouse());
                }
            }
            adapter.submitList(houses);
            boolean empty = houses.isEmpty();
            binding.tvEmptyFavorites.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.rvFavorites.setVisibility(empty ? View.GONE : View.VISIBLE);
        });
    }
}
