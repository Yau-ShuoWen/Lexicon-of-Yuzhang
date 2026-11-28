package com.shuowen.yuzong.dict.controller.edit;

import com.shuowen.yuzong.dict.data.domain.Reference.DictCode;
import com.shuowen.yuzong.dict.pinyin.data.PinyinConfig;
import com.shuowen.yuzong.util.core.Dialect;
import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.text.*;
import com.shuowen.yuzong.util.tuple.APIResponse;
import com.shuowen.yuzong.util.tuple.Maybe;
import com.shuowen.yuzong.util.tuple.Pair;
import com.shuowen.yuzong.util.tuple.Trio;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping ("/api/proofread")
public class ProofreadController
{
    /** 例句逐字注音使用与词条一致的读音展示形式；脏数据保留原值。 */
    @PostMapping ("/display-pinyin/{d}")
    public APIResponse<List<String>> displayPinyin(@PathVariable Dialect d, @RequestBody List<String> pinyins)
    {
        if (pinyins.size() > 500) throw new IllegalArgumentException("一次最多转换500个读音");
        return APIResponse.success(pinyins.stream().map(raw -> {
            try { return d.checkAndCreatePinyin(raw).toRPinyin().toHandleString(); }
            catch (RuntimeException ignored) { return raw; }
        }).toList());
    }

    @PostMapping ("sc-tc-translate/{d}")
    public APIResponse<ScTcText> translate(
            @PathVariable Dialect d,
            @RequestBody Trio<UString> text
    )
    {
        return APIResponse.success(ProofreadTool.retainContextTranslate(
                text.getLeft(), text.getMiddle(), text.getRight(), d)
        );
    }

    @PostMapping ("/check/{l}/{d}")
    public APIResponse<Pair<Boolean, UString>> check(@PathVariable Dialect d, @PathVariable Language l,
                                                     @RequestParam (required = false) DictCode dict,
                                                     @RequestParam UString text
    )
    {
        var str = RichTextUtil.format(text, new PinyinConfig(l, d), true, Maybe.uncertain(dict), false);
        return APIResponse.success(Pair.of(RichTextUtil.checkWarning(str), str));
    }

    @PostMapping ("/translate")
    public APIResponse<String> translate(@RequestParam String from, @RequestParam String to, @RequestBody String text)
    {
        return APIResponse.success(Translate.handle(text, from, to));
    }

    @PostMapping ("/sc-tc-machine/{d}")
    public APIResponse<String> translateScTc(@PathVariable Dialect d, @RequestParam String from, @RequestBody String text)
    {
        return APIResponse.success(from.equals("sc") ?
                Translate.handle(text, "sc", "tc") :
                Translate.toSc(text, d)
        );
    }
}
