package com.shuowen.yuzong.ysw.data.domain.alphabet;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.ext.list.ListTool;
import com.shuowen.yuzong.util.ext.other.ObjectTool;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.text.UString;
import com.shuowen.yuzong.util.tuple.Pair;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.shuowen.yuzong.util.json.JsonTool.readJson;

@Data
public class AlphabetTable
{
    // 一个格子
    @Data
    static class Item
    {
        final boolean exist;    // 是否存在
        final String standard;  // 标准拼音
        final String id;        // 调用地址 initial-b（声母b） last-ang（韵母ang）
        final List<String> children;
        final String description;

        private Item(JsonNode data, String code, Language language)
        {
            // 兼容旧版的字符串格子，包含子项或说明的格子使用对象。
            this.standard = data.isTextual() ? data.asText() : data.path("standard").asText();
            this.exist = !"-".equals(standard);
            this.id = exist ? code + "-" + standard : "-";

            List<String> childTitles = new ArrayList<>();
            for (JsonNode child : data.path("children"))
                childTitles.add(child.asText());
            this.children = List.copyOf(childTitles);
            this.description = data.path("description").path(language.isSimplified() ? "sc" : "tc").asText("");
        }
    }

    // 一组里有最多四个格子，用于最小宽度的换行
    // 需要完整显示，如果剩余控件不够，就整个换行
    @Data
    static class Group
    {
        final List<Item> item = new ArrayList<>();

        public Group(List<JsonNode> standards, String code, Language language)
        {
            int size = ObjectTool.assertEqual(standards.size());
            for (int i = 0; i < size; i++)
                item.add(new Item(standards.get(i), code, language));
        }
    }

    // 一“行”，如果空间不够根据Group会换行，但是一个Line必定换行
    @Data
    static class Line
    {
        final List<Group> group = new ArrayList<>();


        public Line(List<List<JsonNode>> data, String code, Language language)
        {
            for (var standard : data)
                group.add(new Group(standard, code, language));
        }
    }

    // 一个区域，换栏
    @Data
    static class Grid
    {
        UString name;     // 区域名称，如：声母，韵母
        String code;
        List<Line> line;

        public Grid(Pair<Map<String, String>, List<List<List<JsonNode>>>> data, Language l)
        {
            var gridData = data.getLeft();
            name = ScTcText.get(gridData.get("name"),l);
            code = gridData.get("code");
            line = ListTool.mapping(data.getRight(), i -> new Line(i, code, l));
        }
    }

    private final List<Grid> table;

    public AlphabetTable(String json, Language l)
    {
        if (json == null || json.isBlank())
        {
            table = List.of();
            return;
        }
        var data = readJson(json, new TypeReference<List<Pair<Map<String, String>, List<List<List<JsonNode>>>>>>() {});
        table = data == null ? List.of() : ListTool.mapping(data, i -> new Grid(i, l));
    }
}
