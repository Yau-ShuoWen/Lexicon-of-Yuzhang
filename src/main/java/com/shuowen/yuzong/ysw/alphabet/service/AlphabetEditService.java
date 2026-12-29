package com.shuowen.yuzong.ysw.alphabet.service;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.ysw.alphabet.dao.AlphabetMapper;
import com.shuowen.yuzong.ysw.alphabet.dto.EditData;
import com.shuowen.yuzong.ysw.alphabet.table.TableCodec;
import com.shuowen.yuzong.user.data.domain.AuthorityCode;
import com.shuowen.yuzong.user.service.UserService;
import com.shuowen.yuzong.util.err.APIException;
import com.shuowen.yuzong.util.tuple.HTTPCode;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class AlphabetEditService
{
    private final UserService users;
    private final AlphabetMapper mapper;
    private final TableCodec tables;

    public AlphabetEditService(UserService users, AlphabetMapper mapper, TableCodec tables)
    {
        this.users = users;
        this.mapper = mapper;
        this.tables = tables;
    }

    public EditData load(String code, String token)
    {
        code = authorize(code, token).code;
        String intro = mapper.getIntroduce(code);
        return new EditData(intro == null ? "" : intro, tables.read(mapper.getPinyinTable(code)));
    }

    @Transactional
    public void save(String code, String token, EditData data)
    {
        code = authorize(code, token).code;
        if (data.introduce() == null)
            throw new APIException(HTTPCode.BadRequest, "缺少介绍");
        String table = tables.write(data.table());
        if (mapper.countByCode(code) == 0)
            mapper.insertContent(code, data.introduce(), table);
        else
            mapper.updateContent(code, data.introduce(), table);
    }

    private Alphabet authorize(String code, String token)
    {
        if (token == null || token.isBlank())
            throw new APIException(HTTPCode.NotLogin, "请先登录");
        if (!users.hasPermission(users.getUserByToken(token).getAuthority(), AuthorityCode.ALPHABET_EDIT))
            throw new APIException(HTTPCode.NoPermission, "没有字母表编辑权限");
        Alphabet entry = Alphabet.of(code);
        if (!entry.editable())
            throw new APIException(HTTPCode.NotFound, "字母表不存在");
        return entry;
    }
}
