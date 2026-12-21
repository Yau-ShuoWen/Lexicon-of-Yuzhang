package com.shuowen.yuzong.ysw.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.json.JsonTool;
import com.shuowen.yuzong.util.ext.list.ListTool;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.text.UString;
import com.shuowen.yuzong.util.tuple.Pair;
import com.shuowen.yuzong.util.tuple.Twin;
import com.shuowen.yuzong.util.tuple.APIResponse;
import com.shuowen.yuzong.ysw.data.domain.AlphabetTransfer;
import com.shuowen.yuzong.ysw.data.domain.alphabet.AlphabetTable;
import com.shuowen.yuzong.ysw.data.mapper.AlphabetMapper;
import com.shuowen.yuzong.ysw.linguistic.Alphabet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping ("/api/alphabet/")
public class AlphabetController
{
    @Autowired
    AlphabetMapper m;

    @GetMapping ("/introduce/{a}/{l}")
    public APIResponse<Twin<UString>> getIntroduce(@PathVariable Alphabet a, @PathVariable Language l)
    {
        String customTitle = m.getCustomTitle(a.getCode());
        var title = customTitle == null ? a.getName().get(l) : ScTcText.get(customTitle, l);
        String introduce = m.getIntroduce(a.getCode());
        return APIResponse.success(Twin.of(title, ScTcText.get(introduce == null ? "" : introduce, l)));
    }

    @GetMapping ("/table/new/{a}/{l}")
    public APIResponse<AlphabetTable> getTheTable(@PathVariable Alphabet a, @PathVariable Language l)
    {
        return APIResponse.success(new AlphabetTable(m.getPinyinTable(a.getCode()), l));
    }

    @GetMapping ("/trans/{a}/{l}")
    public APIResponse<List<Pair<UString, String>>> getTrans(@PathVariable Alphabet a, @PathVariable Language l)
    {
        return APIResponse.success(a.getTrans(l));
    }

    @GetMapping ("/transfer/{alphabet}/{l}")
    public APIResponse<String> transfer(@PathVariable Alphabet alphabet, @PathVariable Language l,
                           @RequestParam String funName, @RequestParam String s,
                           @RequestParam(defaultValue = "false") boolean tone,
                           @RequestParam(defaultValue = "true") boolean segment,
                           @RequestParam(defaultValue = "false") boolean omitTone
    )
    {
        return APIResponse.success(AlphabetTransfer.format(alphabet, l, funName, s, tone, segment, omitTone));
    }

    @GetMapping ("/catalog/{l}")
    public APIResponse<List<Pair<String, List<Map<String, String>>>>> getCatalog(@PathVariable Language l)
    {
        List<Pair<String, List<Map<String, String>>>> list =
                JsonTool.readJson(m.getPinyinTable("alphabet-catalog"), new TypeReference<>() {});

        var braille = Alphabet.NationalBraille;
        if (list.stream().noneMatch(group -> group.getRight().stream()
                .anyMatch(item -> braille.getCode().equals(item.get("url")))))
        {
            list.stream().filter(group -> group.getRight().stream()
                    .anyMatch(item -> Alphabet.PinYin.getCode().equals(item.get("url"))))
                    .findFirst().ifPresent(group -> group.getRight().add(Map.of(
                            "name", braille.getName().getTc().toString(),
                            "example", "⠃⠮⠄⠛⠡⠁",
                            "url", braille.getCode())));
        }

        return APIResponse.success(ListTool.mapping(list, i ->
        {
            var left = ScTcText.get(i.getLeft(), l);
            var right = ListTool.mapping(i.getRight(), item ->
                    Map.of(
                            "name", ScTcText.get(item.get("name"), l).toString(),
                            "example", ScTcText.get(item.get("example"), l).toString(),
                            "url", item.get("url")
                    )
            );
            return Pair.of(left.toString(), right);
        }));
    }
}
