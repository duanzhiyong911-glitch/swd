package com.swd.ljdw.general.service;

import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * redis service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface RedisService {

	/**
	 * 是否存在key
	 *
	 * @author: saiuna
	 * @Date: 2020/11/25  14:22
	 */
	Boolean haskey(String key);

	/**
	 * 添加
	 * @param key
	 * @param value
	 */
	void add(String key,String value);

	/**
	 * 从缓存中减库存
	 * @return
	 */
	Long decr(String key);
	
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
	public String get(String hashId, String key);


	<T> List<T> hmget(String hashId, List<String> keys, Class<T> clazz);
	/**
	 * 获取一级哈希
	 * @param hashId
	 * @return
	 */
	public Map<String, String> getAll(String hashId);

	/**
	 * 删除
	 * @param key
	 */
	public void del(String key);
	
	/**
	 * 删除二级哈希
	 * @param hashId
	 * @param key
	 */
	public void del(String hashId, String key);
	
	/**
	 * 设置二级哈希
	 * @param hashId
	 * @param key
	 * @param value
	 */
	public void set(String hashId, String key,String value);
	
	void setAll(String hashId, Map<String, String> keyValues);

	void setAll(String hashId, Map<String, String> keyValues,Integer seconds);


	void hset(List<String> hashIds, Map<String, String> keyValues);

	void hdel(List<String> hashIds, List<String> fieldList);

	void hdel(String hashId, List<String> fieldList);
	/**
	 * 添加到列表里面
	 * @param key
	 * @param value
	 */
	public void andToList(String key,String value);
	
	/**
	 * 获取列表
	 * @param key
	 * @return
	 */
	List<String> getList(String key);

	Set<String> keys(String key);

	Map<String, Map<String, String>> getByHashIdsSlave(List<String> hashIds, List<String> fieldList);

	Boolean setIfAbsent(String key, String value);

	Boolean setAndLockIfAbsent(String key, String value, int times, TimeUnit unit);

	String getAndSet(String key, String value);

	void expire(String key, int times, TimeUnit unit);

	Long increOne(String key);

	Long decreOne(String key);

	void sadd(String key, String... value);

	void srem(String key, String... value);

	/**
	 * 取set两个key并集，并存储到key中
	 * @param key
	 * @param otherKey
	 */
	void sunionAndStore(String key, String otherKey);

	/**
	 * 添加用户组信息
	 * @param userMap
	 * @param setKey
	 */
	void userAllSub(Map<Long, Set<String>> userMap, String setKey);



	/**
	 * 根据key 获取过期时间
	 *
	 * @param key 键 不能为null
	 * @return 时间(秒) 返回0代表为永久有效
	 */
	long getExpire(String key);

	/**
	 * 分布式锁
	 *
	 * @param key      锁的key
	 * @param value    锁的value
	 * @param timeout  超时时间
	 * @param timeUnit 时间单位
	 * @return 返回1则标识已经拿到锁
	 */
    boolean setNx(String key, String value, long timeout, TimeUnit timeUnit);

	/**
	 * 通过pipeline批量设置
	 * @param key key
	 * @param values values
	 */
	void setPipeline(String key, List<String> values);

	/**
	 * 通过pipeline批量获取
	 * @param keys keys
	 */
	void getPipeline(String... keys);

	/**
	 * 通过pipeline批量设置set集合
	 * @param key key
	 * @param values values
	 */
	void sAddPipeline(String key, List<String> values);

	/**
	 * 通过pipeline批量删除
	 * @param keys keys
	 */
	void delPipeline(String... keys);

	/**
	 * smember
	 * @param key key
	 * @return Set<String>
	 */
	Set<String> members(String key);

	/**
	 * scard
	 * @param key key
	 * @return Long
	 */
	Long scard(String key);

	TypedTuple<String> getLowScore(String key);

	Map<String, String> multiGet(String key, List<String> hashKeys);

	void zadd(String key, String value, double score);

	void zrem(String key, List<String> values);

	Set<String> getAllFiled(String hashId);

	Set<String> scanTargetKeys(String key);

	HashMap<String, Object> hmGetPipeline(Set<String> keys, String field);

	void hSetPipeline(LinkedList<String> hashKeys, String field, LinkedList<String> values);

	List<String> popLeftBatch(String key, Integer size);

	<T> List<T> popLeftBatch(String key, Integer size, Class<T> clazz);

	Long listSize(String key);

	<HK, HV> Cursor<Map.Entry<HK, HV>> hscan(String key, ScanOptions options);

	Set<TypedTuple<String>> getAllWithScore(String key);

	Map<String,  String> mGet(List<String> keys);

}