package com.shuowen.yuzong.reference.tsv;

import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class ReferenceWordTsvDisplay
{
    private final Map<String, String> dialectSyllables = new HashMap<>();
    private final Map<String, String> mandarinSyllables = new HashMap<>();

    DisplayRow row(ReferenceTsvService.Row row)
    {
        String[] values = row.values();
        return new DisplayRow(row.line(), values, format(values[2], true),
                format(values[3], false), format(values[6], false));
    }

    private String format(String value, boolean dialect)
    {
        if (value.isBlank()) return "";
        String[] syllables = value.trim().split("\\s+");
        Map<String, String> cache = dialect ? dialectSyllables : mandarinSyllables;
        for (int i = 0; i < syllables.length; i++)
        {
            String syllable = syllables[i];
            syllables[i] = cache.computeIfAbsent(syllable, dialect
                    ? ReferenceTsvClassificationService::displayDialect
                    : ReferenceWordTsvDisplay::displayMandarin);
        }
        return String.join(" ", syllables);
    }

    private static String displayMandarin(String syllable)
    {
        try
        {
            return HanPinyin.of(syllable).getRead().toHandleString();
        }
        catch (RuntimeException ignored)
        {
            return syllable;
        }
    }

    record DisplayRow(int line, String[] values, String dialectDisplay,
                      String mandarinDisplay, String officialMandarinDisplay) {}

    record Page(List<String> columns, List<DisplayRow> rows, int total, int page, int size) {}

    record DiffItem(String type, List<DisplayRow> before, List<DisplayRow> after,
                    List<String> changedColumns) {}

    record DiffPage(List<String> columns, Map<String, Integer> counts,
                    List<DiffItem> items, int total, int page, int size) {}

    Page page(ReferenceTsvService.Page page)
    {
        return new Page(page.columns(), page.rows().stream().map(this::row).toList(),
                page.total(), page.page(), page.size());
    }

    DiffPage diff(ReferenceTsvDiffService.DiffPage page)
    {
        List<DiffItem> items = page.items().stream().map(item -> new DiffItem(item.type(),
                item.before().stream().map(this::row).toList(), item.after().stream().map(this::row).toList(),
                item.changedColumns())).toList();
        return new DiffPage(page.columns(), page.counts(), items, page.total(), page.page(), page.size());
    }
}
