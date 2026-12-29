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
public class HanGermanConverter extends MandarinScheme
{
    public HanGermanConverter()
    {
        super(
            "dschï tschï schï jï dsï tsï sï",
            "b p m f d t n l g k h dj tj hs dsch tsch sch j ds ts s",
            "a o o/ö ä ai e au ou an ën ang ëng örl i ya/ia yo/io yä/iä yau/iau yu/iu yän/iän yin/in yang/iang ying/ing wu/u wa/ua wo/o wai/uai we/ui wan/uan wën/un wang/uang wëng/ung yü/ü yüä/üä yüan/üan yün/ün yung/iung",
            "", null
        );
    }

    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.HanGerman, "format", "漢語文本→轉寫", Text.class, List.of(),
                (input, language) -> convert(input.text()));
    }

    @Override
    protected String specialSpelling(HanPinyin pinyin, String onset)
    {
        ShengMu sheng = pinyin.getShengmu();
        JieMu jie = pinyin.getJiemu();
        YunMu yun = pinyin.getYunmu();
        if (jie == JieMu.u && yun == YunMu.o &&
                (sheng == ShengMu.g || sheng == ShengMu.h || sheng == ShengMu.k))
            return onset + "uo";
        if (jie == JieMu.u && yun == YunMu.ei &&
                (sheng == ShengMu.k || sheng == ShengMu.z)) return onset + "ue";
        if (sheng == ShengMu.h && jie == JieMu.$ && yun == YunMu.e) return "ho";
        if (sheng == ShengMu.l && jie == JieMu.i && yun == YunMu.ou) return "liou";
        if (sheng == ShengMu.l && jie == JieMu.ü && yun == YunMu.an) return "lüän";
        if (sheng == ShengMu.d && jie == JieMu.i && yun == YunMu.ang) return "diäng";
        if (sheng == ShengMu.sh && jie == JieMu.$ && yun == YunMu.ei) return "schei";
        if (sheng == ShengMu.x && jie == JieMu.i && yun == YunMu.ao) return "hsiao";
        if (sheng == ShengMu.k && jie == JieMu.u && yun == YunMu.$) return "gu";
        return null;
    }
}
