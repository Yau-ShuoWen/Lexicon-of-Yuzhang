package com.shuowen.yuzong.dict.controller.search;

import com.shuowen.yuzong.dict.ciyu.CiyuMapper;
import com.shuowen.yuzong.dict.ciyu.CiyuService;
import com.shuowen.yuzong.dict.data.dto.SearchResult;
import com.shuowen.yuzong.dict.hanzi.domain.HanziGroup;
import com.shuowen.yuzong.dict.hanzi.mapper.HanziMapper;
import com.shuowen.yuzong.dict.hanzi.model.HanziEntity;
import com.shuowen.yuzong.util.core.Dialect;
import com.shuowen.yuzong.util.core.Language;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class RandomSearchService
{
    private final HanziMapper hanziMapper;
    private final CiyuMapper ciyuMapper;
    private final CiyuService ciyuService;
    private final Map<Dialect, List<HanziEntity>> hanziCandidates = new ConcurrentHashMap<>();
    private final Map<Dialect, WordCandidates> wordCandidates = new ConcurrentHashMap<>();

    public RandomSearchService(HanziMapper hanziMapper, CiyuMapper ciyuMapper, CiyuService ciyuService)
    {
        this.hanziMapper = hanziMapper;
        this.ciyuMapper = ciyuMapper;
        this.ciyuService = ciyuService;
    }

    public List<SearchResult> draw(Language language, Dialect dialect)
    {
        List<SearchResult> result = new ArrayList<>();
        Map<String, Boolean> characters = new HashMap<>();
        for (HanziEntity entity : hanziCandidates.computeIfAbsent(dialect,
                d -> List.copyOf(hanziMapper.getRandomCandidates(d.toString()))))
        {
            String text = language == Language.SC ? entity.getSc() : entity.getTc();
            characters.merge(text, entity.getSpecial() == 1, Boolean::logicalOr);
        }
        List<String> normalHanzi = new ArrayList<>();
        List<String> specialHanzi = new ArrayList<>();
        characters.forEach((text, special) -> (special ? specialHanzi : normalHanzi).add(text));

        boolean extraSpecial = ThreadLocalRandom.current().nextBoolean();
        List<String> chosenHanzi = choose(normalHanzi, specialHanzi, extraSpecial ? 1 : 2,
                extraSpecial ? 2 : 1);
        for (String text : chosenHanzi)
        {
            List<HanziGroup> groups = HanziGroup.listOf(
                    hanziMapper.findHanziByScOrTc(text, language.toString(), dialect.toString()), language, dialect);
            for (HanziGroup group : groups)
            {
                if (!group.getHanzi().toString().equals(text)) continue;
                SearchResult item = new SearchResult();
                item.setTitle(group.getHanzi());
                item.setExplain(group.getPinyin());
                item.setSpecial(group.isSpecial());
                item.setTag("hanzi");
                item.setInfo(Map.of("query", group.getHanzi()));
                result.add(item);
            }
        }

        WordCandidates words = wordCandidates.computeIfAbsent(dialect, d -> new WordCandidates(
                List.copyOf(ciyuMapper.getNormalWordIds(d.toString())),
                List.copyOf(ciyuMapper.getSpecialWordIds(d.toString()))));
        for (Integer id : choose(words.normal(), words.special(), 2, 2))
            result.addAll(ciyuService.getCiyuRandom(id, language, dialect));
        return result;
    }

    private static <T> List<T> choose(List<T> normal, List<T> special, int normalCount, int specialCount)
    {
        List<T> normalCopy = new ArrayList<>(normal);
        List<T> specialCopy = new ArrayList<>(special);
        Collections.shuffle(normalCopy);
        Collections.shuffle(specialCopy);
        Set<T> chosen = new HashSet<>();
        List<T> result = new ArrayList<>();
        add(result, chosen, normalCopy, normalCount);
        add(result, chosen, specialCopy, specialCount);
        int missing = normalCount + specialCount - result.size();
        add(result, chosen, normalCopy, missing);
        missing = normalCount + specialCount - result.size();
        add(result, chosen, specialCopy, missing);
        Collections.shuffle(result);
        return result;
    }

    private static <T> void add(List<T> result, Set<T> chosen, List<T> candidates, int limit)
    {
        int added = 0;
        for (T candidate : candidates)
        {
            if (added >= limit) return;
            if (chosen.add(candidate))
            {
                result.add(candidate);
                added++;
            }
        }
    }

    private record WordCandidates(List<Integer> normal, List<Integer> special) {}
}
