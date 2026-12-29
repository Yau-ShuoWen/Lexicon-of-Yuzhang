package com.shuowen.yuzong.ysw.alphabet.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AlphabetMapper
{
    @Select ("SELECT introduce FROM NC.ysw_alphabet WHERE name = #{code}")
    String getIntroduce(String code);

    @Select ("SELECT pinyin_table FROM NC.ysw_alphabet WHERE name = #{code}")
    String getPinyinTable(String code);

    @Select("SELECT COUNT(*) FROM NC.ysw_alphabet WHERE name = #{code}")
    int countByCode(String code);

    @Insert("INSERT INTO NC.ysw_alphabet (name, introduce, pinyin_table) VALUES (#{code}, #{introduce}, #{table})")
    int insertContent(@Param("code") String code, @Param("introduce") String introduce,
                      @Param("table") String table);

    @Update("""
            UPDATE NC.ysw_alphabet SET introduce = #{introduce}, pinyin_table = #{table}
            WHERE name = #{code}
            """)
    int updateContent(@Param("code") String code, @Param("introduce") String introduce,
                      @Param("table") String table);

}
