package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import java.util.Map;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class BoPoMoFo2Converter extends MandarinScheme
{
    public BoPoMoFo2Converter()
    {
        super(
            "jr chr shr r tz tsz sz",
            "b p m f d t n l g k h j ch sh j ch sh r tz ts s",
            "a o e ê ai ei au ou an en ang eng er yi/i ya/ia yo/io ye/ie yau/iau you/iou yan/ian yin/in yang/iang ying/ing wu/u wa/ua wo/uo wai/uai wei/uei wan/uan wen/uen wang/uang weng/ung yu/iu yue/iue yuan/iuan yun/iun yung/iung",
            "",
            (tone, syll) ->
            {
                Map<String, String[]> map = Map.of(
                        "a", "a ā á ǎ à".split(" "),
                        "o", "o ō ó ǒ ò".split(" "),
                        "e", "e ē é ě è".split(" "),
                        "i", "i ī í ǐ ì".split(" "),
                        "u", "u ū ú ǔ ù".split(" "),
                        "z", "z z̄ ź ž z̀".split(" "),
                        "r", "r r̄ ŕ ř r̀".split(" ")
                );
                for (String i : "aoeiuzr".split(""))
                    if (syll.contains(i)) return syll.replace(i, map.get(i)[tone]);
                return syll;
            }
        );
    }

    @Override
    public void register(TransferRegistry registry)
    {
        registry.add(Alphabet.BoPoMoFo2, "format", "文字標註讀音", Text.class, List.of(),
                (input, language) -> convert(input.text()));
    }
}
