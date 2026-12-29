package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.util.core.Language;
import java.util.List;
import org.springframework.stereotype.Component;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.tuple.Maybe;
import com.shuowen.yuzong.util.tuple.Range;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

@Component
public class SuzhouCode implements Converter
{
    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.SuZhouCode, "encode", "阿拉伯數字→蘇州碼子", Text.class, List.of(),
                (input, language) -> encode(input.text(), language));
        registry.add(Alphabet.SuZhouCode, "decode", "蘇州碼子→阿拉伯數字", Text.class, List.of(),
                (input, language) -> decode(input.text(), language));
    }

    private static Maybe<BigInteger> toBigInt(String s)
    {
        try
        {
            return Maybe.exist(new BigInteger(s));
        } catch (Exception e)
        {
            return Maybe.nothing();
        }
    }
    static char[][] map = {
            "〇〡〢〣〤〥〦〧〨〩".toCharArray(),
            "〇一二三〤〥〦〧〨〩".toCharArray(),
    };

    static Map<Character, Integer> revMap = new HashMap<>();

    static
    {
        for (char[] chars : map)
        {
            for (int j = 0; j < chars.length; j++)
            {
                revMap.put(chars[j], j);
            }
        }
    }

    public static String encode(String str, Language l)
    {
        var maybe = toBigInt(str);
        if (maybe.isEmpty()) return ScTcText.get("數字格式錯誤", "数字格式错误", l);
        BigInteger num = maybe.getValue();

        String ans = "";
        boolean vertical = true;
        for (char c : num.toString().toCharArray())
        {
            if (Range.close('1', '3').contains(c))
            {
                ans += map[vertical ? 0 : 1][c - '0'];
                vertical = !vertical;
            }
            else
            {
                ans += map[0][c - '0'];
                vertical = true;
            }
        }
        return ans;
    }

    public static String decode(String str, Language l)
    {
        String ans = "";
        for (char c : str.toCharArray())
        {
            if (!revMap.containsKey(c)) return ScTcText.get("數字格式錯誤", "数字格式错误", l);
            ans += revMap.get(c);
        }
        return ans;
    }
}
