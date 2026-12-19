package com.keysu.customizedrental.data.local;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "chat_messages")
public class ChatMessageEntity {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public int landlordId;
    public String content;
    public int type; // 0 = received, 1 = sent
    public long timestamp;

    public ChatMessageEntity(int landlordId, String content, int type, long timestamp) {
        this.landlordId = landlordId;
        this.content = content;
        this.type = type;
        this.timestamp = timestamp;
    }
}
