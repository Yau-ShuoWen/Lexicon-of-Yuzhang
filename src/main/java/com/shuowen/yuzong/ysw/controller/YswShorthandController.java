package com.shuowen.yuzong.ysw.controller;

import com.shuowen.yuzong.util.tuple.APIResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/personal/shorthand")
public class YswShorthandController
{
    private final ShorthandMapper mapper;

    public YswShorthandController(ShorthandMapper mapper)
    {
        this.mapper = mapper;
    }

    @GetMapping
    public APIResponse<List<ShorthandSummary>> list(@RequestParam(required = false) String q)
    {
        String keyword = q == null ? "" : q.trim();
        if (keyword.length() > 100) throw new IllegalArgumentException("查询内容过长");
        return APIResponse.success(keyword.isEmpty() ? mapper.list() : mapper.search(keyword));
    }

    @GetMapping("/{id}")
    public APIResponse<ShorthandEntry> get(@PathVariable long id)
    {
        return APIResponse.success(mapper.get(id));
    }

    public record ShorthandSummary(long id, String title) {}
    public record ShorthandEntry(long id, String title, String writing, String tag, String note) {}

    @Mapper
    public interface ShorthandMapper
    {
        @Select("SELECT id, title FROM NC.ysw_shorthand ORDER BY i IS NULL, i, created_at, id")
        List<ShorthandSummary> list();

        @Select("SELECT id, title FROM NC.ysw_shorthand "
                + "WHERE title LIKE CONCAT('%', #{q}, '%') OR writing LIKE CONCAT('%', #{q}, '%') "
                + "ORDER BY i IS NULL, i, created_at, id")
        List<ShorthandSummary> search(@Param("q") String q);

        @Select("SELECT id, title, writing, tag, note FROM NC.ysw_shorthand WHERE id = #{id}")
        ShorthandEntry get(long id);
    }
}
