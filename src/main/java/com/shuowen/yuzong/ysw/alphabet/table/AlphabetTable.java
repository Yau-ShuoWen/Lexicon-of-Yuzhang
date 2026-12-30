package com.shuowen.yuzong.ysw.alphabet.table;

import com.fasterxml.jackson.databind.JsonNode;
import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.text.UString;
import java.util.Arrays;
import java.util.List;
import java.util.stream.StreamSupport;

public record AlphabetTable(List<Grid> table)
{
    public record Grid(UString name, String code, List<Line> line) {}
    public record Line(List<Group> group) {}
    public record Group(List<Item> item) {}
    public record Item(boolean exist, String standard, String id, List<String> children)
    {
        static Item from(String value, String code)
        {
            String[] parts = value.split("\n");
            String standard = parts[0];
            boolean exist = !"-".equals(standard);
            return new Item(exist, standard, exist ? code + "-" + standard : "-",
                    Arrays.asList(parts).subList(1, parts.length));
        }
    }

    public static AlphabetTable from(JsonNode sections, Language language)
    {
        return new AlphabetTable(map(sections, section -> {
            JsonNode meta = section.get("left");
            String code = meta.get("code").asText();
            var name = ScTcText.get(meta.get("name").asText(), language);
            var lines = map(section.get("right"), row ->
                    new Line(map(row, group -> new Group(map(group, cell -> Item.from(cell.asText(), code))))));
            return new Grid(name, code, lines);
        }));
    }

    private static <T> List<T> map(JsonNode array, java.util.function.Function<JsonNode, T> convert)
    {
        return StreamSupport.stream(array.spliterator(), false).map(convert).toList();
    }
}
