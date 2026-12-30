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
public class TYPinyinConverter extends MandarinScheme
{
    public TYPinyinConverter()
    {
        super(
            "jhih chih shih rih zih cih sih",
            "b p m f d t n l g k h j c s jh ch sh r z c s",
            "a o e e ai ei ao ou an en ang eng er yi/i ya/ia yo/io ye/ie yao/iao you/iou yan/ian yin/in yang/iang ying/ing wu/u wa/ua wo/uo wai/uai wei/uei wan/uan wun/un wang/uang wong/ong yu yue yuan yun yong",
            "",
            (tone, syll) ->
            {
                Map<String, String[]> map = Map.of(
                        "a", "å ā á ǎ à".split(" "),
                        "o", "o̊ ō ó ǒ ò".split(" "),
                        "e", "e̊ ē é ě è".split(" "),
                        "i", "i̊ ī í ǐ ì".split(" "),
                        "u", "ů ū ú ǔ ù".split(" ")
                );
                for (String i : "aoeiuü".split(""))
                    if (syll.contains(i)) return syll.replace(i, map.get(i)[tone]);
                return syll;
            }
        );
    }

    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.TYPinyin, "format", "文字標註讀音", Text.class, List.of(),
                (input, language) -> convert(input.text()));
    }

    @Override
    protected String specialSpelling(HanPinyin pinyin, String onset)
    {
        ShengMu sheng = pinyin.getShengmu();
        JieMu jie = pinyin.getJiemu();
        YunMu yun = pinyin.getYunmu();
        return (jie == JieMu.$ && yun == YunMu.eng &&
                (sheng == ShengMu.$ || sheng == ShengMu.f)) ? onset + "ong" : null;
    }
}
