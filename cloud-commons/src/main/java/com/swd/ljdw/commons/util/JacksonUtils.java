package com.swd.ljdw.commons.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Jackson工具类
 * @author ivanhuang
 */
@Slf4j
public class JacksonUtils {

    private static ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);
    }

    /**
     * 将对象转换成JSON数据
     * @param data 对象
     * @return JSON数据
     */
    public static String getBeanToJson(Object data){
        try{
            String result = mapper.writeValueAsString(data);
            return result;
        }
        catch (JsonProcessingException e){
            log.error(e.getMessage());
        }
        return null;
    }

    /**
     * 将对象转换成Map集合
     * @param data 对象
     * @return Map
     */
    public static <K, V> HashMap<K, V> getBeanToMap(Object data) {
        try {
            return mapper.convertValue(data, HashMap.class);
        } catch (IllegalArgumentException e) {
            log.error(e.getMessage());
        }
        return null;
    }


    /**
     * 将对象转换成Map集合
     * @param data 对象
     * @return Map
     */
    public static HashMap<String, String> getBeanToMapString(Object data) {
        try {
            return mapper.convertValue(data, HashMap.class);
        } catch (IllegalArgumentException e) {
            log.error(e.getMessage());
        }
        return null;
    }

    /**
     * 将JSON数据转换成JsonNode对象
     * @param jsonData JSON数据
     * @return JsonNode对象
     */
    public static JsonNode getJson(String jsonData) {
        try{
            return mapper.readTree(jsonData);
        }
        catch (Exception e){
            log.error(e.getMessage());
        }
        return null;
    }

    /**
     * 将JSON数据转换成对象
     * @param jsonData JSON数据
     * @param beanType 对象类型
     * @return 对象
     */
    public static <T> T getJsonToBean(String jsonData, Class<T> beanType){
        try{
            T result = mapper.readValue(jsonData, beanType);
            return result;
        }
        catch (Exception e){
            log.error(e.getMessage());
        }
        return null;
    }

    /**
     * 将JSON数据转换成列表
     * @param jsonData JSON数据
     * @param beanType 对象类型
     * @return 列表
     */
    public static <T> List<T> getJsonToList(String jsonData, Class<T> beanType){
        try{
            JavaType javaType = mapper.getTypeFactory().constructParametricType(List.class, beanType);
            List<T> resultList = mapper.readValue(jsonData, javaType);
            return resultList;
        }
        catch (Exception e){
            log.error(e.getMessage());
        }
        return null;
    }

    /**
     * 将JSON数据转换成Set集合
     * @param jsonData JSON数据
     * @param elementType 元素类型
     * @return Set集合
     */
    public static <E> Set<E> getJsonToSet(String jsonData, Class<E> elementType){
        try{
            JavaType javaType = mapper.getTypeFactory().constructCollectionType(Set.class, elementType);
            Set<E> resultSet = mapper.readValue(jsonData, javaType);
            return resultSet;
        }
        catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 将JSON数据转换成Map集合
     * @param jsonData JSON数据
     * @param keyType 键类型
     * @param valueType 值类型
     * @return Map集合
     */
    public static <K, V> Map<K, V> getJsonToMap(String jsonData, Class<K> keyType, Class<V> valueType){
        try
        {
            JavaType javaType = mapper.getTypeFactory().constructMapType(Map.class, keyType, valueType);
            Map<K, V> resultMap = mapper.readValue(jsonData, javaType);
            return resultMap;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return null;
    }

}
