package com.jo0oy.pointservicebatch;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

public class ConvertTypeTest {

    @Test
    public void test1() throws JsonProcessingException {
        Object obj = new HashMap<>(){
            {
                put("key1", 1);
                put("key2", 2);
                put("key3", 3);
            }
        };

        ObjectMapper mapper = new ObjectMapper();
//        mapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);

        String s = mapper.writeValueAsString(obj);
        System.out.println(s);
        Map<String, String> map = mapper.readValue(s, new TypeReference<>() {
        });

        System.out.println("mapData = " + map);
    }
}
