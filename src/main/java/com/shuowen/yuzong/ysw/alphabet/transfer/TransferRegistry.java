package com.shuowen.yuzong.ysw.alphabet.transfer;

import com.shuowen.yuzong.ysw.alphabet.catalog.Alphabet;
import com.shuowen.yuzong.util.core.Language;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shuowen.yuzong.ysw.alphabet.transfer.Converter.Option;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.shuowen.yuzong.util.err.APIException;
import com.shuowen.yuzong.util.text.ScTcText;
import com.shuowen.yuzong.util.tuple.HTTPCode;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

@Component
public class TransferRegistry
{
    public record Operation(String left, String right, List<Option> options) {}

    private record Handler<T>(String name, Class<T> type, List<Option> options,
                              BiFunction<T, Language, String> action)
    {
        Operation describe(String key, Language language)
        {
            var labels = options.stream().map(option -> new Option(option.field(),
                    ScTcText.get(option.label(), language).toString(), option.initial(), option.requires())).toList();
            return new Operation(ScTcText.get(name, language).toString(), key, labels);
        }

        String run(ObjectMapper mapper, JsonNode body, Language language)
        {
            T input;
            try
            {
                ObjectNode arguments = body.deepCopy();
                for (Option option : options)
                    if (!arguments.has(option.field())) arguments.put(option.field(), option.initial());
                input = mapper.readerFor(type)
                        .with(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                        .with(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                        .readValue(arguments);
            }
            catch (java.io.IOException e)
            {
                throw new APIException(HTTPCode.BadRequest, "转换参数格式错误");
            }
            return action.apply(input, language);
        }
    }

    private final ObjectMapper mapper;
    private final Map<Alphabet, Map<String, Handler<?>>> handlers = new EnumMap<>(Alphabet.class);

    public TransferRegistry(ObjectMapper mapper, List<Converter> converters)
    {
        this.mapper = mapper;
        converters.forEach(converter -> converter.register(this));
    }

    <T> void add(Alphabet code, String key, String name, Class<T> type,
                 List<Option> options, BiFunction<T, Language, String> action)
    {
        var operations = handlers.computeIfAbsent(code, ignored -> new LinkedHashMap<>());
        if (operations.putIfAbsent(key, new Handler<>(name, type, List.copyOf(options), action)) != null)
            throw new IllegalStateException("重复转换：" + code.code + "/" + key);
    }

    public List<Operation> list(Alphabet code, Language language)
    {
        return handlers.getOrDefault(code, Map.of()).entrySet().stream()
                .map(entry -> entry.getValue().describe(entry.getKey(), language)).toList();
    }

    public String convert(Alphabet code, String key, Language language, JsonNode body)
    {
        Handler<?> handler = handlers.getOrDefault(code, Map.of()).get(key);
        if (handler == null) throw new APIException(HTTPCode.NotFound, "转换方式不存在");
        if (body == null || !body.isObject()) throw new APIException(HTTPCode.BadRequest, "转换参数应为对象");
        try
        {
            return handler.run(mapper, body, language);
        }
        catch (IllegalArgumentException e)
        {
            throw new APIException(HTTPCode.BadRequest, e.getMessage());
        }
    }
}
