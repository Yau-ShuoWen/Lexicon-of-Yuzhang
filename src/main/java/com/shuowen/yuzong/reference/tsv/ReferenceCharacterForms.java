package com.shuowen.yuzong.reference.tsv;

import com.shuowen.yuzong.util.text.ScTcCharacterConverter;
import com.shuowen.yuzong.util.text.UChar;
import com.shuowen.yuzong.util.text.DictionaryVariants;
import com.shuowen.yuzong.util.text.DictionaryCharacterForms;

import java.util.List;

/** 导入字表的试点规则；原始简繁资料不在此改写。 */
final class ReferenceCharacterForms
{
    private ReferenceCharacterForms() {}

    static String normalize(String character)
    {
        return DictionaryVariants.normalizeQuery(character);
    }

    static ScTcCharacterConverter.Forms lookup(String character)
    {
        String normalized = normalize(character);
        var reviewed = DictionaryCharacterForms.find(normalized);
        if (reviewed != null) return reviewed.forms();
        String simplified = DictionaryVariants.primarySimplified(normalized);
        if (simplified == null)
        {
            var raw = ScTcCharacterConverter.lookup(normalized);
            if (raw.traditional().size() == 1)
                simplified = DictionaryVariants.primarySimplified(raw.traditional().get(0).toString());
        }
        if (simplified != null)
        {
            String traditional = ScTcCharacterConverter.lookup(simplified).traditional().get(0).toString();
            return new ScTcCharacterConverter.Forms(List.of(UChar.of(simplified)),
                    List.of(UChar.of(traditional)), List.of());
        }
        return ScTcCharacterConverter.lookup(normalized);
    }
}
