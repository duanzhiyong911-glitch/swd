package com.swd.ljdw.location.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.location.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service("redisService")
@Slf4j
public class RedisServiceImpl implements RedisService {
	@Autowired
	private RedisTemplate<String, String> redisTemplate;

	@Autowired
	private RedisTemplate<String, String> redisTemplateSlave;

	@Override
	public Boolean haskey(String key) {
		return redisTemplateSlave.hasKey(key);
	}

	@Override
	public void add(String key,String value) {
		ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
		valueOperation.set(key, value);
	}
	@Override
	public  Long decr(String key) {
		Long res = redisTemplate.execute(new RedisCallback<Long>() {
			@Override
			public Long doInRedis(RedisConnection connection) throws DataAccessException {
				return connection.decr(key.getBytes());
			}
		});
		return res;
	}

	@Override
	public String get(String key) {
		ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
		return valueOperation.get(key);
	}

	@Override
	public String get(String hashId, String key) {
		HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();

		return  hashOperations.get(hashId, key);
	}

	@Override
	public <T> List<T> hmget(String hashId, List<String> keys, Class<T> clazz){
		HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
		return hashOperations.multiGet(hashId, keys).stream().map(v-> JSONObject.parseObject(v, clazz)).collect(Collectors.toList());
	}

	@Override
	public Map<String, String> hmget(String hash, List<String> fields) {
		List<String> values = redisTemplate.<String, String>opsForHash().multiGet(hash, fields);
		Map<String, String> map = new HashMap<>(fields.size());
		for (int index = 0; index < fields.size(); index++) {
			map.put(fields.get(index), values.get(index));
		}
		return map;
	}

	@Override
	public Map<String, String> getAll(String hashId) {
		HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();

		return hashOperations.entries(hashId);
	}

//	@Override
//	public Map<String, Map<String, String>> getByHashIds(final List<String> hashIds) {
//		Map<String, Map<String, String>> result=new HashMap<String,Map<String, String>>();
//
//		List<Object> objects=getKeys(hashIds);
//		for(int i=0;i<objects.size();i++){
//			Object object=objects.get(i);
//			if(object!=null){
//				HashMap<String, String> resultMap=Hash_FormatResult((JedisByteHashMap)object, redisTemplate);
//				result.put(hashIds.get(i), resultMap);
//			}
//		}
//
//		return result;
//	}

	@Override
	public Boolean setIfAbsent(String key, String value) {
		return redisTemplate.opsForValue().setIfAbsent(key, value);
	}

	@Override
	public Boolean setAndLockIfAbsent(String key, String value, int times, TimeUnit unit) {
		//程序中断或redis在第二条命令中断时，会造成死锁（低概率）可以存储时间来判断是否失效~然后解锁 升级2.1就不用那么麻烦
		//God bless you
		Boolean isUnlock = redisTemplate.opsForValue().setIfAbsent(key, value);
		if (isUnlock) {
			redisTemplate.expire(key, times, unit);
			return Boolean.TRUE;
		}
		return Boolean.FALSE;
		//升级2.1就不用那么麻烦
//		SessionCallback sessionCallback = new SessionCallback() {
//			@Override
//			public Object execute(RedisOperations operations) throws DataAccessException {
////				redisTemplate.setEnableTransactionSupport(true);
//				redisTemplate.multi();
//				redisTemplate.opsForValue().setIfAbsent(key, value);
//				redisTemplate.expire(key, times, unit);
//				return redisTemplate.exec();
//			}
//		};
//		Object execute = redisTemplate.execute(sessionCallback);
////		redisTemplate.setEnableTransactionSupport(false);
//		try {
//			for (Object o : (List<?>) execute)
//			{
//				return (Boolean) o;
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return Boolean.FALSE;
	}


	@Override
	public String getAndSet(String key, String value) {
		return redisTemplate.opsForValue().getAndSet(key, value);
	}

	@Override
	public void expire(String key, int times, TimeUnit unit) {
		redisTemplate.expire(key, times, unit);
	}

	/**
	 * 并发下，该方法导致redis连接无法回收
	 * @param keys
	 * @param fieldList
	 * @param template
	 * @return
	 */
	@SuppressWarnings("unchecked")
	@Deprecated
	private List<Object> hMGetPipeline(final List<String> keys, final List<String > fieldList, RedisTemplate<String, String> template) {
		final RedisSerializer<String> strSer = (RedisSerializer<String>) template.getHashKeySerializer();
		final RedisSerializer<String> keySer = (RedisSerializer<String>) template.getKeySerializer();
		final List<byte[]> fields = new ArrayList<>(fieldList.size());
		for(String field:fieldList) {
			fields.add(strSer.serialize(field));
		}
		
		final List<Object> result = template.execute((RedisCallback<List<Object>>) connection -> {
			connection.openPipeline();
			byte[][] fieldsByte = new byte[fields.size()][];
			for(int i=0;i<fieldsByte.length;i++) {
				fieldsByte[i]=fields.get(i);
			}
			for (String keyStr : keys) {
				byte[] key = keySer.serialize(keyStr);
				connection.hMGet(key, fieldsByte);
			}
			
			List<Object> res = new ArrayList<>(keys.size());
			long t1 = System.currentTimeMillis();
			try {
				res = connection.closePipeline();
			} catch (Exception e) {
				long t = (System.currentTimeMillis() - t1)/1000;
				log.warn("getKeys连接时间="+t+"秒，异常信息="+e);
			}
			return res;
		});
		
		return result;
		
	}

	/**管道批量获取*/
	@SuppressWarnings({"rawtypes" })
	private List<Object> getKeys(final List<String> keys) {
		final RedisSerializer hashIdSer = redisTemplate.getKeySerializer();
		final List<Object> result = redisTemplate.execute(new RedisCallback<List<Object>>() {
			@SuppressWarnings("unchecked")
			public List<Object> doInRedis(RedisConnection connection) throws DataAccessException {
				connection.openPipeline();
				for (String keyStr : keys) {
					byte[] key = hashIdSer.serialize(keyStr);
					connection.hGetAll(key);
				}
				return connection.closePipeline();
			}
		});

		return result;
	}

//	/**解析*/
//	@SuppressWarnings("rawtypes")
//	private HashMap<String, String> Hash_FormatResult(JedisByteHashMap byteHashMap, RedisTemplate<String, String> template) {
//		final RedisSerializer proSer = template.getHashKeySerializer();
//		final RedisSerializer valueSer = template.getHashValueSerializer();
//		Set<Map.Entry<byte[], byte[]>> set = byteHashMap.entrySet();
//		HashMap<String, String> resulHash = new HashMap<>();
//		for (Map.Entry<byte[], byte[]> kv : set) {
//			resulHash.put(proSer.deserialize(kv.getKey()).toString(), valueSer.deserialize(kv.getValue()).toString());
//		}
//		return resulHash;
//	}


	@Override
	public void add(String key, String value, Integer seconds) {
		ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
		valueOperation.set(key, value, seconds, TimeUnit.SECONDS);
//		valueOperation.set
	}

	@Override
	public Set<String> keys(String key) {
		return redisTemplateSlave.keys(key);
	}

	@Override
	public void del(String key) {
		redisTemplate.delete(key);
	}

	@Override
	public void set(String hashId, String key, String value) {
		HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
		hashOperations.put(hashId, key, value);
	}

	@Override
	public String getByField(String key, String field) {
		HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
		return hashOperations.get(key, field);
	}

	@Override
	public void setAll(String hashId, Map<String,String> keyValues) {
		HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
		hashOperations.putAll(hashId, keyValues);
	}
	@Override
	public void setAll(String hashId, Map<String,String> keyValues,Integer seconds) {
		HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
		hashOperations.putAll(hashId, keyValues);
		redisTemplate.expire(hashId, seconds, TimeUnit.SECONDS);
	}
	@Override
	@SuppressWarnings("unchecked")
	public void hset(List<String> hashIds, Map<String,String> keyValues){
		Map<byte[], byte[]> hashes = new HashMap<>();
		for (String key : keyValues.keySet()) {
			hashes.put(key.getBytes(StandardCharsets.UTF_8), keyValues.get(key).getBytes(StandardCharsets.UTF_8));
		}
		
		final RedisSerializer<String> serializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
		redisTemplate.executePipelined((RedisCallback<String>) connection -> {
			for (String hashId : hashIds) {
				connection.hMSet(serializer.serialize(hashId), hashes);
			}
			return null;
		});
	}
	
	@Override
	public void hdel(List<String> hashIds, List<String> fieldList){
		List<byte[]> byteList = fieldList.stream().map(v -> v.getBytes(StandardCharsets.UTF_8)).collect(Collectors.toList());
		byte[][] bytes = new byte[1][1];
		byte[][] bytes1 = byteList.toArray(bytes);
		
		RedisSerializer<String> serializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
		redisTemplate.executePipelined((RedisCallback<String>) connection -> {
			for (String hashId : hashIds) {
				connection.hDel(serializer.serialize(hashId), bytes1);
			}
			return null;
		});
	}

	@Override
	public void hdel(String hashId, List<String> fieldList){
		hdel(Arrays.asList(hashId), fieldList);
	}

	@Override
	public void andToList(String key, String value) {
		ListOperations<String, String>  listOpreations=redisTemplate.opsForList();
		listOpreations.rightPush(key, value);
	}

	@Override
	public void addArrayToList(String key, String[] value) {
		ListOperations<String, String> listOperations = redisTemplate.opsForList();
		listOperations.rightPushAll(key, value);
	}

	@Override
	public List<String> getList(String key) {
		ListOperations<String, String>  listOpreations=redisTemplate.opsForList();
		return listOpreations.range(key, 0, -1);
	}

	@Override
	public void del(String hashId, String key) {
		HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
		hashOperations.delete(hashId, key);
	}
	@Override
	public Long increOne(String key) {
		ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
		return valueOperation.increment(key, 1);
	}

	@Override
	public void sadd(String key, String... value) {
		SetOperations<String, String> setOperations = redisTemplate.opsForSet();
		setOperations.add(key, value);
	}

	@Override
	public void srem(String key, String... value) {
	 	SetOperations<String, String> setOperations = redisTemplate.opsForSet();
	 	for (String s : value) {
			// 校验是否存在
			Boolean member = setOperations.isMember(key, s);
			if (!member) {
				continue;
			}
			setOperations.remove(key, s);
		}
	}

	@Override
	public void sunionAndStore(String key, String otherKey) {
		SetOperations<String, String> setOperations = redisTemplate.opsForSet();
		setOperations.unionAndStore(key, otherKey, key);
	}

	@Override
	public void userAllSub(Map<Long, Set<String>> userMap, String setKey) {
		RedisSerializer keySerializer = redisTemplate.getKeySerializer();
		RedisSerializer valueSerializer = redisTemplate.getValueSerializer();

		List<Object> list = redisTemplate.executePipelined((RedisCallback<String>) connection -> {
			for (Long key : userMap.keySet()) {
				Set<String> userAllSubSet = userMap.get(key);
//				byte[] bytes = new byte[userAllSubSet.size()];
				for (String userCardId : userAllSubSet) {
					byte[] bytes = valueSerializer.serialize(userCardId);
					connection.sAdd(keySerializer.serialize(setKey + key), bytes);
				}

			}
			return null;
		});
	}

	/**
	 * 根据key 获取过期时间
	 *
	 * @param key 键 不能为null
	 * @return 时间(秒) 返回0代表为永久有效
	 */
	@Override
	public long getExpire(String key) {
		return redisTemplate.getExpire(key,TimeUnit.SECONDS);
	}

	@Override
	public boolean setNx(String key, String value, long timeout, TimeUnit timeUnit) {
		boolean result = redisTemplate.opsForValue().setIfAbsent(key, value);
		redisTemplate.expire(key, timeout, timeUnit);
		return result;
	}

	@Override
	public void setPipeline(String key, List<String> values) {
		RedisSerializer keySerializer = redisTemplate.getKeySerializer();
		RedisSerializer valueSerializer = redisTemplate.getValueSerializer();

		List<Object> list = redisTemplate.executePipelined((RedisCallback<String>) connection -> {
			for (String value : values) {
				connection.set(keySerializer.serialize(key), valueSerializer.serialize(value));
			}
			return null;
		});
	}
	
	@Override
	public void getPipeline(String... keys) {
		RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
		List<Object> list = redisTemplate.executePipelined((RedisCallback<?>) connection -> {
			for (String s : keys) {
				connection.get(keySerializer.serialize(s));
			}
			return null;
		});
	}

	@Override
	public void sAddPipeline(String key, List<String> values) {
		RedisSerializer keySerializer = redisTemplate.getKeySerializer();
		RedisSerializer valueSerializer = redisTemplate.getValueSerializer();

		List<Object> list = redisTemplate.executePipelined((RedisCallback<String>) connection -> {
			for (String value : values) {
				byte[] bytes = valueSerializer.serialize(value);
				connection.sAdd(keySerializer.serialize(key), bytes);
			}
			return null;
		});
	}
	
	@Override
	public void delPipeline(String... keys) {
		RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
		redisTemplate.executePipelined((RedisCallback<?>) connection -> {
			for (String key : keys) {
				connection.del(keySerializer.serialize(key));
			}
			return null;
		});
	}

	@Override
	public Set<String> members(String key) {
		SetOperations<String, String> setOperations = redisTemplate.opsForSet();
		return setOperations.members(key);
	}

	@Override
	public Long scard(String key) {
		SetOperations<String, String> setOperations = redisTemplate.opsForSet();
		return setOperations.size(key);
	}

	@Override
	public Long listSize(String key) {
		ListOperations<String, String>  listOpreations=redisTemplate.opsForList();
		return listOpreations.size(key);
	}

	@Override
	public <T> List<T> popLeftBatch(String key, Integer size, Class<T> clazz){
		List<String> listStr = popLeftBatch(key, size);
		if(listStr==null||listStr.size()==0) {
			return new ArrayList<>(0);
		}
		List<T> list = new ArrayList<>(listStr.size());
		for(String str:listStr) {
			list.add(JSONObject.parseObject(str,clazz));
		}
		return list;
	}
	@Override
	public List<String> popLeftBatch(String key, Integer size) {
		ListOperations<String, String>  listOpreations=redisTemplate.opsForList();
		List<String> list = listOpreations.range(key, 0, size-1);
		if(list!=null&&list.size()>0) {
			listOpreations.trim(key, list.size(), -1);
		}
		return list;
	}
	@Override
	public List<String> popLeftBatch(String key) {
		ListOperations<String, String>  listOpreations=redisTemplate.opsForList();
		List<String> list = listOpreations.range(key, 0, -1);
		if(list!=null&&list.size()>0) {
			listOpreations.trim(key, list.size(), -1);
		}
		return list;
	}


	@Override
	public Long addToList(String key, String value) {
		ListOperations<String, String>  listOpreations=redisTemplate.opsForList();
		return listOpreations.rightPush(key, value);
	}

	@Override
	public void zadd(String key,String value, double score) {
		ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
		zSetOperation.add(key, value, score);
	}

	@Override
	public void zAddAll(String key,Set<ZSetOperations.TypedTuple<String>> tuples) {
		ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
		zSetOperation.add(key,tuples);
	}

	@Override
	public void zrem(String key,String value) {
		ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
		zSetOperation.remove(key, value);
	}

	@Override
	public void zremArray(String key, String[] value) {
		ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
		zSetOperation.remove(key, value);
	}

	@Override
	public Set<String> getAllByScores(String key) {
		ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
		return zSetOperation.range(key, 0, -1);
	}

	@Override
	public Set<String> getSet(String key) {
		return redisTemplate.opsForSet().members(key);
	}
    
    @Override
    public Map<String, String> hGetKeysPipeline(Collection<String> keys, String field) {
		Map<String, String> hashMap = new HashMap<>();
		RedisSerializer keySerializer = redisTemplate.getKeySerializer();
		RedisSerializer hashKeySerializer = redisTemplate.getHashKeySerializer();
		List<Object> list = redisTemplate.executePipelined((RedisCallback<?>) connection -> {
			for (Object s : keys) {
				connection.hGet(keySerializer.serialize(s), hashKeySerializer.serialize(field));
			}
			return null;
		});
		
		Object[] objects = list.toArray();
		int i = 0;
		for (String s : keys) {
			Object object = objects[i++];
			if (Objects.isNull(object)) {
				continue;
			}
			hashMap.put(s, object.toString());
		}
		
		return hashMap;
    }
	
	@Override
	public void hSetPipeline(List<String> keys, String field, String value) {
		RedisSerializer<String> serializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
		redisTemplate.executePipelined((RedisCallback<String>) connection -> {
			for (int i = 0; i < keys.size(); i++) {
				connection.hSet(serializer.serialize(keys.get(i)), field.getBytes(StandardCharsets.UTF_8), value.getBytes(StandardCharsets.UTF_8));
			}
			return null;
		});
	}

	@Override
	public void resetSet(String keyName, List<String> newElements,Boolean isAppend){
		RedisSerializer keySerializer = redisTemplate.getKeySerializer();
		RedisSerializer valueSerializer = redisTemplate.getValueSerializer();
		redisTemplate.executePipelined((RedisCallback<?>) connection -> {
			if (!isAppend){
				connection.del(keySerializer.serialize(keyName));
			}
			for (String element : newElements) {
				connection.sAdd(keySerializer.serialize(keyName), valueSerializer.serialize(element));
			}
			return null;
		});
	}

	@Override
	public Map<String, Map<String, String>> getByHashIdsSlave(List<String> hashIds, List<String> fieldList) {
		Map<String, Map<String, String>> result=new HashMap<String,Map<String, String>>();
		List<Object> objects = new ArrayList<>(hashIds.size());
		try {
			objects = hMGetPipeline(hashIds, fieldList, redisTemplate);
		} catch (Exception e) {
			log.warn("getByHashIdsSlave异常信息="+e);
			throw new RuntimeException(e);
		}

		RedisSerializer<String> strSer = redisTemplate.getStringSerializer();
		for(int i=0;i<objects.size();i++){
			Object object=objects.get(i);
			if(object==null){
				continue;
			}
			Map<String, String> resulHash = new HashMap<>();
			List<byte[]> valueByteList = (List<byte[]>)object;
			for (int j=0;j<fieldList.size();j++) {
				resulHash.put(fieldList.get(j),strSer.deserialize(valueByteList.get(j)));
			}
			result.put(hashIds.get(i), resulHash);
		}
		return result;
	}

	@Override
	public Set<String> hkeys (String key) {
		HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
		return hashOperations.keys(key);
	}

	@Override
	public void hsetWithExpire (String key, String field, String value, long expireTime, TimeUnit timeUnit) {

		HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
		hashOperations.put(key, field, value);

		// 设置key的过期时间
		redisTemplate.expire(key, expireTime, timeUnit);
	}
}