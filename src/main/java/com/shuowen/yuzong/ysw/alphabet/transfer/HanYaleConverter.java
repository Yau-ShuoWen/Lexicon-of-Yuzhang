package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.JieMu;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.ShengMu;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.YunMu;
import java.util.Map;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class HanYaleConverter extends MandarinScheme
{
    public HanYaleConverter()
    {
        super(
            "jr chr shr r dz tsz sz",
            "b p m f d t n l g k h j ch s j ch sh r dz ts s",
            "a o/wo e e ai ei au ou an en ang eng er yi/i ya yo ye yau you yan yin/in yang ying/ing wu/u wa wo wai wei wan wen/wun wang weng/ung yu ywe ywan yun yung",
            "", null
        );
    }

    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.HanYale, "format", "漢語文本→轉寫", Text.class, List.of(),
                (input, language) -> convert(input.text()));
    }

    @Override
    protected String specialSpelling(HanPinyin pinyin, String onset)
    {
        ShengMu sheng = pinyin.getShengmu();
        JieMu jie = pinyin.getJiemu();
        YunMu yun = pinyin.getYunmu();
        if (sheng == ShengMu.l && jie == JieMu.$ && yun == YunMu.o) return "lo";
        if (sheng == ShengMu.x && jie == JieMu.i &&
                (yun == YunMu.$ || yun == YunMu.en || yun == YunMu.eng))
            return "sy" + (yun == YunMu.$ ? "i" : yun == YunMu.en ? "in" : "ing");
        return null;
    }
}
