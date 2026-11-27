package com.shuowen.yuzong.reference.tsv;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReferenceTsvDiffService
{
    private static final List<String> COLUMNS = List.of("本词", "国际音标", "方言拼音", "汉语拼音", "词汇属性",
            "对应官话词", "官话拼音", "词频", "同义词", "新旧标记");
    private static final List<String> TYPES = List.of("unchanged", "modified", "added", "removed");
    private final ReferenceTsvService tsvService;

    public DiffPage compare(String fromId, String toId, String type, String query, int page, int size) throws IOException
    {
        if (fromId.equals(toId)) throw new IllegalArgumentException("请选择两个不同版本");
        if (!type.equals("changes") && !type.equals("all") && !TYPES.contains(type))
            throw new IllegalArgumentException("差异类型无效");
        if (page < 1 || size < 1 || size > 100) throw new IllegalArgumentException("分页参数无效");
        List<ReferenceTsvService.Row> before = tsvService.readAllRows(fromId);
        List<ReferenceTsvService.Row> after = tsvService.readAllRows(toId);
        List<DiffItem> items = build(before, after);
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String category : TYPES) counts.put(category, 0);
        for (DiffItem item : items) counts.merge(item.type(), 1, Integer::sum);

        String term = query == null ? "" : query.trim();
        List<DiffItem> filtered = items.stream()
                .filter(item -> type.equals("all") || type.equals("changes") && !item.type().equals("unchanged")
                        || item.type().equals(type))
                .filter(item -> term.isEmpty() || contains(item, term))
                .toList();
        long start = (long) (page - 1) * size;
        int from = (int) Math.min(start, filtered.size());
        int to = (int) Math.min(start + size, filtered.size());
        return new DiffPage(COLUMNS, counts, filtered.subList(from, to), filtered.size(), page, size);
    }

    private List<DiffItem> build(List<ReferenceTsvService.Row> before, List<ReferenceTsvService.Row> after)
    {
        List<DiffItem> items = new ArrayList<>();
        Map<String, List<ReferenceTsvService.Row>> oldWords = groupedByWord(before);
        Map<String, List<ReferenceTsvService.Row>> newWords = groupedByWord(after);
        var words = new LinkedHashSet<>(oldWords.keySet());
        words.addAll(newWords.keySet());
        for (String word : words)
        {
            List<ReferenceTsvService.Row> oldRows = oldWords.getOrDefault(word, List.of());
            List<ReferenceTsvService.Row> newRows = newWords.getOrDefault(word, List.of());
            String type = oldRows.isEmpty() ? "added" : newRows.isEmpty() ? "removed"
                    : sameRows(oldRows, newRows) ? "unchanged" : "modified";
            items.add(new DiffItem(type, oldRows, newRows, changedColumns(oldRows, newRows)));
        }
        return items;
    }

    private static Map<String, List<ReferenceTsvService.Row>> groupedByWord(List<ReferenceTsvService.Row> rows)
    {
        Map<String, List<ReferenceTsvService.Row>> groups = new LinkedHashMap<>();
        for (var row : rows)
            groups.computeIfAbsent(row.values()[0], ignored -> new ArrayList<>()).add(row);
        return groups;
    }

    private static boolean sameRows(List<ReferenceTsvService.Row> before, List<ReferenceTsvService.Row> after)
    {
        if (before.size() != after.size()) return false;
        Map<List<String>, Integer> counts = new LinkedHashMap<>();
        for (var row : before) counts.merge(Arrays.asList(row.values()), 1, Integer::sum);
        for (var row : after) counts.merge(Arrays.asList(row.values()), -1, Integer::sum);
        return counts.values().stream().allMatch(count -> count == 0);
    }

    private static List<String> changedColumns(List<ReferenceTsvService.Row> before, List<ReferenceTsvService.Row> after)
    {
        List<String> changed = new ArrayList<>();
        for (int i = 0; i < COLUMNS.size(); i++)
        {
            final int column = i;
            List<String> oldValues = before.stream().map(row -> row.values()[column]).sorted().toList();
            List<String> newValues = after.stream().map(row -> row.values()[column]).sorted().toList();
            if (!oldValues.equals(newValues)) changed.add(COLUMNS.get(i));
        }
        if (changed.isEmpty() && !sameRows(before, after))
        {
            List<ReferenceTsvService.Row> oldSorted = before.stream()
                    .sorted((a, b) -> Arrays.toString(a.values()).compareTo(Arrays.toString(b.values()))).toList();
            List<ReferenceTsvService.Row> newSorted = after.stream()
                    .sorted((a, b) -> Arrays.toString(a.values()).compareTo(Arrays.toString(b.values()))).toList();
            for (int row = 0; row < Math.min(oldSorted.size(), newSorted.size()); row++)
                for (int column = 1; column < COLUMNS.size(); column++)
                    if (!oldSorted.get(row).values()[column].equals(newSorted.get(row).values()[column])
                            && !changed.contains(COLUMNS.get(column))) changed.add(COLUMNS.get(column));
        }
        return changed;
    }

    private static boolean contains(DiffItem item, String term)
    {
        for (var row : item.before()) for (String value : row.values()) if (value.contains(term)) return true;
        for (var row : item.after()) for (String value : row.values()) if (value.contains(term)) return true;
        return false;
    }

    public record DiffItem(String type, List<ReferenceTsvService.Row> before,
                           List<ReferenceTsvService.Row> after, List<String> changedColumns) {}
    public record DiffPage(List<String> columns, Map<String, Integer> counts,
                           List<DiffItem> items, int total, int page, int size) {}
}
