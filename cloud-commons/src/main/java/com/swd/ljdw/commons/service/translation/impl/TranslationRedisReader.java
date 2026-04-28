package com.swd.ljdw.commons.service.translation.impl;

import com.swd.ljdw.commons.constant.LangEnum;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.service.translation.TranslationReader;
import com.swd.ljdw.commons.util.NormalizeTransUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author LSY
 * @since 2023/9/7
 */
@Service
public class TranslationRedisReader implements TranslationReader {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public Map<String, String> translate(TranslationTypeEnum typeEnum, List<String> codeList, LangEnum langEnum) {
        return translate(typeEnum.getType(), codeList, langEnum.getNormalizeLang());
    }

    @Override
    public Map<String, String> translate(String type, List<String> codeList, String lang) {
        lang = NormalizeTransUtil.normalizeLang(lang);
        if (CollectionUtils.isEmpty(codeList)) {
            return Collections.emptyMap();
        }

        List<String> translateList = redisTemplate.<String, String>opsForHash()
                .multiGet(RedisConstant.getTranslationLangKey(type, lang), codeList);
        return toMap(codeList, translateList);
    }

    private <K, V> Map<K, V> toMap(List<K> keysList, List<V> valueList) {
        Assert.isTrue(keysList.size() == valueList.size(), "列表大小不一致");
        HashMap<K, V> map = new HashMap<>(keysList.size());
        for (int index = 0; index < keysList.size(); index++) {
            V v = valueList.get(index);
            if (Objects.isNull(v)) {
                continue;
            }
            map.put(keysList.get(index), v);
        }
        return map;
    }
}
