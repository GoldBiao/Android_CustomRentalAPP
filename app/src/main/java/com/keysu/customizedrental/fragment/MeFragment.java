package com.keysu.customizedrental.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.activity.CardActivity;
import com.keysu.customizedrental.activity.FavoritesActivity;
import com.keysu.customizedrental.activity.LoginActivity;
import com.keysu.customizedrental.data.local.SessionManager;
import com.keysu.customizedrental.databinding.FragmentMeBinding;
import com.keysu.customizedrental.utils.ToastUtil;

/**
 * 我的
 */
public class MeFragment extends Fragment implements View.OnClickListener {

    private FragmentMeBinding binding;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentMeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());

        String username = sessionManager.getUsername();
        if (!TextUtils.isEmpty(username)) {
            binding.tvname.setText(username);
            binding.tvmsg.setText("已登录账号：" + username);
        }

        binding.txtAlbum.setOnClickListener(this);
        binding.txtCard.setOnClickListener(this);
        binding.txtCollect.setOnClickListener(this);
        binding.txtMoney.setOnClickListener(this);
        binding.txtSmail.setOnClickListener(this);
        binding.txtSetting.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.txt_album) {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivity(intent);
        } else if (id == R.id.txt_card) {
            startActivity(new Intent(requireContext(), CardActivity.class));
        } else if (id == R.id.txt_collect) {
            startActivity(new Intent(requireContext(), FavoritesActivity.class));
        } else if (id == R.id.txt_money) {
            ToastUtil.show("钱包功能开发中");
        } else if (id == R.id.txt_smail) {
            ToastUtil.show("表情功能开发中");
        } else if (id == R.id.txt_setting) {
            showLogoutDialog();
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("账号设置")
                .setMessage("是否退出当前账号并返回登录页？")
                .setPositiveButton("退出登录", (dialog, which) -> {
                    sessionManager.logout();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
