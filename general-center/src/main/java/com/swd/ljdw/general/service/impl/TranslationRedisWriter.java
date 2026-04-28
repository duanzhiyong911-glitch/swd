package com.swd.ljdw.general.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.swd.ljdw.commons.constant.LangEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.JacksonUtils;
import com.swd.ljdw.general.entity.dto.mid.LangTransDto;
import com.swd.ljdw.general.entity.dto.req.LanguageTransDto;
import com.swd.ljdw.general.entity.po.LanguageTrans;
import com.swd.ljdw.general.service.TranslationWriter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/9/8
 */
@Service
public class TranslationRedisWriter implements TranslationWriter {
    @Autowired
    private StringRedisTemplate redisTemplate;

    public static final int REFRESH_BATCH = 100;

    @Override
    public void save(LanguageTransDto languageTrans) {
        Map<String, String> transMap = transMap(languageTrans);
        if (CollectionUtils.isEmpty(transMap)) {
            return;
        }
        doSave(languageTrans.getType(), languageTrans.getCode(), transMap);
    }

    private static Map<String, String> transMap(Object languageTrans) {
        HashMap<String, String> map = JacksonUtils.getBeanToMap(languageTrans);
        if (CollectionUtils.isEmpty(map)) {
            return null;
        }

        return getTransMap(map);
    }

    @SuppressWarnings("unchecked")
    private void doSave(String type, Integer code, Map<String, String> transMap) {
        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> hashKeySerializer = (RedisSerializer<String>) redisTemplate.getHashKeySerializer();
        RedisSerializer<String> hashValueSerializer = (RedisSerializer<String>) redisTemplate.getHashValueSerializer();

        byte[] hashKeyBytes = hashKeySerializer.serialize(Objects.toString(code));
        redisTemplate.executePipelined((RedisCallback<?>) connection -> {
            transMap.forEach((key, value) -> {
                byte[] keyBytes = keySerializer.serialize(RedisConstant.getTranslationLangKey(type, key));
                byte[] valueBytes = hashValueSerializer.serialize(value);
                connection.hSet(keyBytes, hashKeyBytes, valueBytes);
            });
            return null;
        });
    }

    private static Map<String, String> getTransMap(HashMap<String, String> map) {
        Map<String, String> transMap = new HashMap<>(map.size());
        for (LangEnum langEnum : LangEnum.values()) {
            String normalizeLang = langEnum.getNormalizeLang();
            String trans = map.get(normalizeLang);
            if (StringUtils.isNotBlank(trans)) {
                transMap.put(normalizeLang, trans);
            }
        }
        return transMap;
    }

    @SuppressWarnings("unchecked")
    @Override
    public void delete(String type, Integer code) {
        List<String> keyList = Arrays.stream(LangEnum.values())
                .map(LangEnum::getNormalizeLang)
                .map(lang -> RedisConstant.getTranslationLangKey(type, lang))
                .collect(Collectors.toList());

        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> hashKeySerializer = (RedisSerializer<String>) redisTemplate.getHashKeySerializer();

        byte[] hashKeyBytes = hashKeySerializer.serialize(Objects.toString(code));
        redisTemplate.executePipelined((RedisCallback<?>) connection -> {
            keyList.forEach(key -> {
                byte[] keyBytes = keySerializer.serialize(key);
                connection.hDel(keyBytes, hashKeyBytes);
            });
            return null;
        });
    }

    @Override
    public void refreshCacheByLang(String lang, List<LangTransDto> langTransDtoList) {
        Map<String, List<LangTransDto>> collect = langTransDtoList.stream()
                .collect(Collectors.groupingBy(LangTransDto::getType));
        collect.entrySet().parallelStream()
                .forEach(entry -> refreshCacheByTypeAndLang(entry.getKey(), lang, entry.getValue()));
    }

    private void refreshCacheByTypeAndLang(String type, String lang, List<LangTransDto> langTransDtoList) {
        String translationLangKey = RedisConstant.getTranslationLangKey(type, lang);
        List<List<LangTransDto>> partition = ListUtil.partition(langTransDtoList, REFRESH_BATCH);
        partition.parallelStream()
                .forEach(partList -> {
                    Map<String, String> map = partList.stream()
                            .collect(Collectors.toMap(dto -> Objects.toString(dto.getCode()), LangTransDto::getTrans, (oldValue, newValue) -> oldValue));
                    redisTemplate.<String, String>opsForHash().putAll(translationLangKey, map);
                });
    }

    @Override
    public void refreshCacheByCode(List<LanguageTrans> languageTransList) {
        Map<String, Map<String, String>> map = new HashMap<>();
        for (LanguageTrans languageTrans : languageTransList) {
            Integer code = languageTrans.getCode();
            String codeStr = Objects.toString(code);
            Map<String, String> transMap = transMap(languageTrans);
            if (CollectionUtils.isEmpty(transMap)) {
                continue;
            }
            transMap.forEach((k, v) -> {
                String translationLangKey = RedisConstant.getTranslationLangKey(languageTrans.getType(), k);
                Map<String, String> codeMap = map.getOrDefault(translationLangKey, new HashMap<>(languageTransList.size()));
                codeMap.put(codeStr, v);
                map.put(translationLangKey, codeMap);
            });
        }

        doRefreshCacheByCode(map);
    }

    @SuppressWarnings("unchecked")
    private void doRefreshCacheByCode(Map<String, Map<String, String>> map) {
        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> hashKeySerializer = (RedisSerializer<String>) redisTemplate.getHashKeySerializer();
        RedisSerializer<String> hashValueSerializer = (RedisSerializer<String>) redisTemplate.getHashValueSerializer();

        // hash的field和value序列化
        Map<String, Map<byte[], byte[]>> redisHashMap = new HashMap<>(map.size());
        map.forEach((k, v) -> {
            Map<byte[], byte[]> temp = new HashMap<>(v.size());
            v.forEach((code, val) -> temp.put(hashKeySerializer.serialize(code), hashValueSerializer.serialize(val)));
            redisHashMap.put(k, temp);
        });

        redisTemplate.executePipelined((RedisCallback<?>) connection -> {
            redisHashMap.forEach((k, v) -> {
                byte[] keyByteArr = keySerializer.serialize(k);
                connection.hMSet(keyByteArr, v);
            });
            return null;
        });
    }
}
