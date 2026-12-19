package com.keysu.customizedrental.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.keysu.customizedrental.R;
import com.keysu.customizedrental.databinding.ActivityRegisterBinding;
import com.keysu.customizedrental.utils.StringUtil;
import com.keysu.customizedrental.utils.ToastUtil;
import com.kongzue.dialog.v3.FullScreenDialog;

public class RegisterActivity extends AppCompatActivity implements View.OnClickListener, View.OnFocusChangeListener, ViewTreeObserver.OnGlobalLayoutListener, TextWatcher {

    private ActivityRegisterBinding binding;

    // 设置密码框可视的图标
    private final int[] images = new int[]{
            R.mipmap.ic_eye,
            R.mipmap.ic_eye_see
    };

    private boolean isEye = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initViews();
    }

    private void initViews() {
        binding.lyRegisterBar.ibNavigationBack.setOnClickListener(this);
        binding.tvProtocol.setOnClickListener(this);

        binding.ivRegisterPwdSee.setOnClickListener(this);
        binding.ivRegisterPwdSee.setImageResource(images[0]);

        binding.etRegisterUsername.setInputType(InputType.TYPE_CLASS_PHONE);
        binding.etRegisterAuthCode.setInputType(InputType.TYPE_CLASS_NUMBER);
        StringUtil.StringWatcher(binding.etRegisterPwdInput);

        binding.ivRegisterPhoneDel.setOnClickListener(this);

        binding.etRegisterUsername.setOnFocusChangeListener(this);
        binding.etRegisterUsername.addTextChangedListener(this);

        binding.etRegisterAuthCode.setOnFocusChangeListener(this);
        binding.etRegisterAuthCode.addTextChangedListener(this);

        binding.etRegisterPwdInput.setOnFocusChangeListener(this);
        binding.etRegisterPwdInput.addTextChangedListener(this);

        binding.btRegisterSubmit.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        String registerUsername = binding.etRegisterUsername.getText().toString().trim();
        String registerAuthCode = binding.etRegisterAuthCode.getText().toString().trim();
        String registerPwd = binding.etRegisterPwdInput.getText().toString().trim();

        int id = v.getId();
        if (id == R.id.et_register_username) {
            binding.etRegisterPwdInput.clearFocus();
            binding.etRegisterAuthCode.clearFocus();
            binding.etRegisterUsername.setFocusableInTouchMode(true);
            binding.etRegisterUsername.requestFocus();
        } else if (id == R.id.et_register_auth_code) {
            binding.etRegisterPwdInput.clearFocus();
            binding.etRegisterUsername.clearFocus();
            binding.etRegisterAuthCode.setFocusableInTouchMode(true);
            binding.etRegisterAuthCode.requestFocus();
        } else if (id == R.id.et_register_pwd_input) {
            binding.etRegisterUsername.clearFocus();
            binding.etRegisterAuthCode.clearFocus();
            binding.etRegisterPwdInput.setFocusableInTouchMode(true);
            binding.etRegisterPwdInput.requestFocus();
        } else if (id == R.id.iv_register_phone_del) {
            binding.etRegisterUsername.setText(null);
            binding.ivRegisterPhoneDel.setVisibility(View.INVISIBLE);
        } else if (id == R.id.tv_register_sms_call) {
            // SMS call placeholder
        } else if (id == R.id.iv_register_pwd_see) {
            if (!isEye) {
                binding.ivRegisterPwdSee.setImageResource(images[1]);
                binding.etRegisterPwdInput.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                isEye = true;
            } else {
                binding.ivRegisterPwdSee.setImageResource(images[0]);
                binding.etRegisterPwdInput.setTransformationMethod(PasswordTransformationMethod.getInstance());
                isEye = false;
            }
            binding.etRegisterPwdInput.setSelection(binding.etRegisterPwdInput.getText().length());
        } else if (id == R.id.cb_protocol) {
            // Protocol checkbox placeholder
        } else if (id == R.id.tv_protocol) {
            FullScreenDialog.show(RegisterActivity.this, R.layout.layout_tv_protocol, new FullScreenDialog.OnBindView() {
                @Override
                public void onBind(FullScreenDialog dialog, View rootView) {

                }
            }).setOkButton("确定")
                    .setTitle("服务条款");
        } else if (id == R.id.bt_register_submit) {
            if (!TextUtils.isEmpty(registerUsername) && !TextUtils.isEmpty(registerAuthCode) && !TextUtils.isEmpty(registerPwd)) {
                ToastUtil.show("注册成功");
                registerRequest();
            }
        } else if (id == R.id.ib_navigation_back) {
            finish();
        }
    }

    private void registerRequest() {
        startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {

    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {

    }

    @Override
    public void afterTextChanged(Editable s) {
        String registerUsername = binding.etRegisterUsername.getText().toString().trim();
        String registerAuthCode = binding.etRegisterAuthCode.getText().toString().trim();
        String registerPwd = binding.etRegisterPwdInput.getText().toString().trim();

        // 判断显示清除按钮
        if (registerUsername.length() > 0) {
            binding.ivRegisterPhoneDel.setVisibility(View.VISIBLE);
        } else {
            binding.ivRegisterPhoneDel.setVisibility(View.INVISIBLE);
        }

        // 登录按钮是否可用
        if (!TextUtils.isEmpty(registerUsername) && !TextUtils.isEmpty(registerAuthCode) && !TextUtils.isEmpty(registerPwd)) {
            binding.btRegisterSubmit.setBackgroundResource(R.drawable.bg_login_submit);
            binding.btRegisterSubmit.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else {
            binding.btRegisterSubmit.setBackgroundResource(R.drawable.bg_login_submit_lock);
            binding.btRegisterSubmit.setTextColor(ContextCompat.getColor(this, R.color.account_lock_font_color));
        }
    }

    @Override
    public void onFocusChange(View v, boolean hasFocus) {
        int id = v.getId();

        if (id == R.id.et_register_username) {
            if (hasFocus) {
                binding.etRegisterUsername.setActivated(true);
                binding.etRegisterAuthCode.setActivated(false);
                binding.etRegisterPwdInput.setActivated(false);
            }
        } else if (id == R.id.et_register_auth_code) {
            if (hasFocus) {
                binding.etRegisterUsername.setActivated(false);
                binding.etRegisterAuthCode.setActivated(true);
                binding.etRegisterPwdInput.setActivated(false);
            }
        } else if (id == R.id.et_register_pwd_input) {
            if (hasFocus) {
                binding.etRegisterUsername.setActivated(false);
                binding.etRegisterAuthCode.setActivated(false);
                binding.etRegisterPwdInput.setActivated(true);
            }
        }
    }

    @Override
    public void onGlobalLayout() {

    }
}
