package com.shuowen.yuzong.util.text;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 词典自己的异体字入口，与原始简繁资料分开。 */
public final class DictionaryVariants
{
    public record Entry(String traditional, String simplified) {}

    private static final Map<String, Entry> ENTRIES = load();

    private DictionaryVariants() {}

    public static Entry entry(String character)
    {
        return ENTRIES.get(character);
    }

    public static String normalizeQuery(String query)
    {
        StringBuilder result = new StringBuilder();
        query.codePoints().forEach(cp -> {
            String character = new String(Character.toChars(cp));
            Entry entry = ENTRIES.get(character);
            String target = entry == null ? DictionaryCharacterForms.normalizedVariant(character) : entry.traditional();
            result.append(target == null ? character : target);
        });
        return result.toString();
    }

    public static List<String> searchForms(String character)
    {
        Entry entry = ENTRIES.get(character);
        if (entry != null) return List.of(character, entry.traditional(), entry.simplified());
        return List.of(character);
    }

    public static String primarySimplified(String traditional)
    {
        for (Entry entry : ENTRIES.values())
            if (entry.traditional().equals(traditional)) return entry.simplified();
        return null;
    }

    private static Map<String, Entry> load()
    {
        Map<String, Entry> result = new LinkedHashMap<>();
        try (var input = DictionaryVariants.class.getResourceAsStream("/text/sctc/dictionary-variants.txt"))
        {
            if (input == null) throw new IllegalStateException("缺少词典异体字表");
            try (var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8)))
            {
                for (String line : reader.lines().toList())
                {
                    if (line.isBlank() || line.startsWith("#")) continue;
                    String[] fields = line.split("\\t", -1);
                    if (fields.length != 3 || fields[0].codePointCount(0, fields[0].length()) != 1
                            || fields[1].codePointCount(0, fields[1].length()) != 1
                            || fields[2].codePointCount(0, fields[2].length()) != 1
                            || result.putIfAbsent(fields[0], new Entry(fields[1], fields[2])) != null)
                        throw new IllegalStateException("词典异体字表格式错误：" + line);
                }
            }
        }
        catch (java.io.IOException e)
        {
            throw new java.io.UncheckedIOException(e);
        }
        return Map.copyOf(result);
    }
}
