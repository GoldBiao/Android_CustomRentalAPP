package com.keysu.customizedrental.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ChatMessageDao {

    @Query("SELECT * FROM chat_messages WHERE landlordId = :landlordId ORDER BY timestamp ASC, id ASC")
    LiveData<List<ChatMessageEntity>> observeByLandlord(int landlordId);

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC, id DESC")
    LiveData<List<ChatMessageEntity>> observeAllMessages();

    @Query("SELECT COUNT(*) FROM chat_messages WHERE landlordId = :landlordId")
    int countForLandlordSync(int landlordId);

    @Insert
    void insert(ChatMessageEntity message);
}
