package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import java.util.Map;
import java.util.List;
import org.springframework.stereotype.Component;

import com.hankcs.hanlp.HanLP;
import com.shuowen.yuzong.linguistics.Mandarin.HanLPinyinTool;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin;
import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.text.ScTcText;

import java.util.HashSet;
import java.util.Set;
import java.util.function.UnaryOperator;

@Component
public final class ConfigurableMandarinTransfer implements Converter
{
    record Request(String text, boolean tone, boolean segment)
    {
        Request
        {
            Converter.requireText(text);
        }
    }

    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.PascalPinyin, "format", "漢語文本→轉寫", Request.class, List.of(
                new Option("tone", "標記聲調", false, null),
                new Option("segment", "分詞", true, null)),
                (input, language) -> format(input.text(), input.tone(), input.segment()));
    }

    private static final UnaryOperator<String> PASCAL = syllable ->
    {
        String result = syllable.replace("v", "ü").replaceFirst("^([jqx])u", "$1ü");
        if (result.startsWith("yu")) result = "ü" + result.substring(2);
        else if (result.startsWith("yi")) result = "i" + result.substring(2);
        else if (result.startsWith("y")) result = "i" + result.substring(1);
        else if (result.startsWith("wu")) result = "u" + result.substring(2);
        else if (result.startsWith("w")) result = "u" + result.substring(1);

        result = result.replaceFirst("iu$", "iou")
                .replaceFirst("ui$", "uei")
                .replaceFirst("^([dtnlgkhzhcs]+)un$", "$1uen");
        return Character.toUpperCase(result.charAt(0)) + result.substring(1);
    };

    public static String format(String input, boolean tone, boolean segment)
    {
        return format(input, PASCAL, tone, segment);
    }

    /**
     * 所有基于拉丁字母的拼音方案，转写结果统一使用 [拼音] 富文本语法，
     * 连续音节与词间空格放在同一对方括号中，原文中的标点等内容保留在括号外。
     */
    public static String format(String input, UnaryOperator<String> spelling, boolean tone, boolean segment)
    {
        String text = ScTcText.get(input, Language.SC).toString();
        var pinyin = HanLPinyinTool.textPinyin(text);
        Set<Integer> boundaries = new HashSet<>();
        if (segment)
        {
            int offset = 0;
            for (var term : HanLP.segment(text))
            {
                int start = text.indexOf(term.word, offset);
                if (start < 0) continue;
                boundaries.add(start);
                offset = start + term.word.length();
            }
        }

        StringBuilder output = new StringBuilder();
        boolean previousPinyin = false;
        for (int i = 0; i < text.length(); i++)
        {
            var reading = pinyin.get(i);
            if (reading.isEmpty())
            {
                if (previousPinyin) output.append(']');
                output.append(input.length() == text.length() ? input.charAt(i) : text.charAt(i));
                previousPinyin = false;
                continue;
            }
            if (!previousPinyin) output.append('[');
            else if (boundaries.contains(i)) output.append(' ');
            HanPinyin syllable = reading.getValue();
            String written = spelling.apply(syllable.getSyll());
            output.append(tone ? markTone(written, syllable.getTone()) : written);
            previousPinyin = true;
        }
        if (previousPinyin) output.append(']');
        return output.toString();
    }

    private static String markTone(String syllable, int tone)
    {
        if (tone == 0) return syllable;
        String vowels = "aoeêiuü";
        String[] marks = {"aāáǎà", "oōóǒò", "eēéěè", "êêêêê", "iīíǐì", "uūúǔù", "üǖǘǚǜ"};
        for (int j = 0; j < vowels.length(); j++)
        {
            for (int i = 0; i < syllable.length(); i++)
            {
                char letter = syllable.charAt(i);
                if (Character.toLowerCase(letter) != vowels.charAt(j)) continue;
                String marked = j == 3 ? "ê" + "̄́̌̀".charAt(tone - 1) : String.valueOf(marks[j].charAt(tone));
                if (Character.isUpperCase(letter)) marked = marked.toUpperCase(java.util.Locale.ROOT);
                return syllable.substring(0, i) + marked + syllable.substring(i + 1);
            }
        }
        return syllable;
    }
}
