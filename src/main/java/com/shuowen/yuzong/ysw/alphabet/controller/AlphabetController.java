package com.shuowen.yuzong.ysw.alphabet.controller;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.ysw.alphabet.catalog.AlphabetCatalog;
import com.shuowen.yuzong.ysw.alphabet.service.AlphabetContentService;
import com.shuowen.yuzong.ysw.alphabet.table.AlphabetTable;
import com.shuowen.yuzong.ysw.alphabet.transfer.TransferRegistry;
import com.fasterxml.jackson.databind.JsonNode;
import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.text.UString;
import com.shuowen.yuzong.util.tuple.Twin;
import com.shuowen.yuzong.util.tuple.APIResponse;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/alphabet")
public class AlphabetController
{
    private final AlphabetContentService content;
    private final TransferRegistry registry;

    public AlphabetController(AlphabetContentService content, TransferRegistry registry)
    {
        this.content = content;
        this.registry = registry;
    }

    @GetMapping("/introduce/{code}/{language}")
    public APIResponse<Twin<UString>> introduce(@PathVariable String code, @PathVariable Language language)
    {
        return APIResponse.success(content.introduce(Alphabet.of(code), language));
    }

    @GetMapping("/table/new/{code}/{language}")
    public APIResponse<AlphabetTable> table(@PathVariable String code, @PathVariable Language language)
    {
        return APIResponse.success(content.table(Alphabet.of(code), language));
    }

    @GetMapping("/trans/{code}/{language}")
    public APIResponse<List<TransferRegistry.Operation>> operations(@PathVariable String code, @PathVariable Language language)
    {
        return APIResponse.success(registry.list(Alphabet.of(code), language));
    }

    @PostMapping("/transfer/{code}/{operation}/{language}")
    public APIResponse<String> transfer(@PathVariable String code, @PathVariable String operation,
                                        @PathVariable Language language, @RequestBody JsonNode body)
    {
        return APIResponse.success(registry.convert(Alphabet.of(code), operation, language, body));
    }

    @GetMapping("/catalog/{language}")
    public APIResponse<List<AlphabetCatalog.Group>> catalog(@PathVariable Language language)
    {
        return APIResponse.success(AlphabetCatalog.list(language));
    }
}
