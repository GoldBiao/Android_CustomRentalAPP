package com.keysu.customizedrental.utils;

import android.text.InputFilter;
import android.text.Spanned;
import android.widget.EditText;

import java.util.Arrays;

public class StringUtil {

    // 限制输入框不能输入汉字（使用 InputFilter 避免 TextWatcher 删字符时索引偏移漏删）
    public static void StringWatcher(final EditText editText) {
        InputFilter noChineseFilter = new InputFilter() {
            @Override
            public CharSequence filter(CharSequence source, int start, int end,
                                       Spanned dest, int dstart, int dend) {
                StringBuilder filtered = null;
                for (int i = start; i < end; i++) {
                    char c = source.charAt(i);
                    if (c >= 0x4e00 && c <= 0x9fff) {
                        if (filtered == null) {
                            filtered = new StringBuilder(end - start);
                            filtered.append(source, start, i);
                        }
                    } else if (filtered != null) {
                        filtered.append(c);
                    }
                }
                return filtered;
            }
        };

        InputFilter[] existing = editText.getFilters();
        if (existing == null || existing.length == 0) {
            editText.setFilters(new InputFilter[]{noChineseFilter});
        } else {
            InputFilter[] updated = Arrays.copyOf(existing, existing.length + 1);
            updated[existing.length] = noChineseFilter;
            editText.setFilters(updated);
        }
    }
}
