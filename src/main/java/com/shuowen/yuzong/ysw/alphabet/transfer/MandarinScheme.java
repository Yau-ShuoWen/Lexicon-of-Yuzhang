package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.linguistics.Mandarin.HanLPinyinTool;
import com.shuowen.yuzong.util.tuple.Range;

import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.ShengMu;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.JieMu;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.YunMu;
import com.shuowen.yuzong.linguistics.util.RPinyin;
import com.shuowen.yuzong.util.tuple.Maybe;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;

/** 基于普通话音节结构的拼写方案。 */
abstract class MandarinScheme implements Converter
{
    private record SyllableKey(ShengMu shengmu, JieMu jiemu, YunMu yunmu)
    {
        static SyllableKey of(HanPinyin pinyin)
        {
            return new SyllableKey(pinyin.getShengmu(), pinyin.getJiemu(), pinyin.getYunmu());
        }
    }

    private record FinalPart(JieMu jiemu, YunMu yunmu) {}

    private record FinalKey(JieMu jiemu, YunMu yunmu, boolean zero) {}

    private static class Phoneme
    {
        final Map<SyllableKey, String> rule = new LinkedHashMap<>();

        Phoneme(String source)
        {
            if (source.isEmpty()) return;
            for (String item : source.split(" "))
            {
                String[] parts = item.split("->");
                rule.put(SyllableKey.of(HanPinyin.of(parts[0])), parts[1]);
            }
        }

        HanPinyin preHandle(HanPinyin pinyin)
        {
            String replacement = rule.get(SyllableKey.of(pinyin));
            return replacement == null ? pinyin : HanPinyin.of(replacement + pinyin.getTone());
        }
    }

    private static class Single
    {
        final Map<ShengMu, String> rule = new EnumMap<>(ShengMu.class);
        private static final ShengMu[] ORDER = {
                ShengMu.zh, ShengMu.ch, ShengMu.sh, ShengMu.r,
                ShengMu.z, ShengMu.c, ShengMu.s
        };

        Single(String source)
        {
            String[] writing = source.split(" ");
            for (int i = 0; i < Math.min(writing.length, ORDER.length); i++)
                rule.put(ORDER[i], writing[i]);
        }

        Maybe<String> get(HanPinyin pinyin)
        {
            if (pinyin.getJiemu() != JieMu.$ || pinyin.getYunmu() != YunMu.$)
                return Maybe.nothing();
            return Maybe.uncertain(rule.get(pinyin.getShengmu()));
        }
    }

    private static class Initial
    {
        final Map<ShengMu, String> rule = new EnumMap<>(ShengMu.class);
        private static final ShengMu[] ORDER = {
                ShengMu.b, ShengMu.p, ShengMu.m, ShengMu.f,
                ShengMu.d, ShengMu.t, ShengMu.n, ShengMu.l,
                ShengMu.g, ShengMu.k, ShengMu.h,
                ShengMu.j, ShengMu.q, ShengMu.x,
                ShengMu.zh, ShengMu.ch, ShengMu.sh,
                ShengMu.r, ShengMu.z, ShengMu.c, ShengMu.s
        };

        Initial(String source)
        {
            String[] writing = source.split(" ");
            for (int i = 0; i < Math.min(writing.length, ORDER.length); i++)
                rule.put(ORDER[i], writing[i]);
        }

        Maybe<String> get(HanPinyin pinyin)
        {
            return Maybe.uncertain(rule.get(pinyin.getShengmu()));
        }
    }

    private static class Last
    {
        private static FinalPart part(JieMu jiemu, YunMu yunmu)
        {
            return new FinalPart(jiemu, yunmu);
        }

        private static final FinalPart[] ORDER = {
                part(JieMu.$, YunMu.a), part(JieMu.$, YunMu.o),
                part(JieMu.$, YunMu.e), part(JieMu.$, YunMu.ê),
                part(JieMu.$, YunMu.ai), part(JieMu.$, YunMu.ei),
                part(JieMu.$, YunMu.ao), part(JieMu.$, YunMu.ou),
                part(JieMu.$, YunMu.an), part(JieMu.$, YunMu.en),
                part(JieMu.$, YunMu.ang), part(JieMu.$, YunMu.eng),
                part(JieMu.$, YunMu.er),
                part(JieMu.i, YunMu.$), part(JieMu.i, YunMu.a),
                part(JieMu.i, YunMu.o), part(JieMu.i, YunMu.ê),
                part(JieMu.i, YunMu.ao), part(JieMu.i, YunMu.ou),
                part(JieMu.i, YunMu.an), part(JieMu.i, YunMu.en),
                part(JieMu.i, YunMu.ang), part(JieMu.i, YunMu.eng),
                part(JieMu.u, YunMu.$), part(JieMu.u, YunMu.a),
                part(JieMu.u, YunMu.o), part(JieMu.u, YunMu.ai),
                part(JieMu.u, YunMu.ei), part(JieMu.u, YunMu.an),
                part(JieMu.u, YunMu.en), part(JieMu.u, YunMu.ang),
                part(JieMu.u, YunMu.eng),
                part(JieMu.ü, YunMu.$), part(JieMu.ü, YunMu.ê),
                part(JieMu.ü, YunMu.an), part(JieMu.ü, YunMu.en),
                part(JieMu.ü, YunMu.eng)
        };

        final Map<FinalKey, String> rule = new LinkedHashMap<>();

        Last(String source)
        {
            String[] writing = source.split(" ");
            for (int i = 0; i < Math.min(writing.length, ORDER.length); i++)
            {
                FinalPart part = ORDER[i];
                String value = writing[i];
                if (value.contains("/"))
                {
                    String[] forms = value.split("/");
                    rule.put(new FinalKey(part.jiemu(), part.yunmu(), true), forms[0]);
                    rule.put(new FinalKey(part.jiemu(), part.yunmu(), false), forms[1]);
                }
                else
                {
                    rule.put(new FinalKey(part.jiemu(), part.yunmu(), true), value);
                    rule.put(new FinalKey(part.jiemu(), part.yunmu(), false), value);
                }
            }
        }

        String get(HanPinyin pinyin, boolean zero)
        {
            return Maybe.exist(rule.get(new FinalKey(pinyin.getJiemu(), pinyin.getYunmu(), zero))).getValue();
        }
    }

    private static class Tone
    {
        final BiFunction<Integer, String, String> fun;

        Tone(BiFunction<Integer, String, String> fun)
        {
            this.fun = fun == null ? (tone, syllable) -> syllable : fun;
        }

        String format(HanPinyin pinyin, String syllable)
        {
            return fun.apply(pinyin.getTone(), syllable);
        }
    }

    private final Phoneme phoneme;
    private final Single single;
    private final Initial initial;
    private final Last last;
    private final Tone tone;

    MandarinScheme(String single, String initial, String last,
                       String phoneme, BiFunction<Integer, String, String> tone)
    {
        this.single = new Single(single);
        this.initial = new Initial(initial);
        this.last = new Last(last);
        this.phoneme = new Phoneme(phoneme);
        this.tone = new Tone(tone);
    }

    private RPinyin format(HanPinyin input)
    {
        HanPinyin pinyin = phoneme.preHandle(input);
        var singleForm = single.get(pinyin);
        String result;
        if (!singleForm.isEmpty()) result = singleForm.getValue();
        else
        {
            String onset = initial.get(pinyin).getValueOrDefault("");
            result = specialSpelling(pinyin, onset);
            if (result == null) result = onset + last.get(pinyin, onset.isEmpty());
        }
        return RPinyin.of(tone.format(pinyin, result));
    }

    protected String specialSpelling(HanPinyin pinyin, String onset)
    {
        return null;
    }

    protected String convert(String text)
    {
        String s = ScTcText.get(text, Language.SC).toString();
        var pys = HanLPinyinTool.textPinyin(s);
        StringBuilder ans = new StringBuilder();

        for (var idx : Range.of(pys.size()))
        {
            try
            {
                ans.append(format(pys.get(idx).getValue()));
            } catch (Exception e)
            {
                ans.append(s.charAt(idx));
            }
        }
        return ans.toString().replace("]  [", " ");
    }
}
