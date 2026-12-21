package com.shuowen.yuzong.ysw.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shuowen.yuzong.user.data.domain.AuthorityCode;
import com.shuowen.yuzong.user.service.UserService;
import com.shuowen.yuzong.util.err.APIException;
import com.shuowen.yuzong.util.tuple.APIResponse;
import com.shuowen.yuzong.util.tuple.HTTPCode;
import com.shuowen.yuzong.ysw.data.mapper.AlphabetMapper;
import com.shuowen.yuzong.ysw.linguistic.Alphabet;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api/alphabet/edit")
public class AlphabetEditController
{
    private final AlphabetMapper mapper;
    private final UserService users;
    private final ObjectMapper json;

    public AlphabetEditController(AlphabetMapper mapper, UserService users, ObjectMapper json)
    {
        this.mapper = mapper;
        this.users = users;
        this.json = json;
    }

    public record EditData(String title, String example, String introduce, JsonNode table) {}

    @GetMapping("/{code}")
    public APIResponse<EditData> load(@PathVariable Alphabet code,
                                     @RequestHeader(value = "X-Auth-Token", required = false) String token)
    {
        requirePermission(token);
        requireEntry(code);
        String title = mapper.getCustomTitle(code.getCode());
        if (title == null) title = code.getName().getTc().toString();
        String example = mapper.getCatalogExample(code.getCode());
        if (example == null && code == Alphabet.NationalBraille) example = "⠃⠮⠄⠛⠡⠁";
        String introduce = mapper.getIntroduce(code.getCode());
        String table = mapper.getPinyinTable(code.getCode());
        try
        {
            return APIResponse.success(new EditData(title, example == null ? "" : example, introduce == null ? "" : introduce,
                    table == null || table.isBlank() ? json.createArrayNode() : json.readTree(table)));
        }
        catch (Exception e)
        {
            throw new APIException(HTTPCode.InternalError, "字母表数据无法读取");
        }
    }

    @PutMapping("/{code}")
    @Transactional
    public APIResponse<Void> save(@PathVariable Alphabet code, @RequestBody EditData data,
                                  @RequestHeader(value = "X-Auth-Token", required = false) String token)
    {
        requirePermission(token);
        requireEntry(code);
        if (data.title() == null || data.title().isBlank() || data.introduce() == null)
            throw new APIException(HTTPCode.BadRequest, "请填写标题及介绍");
        validateTable(data.table());
        if (mapper.countByCode(code.getCode()) == 0)
            mapper.insertContent(code.getCode(), data.introduce(), data.table().toString());
        else
            mapper.updateContent(code.getCode(), data.introduce(), data.table().toString());
        String example = data.example() == null ? mapper.getCatalogExample(code.getCode()) : data.example();
        if (code == Alphabet.NationalBraille && mapper.countCatalogEntry(code.getCode()) == 0)
        {
            mapper.insertNationalBrailleCatalogEntry(code.getCode(), data.title().trim(), example == null ? "" : example);
            if (mapper.countCatalogEntry(code.getCode()) == 0)
                throw new APIException(HTTPCode.InternalError, "盲文目录无法保存");
        }
        mapper.updateCatalogEntry(code.getCode(), data.title().trim(), example == null ? "" : example);
        return APIResponse.success();
    }

    private void requirePermission(String token)
    {
        if (token == null || token.isBlank())
            throw new APIException(HTTPCode.NotLogin, "请先登录");
        if (!users.hasPermission(users.getUserByToken(token).getAuthority(), AuthorityCode.ALPHABET_EDIT))
            throw new APIException(HTTPCode.NoPermission, "没有字母表编辑权限");
    }

    private void requireEntry(Alphabet code)
    {
        if (code == Alphabet.ScAndTc || (code != Alphabet.NationalBraille && mapper.countCatalogEntry(code.getCode()) == 0))
            throw new APIException(HTTPCode.NotFound, "字母表不存在");
    }

    private void validateTable(JsonNode table)
    {
        if (table == null || !table.isArray()) invalidTable();
        Set<String> codes = new HashSet<>();
        for (JsonNode section : table)
        {
            JsonNode meta = section.path("left");
            JsonNode rows = section.path("right");
            if (!meta.path("name").isTextual() || meta.path("name").asText().isBlank()
                    || !meta.path("code").isTextual() || meta.path("code").asText().isBlank()
                    || !codes.add(meta.path("code").asText()) || !rows.isArray()) invalidTable();
            for (JsonNode row : rows)
            {
                if (!row.isArray()) invalidTable();
                for (JsonNode group : row)
                {
                    if (!group.isArray()) invalidTable();
                    for (JsonNode item : group)
                        validateItem(item);
                }
            }
        }
    }

    private void validateItem(JsonNode item)
    {
        if (item.isTextual())
        {
            if (item.asText().isBlank()) invalidTable();
            return;
        }
        if (!item.isObject() || !item.path("standard").isTextual()
                || item.path("standard").asText().isBlank()) invalidTable();

        JsonNode children = item.path("children");
        if (!children.isMissingNode())
        {
            if (!children.isArray()) invalidTable();
            for (JsonNode child : children)
                if (!child.isTextual()) invalidTable();
        }

        JsonNode description = item.path("description");
        if (!description.isMissingNode())
        {
            JsonNode sc = description.path("sc");
            JsonNode tc = description.path("tc");
            if (!sc.isTextual() || !tc.isTextual()
                    || sc.asText().codePointCount(0, sc.asText().length())
                    != tc.asText().codePointCount(0, tc.asText().length())) invalidTable();
            JsonNode machineSide = description.path("machineSide");
            if (!machineSide.isMissingNode() && (!machineSide.isTextual()
                    || !Set.of("sc", "tc").contains(machineSide.asText()))) invalidTable();
        }
    }

    private void invalidTable()
    {
        throw new APIException(HTTPCode.BadRequest, "字母表结构无效");
    }
}
