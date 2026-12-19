package com.keysu.customizedrental.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FavoriteHouseDao {

    @Query("SELECT * FROM favorite_houses ORDER BY savedAt DESC")
    LiveData<List<FavoriteHouseEntity>> observeAll();

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_houses WHERE houseAddress = :address)")
    LiveData<Boolean> observeIsFavorite(String address);

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_houses WHERE houseAddress = :address)")
    boolean isFavoriteSync(String address);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(FavoriteHouseEntity entity);

    @Query("DELETE FROM favorite_houses WHERE houseAddress = :address")
    void deleteByAddress(String address);
}
