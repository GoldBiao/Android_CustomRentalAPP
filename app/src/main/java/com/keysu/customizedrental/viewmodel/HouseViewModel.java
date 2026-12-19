package com.keysu.customizedrental.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.keysu.customizedrental.data.local.FavoriteHouseEntity;
import com.keysu.customizedrental.data.repository.RentalRepository;
import com.keysu.customizedrental.entity.HouseList;

import java.util.List;

public class HouseViewModel extends AndroidViewModel {

    private final RentalRepository repository;
    private final MutableLiveData<List<HouseList>> filteredHouses = new MutableLiveData<>();

    private String currentArea = "";
    private String currentAcreage = "";
    private String currentKeyword = "";

    public HouseViewModel(@NonNull Application application) {
        super(application);
        this.repository = RentalRepository.getInstance(application);
        applyFilters();
    }

    public LiveData<List<HouseList>> getFilteredHouses() {
        return filteredHouses;
    }

    public void setAreaFilter(String area) {
        this.currentArea = area == null ? "" : area;
        applyFilters();
    }

    public void setAcreageFilter(String acreage) {
        this.currentAcreage = acreage == null ? "" : acreage;
        applyFilters();
    }

    public void setKeywordFilter(String keyword) {
        this.currentKeyword = keyword == null ? "" : keyword;
        applyFilters();
    }

    private void applyFilters() {
        filteredHouses.setValue(repository.filterHouses(currentArea, currentAcreage, currentKeyword));
    }

    public LiveData<List<FavoriteHouseEntity>> observeFavorites() {
        return repository.observeFavorites();
    }

    public LiveData<Boolean> observeIsFavorite(String houseAddress) {
        return repository.observeIsFavorite(houseAddress);
    }

    public void toggleFavorite(HouseList house) {
        repository.toggleFavorite(house);
    }
}
