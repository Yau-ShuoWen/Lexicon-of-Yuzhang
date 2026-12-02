package com.shuowen.yuzong.ysw.controller;

import com.shuowen.yuzong.util.tuple.APIResponse;
import com.shuowen.yuzong.media.image.ImageService;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class YswShorthandController
{
    private final ShorthandMapper mapper;
    private final ImageService imageService;

    public YswShorthandController(ShorthandMapper mapper, ImageService imageService)
    {
        this.mapper = mapper;
        this.imageService = imageService;
    }

    @GetMapping("/personal/shorthand")
    public APIResponse<List<ShorthandSummary>> list(@RequestParam(required = false) String q)
    {
        String keyword = q == null ? "" : q.trim();
        if (keyword.length() > 100) throw new IllegalArgumentException("查询内容过长");
        return APIResponse.success(keyword.isEmpty() ? mapper.list() : mapper.search(keyword));
    }

    @GetMapping("/personal/shorthand/{id}")
    public APIResponse<ShorthandEntry> get(@PathVariable long id)
    {
        ShorthandRow row = mapper.get(id);
        if (row == null) return APIResponse.success(null);
        String imageUrl = row.imageId() == null ? null : imageService.get(row.imageId()).getUrl();
        return APIResponse.success(new ShorthandEntry(row.id(), row.title(), row.writing(), row.tag(), row.note(), row.imageId(), imageUrl));
    }

    @PutMapping("/edit/ysw-shorthand/{id}")
    public APIResponse<Void> update(@PathVariable long id, @RequestBody ShorthandEdit edit)
    {
        if (edit == null || edit.title() == null || edit.title().isBlank() || edit.title().length() > 500)
            throw new IllegalArgumentException("标题不能为空且不能超过 500 字");
        if (edit.writing() != null && edit.writing().length() > 1000)
            throw new IllegalArgumentException("书写不能超过 1000 字");
        if (edit.imageId() != null) imageService.get(edit.imageId());
        if (mapper.update(id, edit.title().trim(), edit.writing(), edit.imageId()) == 0)
            throw new IllegalArgumentException("速记不存在");
        return APIResponse.success();
    }

    public record ShorthandSummary(long id, String title) {}
    public record ShorthandRow(long id, String title, String writing, String tag, String note, Long imageId) {}
    public record ShorthandEntry(long id, String title, String writing, String tag, String note, Long imageId, String imageUrl) {}
    public record ShorthandEdit(String title, String writing, Long imageId) {}

    @Mapper
    public interface ShorthandMapper
    {
        @Select("SELECT id, title FROM NC.ysw_shorthand ORDER BY i IS NULL, i, created_at, id")
        List<ShorthandSummary> list();

        @Select("SELECT id, title FROM NC.ysw_shorthand "
                + "WHERE title LIKE CONCAT('%', #{q}, '%') OR writing LIKE CONCAT('%', #{q}, '%') "
                + "ORDER BY i IS NULL, i, created_at, id")
        List<ShorthandSummary> search(@Param("q") String q);

        @Select("SELECT id, title, writing, tag, note, image_id AS imageId FROM NC.ysw_shorthand WHERE id = #{id}")
        ShorthandRow get(long id);

        @Update("UPDATE NC.ysw_shorthand SET title = #{title}, writing = #{writing}, image_id = #{imageId} WHERE id = #{id}")
        int update(@Param("id") long id, @Param("title") String title, @Param("writing") String writing, @Param("imageId") Long imageId);
    }
}
