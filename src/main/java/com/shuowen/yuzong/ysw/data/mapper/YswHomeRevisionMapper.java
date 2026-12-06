package com.shuowen.yuzong.ysw.data.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface YswHomeRevisionMapper
{
    record Revision(long id, String sc, String tc, LocalDateTime createdAt) {}

    @Select("SELECT id, sc_content AS sc, tc_content AS tc, created_at AS createdAt "
            + "FROM NC.ysw_home_revision ORDER BY id DESC LIMIT 1")
    Revision latest();

    @Select("SELECT id, sc_content AS sc, tc_content AS tc, created_at AS createdAt "
            + "FROM NC.ysw_home_revision ORDER BY id DESC")
    List<Revision> history();

    @Insert("INSERT INTO NC.ysw_home_revision (sc_content, tc_content) VALUES (#{sc}, #{tc})")
    int insert(@Param("sc") String sc, @Param("tc") String tc);
}
