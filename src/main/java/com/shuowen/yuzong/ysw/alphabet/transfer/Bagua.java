package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import java.util.Map;
import java.util.List;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** 陰爻為 0，陽爻為 1，初爻為最低位。 */
@Component
public final class Bagua implements Converter
{
    record Request(String text, String mode)
    {
        Request
        {
            Converter.requireText(text);
            if (mode == null) throw new IllegalArgumentException("缺少转换模式");
        }
    }

    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.Bagua, "encode", "文字→卦象", Request.class, List.of(),
                (input, language) -> format(true, input.mode(), input.text()));
        registry.add(Alphabet.Bagua, "decode", "卦象→文字", Request.class, List.of(),
                (input, language) -> format(false, input.mode(), input.text()));
    }

    private static final String YIN_YANG = "⚋⚊";
    private static final String FOUR = "⚏⚎⚍⚌";
    private static final String EIGHT = "☷☳☵☱☶☲☴☰";
    private static final String HEXAGRAMS = "䷁䷗䷆䷒䷎䷣䷭䷊䷏䷲䷧䷵䷽䷶䷟䷡䷇䷂䷜䷻䷦䷾䷯䷄䷬䷐䷮䷹䷞䷰䷛䷪䷖䷚䷃䷨䷳䷕䷑䷙䷢䷔䷿䷥䷷䷝䷱䷍䷓䷩䷺䷼䷴䷤䷸䷈䷋䷘䷅䷉䷠䷌䷫䷀";
    private static final String BASE64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";

    private static String format(boolean encode, String mode, String text)
    {
        return switch (mode)
        {
            case "base64" -> encode ? encodeBase64(text) : decodeBase64(text);
            case "binary" -> convertBytes(text, encode, YIN_YANG, 1, 8);
            case "four" -> convertBytes(text, encode, FOUR, 2, 4);
            case "eight" -> convertBytes(text, encode, EIGHT, 3, 3);
            case "byte" -> convertBytes(text, encode, HEXAGRAMS, 6, 2);
            case "mixed" -> mixed(text, encode);
            default -> throw new IllegalArgumentException("無效的轉換模式");
        };
    }

    private static String encodeBase64(String text)
    {
        return translate(Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8)), BASE64, HEXAGRAMS);
    }

    private static String decodeBase64(String text)
    {
        String encoded = translate(text.replaceAll("\\s", ""), HEXAGRAMS, BASE64);
        byte[] bytes = Base64.getDecoder().decode(encoded);
        if (!Base64.getEncoder().encodeToString(bytes).equals(encoded))
            throw new IllegalArgumentException("補位或編碼長度錯誤");
        return decodeUtf8(bytes);
    }

    private static String translate(String input, String from, String to)
    {
        StringBuilder result = new StringBuilder();
        for (char c : input.toCharArray())
            result.append(c == '=' ? '=' : to.charAt(index(from, c)));
        return result.toString();
    }

    private static String convertBytes(String text, boolean encode, String symbols, int bits, int count)
    {
        if (encode)
        {
            StringBuilder result = new StringBuilder();
            for (byte b : text.getBytes(StandardCharsets.UTF_8))
                for (int i = count - 1; i >= 0; i--)
                    result.append(symbols.charAt(((b & 255) >> (i * bits)) & (symbols.length() - 1)));
            return result.toString();
        }
        String input = text.replaceAll("\\s", "");
        if (input.length() % count != 0)
            throw new IllegalArgumentException("編碼長度錯誤");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        for (int i = 0; i < input.length(); i += count)
        {
            int value = 0;
            for (int j = 0; j < count; j++)
                value = (value << bits) | index(symbols, input.charAt(i + j));
            if (value > 255)
                throw new IllegalArgumentException("字節數值超出範圍");
            bytes.write(value);
        }
        return decodeUtf8(bytes.toByteArray());
    }

    private static String mixed(String text, boolean encode)
    {
        if (encode)
        {
            StringBuilder result = new StringBuilder();
            for (byte b : text.getBytes(StandardCharsets.UTF_8))
                result.append(FOUR.charAt((b & 255) >> 6)).append(HEXAGRAMS.charAt(b & 63));
            return result.toString();
        }
        String input = text.replaceAll("\\s", "");
        if (input.length() % 2 != 0)
            throw new IllegalArgumentException("編碼長度錯誤");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        for (int i = 0; i < input.length(); i += 2)
            bytes.write((index(FOUR, input.charAt(i)) << 6) | index(HEXAGRAMS, input.charAt(i + 1)));
        return decodeUtf8(bytes.toByteArray());
    }

    private static int index(String symbols, char c)
    {
        int value = symbols.indexOf(c);
        if (value < 0)
            throw new IllegalArgumentException("無效的陰陽符號：" + c);
        return value;
    }

    private static String decodeUtf8(byte[] bytes)
    {
        try
        {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e)
        {
            throw new IllegalArgumentException("無效的 UTF-8 編碼", e);
        }
    }
}
