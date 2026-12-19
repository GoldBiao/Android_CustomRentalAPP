package com.keysu.customizedrental.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.keysu.customizedrental.data.local.SearchHistoryEntity;
import com.keysu.customizedrental.data.repository.RentalRepository;

import java.util.List;

public class SearchViewModel extends AndroidViewModel {

    private final RentalRepository repository;

    public SearchViewModel(@NonNull Application application) {
        super(application);
        this.repository = RentalRepository.getInstance(application);
        this.repository.seedSearchHistoryIfEmpty();
    }

    public LiveData<List<SearchHistoryEntity>> observeHistory() {
        return repository.observeSearchHistory();
    }

    public void saveKeyword(String keyword) {
        repository.saveSearchKeyword(keyword);
    }

    public void clearHistory() {
        repository.clearSearchHistory();
    }
}
