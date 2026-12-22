package com.shuowen.yuzong.ysw.data.domain;

import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.linguistics.Mandarin.HanLPinyinTool;
import com.shuowen.yuzong.linguistics.Mandarin.Zhuyin;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.tuple.Range;
import com.shuowen.yuzong.ysw.linguistic.Alphabet;
import com.shuowen.yuzong.ysw.linguistic.JianTuan;
import com.shuowen.yuzong.ysw.linguistic.JapanScheme;
import com.shuowen.yuzong.ysw.linguistic.MdrPYSceme;
import com.shuowen.yuzong.ysw.linguistic.Romatzyh;
import com.shuowen.yuzong.ysw.linguistic.ConfigurableMandarinTransfer;
import com.shuowen.yuzong.ysw.linguistic.NationalBraille;

/**
 * 各种转写的控制类
 * 基于拉丁字母的拼音转写统一返回 [拼音] 富文本格式，由前端负责渲染。
 */
public class AlphabetTransfer
{
    public static String format(Alphabet a, Language l, String funName, String s)
    {
        return format(a, l, funName, s, false, true);
    }

    public static String format(Alphabet a, Language l, String funName, String s, boolean tone, boolean segment)
    {
        return format(a, l, funName, s, tone, segment, false);
    }

    public static String format(Alphabet a, Language l, String funName, String s, boolean tone, boolean segment, boolean omitTone)
    {
        if (a == Alphabet.Bagua)
            return com.shuowen.yuzong.ysw.linguistic.Bagua.format(funName, s);
        if (a == Alphabet.NationalBraille)
            return NationalBraille.format(s, tone, omitTone, segment);
        if (a == Alphabet.PascalPinyin)
            return ConfigurableMandarinTransfer.format(s, tone, segment);

        s = ScTcText.get(s, Language.SC).toString(); // 对繁体的支持不太好，会出现厦sha门这样的错误
        switch (a)
        {
            // 拼音
            case PinYin ->
            {
                var pys = HanLPinyinTool.textPinyin(s);
                String ans = ""; ;
                for (var idx : Range.of(pys.size()))
                {
                    try
                    {
                        ans += pys.get(idx).getValue().getRead();
                    } catch (Exception e)
                    {
                        ans += String.format("%s", s.charAt(idx));
                    }
                }
                return ans.replace("]  [", " ");
            }

            // 注音
            case BoPoMoFo ->
            {
                var pys = HanLPinyinTool.textPinyin(s);
                String ans = ""; ;
                for (var idx : Range.of(pys.size()))
                {
                    try
                    {
                        ans += String.format(" %s ", Zhuyin.tryOf(pys.get(idx).getValue()).getValue().toString());
                    } catch (Exception e)
                    {
                        ans += String.format("%s", s.charAt(idx));
                    }
                }
                return ans;
            }

            // 罗马字：单独处理
            case Romatzyh ->
            {
                // 唯一一个广泛接受的专有名词
                s = s
                        .replace("国语罗马字", " [GwoYeu Romatzyh] ")
                        .replace("國語羅馬字", " [GwoYeu Romatzyh] ")
                        .replace("罗马字", " [Romatzyh] ")
                        .replace("羅馬字", " [Romatzyh] ");

                var pys = HanLPinyinTool.textPinyin(s);
                String ans = "";

                for (var idx : Range.of(pys.size()))
                {
                    try
                    {
                        ans += Romatzyh.format(Zhuyin.tryOf(pys.get(idx).getValue()).getValue());
                    } catch (Exception e)
                    {
                        ans += String.format("%s", s.charAt(idx));
                    }
                }
                return ans.replace("]  [", " ");
            }

            // 基于汉语拼音替换的拼音方案
            case Wade, BoPoMoFo2, TYPinyin, HanYale, HanEFEO, HanGerman ->
            {
                var tool = MdrPYSceme.of(a);

                var pys = HanLPinyinTool.textPinyin(s);
                String ans = "";

                for (var idx : Range.of(pys.size()))
                {
                    try
                    {
                        ans += tool.format(pys.get(idx).getValue());
                    } catch (Exception e)
                    {
                        ans += String.format("%s", s.charAt(idx));
                    }
                }
                return ans.replace("]  [", " ");
            }

            // 数字类
            case SuZhouCode, RomanNumber, NumberSystem ->
            {
                return NumberTransfer.format(a, l, funName, s);
            }

            // 日语
            case HiRaGaNa, KaTaKaNa ->
            {
                return JapanScheme.format(funName, s);
            }

            // 尖团音判断表
            case JianTuan ->
            {
                return JianTuan.format(s);
            }

            default -> throw new RuntimeException("");
        }
    }
}

