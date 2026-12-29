package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.util.core.Language;
import java.util.List;
import org.springframework.stereotype.Component;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.linguistics.Mandarin.HanLPinyinTool;
import com.shuowen.yuzong.linguistics.Mandarin.Zhuyin;
import com.shuowen.yuzong.util.tuple.Range;
import java.util.Map;

@Component
public class RomatzyhConverter implements Converter
{
    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.Romatzyh, "format", "漢語文本→轉寫", Text.class, List.of(),
                (input, language) -> format(ScTcText.get(input.text(), Language.SC).toString()));
    }

    private String format(String s)
    {

        // 唯一一个广泛接受的专有名词
        s = s
                .replace("国语罗马字", " [GwoYeu Romatzyh] ")
                .replace("國語羅馬字", " [GwoYeu Romatzyh] ")
                .replace("罗马字", " [Romatzyh] ")
                .replace("羅馬字", " [Romatzyh] ");

        var pys = HanLPinyinTool.textPinyin(s);
        String ans = "";

        for (var idx : Range.of(pys.size()))
        {
            try
            {
                ans += Romatzyh.format(Zhuyin.tryOf(pys.get(idx).getValue()).getValue());
            } catch (Exception e)
            {
                ans += String.format("%s", s.charAt(idx));
            }
        }
        return ans.replace("]  [", " ");
    }
}
