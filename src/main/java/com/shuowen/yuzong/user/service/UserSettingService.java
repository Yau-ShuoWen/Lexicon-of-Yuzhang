package com.shuowen.yuzong.user.service;

import com.shuowen.yuzong.user.data.mapper.UserSettingMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserSettingService
{
    private final UserService users;
    private final UserSettingMapper settings;

    public record Values(String lacKeyboardScheme) {}

    public record Change(String lacKeyboardScheme) {}

    private String normalizeKeyboardScheme(String value)
    {
        return "yzc".equals(value) ? "yzc" : "gon";
    }

    public String getKeyboardScheme(String token)
    {
        Integer userId = users.getUserByToken(token).getId();
        return normalizeKeyboardScheme(settings.getKeyboardScheme(userId));
    }

    @Transactional(readOnly = true)
    public Values get(String token)
    {
        Integer userId = users.getUserByToken(token).getId();
        return new Values(normalizeKeyboardScheme(settings.getKeyboardScheme(userId)));
    }

    @Transactional
    public Values update(String token, Change values)
    {
        if (values == null || !("gon".equals(values.lacKeyboardScheme()) || "yzc".equals(values.lacKeyboardScheme())))
            throw new IllegalArgumentException("设置内容不完整");
        Integer userId = users.getUserByToken(token).getId();
        settings.upsertKeyboardScheme(userId, values.lacKeyboardScheme());
        return get(token);
    }
}
