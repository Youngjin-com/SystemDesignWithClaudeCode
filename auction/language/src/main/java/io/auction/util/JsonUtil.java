package io.auction.util;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(MapperFeature.PROPAGATE_TRANSIENT_MARKER, true);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);

        try {
            ObjectWriter writer = mapper.writer().withoutAttribute("logger")
                .withoutAttribute("typeName");
            return writer.writeValueAsString(target);
        } catch (JsonProcessingException e) {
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
        ObjectMapper mapper = new ObjectMapper();
        try {
            mapper.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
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

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(MapperFeature.PROPAGATE_TRANSIENT_MARKER, true);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);

        try {
            result = (ObjectNode) mapper.readTree(json);
        } catch (JsonProcessingException e) {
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

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(MapperFeature.PROPAGATE_TRANSIENT_MARKER, true);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);

        try {
            result = mapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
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

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(MapperFeature.PROPAGATE_TRANSIENT_MARKER, true);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        try {
            JavaType type = mapper.getTypeFactory().constructCollectionType(List.class, clazz);
            results = mapper.readValue(json, type);
        } catch (JsonProcessingException e) {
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

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(MapperFeature.PROPAGATE_TRANSIENT_MARKER, true);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        try {
            JavaType type = mapper.getTypeFactory().constructCollectionType(Set.class, clazz);
            results = mapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            logger.error("", e);
        }

        return results;
    }

    public abstract class IgnoreMixIn {
        @JsonIgnore abstract String getTypeName();
    }
}
