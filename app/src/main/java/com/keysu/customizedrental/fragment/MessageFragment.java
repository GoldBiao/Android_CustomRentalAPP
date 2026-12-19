package com.keysu.customizedrental.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.keysu.customizedrental.activity.ItemDetailActivity;
import com.keysu.customizedrental.adapter.ConversationAdapter;
import com.keysu.customizedrental.data.local.ChatMessageEntity;
import com.keysu.customizedrental.databinding.FragmentMessageBinding;
import com.keysu.customizedrental.entity.LandlordConversation;
import com.keysu.customizedrental.viewmodel.ChatViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 消息列表
 */
public class MessageFragment extends Fragment {

    private FragmentMessageBinding binding;
    private ChatViewModel chatViewModel;
    private ConversationAdapter adapter;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMessageBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        chatViewModel = new ViewModelProvider(this).get(ChatViewModel.class);

        adapter = new ConversationAdapter(conversation -> {
            Intent intent = new Intent(requireContext(), ItemDetailActivity.class);
            intent.putExtra("who", conversation.getName());
            intent.putExtra("whose", conversation.getId());
            startActivity(intent);
        });

        binding.rvConversations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvConversations.setAdapter(adapter);

        List<LandlordConversation> defaults = chatViewModel.getDefaultLandlords();
        adapter.submitList(defaults);

        chatViewModel.observeAllMessages().observe(getViewLifecycleOwner(), messages -> {
            Map<Integer, ChatMessageEntity> latestByLandlord = new HashMap<>();
            if (messages != null) {
                for (ChatMessageEntity msg : messages) {
                    if (!latestByLandlord.containsKey(msg.landlordId)) {
                        latestByLandlord.put(msg.landlordId, msg);
                    }
                }
            }
            List<LandlordConversation> updated = new ArrayList<>();
            for (LandlordConversation base : defaults) {
                ChatMessageEntity latest = latestByLandlord.get(base.getId());
                if (latest != null) {
                    updated.add(new LandlordConversation(
                            base.getId(),
                            base.getName(),
                            base.getAvatarRes(),
                            latest.content,
                            timeFormat.format(new Date(latest.timestamp))
                    ));
                } else {
                    updated.add(base);
                }
            }
            adapter.submitList(updated);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
