package com.shuowen.yuzong.linguistics.Mandarin;

import com.shuowen.yuzong.util.err.InvalidPinyinException;
import com.shuowen.yuzong.util.tuple.Maybe;
import com.shuowen.yuzong.util.tuple.Range;
import lombok.Getter;

/**
 * 不可变汉语注音对象
 */
@Getter
public class Zhuyin
{
    final private String initial; // 声母
    final private String middle;  // 介母
    final private String last;    // 韵母
    final private Maybe<Integer> tone;   // 音调
    final private String code;    // 代码
    final private HanPinyin han;  // 汉语拼音

    public Integer getTheTone()
    {
        return tone.getValueOrDefault(0);
    }

    public String getToneStr()
    {
        return tone.isValid() ? tone.getValue().toString() : "";
    }

    public String toString()
    {
        String[] sidemark = {null, "", "ˊ", "ˇ", "ˋ"};

        if (tone.isEmpty()) return initial + middle + last;

        return Range.close(1, 4).contains(tone.getValue()) ?
                initial + middle + last + sidemark[tone.getValue()] :
                "·" + initial + middle + last;
    }

    public String toStringWithNumTone()
    {
        return initial + middle + last + tone;
    }

    public String toStringWithoutTone()
    {
        return initial + middle + last;
    }

    public static Maybe<Zhuyin> tryOf(String pinyin)
    {
        try
        {
            var hanPY = HanPinyin.of(pinyin);
            return Maybe.exist(new Zhuyin(hanPY));
        } catch (InvalidPinyinException e)
        {
            return Maybe.nothing();
        }
    }

    public static Zhuyin of(String pinyin)
    {
        var maybe = tryOf(pinyin);
        if (maybe.isEmpty()) throw new InvalidPinyinException("初始化失败");
        return maybe.getValue();
    }

    public static Maybe<Zhuyin> tryOf(HanPinyin hanPY)
    {
        try
        {
            return Maybe.exist(new Zhuyin(hanPY));
        } catch (InvalidPinyinException e)
        {
            return Maybe.nothing();
        }
    }

    private Zhuyin(HanPinyin py)
    {
        initial = py.getZhuyinInitial();
        middle = py.getZhuyinMiddle();
        last = py.getZhuyinLast();

        tone = py.getTheTone();
        code = initCode();
        han = py;
    }
    private String initCode()
    {
        return switch (initial)
        {
            case "ㄅ" -> "01";
            case "ㄆ" -> "02";
            case "ㄇ" -> "03";
            case "ㄈ" -> "04";
            case "ㄉ" -> "05";
            case "ㄊ" -> "06";
            case "ㄋ" -> "07";
            case "ㄌ" -> "08";
            case "ㄍ" -> "09";
            case "ㄎ" -> "10";
            case "ㄏ" -> "11";
            case "ㄐ" -> "12";
            case "ㄑ" -> "13";
            case "ㄒ" -> "14";
            case "ㄓ" -> "15";
            case "ㄔ" -> "16";
            case "ㄕ" -> "17";
            case "ㄖ" -> "18";
            case "ㄗ" -> "19";
            case "ㄘ" -> "20";
            case "ㄙ" -> "21";
            default -> "00";
        } + switch (middle)
        {
            case "ㄧ" -> "1";
            case "ㄨ" -> "2";
            case "ㄩ" -> "3";
            default -> "0";
        } + switch (last)
        {
            case "ㄚ" -> "01";
            case "ㄛ" -> "02";
            case "ㄜ" -> "03";
            case "ㄝ" -> "04";
            case "ㄞ" -> "05";
            case "ㄟ" -> "06";
            case "ㄠ" -> "07";
            case "ㄡ" -> "08";
            case "ㄢ" -> "09";
            case "ㄣ" -> "10";
            case "ㄤ" -> "11";
            case "ㄥ" -> "12";
            case "ㄦ" -> "13";
            default -> "00";
        };
    }


}
