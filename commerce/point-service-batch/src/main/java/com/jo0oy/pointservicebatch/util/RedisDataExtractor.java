package com.jo0oy.pointservicebatch.util;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

public class RedisDataExtractor {

    private static final ObjectMapper mapper = new ObjectMapper();

    public static Map<String, String> getMapData(Object value) throws JsonProcessingException {
        String stringData = mapper.writeValueAsString(value);
        if(StringUtils.isBlank(stringData)){
            return null;
        } else {
            return mapper.readValue(stringData, new TypeReference<>() {});
        }
    }

    public static <T> T getData(Object value, Class<T> classType) throws JsonProcessingException {
        String stringData = value.toString();
        if(StringUtils.isBlank(stringData)){
            return null;
        } else {
            return mapper.readValue(stringData, classType);
        }
    }
}
