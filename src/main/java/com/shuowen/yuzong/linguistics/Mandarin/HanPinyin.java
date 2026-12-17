package com.shuowen.yuzong.linguistics.Mandarin;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.shuowen.yuzong.linguistics.util.RPinyin;
import com.shuowen.yuzong.linguistics.util.SplitedPinyin;
import com.shuowen.yuzong.util.err.InvalidPinyinException;
import com.shuowen.yuzong.util.text.StringRef;
import com.shuowen.yuzong.util.tuple.Maybe;
import lombok.Data;

import java.util.Map;

/**
 * 汉语拼音音节。解析和校验以注音的声、介、韵结构为准。
 */
@Data
public class HanPinyin
{
    public enum ShengMu
    {
        $("", ""),
        b("b", "ㄅ"), p("p", "ㄆ"), m("m", "ㄇ"), f("f", "ㄈ"),
        d("d", "ㄉ"), t("t", "ㄊ"), n("n", "ㄋ"), l("l", "ㄌ"),
        g("g", "ㄍ"), k("k", "ㄎ"), h("h", "ㄏ"),
        j("j", "ㄐ"), q("q", "ㄑ"), x("x", "ㄒ"),
        zh("zh", "ㄓ"), ch("ch", "ㄔ"), sh("sh", "ㄕ"),
        r("r", "ㄖ"), z("z", "ㄗ"), c("c", "ㄘ"), s("s", "ㄙ");

        private final String text;
        private final String zhuyin;

        ShengMu(String text, String zhuyin)
        {
            this.text = text;
            this.zhuyin = zhuyin;
        }

        static ShengMu of(StringRef input)
        {
            for (var item : values())
            {
                if (item != $ && input.s.startsWith(item.text))
                {
                    input.s = input.s.substring(item.text.length());
                    return item;
                }
            }
            return $;
        }
    }

    public enum JieMu
    {
        $("", ""), i("i", "ㄧ"), u("u", "ㄨ"), ü("ü", "ㄩ");

        private final String text;
        private final String zhuyin;

        JieMu(String text, String zhuyin)
        {
            this.text = text;
            this.zhuyin = zhuyin;
        }

        static JieMu of(StringRef input)
        {
            for (var item : values())
            {
                if (item != $ && input.s.startsWith(item.text))
                {
                    input.s = input.s.substring(item.text.length());
                    return item;
                }
            }
            return $;
        }
    }

    public enum YunMu
    {
        $("", ""),
        a("a", "ㄚ"), o("o", "ㄛ"), e("e", "ㄜ"), ê("ê", "ㄝ"),
        ai("ai", "ㄞ"), ei("ei", "ㄟ"), ao("ao", "ㄠ"), ou("ou", "ㄡ"),
        an("an", "ㄢ"), en("en", "ㄣ"), ang("ang", "ㄤ"), eng("eng", "ㄥ"),
        er("er", "ㄦ");

        private final String text;
        private final String zhuyin;

        YunMu(String text, String zhuyin)
        {
            this.text = text;
            this.zhuyin = zhuyin;
        }

        static YunMu of(StringRef input)
        {
            for (var item : values())
            {
                if (input.s.equals(item.text))
                {
                    input.s = "";
                    return item;
                }
            }
            throw new InvalidPinyinException("韵母无法完整解析：" + input.s);
        }
    }

    public enum YinDiao
    {
        $(null), t0(0), t1(1), t2(2), t3(3), t4(4);

        private final Integer value;

        YinDiao(Integer value)
        {
            this.value = value;
        }

        static YinDiao of(Maybe<Integer> tone)
        {
            if (tone.isEmpty()) return $;
            return switch (tone.getValue())
            {
                case 0, 5 -> t0;
                case 1 -> t1;
                case 2 -> t2;
                case 3 -> t3;
                case 4 -> t4;
                default -> throw new InvalidPinyinException("音调超出范围");
            };
        }

        Maybe<Integer> asMaybe()
        {
            return this == $ ? Maybe.nothing() : Maybe.exist(value);
        }
    }

    private final SplitedPinyin split;
    @JsonValue
    private final RPinyin read;
    private final ShengMu shengmu;
    private final JieMu jiemu;
    private final YunMu yunmu;
    private final YinDiao yindiao;

    private HanPinyin(String syll, Maybe<Integer> tone)
    {
        yindiao = YinDiao.of(tone);
        split = SplitedPinyin.of(syll, yindiao.asMaybe());

        StringRef input = new StringRef(syll.replace("v", "ü"));
        shengmu = ShengMu.of(input);
        input.s = normalizeRhyme(shengmu, input.s);
        jiemu = JieMu.of(input);
        yunmu = YunMu.of(input);

        if (!input.s.isEmpty() || !syll.equals(fromZhuyin(shengmu, getZhuyinMiddle(), getZhuyinLast())))
            throw new InvalidPinyinException("校验失败，拼音无效：" + syll);
        read = topMark();
    }

    private static String normalizeRhyme(ShengMu initial, String remainder)
    {
        if (initial == ShengMu.$)
        {
            if (remainder.startsWith("yu")) remainder = "ü" + remainder.substring(2);
            else if (remainder.startsWith("yi")) remainder = "i" + remainder.substring(2);
            else if (remainder.startsWith("y")) remainder = "i" + remainder.substring(1);
            else if (remainder.startsWith("wu")) remainder = "u" + remainder.substring(2);
            else if (remainder.startsWith("w")) remainder = "u" + remainder.substring(1);
        }
        if ((initial == ShengMu.j || initial == ShengMu.q || initial == ShengMu.x) && remainder.startsWith("u"))
            remainder = "ü" + remainder.substring(1);
        if (switch (initial)
        {
            case zh, ch, sh, r, z, c, s -> true;
            default -> false;
        })
        {
            if (remainder.startsWith("i")) remainder = remainder.substring(1);
        }

        return remainder.replace("ie", "iê")
                .replace("iu", "iou")
                .replace("in", "ien")
                .replace("ing", "ieng")
                .replace("ui", "uei")
                .replace("un", "uen")
                .replace("üe", "üê")
                .replace("ün", "üen")
                .replace("iong", "üeng")
                .replace("ong", "ueng");
    }

    public String getSyll()
    {
        return split.getSyll();
    }

    // 无声调与轻声的数字返回值都是 0，getTheTone() 保留两者的区别。
    public int getTone()
    {
        return yindiao.value == null ? 0 : yindiao.value;
    }

    public Maybe<Integer> getTheTone()
    {
        return yindiao.asMaybe();
    }

    public String getZhuyinInitial()
    {
        return shengmu.zhuyin;
    }

    public String getZhuyinMiddle()
    {
        return jiemu.zhuyin;
    }

    public String getZhuyinLast()
    {
        if (yunmu == YunMu.er && (shengmu != ShengMu.$ || jiemu != JieMu.$))
            throw new InvalidPinyinException("儿韵只能单独成音节");
        return yunmu.zhuyin;
    }

    /** 只接受一个完整的规范拼写音节及可选的单个声调数字。 */
    @JsonCreator
    public static HanPinyin of(String p)
    {
        var pinyin = SplitedPinyin.of(p);
        if (!p.equals(pinyin.toString())) throw new InvalidPinyinException("拼音格式无效：" + p);
        return new HanPinyin(pinyin.getSyll(), pinyin.getTone());
    }

    private static String fromZhuyin(ShengMu initial, String middle, String last)
    {
        String sheng = initial.text;
        boolean zero = sheng.isEmpty();

        String yun = switch (middle + last)
        {
            case "ㄚ" -> "a";
            case "ㄛ" -> "o";
            case "ㄜ" -> "e";
            case "ㄝ" -> "ê";
            case "ㄞ" -> "ai";
            case "ㄟ" -> "ei";
            case "ㄠ" -> "ao";
            case "ㄡ" -> "ou";
            case "ㄢ" -> "an";
            case "ㄣ" -> "en";
            case "ㄤ" -> "ang";
            case "ㄥ" -> "eng";
            case "ㄦ" -> "er";

            case "ㄧ" -> (zero) ? "yi" : "i";
            case "ㄧㄚ" -> (zero) ? "ya" : "ia";
            case "ㄧㄛ" -> (zero) ? "yo" : "io";
            case "ㄧㄝ" -> (zero) ? "ye" : "ie";
            case "ㄧㄠ" -> (zero) ? "yao" : "iao";
            case "ㄧㄡ" -> (zero) ? "you" : "iu";
            case "ㄧㄢ" -> (zero) ? "yan" : "ian";
            case "ㄧㄣ" -> (zero) ? "yin" : "in";
            case "ㄧㄤ" -> (zero) ? "yang" : "iang";
            case "ㄧㄥ" -> (zero) ? "ying" : "ing";

            case "ㄨ" -> (zero) ? "wu" : "u";
            case "ㄨㄚ" -> (zero) ? "wa" : "ua";
            case "ㄨㄛ" -> (zero) ? "wo" : "uo";
            case "ㄨㄞ" -> (zero) ? "wai" : "uai";
            case "ㄨㄟ" -> (zero) ? "wei" : "ui";
            case "ㄨㄢ" -> (zero) ? "wan" : "uan";
            case "ㄨㄣ" -> (zero) ? "wen" : "un";
            case "ㄨㄤ" -> (zero) ? "wang" : "uang";
            case "ㄨㄥ" -> (zero) ? "weng" : "ong";

            case "ㄩ" -> (zero) ? "yu" : "ü";
            case "ㄩㄝ" -> (zero) ? "yue" : "üe";
            case "ㄩㄢ" -> (zero) ? "yuan" : "üan";
            case "ㄩㄣ" -> (zero) ? "yun" : "ün";
            case "ㄩㄥ" -> (zero) ? "yong" : "iong";

            case "" -> "i";//如果没有任何声母，那说明是zhi chi shi ri zi ci si
            default -> "";
        };
        String ans = (sheng + yun);
        return ans.replace("ü", (ans.matches("[jqx]ü[a-z]*")) ? "u" : "v");
    }

    /**
     * 把使用数字标注音调的读音，把{@code pin1} 转换成{@code pīn}。
     * 使用的算法是基于简化描述：<br>
     * 1. 依照 {@code a > o > e > i > u > ü} 的顺序标记在最先出现的字母上<br>
     * 2. 例外的只有当出现 {@code iu/ui}组合时标记在后一个字母上（而{@code ui}也符合{@code i > u}，所以不用单独拿出来）
     *
     **/
    private RPinyin topMark()
    {
        var syll = getSyll().replace("v", "ü");
        var tone = getTone();

        // 二维查找：map.get(元音)[声调]
        Map<String, String[]> map = Map.of(
                "a", "aāáǎà".split(""),
                "o", "oōóǒò".split(""),
                "e", "eēéěè".split(""),
                "ê", new String[]{"ê", "ê̄", "ế", "ê̌", "ề"},
                "i", "iīíǐì".split(""),
                "u", "uūúǔù".split(""),
                "ü", "üǖǘǚǜ".split("")
        );

        // iu是特殊规则的例外，改变后直接返回
        if (syll.contains("iu")) return RPinyin.of(syll.replace("u", map.get("u")[tone]));
        // 通常情况按照顺序识别
        for (String i : "aoeêiuü".split(""))
            if (syll.contains(i)) return RPinyin.of(syll.replace(i, map.get(i)[tone]));
        // 例外抛出异常，有限的校验
        throw new InvalidPinyinException("无效拼音：" + split);
    }
}
