package com.shuowen.yuzong.ysw.alphabet.catalog;

import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.text.ScTcText;
import java.util.*;

public final class AlphabetCatalog
{
    public record Group(String left, List<Entry> right) {}
    public record Entry(String name, String example, String url) {}

    public static List<Group> list(Language language)
    {
        Map<String, List<Entry>> groups = new LinkedHashMap<>();
        for (Alphabet item : Alphabet.values())
        {
            groups.computeIfAbsent(item.group, key -> new ArrayList<>()).add(new Entry(
                    ScTcText.get(item.name, language).toString(),
                    ScTcText.get(item.example, language).toString(), item.code));
        }
        return groups.entrySet().stream()
                .map(group -> new Group(ScTcText.get(group.getKey(), language).toString(), group.getValue()))
                .toList();
    }
}
