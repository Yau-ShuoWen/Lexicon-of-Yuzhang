package com.shuowen.yuzong.ysw.alphabet.service;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.ysw.alphabet.dao.AlphabetMapper;
import com.shuowen.yuzong.ysw.alphabet.table.AlphabetTable;
import com.shuowen.yuzong.ysw.alphabet.table.TableCodec;
import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.text.UString;
import com.shuowen.yuzong.util.tuple.Twin;
import org.springframework.stereotype.Service;

@Service
public class AlphabetContentService
{
    private final AlphabetMapper mapper;
    private final TableCodec tables;

    public AlphabetContentService(AlphabetMapper mapper, TableCodec tables)
    {
        this.mapper = mapper;
        this.tables = tables;
    }

    public Twin<UString> introduce(Alphabet entry, Language language)
    {
        String content = mapper.getIntroduce(entry.code);
        return Twin.of(ScTcText.get(entry.name, language), ScTcText.get(content == null ? "" : content, language));
    }

    public AlphabetTable table(Alphabet entry, Language language)
    {
        return AlphabetTable.from(tables.read(mapper.getPinyinTable(entry.code)), language);
    }
}
