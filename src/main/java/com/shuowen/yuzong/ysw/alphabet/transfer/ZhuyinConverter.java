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
public class ZhuyinConverter implements Converter
{
    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.BoPoMoFo, "format", "文字標註讀音", Text.class, List.of(),
                (input, language) -> format(ScTcText.get(input.text(), Language.SC).toString()));
    }

    private String format(String s)
    {

        var pys = HanLPinyinTool.textPinyin(s);
        String ans = "";
        for (var idx : Range.of(pys.size()))
        {
            try
            {
                ans += String.format(" %s ", Zhuyin.tryOf(pys.get(idx).getValue()).getValue().toString());
            } catch (Exception e)
            {
                ans += String.format("%s", s.charAt(idx));
            }
        }
        return ans;
    }
}
