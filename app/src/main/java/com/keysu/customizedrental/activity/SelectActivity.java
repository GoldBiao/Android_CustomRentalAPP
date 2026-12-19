package com.keysu.customizedrental.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.adapter.HistoryDataAdapter;
import com.keysu.customizedrental.data.local.SearchHistoryEntity;
import com.keysu.customizedrental.databinding.ActivitySelectBinding;
import com.keysu.customizedrental.entity.HistoryData;
import com.keysu.customizedrental.viewmodel.SearchViewModel;

import java.util.ArrayList;
import java.util.List;

// 搜索框
public class SelectActivity extends AppCompatActivity implements View.OnClickListener {

    private ActivitySelectBinding binding;
    private SearchViewModel searchViewModel;
    private final List<HistoryData> historyDataList = new ArrayList<>();
    private HistoryDataAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySelectBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        searchViewModel = new ViewModelProvider(this).get(SearchViewModel.class);

        String selectEtData = getIntent().getStringExtra("selectEtData");
        if (!TextUtils.isEmpty(selectEtData)) {
            binding.etSelect.setText(selectEtData);
            binding.etSelect.setSelection(selectEtData.length());
        }

        initRecyclerView();
        observeHistory();
    }

    private void initRecyclerView() {
        StaggeredGridLayoutManager layoutManager =
                new StaggeredGridLayoutManager(3, StaggeredGridLayoutManager.VERTICAL);
        binding.recyclerView.setLayoutManager(layoutManager);
        adapter = new HistoryDataAdapter(historyDataList);
        binding.recyclerView.setAdapter(adapter);

        binding.btnSelect.setOnClickListener(this);
        binding.tvClean.setOnClickListener(this);
    }

    private void observeHistory() {
        searchViewModel.observeHistory().observe(this, entities -> {
            historyDataList.clear();
            if (entities != null) {
                for (SearchHistoryEntity entity : entities) {
                    historyDataList.add(new HistoryData(entity.keyword));
                }
            }
            adapter.notifyDataSetChanged();
        });
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_select) {
            String keyword = binding.etSelect.getText().toString().trim();
            if (!TextUtils.isEmpty(keyword)) {
                searchViewModel.saveKeyword(keyword);
            }
            Intent intent = new Intent(SelectActivity.this, ConditionSelectActivity.class);
            intent.putExtra(ConditionSelectActivity.EXTRA_KEYWORD, keyword);
            startActivity(intent);
        } else if (id == R.id.tv_clean) {
            searchViewModel.clearHistory();
        }
    }
}
