package com.swd.ljdw.gateway.util;

import lombok.extern.slf4j.Slf4j;
import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * Ehcache 工具类
 * @author ivanhuang
 */
@Slf4j
@Component
public class EhcacheUtils {

    @Resource
    private CacheManager ehCacheManager;

    private static String cacheName = "functionCache";

    public static String InternationCacheName = "InternationCache";

    public static String NacosSentinelCacheName = "NacosSentinelCache";

    public static String InternationKey = "InternationKey:%s";

    /** 服务拆分-翻译工程 */
    public static final String REDIS_TRANSLATION_LANG_TEMPLATE = "translate:type:%s:lang:%s";

    public static final String NACOS_SENTINEL_KEY = "nacos:sentinel:%s:%s";


    /**
     * 添加缓存数据
     * @param
     * @param key
     * @param value
     */
    public void put(String key, Object value) {
        try {
            Cache cache = ehCacheManager.getCache(cacheName);
            Element element = new Element(key, value);
            cache.put(element);
        } catch (Exception e) {
            log.error("添加缓存失败：{}",e.getMessage());
        }
    }

    /**
     * 获取缓存数据
     * @param
     * @param key
     * @return
     */
    public Object get(String key) {
        try {
            Cache cache = ehCacheManager.getCache(cacheName);
            Element element = cache.get(key);
            return element == null ? null : element.getObjectValue();
        } catch (Exception e) {
            log.error("获取缓存数据失败：{}",e.getMessage());
            return null;
        }
    }

    /**
     * 添加缓存数据
     * @param
     * @param key
     * @param value
     */
    public void put(String key, Object value, String cacheName) {
        try {
            Cache cache = ehCacheManager.getCache(cacheName);
            Element element = new Element(key, value);
            cache.put(element);
        } catch (Exception e) {
            log.error("添加缓存失败：{}",e.getMessage());
        }
    }

    /**
     * 获取缓存数据
     * @param
     * @param key
     * @return
     */
    public Object get(String key, String cacheName) {
        try {
            Cache cache = ehCacheManager.getCache(cacheName);
            Element element = cache.get(key);
            return element == null ? null : element.getObjectValue();
        } catch (Exception e) {
            log.error("获取缓存数据失败：{}",e.getMessage());
            return null;
        }
    }

    public String formatKey(String keyPre, Object... args){
        return String.format(keyPre, args);
    }

    public String getTranslationLangKey(String type, String lang) {
        return String.format(REDIS_TRANSLATION_LANG_TEMPLATE, type, lang);
    }

    public String getNaocsEcacheKey(String dataId, String group) {
        return String.format(NACOS_SENTINEL_KEY, dataId, group);
    }
}
