package com.shuowen.yuzong.ysw.linguistic;

import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.JieMu;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.ShengMu;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.YunMu;
import com.shuowen.yuzong.linguistics.Mandarin.Zhuyin;
import com.shuowen.yuzong.linguistics.util.PinyinCommon;
import com.shuowen.yuzong.linguistics.util.RPinyin;
import com.shuowen.yuzong.util.err.InvalidPinyinException;
import com.shuowen.yuzong.util.tuple.Maybe;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

/** 基于普通话音节结构的拼写方案。 */
public class MdrPYSceme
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

    private MdrPYSceme(Alphabet alphabet, String single, String initial, String last,
                       String phoneme, BiFunction<Integer, String, String> tone)
    {
        this.single = new Single(single);
        this.initial = new Initial(initial);
        this.last = new Last(last);
        this.phoneme = new Phoneme(phoneme);
        this.tone = new Tone(tone);
    }

    private static final Map<Alphabet, MdrPYSceme> CACHE = new ConcurrentHashMap<>();

    public static MdrPYSceme of(Alphabet alphabet)
    {
        return switch (alphabet)
        {
            case Wade, BoPoMoFo2, TYPinyin -> CACHE.get(alphabet);
            default -> throw new InvalidPinyinException("");
        };
    }

    public RPinyin format(HanPinyin input)
    {
        HanPinyin pinyin = phoneme.preHandle(input);
        var singleForm = single.get(pinyin);
        String result;
        if (!singleForm.isEmpty()) result = singleForm.getValue();
        else
        {
            result = initial.get(pinyin).getValueOrDefault("");
            result += last.get(pinyin, result.isEmpty());
        }
        return RPinyin.of(tone.format(pinyin, result));
    }

    public RPinyin format(Zhuyin input)
    {
        return format(input.getHan());
    }
    // 初始化
    static
    {
        CACHE.put(Alphabet.BoPoMoFo2, new MdrPYSceme(
                Alphabet.BoPoMoFo2,
                "jr chr shr r tz tsz sz",
                "b p m f d t n l g k h j ch sh j ch sh r tz ts s",
                "a o e e ai ei au ou an en ang eng er yi/i ya/ia yo/io ye/ie yau/iao you/iou yan/ian yin/in yang/iang ying/ing wu/u wa/ua wo/uo wai/uai wei/uei wan/uan wen/uen wang/uang weng/ung yu/iu yue/iue yuan/iuan yun/iun yung/iung",
                "",
                (tone, syll) ->
                {
                    Map<String, String[]> map = Map.of(
                            "a", "a ā á ǎ à".split(" "),
                            "o", "o ō ó ǒ ò".split(" "),
                            "e", "e ē é ě è".split(" "),
                            "i", "i ī í ǐ ì".split(" "),
                            "u", "u ū ú ǔ ù".split(" "),
                            "z", "z z̄ ź ž z̀".split(" "),
                            "r", "r r̄ ŕ ř r̀".split(" ")
                    );
                    for (String i : "aoeiuzr".split(""))
                        if (syll.contains(i)) return syll.replace(i, map.get(i)[tone]);
                    return syll;
                }
        ));

        CACHE.put(Alphabet.TYPinyin, new MdrPYSceme(
                Alphabet.TYPinyin,
                "jhih chih shih rih zih cih sih",
                "b p m f d t n l g k h j c s jh ch sh r z c s",
                "a o e e ai ei au ou an en ang eng er yi/i ya/ia yo/io ye/ie yao/iao you/iou yan/ian yin/in yang/iang ying/ing wu/u wa/ua wo/uo wai/uai wei/uei wan/uan wun/un wang/uang wong/ong yu yue yuan yun yong",
                "",
                (tone, syll) ->
                {
                    Map<String, String[]> map = Map.of(
                            "a", "å ā á ǎ à".split(" "),
                            "o", "o̊ ō ó ǒ ò".split(" "),
                            "e", "e̊ ē é ě è".split(" "),
                            "i", "i̊ ī í ǐ ì".split(" "),
                            "u", "ů ū ú ǔ ù".split(" ")
                    );
                    for (String i : "aoeiuü".split(""))
                        if (syll.contains(i)) return syll.replace(i, map.get(i)[tone]);
                    return syll;
                }
        ));

        CACHE.put(Alphabet.Wade, new MdrPYSceme(
                Alphabet.Wade,
                "chih chʻih shih jih tzŭ tzʻŭ ssŭ",
                "p pʻ m f t tʻ n l k kʻ h ch chʻ hs ch chʻ sh j ts tsʻ s",
                "a o ê eh ai ei ao ou an ên ang êng êrh i ya/ia yo/io yeh/ieh yao/iao yu/iu yen/ien yin/in yang/iang ying/ing wu/u wa/ua wo/uo wai/uai wei/ui wan/uan wen/un wang/uang wêng/ung yü/ü yüeh/üeh yüan/üan yün/ün yung/iung",
                "ge->go ke->ko he->ho duo->do tuo->to nuo->no luo->lo zhuo->zho chuo->cho shuo->sho ruo->ro zuo->zo cuo->co suo->so",
                (tone, syll) -> syll + PinyinCommon.toSuperScript(tone)
        ));

        CACHE.put(Alphabet.HanYale,new MdrPYSceme(
                Alphabet.HanYale,
                "jr chr shr r dz tsz sz",
                "b p m f d t n l g k h jy chy sy j ch sh r dz ts s",
                "a wo e e ai ei au ou an en ang eng ya ye yau you yan yin yang ying wa wo wai wei wan wen wang weng/ung yu ywe ywan yun yung",
                "",
                null
        ));


        CACHE.put(Alphabet.HanRussia, new MdrPYSceme(
                Alphabet.HanRussia,
                "чжи чи ши жи цзы цы сы",
                "б п м ф д т н л г к х цз ц с чж ч ш ж цз ц с",
                "а о э э ай эй ао оу ань энь ан эн эр и я - е яо ю янь инь ян ин у уа/ва о/во уай/вай уй/вэй уань/вань унь/вэнь уан/ван ун/вэн юй юэ юань юнь юн",
                "",
                null
        ));

//        CACHE.put(Alphabet.HanRussiaNew, new MdrPYSceme(
//                Alphabet.HanRussiaNew,
//                "жи чи ши ри цзы цы зы",
//                "б п м ф д т н л г к х цз ц с ж ч ш р цз ц з",
//                "а о э э ай эй аy оу ань энь ан эн эр и я - е яу ю янь инь ян ин у уа/ва о/во уай/вай уй/вэй уань/вань унь/вэнь уан/ван ун/вэн юй юэ юань юнь юн",
//                "",
//                null
//        ));
//
//        CACHE.put(Alphabet.HanUkraine, new MdrPYSceme(
//                Alphabet.HanUkraine,
//                "",
//                "б п м ф д т н л ґ к х цз ц с чж ч ш ж цз ц с",
//                "？？а о э э ай эй ао оу ань энь ан эн эр и я - е яо ю янь инь ян ин у уа/ва о/во уай/вай уй/вэй уань/вань унь/вэнь уан/ван ун/вэн юй юэ юань юнь юн",
//                "",
//                null
//        ));
//
//        CACHE.put(Alphabet.HanBelarus, new MdrPYSceme(
//                Alphabet.HanBelarus,
//                "чжы чы шы жы цзы цы сы",
//                "б п м ф д т н л г к х цз ц с чж ч ш ж цз ц с",
//                "а о э э ай эй аа оу ань энь ан эн эр і я - е яа ю янь інь ян ін у уа/ва о/во уай/вай уй/вэй уань/вань унь/вэнь уан/ван ун/вэн юй юэ юань юнь юн",
//                "",
//                null
//        ));
//
//        CACHE.put(Alphabet.HanSerbia, new MdrPYSceme(
//                Alphabet.HanSerbia,
//                "џи чи ши жи ци ци си",
//                "б п м ф д т н л г к х ђ ћ с џ ч ш ж ц ц с",
//                "",
//                "",
//                null
//        ));
//
//        CACHE.put(Alphabet.HanMavrfonis, new MdrPYSceme(
//                Alphabet.HanMavrfonis,
//                "",
//                "",
//                "",
//                "",
//                null
//        ));
//
//        CACHE.put(Alphabet.HanBulgaria, new MdrPYSceme(
//                Alphabet.HanBulgaria,
//                "",
//                "",
//                "",
//                "",
//                null
//        ));
    }

    // 测试
    public static void main(String[] args)
    {
        MdrPYSceme.of(Alphabet.Wade);
    }
}
