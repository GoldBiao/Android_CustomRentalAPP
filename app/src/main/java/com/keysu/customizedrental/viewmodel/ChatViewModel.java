package com.keysu.customizedrental.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.keysu.customizedrental.data.local.ChatMessageEntity;
import com.keysu.customizedrental.data.repository.RentalRepository;
import com.keysu.customizedrental.entity.LandlordConversation;

import java.util.List;

public class ChatViewModel extends AndroidViewModel {

    private final RentalRepository repository;

    public ChatViewModel(@NonNull Application application) {
        super(application);
        this.repository = RentalRepository.getInstance(application);
    }

    public List<LandlordConversation> getDefaultLandlords() {
        return repository.getDefaultLandlords();
    }

    public int getLandlordAvatarRes(int landlordId) {
        return repository.getLandlordAvatarRes(landlordId);
    }

    public LiveData<List<ChatMessageEntity>> observeAllMessages() {
        return repository.observeAllChatMessages();
    }

    public LiveData<List<ChatMessageEntity>> observeMessages(int landlordId) {
        repository.ensureInitialChatMessages(landlordId);
        return repository.observeChatMessages(landlordId);
    }

    public void sendMessage(int landlordId, String content) {
        repository.sendChatMessage(landlordId, content);
    }
}
