package ai.auction.language;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.*;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class JsonUtil {
    //
    private static final Logger logger = LoggerFactory.getLogger(JsonUtil.class);
    //
    private JsonUtil() {
        //
    }

    /**
     * 객체를 JSON으로 변환한다.
     * @param target
     * @return
     */
    public static String toJson(Object target) {
        //
        String result = "";

        JsonMapper mapper = JsonMapper.builder()
                .enable(MapperFeature.PROPAGATE_TRANSIENT_MARKER)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .build();

        try {
            ObjectWriter writer = mapper.writer().withoutAttribute("logger")
                    .withoutAttribute("typeName");
            return writer.writeValueAsString(target);
        } catch (JacksonException e) {
            logger.error("", e);
        }

        return result;
    }

    /**
     * 올바른 JSON 포맷인지 검사한다.
     * @param json
     * @return
     */
    public static boolean isValid(String json) {
        //
        JsonMapper mapper = new JsonMapper();
        try {
            mapper.readTree(json);
            return true;
        } catch (JacksonException e) {
            return false;
        }
    }

    /**
     * JSON을 ObjectNode로 변환한다.
     * @param json
     * @return
     */
    public static ObjectNode toJsonNode(String json) {
        //
        ObjectNode result = null;

        JsonMapper mapper = JsonMapper.builder()
                .enable(MapperFeature.PROPAGATE_TRANSIENT_MARKER)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .build();

        try {
            result = (ObjectNode) mapper.readTree(json);
        } catch (JacksonException e) {
            logger.error("", e);
        }

        return result;
    }

    /**
     * JSON 문자열을 객체로 변환한다.
     * @param json
     * @param clazz
     * @return
     * @param <T>
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        //
        T result = null;

        JsonMapper mapper = JsonMapper.builder()
                .enable(MapperFeature.PROPAGATE_TRANSIENT_MARKER)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                .build();

        try {
            result = mapper.readValue(json, clazz);
        } catch (JacksonException e) {
            logger.error("", e);
        }

        return result;
    }

    /**
     * JSON 문자열을 객체 배열로 변환한다.
     * @param json
     * @param clazz
     * @return
     * @param <T>
     */
    public static <T> List<T> fromJsonList(String json, Class<T> clazz) {
        //
        List<T> results = new ArrayList<>();

        JsonMapper mapper = JsonMapper.builder()
                .enable(MapperFeature.PROPAGATE_TRANSIENT_MARKER)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        try {
            JavaType type = mapper.getTypeFactory().constructCollectionType(List.class, clazz);
            results = mapper.readValue(json, type);
        } catch (JacksonException e) {
            logger.error("", e);
        }

        return results;
    }

    /**
     * JSON 문자열을 객체 Set으로 변환한다.
     * @param json
     * @param clazz
     * @return
     * @param <T>
     */
    public static <T> Set<T> fromJsonSet(String json, Class<T> clazz) {
        //
        Set<T> results = new HashSet<>();

        JsonMapper mapper = JsonMapper.builder()
                .enable(MapperFeature.PROPAGATE_TRANSIENT_MARKER)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .build();
        try {
            JavaType type = mapper.getTypeFactory().constructCollectionType(Set.class, clazz);
            results = mapper.readValue(json, type);
        } catch (JacksonException e) {
            logger.error("", e);
        }

        return results;
    }

    public abstract class IgnoreMixIn {
        @JsonIgnore abstract String getTypeName();
    }
}

