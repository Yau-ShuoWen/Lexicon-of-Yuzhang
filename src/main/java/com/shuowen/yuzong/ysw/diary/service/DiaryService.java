package com.shuowen.yuzong.ysw.diary.service;

import com.shuowen.yuzong.util.core.Language;
import com.shuowen.yuzong.util.ext.list.ListTool;
import com.shuowen.yuzong.util.text.ScTcRegex;
import com.shuowen.yuzong.util.text.UString;
import com.shuowen.yuzong.util.tuple.Maybe;
import com.shuowen.yuzong.util.err.APIException;
import com.shuowen.yuzong.util.tuple.HTTPCode;
import com.shuowen.yuzong.util.tuple.Twin;
import com.shuowen.yuzong.ysw.diary.data.*;
import com.shuowen.yuzong.ysw.diary.mapper.DiaryMapper;
import com.shuowen.yuzong.media.image.ImageService;
import com.shuowen.yuzong.media.image.ImageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.regex.Pattern;

@Service
public class DiaryService
{
    @Autowired
    private DiaryMapper m;
    @Autowired
    private ImageService imageService;
    // 旧版本标记为 {p 数字ID}，仅作兼容读取；新上传使用 OSS 对象名中的 UUID。
    private static final Pattern PICTURE = Pattern.compile("\\{p (?:(?:[^{}\\r\\n]*?)=>)?([1-9][0-9]*|[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})(?:~[0-9]{2,3})?}");

    private Map<String, ImageVO> imagesFor(Integer diaryId, String body)
    {
        Map<String, ImageVO> images = new LinkedHashMap<>();
        if (body == null) return images;
        var matcher = PICTURE.matcher(body);
        while (matcher.find())
        {
            String id = matcher.group(1);
            images.computeIfAbsent(id, key -> key.matches("[1-9][0-9]*")
                    ? imageService.getDiaryImage(Long.valueOf(key), diaryId)
                    : imageService.getDiaryImage(key, diaryId));
        }
        return images;
    }

    private void collectPictureIds(String body, Set<String> ids)
    {
        if (body == null) return;
        var matcher = PICTURE.matcher(body);
        while (matcher.find()) ids.add(matcher.group(1));
    }

    private DiaryEditData editData(DiaryEntity diary)
    {
        var data = DiaryEditData.of(diary);
        return new DiaryEditData(data.id(), data.date(), data.sort(), data.content(), data.forFriend(),
                data.forStranger(), data.startDate(), data.finalizeDate(), data.visibility(),
                imagesFor(diary.getId(), diary.getContent()));
    }

    public DiaryCatalog getCatalog()
    {
        return getCatalog(DiaryViewMode.STRANGER, DiaryViewMode.STRANGER);
    }

    public DiaryCatalog getCatalog(DiaryViewMode requestedView, DiaryViewMode allowedView)
    {
        var view = DiaryViewMode.clamp(requestedView, allowedView);
        return new DiaryCatalog(m.getCatalog(view.name()));
    }

    public List<DiaryDigest> query(Language l, Integer year, Integer month)
    {
        return query(l, year, month, DiaryViewMode.STRANGER, DiaryViewMode.STRANGER);
    }

    public List<DiaryDigest> query(Language l, Integer year, Integer month, DiaryViewMode requestedView, DiaryViewMode allowedView)
    {
        if ((year == null) != (month == null))
        {
            throw new IllegalArgumentException("year 和 month 必须同时传或同时不传");
        }

        var view = DiaryViewMode.clamp(requestedView, allowedView);

        if (year == null)
        {
            return getRecent(l, view, view);
        }

        return ListTool.mapping(
                m.query(year, month, view.name()),
                item -> new DiaryDigest(item, l, resolveBody(item, view))
        );
    }

    public List<DiaryDigest> getRecent(Language l)
    {
        return getRecent(l, DiaryViewMode.STRANGER, DiaryViewMode.STRANGER);
    }

    public List<DiaryDigest> getRecent(Language l, DiaryViewMode requestedView, DiaryViewMode allowedView)
    {
        var view = DiaryViewMode.clamp(requestedView, allowedView);
        return ListTool.mapping(m.getRecent(view.name()), item -> new DiaryDigest(item, l, resolveBody(item, view)));
    }

    public List<DiaryDigest> search(Language l, String keyword)
    {
        return search(l, keyword, DiaryViewMode.STRANGER, DiaryViewMode.STRANGER);
    }

    /**
     * 在当前可见的日记正文中做简繁模糊搜索。
     * 日记数量少，直接使用 MySQL REGEXP 扫描，不引入额外索引结构。
     */
    public List<DiaryDigest> search(
            Language l,
            String keyword,
            DiaryViewMode requestedView,
            DiaryViewMode allowedView
    )
    {
        if (keyword == null || keyword.trim().isEmpty())
        {
            throw new IllegalArgumentException("搜索内容不能为空");
        }

        UString query = UString.of(keyword);
        if (query.length() > 100)
        {
            throw new IllegalArgumentException("搜索内容不能超过 100 个字符");
        }

        var view = DiaryViewMode.clamp(requestedView, allowedView);
        var regex = new ScTcRegex(query);
        return ListTool.mapping(
                m.search(regex.getSqlRegex(), view.name()),
                item -> new DiaryDigest(item, l, resolveBody(item, view))
        );
    }

    public DiaryEditData getForEdit(Integer id)
    {
        var diary = m.getDiaryById(id);
        if (diary == null)
        {
            throw new IllegalArgumentException("日记不存在");
        }
        return editData(diary);
    }

    public DiaryEditData createForEdit(DiaryCreateRequest request)
    {
        if (request == null || request.date() == null)
        {
            throw new IllegalArgumentException("日期不能为空");
        }
        if (request.sort() == null || request.sort() <= 0)
        {
            throw new IllegalArgumentException("sort 必须大于 0");
        }

        var diary = new DiaryEntity();
        diary.setDate(request.date());
        diary.setSort(request.sort());
        diary.setContent("");
        diary.setForFriend(null);
        diary.setForStranger(null);

        try
        {
            if (m.insert(diary) != 1 || diary.getId() == null)
            {
                throw new IllegalStateException("日记创建失败");
            }
        }
        catch (DuplicateKeyException exception)
        {
            throw new APIException(HTTPCode.Conflict, "该日期和排序的日记已存在");
        }
        return editData(diary);
    }

    @Transactional(rollbackFor = Exception.class)
    public DiaryEditData updateForEdit(Integer id, DiaryEditRequest request)
    {
        if (request == null)
        {
            throw new IllegalArgumentException("编辑内容不能为空");
        }
        if (request.date() == null)
        {
            throw new IllegalArgumentException("日期不能为空");
        }
        if (request.sort() == null || request.sort() <= 0)
        {
            throw new IllegalArgumentException("sort 必须大于 0");
        }
        if (request.content() == null)
        {
            throw new IllegalArgumentException("正文不能为空");
        }

        var visibility = DiaryEditVisibility.of(request.visibility());
        var diary = m.getDiaryByIdForUpdate(id);
        if (diary == null)
        {
            throw new IllegalArgumentException("日记不存在");
        }

        diary.setDate(request.date());
        diary.setSort(request.sort());
        imagesFor(id, request.content());
        if (visibility != DiaryEditVisibility.PRIVATE) imagesFor(id, request.forFriend());
        if (visibility == DiaryEditVisibility.STRANGER) imagesFor(id, request.forStranger());
        diary.setContent(request.content());
        diary.setStartDate(request.startDate());
        diary.setFinalizeDate(request.finalizeDate());
        diary.setForFriend(visibility == DiaryEditVisibility.PRIVATE ? null : request.forFriend());
        diary.setForStranger(visibility == DiaryEditVisibility.STRANGER ? request.forStranger() : null);

        if (m.archiveCurrent(id) != 1)
        {
            throw new IllegalStateException("日记历史记录保存失败");
        }
        if (m.updateForEdit(diary) != 1)
        {
            throw new IllegalStateException("日记保存失败");
        }
        Set<String> references = new HashSet<>();
        collectPictureIds(diary.getContent(), references);
        collectPictureIds(diary.getForFriend(), references);
        collectPictureIds(diary.getForStranger(), references);
        imageService.syncDiaryReferences(id, references);
        return editData(diary);
    }

    public Maybe<DiaryText> getDiaryById(Integer id, Language l)
    {
        return getDiaryById(id, l, DiaryViewMode.STRANGER, DiaryViewMode.STRANGER);
    }

    public Maybe<DiaryText> getDiaryById(Integer id, Language l, DiaryViewMode requestedView, DiaryViewMode allowedView)
    {
        var item = m.getDiaryById(id);
        if (item == null)
        {
            return Maybe.nothing();
        }

        var availableViews = getAvailableViews(item);
        var view = resolveEffectiveView(requestedView, allowedView, availableViews);
        if (view == null)
        {
            return Maybe.nothing();
        }

        String body = resolveBody(item, view);
        var result = new DiaryText(item, l, body, view.name().toLowerCase(), availableViews);
        result.setImages(imagesFor(id, body));
        return Maybe.exist(result);
    }

    public Twin<Maybe<Map>> getNearby(Integer id)
    {
        return getNearby(id, DiaryViewMode.STRANGER, DiaryViewMode.STRANGER);
    }

    public Twin<Maybe<Map>> getNearby(Integer id, DiaryViewMode requestedView, DiaryViewMode allowedView)
    {
        var item = m.getDiaryById(id);
        if (item == null)
        {
            return Twin.of(Maybe.nothing(), Maybe.nothing());
        }

        var availableViews = getAvailableViews(item);
        var view = resolveEffectiveView(requestedView, allowedView, availableViews);
        if (view == null)
        {
            return Twin.of(Maybe.nothing(), Maybe.nothing());
        }

        Maybe<Map> prev = Maybe.uncertain(m.selectPrev(id, view.name())).handleIfExist(this::toNearbyMap);
        Maybe<Map> next = Maybe.uncertain(m.selectNext(id, view.name())).handleIfExist(this::toNearbyMap);

        return Twin.of(prev, next);
    }

    private String resolveBody(DiaryEntity item, DiaryViewMode view)
    {
        if (item == null)
        {
            return null;
        }

        return switch (view)
        {
            case SELF -> item.getContent();
            case FRIEND -> item.getForFriend() != null ? item.getForFriend() : item.getForStranger();
            case STRANGER -> item.getForStranger();
        };
    }

    private List<String> getAvailableViews(DiaryEntity item)
    {
        List<String> views = new ArrayList<>(3);
        if (item.getContent() != null)
        {
            views.add(DiaryViewMode.SELF.name().toLowerCase());
        }
        if (item.getForFriend() != null)
        {
            views.add(DiaryViewMode.FRIEND.name().toLowerCase());
        }
        if (item.getForStranger() != null)
        {
            views.add(DiaryViewMode.STRANGER.name().toLowerCase());
        }
        return views;
    }

    private DiaryViewMode resolveEffectiveView(DiaryViewMode requestedView, DiaryViewMode allowedView, List<String> availableViews)
    {
        List<DiaryViewMode> candidates = new ArrayList<>();
        for (String view : availableViews)
        {
            var mode = DiaryViewMode.of(view);
            if (rank(mode) <= rank(allowedView))
            {
                candidates.add(mode);
            }
        }

        if (candidates.isEmpty())
        {
            return null;
        }

        var requested = DiaryViewMode.clamp(requestedView, allowedView);
        if (candidates.contains(requested))
        {
            return requested;
        }

        return candidates.stream()
                .min((left, right) -> {
                    int leftDistance = Math.abs(rank(left) - rank(requested));
                    int rightDistance = Math.abs(rank(right) - rank(requested));
                    if (leftDistance != rightDistance)
                    {
                        return Integer.compare(leftDistance, rightDistance);
                    }
                    return Integer.compare(rank(right), rank(left));
                })
                .orElse(candidates.get(0));
    }

    private int rank(DiaryViewMode view)
    {
        return switch (view)
        {
            case SELF -> 3;
            case FRIEND -> 2;
            case STRANGER -> 1;
        };
    }

    private Map<String, Object> toNearbyMap(DiaryEntity item)
    {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", item.getId());
        map.put("date", item.getDate());
        map.put("sort", item.getSort());
        return map;
    }
}
