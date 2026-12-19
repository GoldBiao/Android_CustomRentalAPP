package com.keysu.customizedrental.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface SearchHistoryDao {

    @Query("SELECT * FROM search_history ORDER BY timestamp DESC")
    LiveData<List<SearchHistoryEntity>> observeAll();

    @Query("SELECT COUNT(*) FROM search_history")
    int countSync();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SearchHistoryEntity entity);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<SearchHistoryEntity> entities);

    @Query("DELETE FROM search_history")
    void clearAll();
}
