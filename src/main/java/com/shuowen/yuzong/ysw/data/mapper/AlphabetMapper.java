package com.shuowen.yuzong.ysw.data.mapper;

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

    @Select("""
            SELECT JSON_UNQUOTE(JSON_EXTRACT(pinyin_table,
                CONCAT(SUBSTRING_INDEX(JSON_UNQUOTE(JSON_SEARCH(pinyin_table, 'one', #{code},
                    NULL, '$[*].right[*].url')), '.url', 1), '.title')))
            FROM NC.ysw_alphabet WHERE name = 'alphabet-catalog'
            """)
    String getCustomTitle(String code);

    @Select("""
            SELECT JSON_UNQUOTE(JSON_EXTRACT(pinyin_table,
                CONCAT(SUBSTRING_INDEX(JSON_UNQUOTE(JSON_SEARCH(pinyin_table, 'one', #{code},
                    NULL, '$[*].right[*].url')), '.url', 1), '.example')))
            FROM NC.ysw_alphabet WHERE name = 'alphabet-catalog'
            """)
    String getCatalogExample(String code);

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

    @Update("""
            UPDATE NC.ysw_alphabet
            SET pinyin_table = JSON_SET(pinyin_table,
                CONCAT(SUBSTRING_INDEX(JSON_UNQUOTE(JSON_SEARCH(pinyin_table, 'one', #{code},
                    NULL, '$[*].right[*].url')), '.url', 1), '.name'), #{title},
                CONCAT(SUBSTRING_INDEX(JSON_UNQUOTE(JSON_SEARCH(pinyin_table, 'one', #{code},
                    NULL, '$[*].right[*].url')), '.url', 1), '.title'), #{title},
                CONCAT(SUBSTRING_INDEX(JSON_UNQUOTE(JSON_SEARCH(pinyin_table, 'one', #{code},
                    NULL, '$[*].right[*].url')), '.url', 1), '.example'), #{example})
            WHERE name = 'alphabet-catalog'
              AND JSON_SEARCH(pinyin_table, 'one', #{code}, NULL, '$[*].right[*].url') IS NOT NULL
            """)
    int updateCatalogEntry(@Param("code") String code, @Param("title") String title,
                           @Param("example") String example);

    @Update("""
            UPDATE NC.ysw_alphabet
            SET pinyin_table = JSON_ARRAY_APPEND(pinyin_table,
                CONCAT(SUBSTRING_INDEX(JSON_UNQUOTE(JSON_SEARCH(pinyin_table, 'one', 'pinyin',
                    NULL, '$[*].right[*].url')), '.right', 1), '.right'),
                JSON_OBJECT('url', #{code}, 'name', #{title}, 'title', #{title}, 'example', #{example}))
            WHERE name = 'alphabet-catalog'
              AND JSON_SEARCH(pinyin_table, 'one', 'pinyin', NULL, '$[*].right[*].url') IS NOT NULL
              AND JSON_SEARCH(pinyin_table, 'one', #{code}, NULL, '$[*].right[*].url') IS NULL
            """)
    int insertNationalBrailleCatalogEntry(@Param("code") String code, @Param("title") String title,
                                          @Param("example") String example);

    @Select("""
            SELECT COUNT(*) FROM NC.ysw_alphabet WHERE name = 'alphabet-catalog'
              AND JSON_SEARCH(pinyin_table, 'one', #{code}, NULL, '$[*].right[*].url') IS NOT NULL
            """)
    int countCatalogEntry(String code);
}
