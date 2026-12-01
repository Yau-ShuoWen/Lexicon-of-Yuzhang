package com.shuowen.yuzong.dict.ciyu;

import com.shuowen.yuzong.dict.data.model.Word.CiyuEntity;
import com.shuowen.yuzong.dict.data.model.Word.CiyuSimilar;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CiyuMapper
{
    /**
     * 使用简繁体句子寻找词语，打开模糊识别
     */
    List<CiyuEntity> findCiyuByVagueInRange(String ciyu, String dialect);

    /**
     * 通过主键寻找词语
     */
    List<CiyuEntity> findCiyuByWordId(Integer id, String dialect);

    List<CiyuEntity> findCiyuByScOrTc(String ciyu, String dialect, String language);

    /**
     * 使用简繁体句子寻找词语
     */
    List<CiyuEntity> findCiyuByScTcInRange(String ciyu, String dialect);

    /** 查询主词形中包含指定简体或繁体汉字的词语，不包含相似词语。 */
    List<CiyuEntity> findCiyuContainingHanzi(
            @Param ("sc") String sc, @Param ("tc") String tc, @Param ("dialect") String dialect);

    List<CiyuEntity> getAllCiyu(String dialect);

    /**
     * 通过词语外键寻找相似字
     */
    List<CiyuSimilar> findCiyuSimilarByWordId(Integer id, String dialect);

    @Select("SELECT id FROM NC.${dialect}_word WHERE special = 0")
    List<Integer> getNormalWordIds(String dialect);

    @Select("SELECT id FROM NC.${dialect}_word WHERE special BETWEEN 1 AND 4")
    List<Integer> getSpecialWordIds(String dialect);

    /**
     * 查找唯一键
     */
    CiyuEntity findByUniqueKey(@Param ("wd") CiyuEntity wd, @Param ("dialect") String dialect);

    // 修改数据 ----------------------------------------------------------------

    /**
     * 插入主表数据
     */
    void insertWord(@Param ("wd") CiyuEntity wd, @Param ("dialect") String dialect);

    /**
     * 插入相似词语表
     */
    void insertWordSimilar(@Param (("wd")) CiyuSimilar wd, @Param ("dialect") String dialect);

    /**
     * 更新主表数据
     */
    void updateWordById(@Param ("wd") CiyuEntity wd, @Param ("dialect") String dialect);

    /**
     * 更新相似词语表数据
     */
    void updateWordSimilarById(@Param ("wd") CiyuSimilar wd, @Param ("dialect") String dialect);

    /**
     * 删除读音变体表数据
     */
    void deleteWordSimilarById(Integer id, String dialect);

    // 展示 -----------------------------------------------------------------

    /**
     * 展示用，返回词语数据行数
     */
    Integer findRowCountInCiyuTable(String dialect);
}
