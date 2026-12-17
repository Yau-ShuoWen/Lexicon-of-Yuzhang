package com.shuowen.yuzong.linguistics.Mandarin;

import com.hankcs.hanlp.HanLP;
import com.hankcs.hanlp.dictionary.py.Pinyin;
import com.hankcs.hanlp.dictionary.py.PinyinDictionary;
import com.shuowen.yuzong.util.err.InvalidPinyinException;
import com.shuowen.yuzong.util.ext.list.ListTool;
import com.shuowen.yuzong.util.tuple.Maybe;

import java.util.ArrayList;
import java.util.List;

/** HanLP 的汉字取音入口。 */
public final class HanLPinyinTool
{
    private HanLPinyinTool() {}

    private static Maybe<HanPinyin> tryOf(Pinyin p)
    {
        try
        {
            var syll = p.getPinyinWithoutTone();
            if ("none".equals(syll)) return Maybe.nothing();
            var tone = p.getTone();
            return Maybe.exist(HanPinyin.of(syll + (tone == 5 ? 0 : tone)));
        } catch (InvalidPinyinException e)
        {
            return Maybe.nothing();
        }
    }

    /** 根据上下文给文字逐字取音。 */
    public static List<Maybe<HanPinyin>> textPinyin(String text)
    {
        List<Pinyin> pinyin = HanLP.convertToPinyinList(text);
        List<Maybe<HanPinyin>> ans = new ArrayList<>();
        if (pinyin.size() != text.length()) throw new RuntimeException("数量不对应");
        for (int i = 0; i < pinyin.size(); i++)
        {
            ans.add(switch (text.charAt(i))
                    {
                        case '兀' -> Maybe.exist(HanPinyin.of("wu4"));
                        case '嗀' -> Maybe.exist(HanPinyin.of("hu4"));
                        default -> tryOf(pinyin.get(i));
                    }
            );
        }
        return ans;
    }

    /** 查询单个汉字的全部读音。 */
    public static List<HanPinyin> toPinyinList(String c)
    {
        if ("兀".equals(c)) return new ArrayList<>(List.of(HanPinyin.of("wu4")));
        if ("嗀".equals(c)) return new ArrayList<>(List.of(HanPinyin.of("hu4"), HanPinyin.of("gu3")));

        Pinyin[] py = PinyinDictionary.get(c);
        return py == null ? new ArrayList<>() :
                ListTool.mapping(py, i -> tryOf(i).getValue());
    }
}
