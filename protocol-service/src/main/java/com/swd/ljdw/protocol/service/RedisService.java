package com.swd.ljdw.protocol.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * redis service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface RedisService {  
	/**
	 * 添加
	 * @param key
	 * @param value
	 */
	void add(String key,String value);
	
	/**
	 * 设置有效期
	 * @param key
	 * @param value
	 * @param seconds
	 */
	void add(String key,String value,Integer seconds);
	
	/**
	 * 获取
	 * @param key
	 * @return
	 */
	String get(String key);
	
	/**
	 * 获取二级哈希
	 * @param hashId
	 * @param key
	 * @return
	 */
	String get(String hashId, String key);

	/**
	 * 获取二级哈希
	 * @param hashId
	 * @param key
	 * @return
	 */
	String hgetByPlatform(Integer platformFlag, String hashId, String key);


	/**
	 * 获取一级哈希
	 * @param hashId
	 * @return
	 */
	Map<String, String> getAll(String hashId);
	
	/**
	 * 删除
	 * @param key
	 */
	void del(String key);


	void del(String hashId, String key);

	void hset(List<String> hashIds, Map<String,String> keyValues);
	/**
	 * 设置二级哈希
	 * @param hashId
	 * @param key
	 * @param value
	 */
	void set(String hashId, String key,String value);

	void setAll(String hashId, Map<String, String> keyValues);
	
	/**
	 * 获取列表
	 * @param key
	 * @return
	 */
	List<String> getList(String key);

	void zadd(String key, String value, double score);

	Long increOne(String key);

	void sadd(String key, String value);

	Set<String> getSet(String key);

	List<Integer> getSupplementList(String fileId, int chunkNum);

	void setAll(String hashId, Map<String, String> keyValues, Integer seconds);

	void addVoice(String key, String jsonString, Integer gatewayVoiceTimeout);

	Long getListLength(String key);

	Double zScore(String key, String value);

	void rightPush(String key, String value);

	void zrem(String key, String value);

	String getInPlatform(String key, Integer platformFlag);

	boolean hasKeyInPlatform(String key, Integer platformFlag);

	void expire(String key, Integer seconds);
}