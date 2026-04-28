package com.swd.ljdw.general.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.general.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author admin
 */
@Slf4j
@Service("redisService")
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
    public void add(String key, String value) {
        ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
        valueOperation.set(key, value);
    }

    @Override
    public Long decr(String key) {
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        Long res = redisTemplate.execute(new RedisCallback<Long>() {
            @Override
            public Long doInRedis(RedisConnection connection) throws DataAccessException {
                return connection.decr(keySerializer.serialize(key));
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
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();

        return hashOperations.get(hashId, key);
    }

    @Override
    public <T> List<T> hmget(String hashId, List<String> keys, Class<T> clazz) {
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
        return hashOperations.multiGet(hashId, keys).stream().map(v -> JSONObject.parseObject(v, clazz)).collect(Collectors.toList());
    }

    @Override
    public Map<String, String> getAll(String hashId) {
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();

        return hashOperations.entries(hashId);
    }

    @SuppressWarnings("unchecked")
    @Override
    public Map<String, Map<String, String>> getByHashIdsSlave(final List<String> hashIds, List<String> fieldList) {
        List<Object> objects = new ArrayList<>();
        try {
            objects = hMGetPipeline(hashIds, fieldList, redisTemplateSlave);
        } catch (Exception e) {
            log.warn("getByHashIdsSlave异常信息=" + e);
            throw new RuntimeException(e);
        }
        Map<String, Map<String, String>> result = new HashMap<>(objects.size() + 1);

        RedisSerializer<String> strSer = redisTemplateSlave.getStringSerializer();
        for (int i = 0; i < objects.size(); i++) {
            Object object = objects.get(i);
            if (object == null) {
                continue;
            }
            Map<String, String> resulHash = new HashMap<>();
            List<byte[]> valueByteList = (List<byte[]>) object;
            for (int j = 0; j < fieldList.size(); j++) {
                resulHash.put(fieldList.get(j), strSer.deserialize(valueByteList.get(j)));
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
     *
     * @param keys
     * @param fieldList
     * @param template
     * @return
     */
    @Deprecated
    private List<Object> hMGetPipeline(final List<String> keys, final List<String> fieldList, RedisTemplate<String, String> template) {
        final RedisSerializer keySerializer = template.getKeySerializer();
        final RedisSerializer hashKeySerializer = template.getHashKeySerializer();
        final List<byte[]> fields = new ArrayList<>(fieldList.size());
        for (String field : fieldList) {
            fields.add(hashKeySerializer.serialize(field));
        }

        final List<Object> result = template.execute(new RedisCallback<List<Object>>() {
            public List<Object> doInRedis(RedisConnection connection) throws DataAccessException {
                connection.openPipeline();
                byte[][] fieldsByte = new byte[fields.size()][];
                for (int i = 0; i < fieldsByte.length; i++) {
                    fieldsByte[i] = fields.get(i);
                }
                for (String keyStr : keys) {
                    byte[] key = keySerializer.serialize(keyStr);
                    connection.hMGet(key, fieldsByte);
                }

                List<Object> res = new ArrayList<>(keys.size());
                long t1 = System.currentTimeMillis();
                try {
                    res = connection.closePipeline();
                } catch (Exception e) {
                    long t = (System.currentTimeMillis() - t1) / 1000;
                    log.warn("getKeys连接时间=" + t + "秒，异常信息=" + e);
                }
                return res;
            }
        });

        return result;

    }

    /**
     * 管道批量获取
     */
    @SuppressWarnings({"rawtypes"})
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
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
        hashOperations.put(hashId, key, value);
    }

    @Override
    public void setAll(String hashId, Map<String, String> keyValues) {
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
        hashOperations.putAll(hashId, keyValues);
    }

    @Override
    public void setAll(String hashId, Map<String, String> keyValues, Integer seconds) {
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
        hashOperations.putAll(hashId, keyValues);
        redisTemplate.expire(hashId, seconds, TimeUnit.SECONDS);
    }

    @Override
    public void hset(List<String> hashIds, Map<String, String> keyValues) {
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        RedisSerializer hashKeySerializer = redisTemplate.getHashKeySerializer();
        RedisSerializer hashValueSerializer = redisTemplate.getHashValueSerializer();
        Map<byte[], byte[]> hashes = new HashMap<>();
        for (String key : keyValues.keySet()) {
            hashes.put(hashKeySerializer.serialize(key), hashValueSerializer.serialize(keyValues.get(key)));
        }

        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            for (String hashId : hashIds) {
                connection.hMSet(keySerializer.serialize(hashId), hashes);
            }
            return null;
        });
    }

    @Override
    public void hdel(List<String> hashIds, List<String> fieldList) {
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        RedisSerializer hashKeySerializer = redisTemplate.getHashKeySerializer();
        List<byte[]> byteList = fieldList.stream().map(v -> hashKeySerializer.serialize(v)).collect(Collectors.toList());
        byte[][] bytes = new byte[1][1];
        byte[][] bytes1 = byteList.toArray(bytes);

        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            for (String hashId : hashIds) {
                connection.hDel(keySerializer.serialize(hashId), bytes1);
            }
            return null;
        });
    }

    @Override
    public void hdel(String hashId, List<String> fieldList) {
        hdel(Arrays.asList(hashId), fieldList);
    }

    @Override
    public void andToList(String key, String value) {
        ListOperations<String, String> listOpreations = redisTemplate.opsForList();
        listOpreations.rightPush(key, value);
    }

    @Override
    public List<String> getList(String key) {
        ListOperations<String, String> listOpreations = redisTemplate.opsForList();
        return listOpreations.range(key, 0, -1);
    }

    @Override
    public void del(String hashId, String key) {
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
        hashOperations.delete(hashId, key);
    }

    @Override
    public Long increOne(String key) {
        ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
        return valueOperation.increment(key, 1);
    }

    @Override
    public Long decreOne(String key){
        ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
        return valueOperation.decrement(key, 1);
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
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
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
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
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
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        redisTemplate.executePipelined((RedisCallback<?>) connection -> {
            for (String s : keys) {
                connection.del(keySerializer.serialize(s));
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
    public TypedTuple<String> getLowScore(String key) {
        ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
        Set<TypedTuple<String>> tuples = zSetOperation.rangeWithScores(key, 0, 0);
        if (tuples == null || tuples.size() == 0) {
            return null;
        }
        return tuples.iterator().next();
    }

    @Override
    public Map<String, String> multiGet(String key, List<String> hashKeys) {
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
        List<String> list = hashOperations.multiGet(key, hashKeys);
        Map<String, String> result = new HashMap<String, String>();
        for (int i = 0; i < hashKeys.size(); i++) {
            result.put(hashKeys.get(i), list.get(i));
        }
        return result;
    }

    @Override
    public void zadd(String key, String value, double score) {
        ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
        zSetOperation.add(key, value, score);
    }

    @Override
    public void zrem(String key, List<String> values) {
        ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
        zSetOperation.remove(key, values.toArray(new String[0]));
    }

    @Override
    public Set<String> getAllFiled(String hashId) {
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
        return hashOperations.keys(hashId);
    }

    @Override
    public Set<String> scanTargetKeys(String key) {
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        String newKey = new String(keySerializer.serialize(key + "*"), StandardCharsets.UTF_8);
        return redisTemplate.execute((RedisCallback<Set<String>>) connection -> {
            Set<String> keysTmp = new HashSet<>();
            Cursor<byte[]> cursor = connection.scan(
                    ScanOptions.scanOptions().match(newKey).count(2000).build()
            );

            while (cursor.hasNext()) {
                keysTmp.add(new String(cursor.next()));
            }

            return keysTmp;
        });
    }

    @Override
    public HashMap<String, Object> hmGetPipeline(Set<String> keys, String field) {
        HashMap<String, Object> hashMap = new HashMap<>();
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        RedisSerializer hashKeySerializer = redisTemplate.getHashKeySerializer();
        List<Object> list = redisTemplate.executePipelined((RedisCallback<?>) connection -> {
            for (String s : keys) {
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
    public void hSetPipeline(LinkedList<String> hashKeys, String field, LinkedList<String> values) {
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        RedisSerializer hashKeySerializer = redisTemplate.getHashKeySerializer();
        RedisSerializer hashValueSerializer = redisTemplate.getHashValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            for (int i = 0; i < hashKeys.size(); i++) {
                connection.hSet(
                        keySerializer.serialize(hashKeys.get(i)),
                        hashKeySerializer.serialize(field),
                        hashValueSerializer.serialize(values.get(i)));
            }
            return null;
        });
    }

    @Override
    public List<String> popLeftBatch(String key, Integer size) {
        ListOperations<String, String> listOpreations = redisTemplate.opsForList();
        List<String> list = listOpreations.range(key, 0, size - 1);
        if (list != null && list.size() > 0) {
            listOpreations.trim(key, list.size(), -1);
        }
        return list;
    }

    @Override
    public <T> List<T> popLeftBatch(String key, Integer size, Class<T> clazz) {
        List<String> listStr = popLeftBatch(key, size);
        if (listStr == null || listStr.size() == 0) {
            return new ArrayList<>(0);
        }
        List<T> list = new ArrayList<>(listStr.size());
        for (String str : listStr) {
            list.add(JSONObject.parseObject(str, clazz));
        }
        return list;
    }

    @Override
    public Long listSize(String key) {
        ListOperations<String, String> listOpreations = redisTemplate.opsForList();
        return listOpreations.size(key);
    }

    @Override
    public <HK, HV> Cursor<Map.Entry<HK, HV>> hscan(String key, ScanOptions options) {
        HashOperations<String, HK, HV> hashOperations = redisTemplate.opsForHash();
        return hashOperations.scan(key, options);
    }

    @Override
    public Set<TypedTuple<String>> getAllWithScore(String key) {
        ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
        Set<TypedTuple<String>> tuples = zSetOperation.rangeWithScores(key, 0, -1);
        if(tuples==null||tuples.size()==0) {
            return null;
        }
        return tuples;
    }

    @Override
    public Map<String,  String> mGet(List<String> keys){
        List<String> strings = redisTemplate.opsForValue().multiGet(keys);
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < strings.size(); i++) {
            map.put(keys.get(i), strings.get(i));
        }
        return map;
    }


}