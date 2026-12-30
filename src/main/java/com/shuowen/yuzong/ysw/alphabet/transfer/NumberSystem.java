package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.util.core.Language;
import java.util.List;
import org.springframework.stereotype.Component;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.text.RichTextTable;
import java.math.BigInteger;
import java.util.Map;

@Component
public class NumberSystem implements Converter
{
    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.NumberSystem, "decimal", "十進制→其他進制", Text.class, List.of(),
                (input, language) -> decimal(input.text(), language));
        registry.add(Alphabet.NumberSystem, "binary", "二進制→其他進制", Text.class, List.of(),
                (input, language) -> binary(input.text(), language));
        registry.add(Alphabet.NumberSystem, "octal", "八進制→其他進制", Text.class, List.of(),
                (input, language) -> octal(input.text(), language));
        registry.add(Alphabet.NumberSystem, "hexadecimal", "十六進制→其他進制", Text.class, List.of(),
                (input, language) -> hexadecimal(input.text(), language));
    }


    private static String handle(String str, Language l, int base)
    {
        boolean valid = switch (base)
        {
            case 2 -> str.matches("^-?[01]+$");
            case 8 -> str.matches("^-?[0-7]+$");
            case 10 -> str.matches("^-?\\d+$");
            case 16 -> str.matches("^-?[0-9A-Fa-f]+$");
            default -> throw new RuntimeException("进制错误");
        };
        if (!valid) return ScTcText.get("數字格式錯誤", "数字格式错误", l);


        BigInteger val;
        try
        {
            val = new BigInteger(str, base);
        } catch (NumberFormatException e)
        {
            return ScTcText.get("數字格式錯誤", "数字格式错误", l);
        }

        return new RichTextTable()
                .addColumn(RichTextTable.Alignment.CENTER, RichTextTable.Width.NOWRAP)
                .addColumn(RichTextTable.Alignment.LEFT, RichTextTable.Width.LONG)
                .addRow(ScTcText.get("二進制", "二进制", l), val.toString(2))
                .addRow(ScTcText.get("八進制", "八进制", l), val.toString(8))
                .addRow(ScTcText.get("十進制", "十进制", l), val.toString(10))
                .addRow(ScTcText.get("十六進制", "十六进制", l), val.toString(16).toUpperCase())
                .toString();
    }


    // 二進制→其他進制
    public static String binary(String str, Language l)
    {
        return handle(str, l, 2);
    }

    // 八進制→其他進制
    public static String octal(String str, Language l)
    {
        return handle(str, l, 8);
    }

    // 十進制→其他進制
    public static String decimal(String str, Language l)
    {
        return handle(str, l, 10);
    }

    // 十六進制→其他進制
    public static String hexadecimal(String str, Language l)
    {
        return handle(str, l, 16);
    }
}
