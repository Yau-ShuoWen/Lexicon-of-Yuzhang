package com.shuowen.yuzong.user.data.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserSettingMapper
{
    String getKeyboardScheme(@Param("userId") Integer userId);

    void upsertKeyboardScheme(@Param("userId") Integer userId, @Param("value") String value);

}
