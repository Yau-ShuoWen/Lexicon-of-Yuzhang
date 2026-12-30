package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.util.core.Language;
import java.util.List;
import org.springframework.stereotype.Component;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.tuple.Maybe;
import com.shuowen.yuzong.util.tuple.Range;
import java.util.Map;

@Component
public class RomanNumber implements Converter
{
    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.RomanNumber, "encode", "阿拉伯數字→羅馬數字", Text.class, List.of(),
                (input, language) -> encode(input.text(), language));
    }

    private static Maybe<Integer> toInt(String s)
    {
        try
        {
            return Maybe.exist(Integer.valueOf(s));
        } catch (NumberFormatException e)
        {
            return Maybe.nothing();
        }
    }
    private static final int[] VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] ASCII = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
    private static final String[] UNICODE = {"Ⅿ", "ⅭⅯ", "Ⅾ", "ⅭⅮ", "Ⅽ", "ⅩⅭ", "Ⅼ", "ⅩⅬ", "Ⅹ", "Ⅸ", "Ⅴ", "Ⅳ", "Ⅰ"};

    public static String encode(String str, Language l)
    {
        var maybe = toInt(str);
        if (maybe.isEmpty()) return ScTcText.get("數字格式錯誤", "数字格式错误", l);
        int num = maybe.getValue();

        if (!Range.close(1, 3999).contains(num))
            return ScTcText.get("傳統羅馬數字僅支持數字1-3999", "传统罗马数字仅支持数字1-3999", l);

        String ascii = "", unicode = "";
        for (int i = 0; i < VALUES.length; i++)
        {
            while (num >= VALUES[i])
            {
                ascii += ASCII[i];
                unicode += UNICODE[i];
                num -= VALUES[i];
            }
        }

        String fmt = ScTcText.get("英文字母：%s\n專用符號：%s", "英文字母：%s\n专用符号：%s", l);

        return String.format(fmt, ascii, unicode);
    }
}
