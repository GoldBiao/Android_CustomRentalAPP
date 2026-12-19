package com.keysu.customizedrental.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.adapter.MsgAdapter;
import com.keysu.customizedrental.data.local.ChatMessageEntity;
import com.keysu.customizedrental.databinding.ActivityItemDetailBinding;
import com.keysu.customizedrental.entity.Msg;
import com.keysu.customizedrental.viewmodel.ChatViewModel;

import java.util.ArrayList;
import java.util.List;

// 聊天界面
public class ItemDetailActivity extends AppCompatActivity {

    private ActivityItemDetailBinding binding;
    private ChatViewModel chatViewModel;
    private MsgAdapter msgAdapter;
    private int landlordId = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityItemDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        chatViewModel = new ViewModelProvider(this).get(ChatViewModel.class);

        landlordId = getIntent().getIntExtra("whose", 1);
        String landlordName = getIntent().getStringExtra("who");
        binding.msgToolbar.setTitle(TextUtils.isEmpty(landlordName) ? "房东" + landlordId : landlordName);
        binding.msgToolbar.setNavigationOnClickListener(v -> finish());

        int avatarRes = chatViewModel.getLandlordAvatarRes(landlordId);
        msgAdapter = new MsgAdapter(avatarRes);
        binding.msgList.setLayoutManager(new LinearLayoutManager(this));
        binding.msgList.setAdapter(msgAdapter);

        chatViewModel.observeMessages(landlordId).observe(this, entities -> {
            List<Msg> msgs = new ArrayList<>();
            if (entities != null) {
                for (ChatMessageEntity entity : entities) {
                    msgs.add(new Msg(entity.content, entity.type));
                }
            }
            msgAdapter.submitList(msgs);
            if (!msgs.isEmpty()) {
                binding.msgList.scrollToPosition(msgs.size() - 1);
            }
        });

        binding.msgSay.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!TextUtils.isEmpty(s.toString().trim())) {
                    binding.msgSend.setBackgroundResource(R.drawable.ic_send_24);
                } else {
                    binding.msgSend.setBackgroundResource(R.drawable.ic_add_24);
                }
            }
        });

        binding.msgSend.setOnClickListener(v -> {
            String content = binding.msgSay.getText().toString().trim();
            if (!TextUtils.isEmpty(content)) {
                chatViewModel.sendMessage(landlordId, content);
                binding.msgSay.setText("");
            }
        });
    }
}