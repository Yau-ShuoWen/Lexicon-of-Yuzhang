package com.shuowen.yuzong.ysw.alphabet.table;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.shuowen.yuzong.util.err.APIException;
import com.shuowen.yuzong.util.tuple.HTTPCode;
import org.springframework.stereotype.Component;
import java.util.HashSet;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import java.util.regex.Pattern;

@Component
public class TableCodec
{
    private static final Pattern SPACE = Pattern.compile("(?U)\\s+");
    private final ObjectMapper json;

    public TableCodec(ObjectMapper json) { this.json = json; }

    public JsonNode read(String raw)
    {
        if (raw == null || raw.isBlank()) return json.createArrayNode();
        try
        {
            JsonNode table = json.readTree(raw);
            if (table.isNull()) return json.createArrayNode();
            normalize(table, true);
            return table;
        }
        catch (com.fasterxml.jackson.core.JsonProcessingException e)
        {
            throw new APIException(HTTPCode.InternalError, "字母表数据无法读取");
        }
    }

    public String write(JsonNode table)
    {
        normalize(table, false);
        return table.toString();
    }

    private void normalize(JsonNode table, boolean legacy)
    {
        array(table, "表格");
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < table.size(); i++)
        {
            String path = "第" + (i + 1) + "区块";
            JsonNode section = table.get(i);
            JsonNode meta = section.path("left");
            if (!legacy)
            {
                fields(section, path, Set.of("left", "right"));
                fields(meta, path + "标题", Set.of("code", "name"));
            }
            text(meta.path("name"), path + "名称");
            String code = text(meta.path("code"), path + "代码").strip();
            if (!legacy && !codes.add(code)) invalid(path + "代码重复");
            ((com.fasterxml.jackson.databind.node.ObjectNode) meta).put("code", code);
            JsonNode rows = array(section.path("right"), path);
            for (int j = 0; j < rows.size(); j++)
            {
                String rowPath = path + "第" + (j + 1) + "行";
                JsonNode row = array(rows.get(j), rowPath);
                for (int k = 0; k < row.size(); k++)
                {
                    String groupPath = rowPath + "第" + (k + 1) + "组";
                    ArrayNode group = array(row.get(k), groupPath);
                    for (int n = 0; n < group.size(); n++)
                    {
                        String cell = groupPath + "第" + (n + 1) + "格";
                        JsonNode value = group.get(n);
                        String content = legacy && value.isObject() ? legacyCell(value, cell) : text(value, cell);
                        content = normalizeCell(content, cell);
                        group.set(n, json.getNodeFactory().textNode(content));
                    }
                }
            }
        }
    }

    // 旧格子用空白分隔。新格子以换行分隔，子项内部的空格保留。
    private String normalizeCell(String content, String path)
    {
        String normalized = content.lines().map(String::strip).filter(line -> !line.isEmpty())
                .collect(Collectors.joining("\n"));
        if (!normalized.contains("\n"))
            normalized = SPACE.matcher(normalized).replaceAll("\n").strip();
        if (normalized.isEmpty() || normalized.startsWith("-\n")) invalid(path + "内容无效");
        String standard = normalized.split("\n", 2)[0];
        if (SPACE.matcher(standard).find()) invalid(path + "主项不能包含空白");
        return normalized;
    }

    private String legacyCell(JsonNode value, String path)
    {
        StringJoiner parts = new StringJoiner("\n");
        parts.add(text(value.path("standard"), path));
        if (value.has("children"))
        {
            for (JsonNode child : array(value.get("children"), path + "子项"))
            {
                if (!child.isTextual()) invalid(path + "子项应为文本");
                if (!child.asText().isBlank()) parts.add(child.asText());
            }
        }
        return parts.toString();
    }

    private void fields(JsonNode node, String path, Set<String> allowed)
    {
        if (!node.isObject()) invalid(path + "应为对象");
        node.fieldNames().forEachRemaining(field -> {
            if (!allowed.contains(field)) invalid(path + "含有未知字段 " + field);
        });
    }

    private ArrayNode array(JsonNode value, String path)
    {
        if (!(value instanceof ArrayNode)) invalid(path + "应为数组");
        return (ArrayNode) value;
    }

    private String text(JsonNode value, String path)
    {
        if (!value.isTextual() || value.asText().isBlank()) invalid(path + "应为非空文本");
        return value.asText();
    }

    private void invalid(String message)
    {
        throw new APIException(HTTPCode.BadRequest, message);
    }
}
