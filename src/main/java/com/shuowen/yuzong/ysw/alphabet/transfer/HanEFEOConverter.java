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
public class HanEFEOConverter extends MandarinScheme
{
    public HanEFEOConverter()
    {
        super(
            "tche tch'e che je tseu ts'eu sseu",
            "p p' m f t t' n l k k' h k k' h tch tch' ch j ts ts' s",
            "a o ngo/ö e ngai/ai ei ngao/ao ngeou/eou ngan/an ngen/en ngang/ang ngeng/eng eul yi/i ya/ia yo/io ye/ie yao/iao yeou/ieou yen/ien yin/in yang/iang ying/ing wou/ou wa/oua wo/ouo wai/ouai wei/ouei wan/ouan wen/ouen wang/ouang weng/ong yu/iu yue/iue yuan/iuan yun/iun yong/iong",
            "", null
        );
    }

    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.HanEFEO, "format", "漢語文本→轉寫", Text.class, List.of(),
                (input, language) -> convert(input.text()));
    }

    @Override
    protected String specialSpelling(HanPinyin pinyin, String onset)
    {
        ShengMu sheng = pinyin.getShengmu();
        JieMu jie = pinyin.getJiemu();
        YunMu yun = pinyin.getYunmu();
        if (jie == JieMu.u && yun == YunMu.o &&
                (sheng == ShengMu.c || sheng == ShengMu.d || sheng == ShengMu.n ||
                        sheng == ShengMu.r || sheng == ShengMu.s || sheng == ShengMu.t || sheng == ShengMu.z))
            return onset + "o";
        if (sheng == ShengMu.l && jie == JieMu.i && (yun == YunMu.a || yun == YunMu.ang))
            return "le" + (yun == YunMu.a ? "a" : "ang");
        if (sheng == ShengMu.l && jie == JieMu.u && yun == YunMu.en) return "loun";
        if (sheng == ShengMu.m && jie == JieMu.i && yun == YunMu.an) return "mian";
        if (sheng == ShengMu.n && jie == JieMu.ü && yun == YunMu.ê) return "nio";
        if (sheng == ShengMu.s && jie == JieMu.$ && (yun == YunMu.en || yun == YunMu.eng))
            return "së" + (yun == YunMu.en ? "n" : "ng");
        return null;
    }
}
