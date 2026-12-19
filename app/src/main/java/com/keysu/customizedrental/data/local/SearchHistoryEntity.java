package com.keysu.customizedrental.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "search_history")
public class SearchHistoryEntity {

    @PrimaryKey
    @NonNull
    public String keyword;

    public long timestamp;

    public SearchHistoryEntity(@NonNull String keyword, long timestamp) {
        this.keyword = keyword;
        this.timestamp = timestamp;
    }
}
