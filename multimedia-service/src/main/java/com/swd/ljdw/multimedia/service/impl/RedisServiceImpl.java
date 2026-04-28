package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service("redisService")
public class RedisServiceImpl implements RedisService {

	private boolean checkDefaultForVoice = true;

	@Autowired
	private RedisTemplate<String, String> redisTemplate;

	@Autowired
	private RedisTemplate<String, String> redisTemplateSlave;

	@Autowired(required = false)
	@Qualifier("voiceRedisTemplate")
	private RedisTemplate<String, String> voiceRedisTemplate;

    @Autowired(required = false)
    @Qualifier("stringRedisTemplateForOnlyMaster")
    private StringRedisTemplate stringRedisTemplateForOnlyMaster;

	@PostConstruct
	public void init() {
		String str = get(RedisConstant.CHECK_DEFAULT_FOR_VOICE);
		if (StringUtil.isNotBlank(str)) {
			checkDefaultForVoice = Boolean.parseBoolean(str);
		}
		log.info("录音内容是否检测默认redis标识：{}", checkDefaultForVoice);
	}

	@Override
	public Set<String> members(String key) {
		SetOperations<String, String> setOperations = redisTemplate.opsForSet();
		return setOperations.members(key);
	}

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
    public String getFromMasterDefault(String key) {
        if (Objects.isNull(stringRedisTemplateForOnlyMaster)) {
            return get(key);
        }
        ValueOperations<String, String> valueOperation = stringRedisTemplateForOnlyMaster.opsForValue();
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
	public Map<String, String> getAll(String hashId) {
		HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();

		return hashOperations.entries(hashId);
	}


	@SuppressWarnings("unchecked")
	@Override
	public Map<String, Map<String, String>> getByHashIdsSlave(final List<String> hashIds, List<String> fieldList) {
		Map<String, Map<String, String>> result=new HashMap<String,Map<String, String>>();
		List<Object> objects = new ArrayList<>(hashIds.size());
		try {
			objects = hMGetPipeline(hashIds, fieldList, redisTemplateSlave);
		} catch (Exception e) {
			log.warn("getByHashIdsSlave异常信息="+e);
			throw new RuntimeException(e);
		}

		RedisSerializer<String> strSer = redisTemplateSlave.getStringSerializer();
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
	public List<String> getList(String key) {
		ListOperations<String, String>  listOpreations=redisTemplate.opsForList();
		return listOpreations.range(key, 0, -1);
	}

	@Override
	public List<String> getVoiceList(String key) {
		RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
		ListOperations<String, String> listOperations = template.opsForList();
		return listOperations.range(key, 0, -1);
	}

	@Override
	public List<String> lRangeVoice(String key, Integer start, Integer end) {
		RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
		ListOperations<String, String> listOperations = template.opsForList();
		return listOperations.range(key, start, end);
	}

	@Override
	public void leftPushVoice(String key, String value) {
		RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
		ListOperations<String, String> listOperations = template.opsForList();
		listOperations.leftPush(key, value);
	}

	public Boolean executeBatchSaveVoiceInfo(String mergeVoiceListKey, String inputFilePath, String sessionCollectionKey,
											 String sessionId, String sessionInfoKey, String sessionInfoJson) {

		String luaScript = "redis.call('RPUSH', KEYS[1], ARGV[1]);" +
				"redis.call('SADD', KEYS[2], ARGV[2]);" +
				"redis.call('SET', KEYS[3], ARGV[3]);" +
				"return 'OK';";
		// Define keys and values
		List<String> keys = Arrays.asList(mergeVoiceListKey, sessionCollectionKey, sessionInfoKey);
		List<String> args = Arrays.asList(inputFilePath, sessionId, sessionInfoJson);
		RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
		RedisScript<String> script = RedisScript.of(luaScript, String.class);
		String result = template.execute(script, keys, args.toArray());
		if ("OK".equals(result)) {
			return true;
		}
		return false;
	}

	@Override
	public void zadd(String key,String value, double score) {
		RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
		ZSetOperations<String, String> zSetOperation = template.opsForZSet();
		zSetOperation.add(key, value, score);
	}

	@Override
	public List<String> getAndRemoveAll(String key, String sessionSetKey, String sessionInfoKey,String setValueToRemove){
		// Lua脚本
		String script = "local list = redis.call('LRANGE', KEYS[1], 0, -1); " +
				"redis.call('DEL', KEYS[1]); " +
				"redis.call('SREM', KEYS[2], ARGV[1]); " +
				"redis.call('DEL', KEYS[3]); " +
				"return list;";
		RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
		RedisScript<List> redisScript = new DefaultRedisScript<>(script, List.class);
		// 执行Lua脚本
		List<String> result = template.execute(redisScript, Arrays.asList(key, sessionSetKey ,sessionInfoKey),setValueToRemove);
		return result;
	}

	/**
	 * 从 Redis 列表中弹出指定数量的元素，使用 Lua 脚本保证原子性
	 *
	 * @param key   Redis 列表的键
	 * @param count 要弹出的元素个数
	 * @return 弹出的元素列表
	 */
	public List<String> popElementsIfEnough(String key, long count) {
		String script = "local list_length = redis.call('LLEN', KEYS[1]); " +
				"if list_length >= tonumber(ARGV[1]) then " +
				"    local result = redis.call('LRANGE', KEYS[1], 0, ARGV[1] - 1); " +
				"    redis.call('LTRIM', KEYS[1], ARGV[1], -1); " +
				"    return result; " +
				"elseif list_length == 0 then " +
				"    return {}; " +
				"else " +
				"    return {}; " +
				"end";
		RedisScript<List> redisScript = new DefaultRedisScript<>(script, List.class);
		RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
		return (List<String>) template.execute(redisScript, Collections.singletonList(key), String.valueOf(count));
	}

	@Override
	public Long listSize(String key) {
		ListOperations<String, String> listOperations = redisTemplate.opsForList();
		return listOperations.size(key);
	}

	@Override
	public Long voiceListSize(String key) {
		RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
		ListOperations<String, String> listOperations = template.opsForList();
		return listOperations.size(key);
	}

	@Override
	public void del(String hashId, String key) {
		HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
		hashOperations.delete(hashId, key);
	}

	@Override
	public void delVoice(String key) {
		RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
		template.delete(key);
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
	public Set smber(String key) {
		Set<String> members = redisTemplate.opsForSet().members(key);
		return members;
	}

	@Override
	public void sunionAndStore(String key, String otherKey) {
		SetOperations<String, String> setOperations = redisTemplate.opsForSet();
		setOperations.unionAndStore(key, otherKey, key);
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
	public Long decrement(String key, long delta) {
		return redisTemplate.opsForValue().decrement(key, delta);
	}

	@Override
	public ZSetOperations.TypedTuple<String> getLowScore(String key) {
		ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
		Set<ZSetOperations.TypedTuple<String>> tuples = zSetOperation.rangeWithScores(key, 0, 0);
		if(tuples==null||tuples.size()==0) {
			return null;
		}
		return tuples.iterator().next();
	}

	@Override
	public void zrem(String key,String value) {
		ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
		zSetOperation.remove(key, value);
	}

	@Override
	public Set<String> getSetList(String key) {
		SetOperations<String, String> stringStringSetOperations = redisTemplate.opsForSet();
		return  stringStringSetOperations.members(key);
	}

	@Override
	public Pair<Boolean, String> getVoice(String key) {
		String res = null;
		boolean isDefault = true;
		if (checkDefaultForVoice) {
			res = get(key);
		}
		if (StringUtil.isBlank(res) && Objects.nonNull(voiceRedisTemplate)) {
			ValueOperations<String, String> valueOperation = voiceRedisTemplate.opsForValue();
			res = valueOperation.get(key);
			isDefault = false;
		}
		return Pair.of(isDefault, res);
	}

	@Override
	public void delVoice(String key, Boolean isDefault) {
		if (isDefault) {
			del(key);
		} else {
			voiceRedisTemplate.delete(key);
		}
	}

}