package com.shuowen.yuzong.util.text;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** 词典直接维护的字形分类覆盖；未列字形仍使用原始简繁字表。 */
public final class DictionaryCharacterForms
{
    public record Entry(String source, ScTcCharacterConverter.Forms forms) {}

    private static final Map<String, Entry> ENTRIES = load();

    private DictionaryCharacterForms() {}

    public static Entry find(String character)
    {
        return ENTRIES.get(character);
    }

    public static String normalizedVariant(String character)
    {
        Entry entry = find(character);
        if (entry == null || !entry.forms().variants().contains(UChar.of(character))) return null;
        String target = entry.forms().traditional().get(0).toString();
        return target.equals(character) ? null : target;
    }

    private static Map<String, Entry> load()
    {
        Map<String, Entry> original = new LinkedHashMap<>();
        try (var stream = DictionaryCharacterForms.class.getResourceAsStream("/text/sctc/dictionary-character-rules.tsv"))
        {
            if (stream == null) throw new IllegalStateException("缺少词典单字分类规则");
            try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8)))
            {
                for (String line : reader.lines().toList())
                {
                    if (line.isBlank() || line.startsWith("#")) continue;
                    String[] cells = line.split("\\t", -1);
                    if (cells.length != 4 || !single(cells[0]))
                        throw new IllegalStateException("已审核字表格式错误：" + line);
                    var forms = new ScTcCharacterConverter.Forms(chars(cells[1]), chars(cells[2]), chars(cells[3]));
                    if (forms.simplified().isEmpty() || forms.traditional().isEmpty()
                            || original.putIfAbsent(cells[0], new Entry(cells[0], forms)) != null)
                        throw new IllegalStateException("已审核字表重复或缺少简繁：" + line);
                }
            }
        }
        catch (IOException e) { throw new UncheckedIOException(e); }

        Map<String, List<Entry>> candidates = new HashMap<>();
        for (Entry entry : original.values())
        {
            var shapes = new LinkedHashSet<String>();
            shapes.add(entry.source());
            entry.forms().simplified().forEach(ch -> shapes.add(ch.toString()));
            entry.forms().traditional().forEach(ch -> shapes.add(ch.toString()));
            entry.forms().variants().forEach(ch -> shapes.add(ch.toString()));
            for (String shape : shapes)
                candidates.computeIfAbsent(shape, ignored -> new ArrayList<>()).add(entry);
        }

        Map<String, Entry> result = new LinkedHashMap<>(original);
        candidates.forEach((shape, matches) -> {
            if (result.containsKey(shape)) return;
            ScTcCharacterConverter.Forms first = matches.get(0).forms();
            if (matches.stream().allMatch(entry -> entry.forms().equals(first))) result.put(shape, matches.get(0));
        });
        return Map.copyOf(result);
    }

    private static boolean single(String text)
    {
        return text.codePointCount(0, text.length()) == 1;
    }

    private static List<UChar> chars(String text)
    {
        if (text.isEmpty()) return List.of();
        List<UChar> result = new ArrayList<>();
        for (String value : text.split("、", -1))
        {
            if (!single(value)) throw new IllegalStateException("已审核字表存在非单字：" + text);
            result.add(UChar.of(value));
        }
        return List.copyOf(result);
    }
}
