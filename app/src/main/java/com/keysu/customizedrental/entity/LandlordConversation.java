package com.keysu.customizedrental.entity;

import java.io.Serializable;

public class LandlordConversation implements Serializable {

    private final int id;
    private final String name;
    private final int avatarRes;
    private final String lastMessage;
    private final String lastTime;

    public LandlordConversation(int id, String name, int avatarRes, String lastMessage, String lastTime) {
        this.id = id;
        this.name = name;
        this.avatarRes = avatarRes;
        this.lastMessage = lastMessage;
        this.lastTime = lastTime;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAvatarRes() {
        return avatarRes;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public String getLastTime() {
        return lastTime;
    }
}
