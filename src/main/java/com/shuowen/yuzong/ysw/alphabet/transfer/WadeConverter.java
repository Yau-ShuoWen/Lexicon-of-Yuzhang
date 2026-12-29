package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.JieMu;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.ShengMu;
import com.shuowen.yuzong.linguistics.Mandarin.HanPinyin.YunMu;
import com.shuowen.yuzong.linguistics.util.PinyinCommon;
import java.util.Map;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class WadeConverter extends MandarinScheme
{
    public WadeConverter()
    {
        super(
            "chih chʻih shih jih tzŭ tzʻŭ ssŭ",
            "p pʻ m f t tʻ n l k kʻ h ch chʻ hs ch chʻ sh j ts tsʻ s",
            "a o ê eh ai ei ao ou an ên ang êng êrh i ya/ia yo/io yeh/ieh yao/iao yu/iu yen/ien yin/in yang/iang ying/ing wu/u wa/ua wo/uo wai/uai wei/ui wan/uan wên/un wang/uang wêng/ung yü/ü yüeh/üeh yüan/üan yün/ün yung/iung",
            "ge->go ke->ko he->ho duo->do tuo->to nuo->no luo->lo zhuo->zho chuo->cho ruo->ro zuo->zo cuo->co suo->so",
            (tone, syll) -> syll + PinyinCommon.toSuperScript(tone)
        );
    }

    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.Wade, "format", "漢語文本→轉寫", Text.class, List.of(),
                (input, language) -> convert(input.text()));
    }

    @Override
    protected String specialSpelling(HanPinyin pinyin, String onset)
    {
        ShengMu sheng = pinyin.getShengmu();
        JieMu jie = pinyin.getJiemu();
        YunMu yun = pinyin.getYunmu();
        return (jie == JieMu.u && yun == YunMu.ei &&
                (sheng == ShengMu.g || sheng == ShengMu.k)) ? onset + "uei" : null;
    }
}
