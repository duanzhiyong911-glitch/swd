package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.swd.ljdw.device.constant.EhcacheConstant;
import com.swd.ljdw.device.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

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

    @Override
    public Map<String, Map<String, String>> getByHashIds(final List<String> hashIds) {
        Map<String, Map<String, String>> result = new HashMap<String, Map<String, String>>();

        List<Object> objects = getKeys(hashIds);
        for (int i = 0; i < objects.size(); i++) {
            Object object = objects.get(i);
            if (object != null) {
                HashMap<String, String> resultMap = Hash_FormatResult((Map) object, redisTemplate);
                result.put(hashIds.get(i), resultMap);
            }
        }

        return result;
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
//        RedisSerializer<String> strSer = redisTemplateSlave.getStringSerializer();
        final RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();

        for (int i = 0; i < objects.size(); i++) {
            Object object = objects.get(i);
            if (object == null) {
                continue;
            }
            Map<String, String> resulHash = new HashMap<>();
            List<byte[]> valueByteList = (List<byte[]>) object;
            for (int j = 0; j < fieldList.size(); j++) {
                resulHash.put(fieldList.get(j), keySerializer.deserialize(valueByteList.get(j)));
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
    @SuppressWarnings("unchecked")
    @Deprecated
    private List<Object> hMGetPipeline(final List<String> keys, final List<String > fieldList, RedisTemplate<String, String> template) {
        final RedisSerializer<String> strSer = (RedisSerializer<String>) template.getHashKeySerializer();
//        final RedisSerializer<String> keySer = (RedisSerializer<String>) template.getKeySerializer();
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

    /**
     * 解析
     */
    @SuppressWarnings("rawtypes")
    private HashMap<String, String> Hash_FormatResult(Map byteHashMap, RedisTemplate<String, String> template) {
        final RedisSerializer proSer = template.getHashKeySerializer();
        final RedisSerializer valueSer = template.getHashValueSerializer();
        Set<Map.Entry<byte[], byte[]>> set = byteHashMap.entrySet();
        HashMap<String, String> resulHash = new HashMap<>();
        for (Map.Entry<byte[], byte[]> kv : set) {
            resulHash.put(proSer.deserialize(kv.getKey()).toString(), valueSer.deserialize(kv.getValue()).toString());
        }
        return resulHash;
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
    public void hSetNxTTL(String hashId, String key, String value, long timeout, TimeUnit timeUnit) {
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
        Boolean flag = hashOperations.putIfAbsent(hashId, key, value);
        if (flag) {
            redisTemplate.expire(hashId, timeout, timeUnit);
        }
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
    @SuppressWarnings("unchecked")
    public void hsetBatch(Map<String, Map<String, String>> values){
        Map<String, Map<byte[], byte[]>> newValues = Maps.newHashMap();
        for (String key : values.keySet()) {
            Map<String, String> keyValues = values.get(key);
            Map<byte[], byte[]> newKeyValues = new HashMap<>();
            for (String key1 : keyValues.keySet()) {
                newKeyValues.put(key1.getBytes(StandardCharsets.UTF_8), keyValues.get(key1).getBytes(StandardCharsets.UTF_8));
            }
            newValues.put(key, newKeyValues);
        }

        final RedisSerializer<String> serializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            newValues.forEach((k, v) -> {
                 connection.hMSet(serializer.serialize(k), v);
            });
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
    public void hdel(String hashId, List<String> fieldList) {
        hdel(Arrays.asList(hashId), fieldList);
    }

    @Override
    public void andToList(String key, String value) {
        ListOperations<String, String> listOpreations = redisTemplate.opsForList();
        listOpreations.rightPush(key, value);
    }

    @Override
    public void addToSet(String key, String value) {
        SetOperations<String, String> stringStringSetOperations = redisTemplate.opsForSet();
        stringStringSetOperations.add(key,value);
    }

    @Override
    public void delToSet(String key, String value) {
        SetOperations<String, String> stringStringSetOperations = redisTemplate.opsForSet();
        stringStringSetOperations.remove(key,value);
    }

    @Override
    public boolean containToSet(String key, String value){
        SetOperations<String, String> stringStringSetOperations = redisTemplate.opsForSet();
        return stringStringSetOperations.isMember(key,value);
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
        // 如果键不存在，则设置键的值为给定的值。
        // 如果键已经存在，则不会进行任何操作，保留原来的值。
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

    @SuppressWarnings("unchecked")
    @Override
    public Map<String, String> getPipeline(List<String> keys) {
        Map<String, String> hashMap = new HashMap<>();
        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        List<Object> list = redisTemplate.executePipelined((RedisCallback<?>) connection -> {
            for (String s : keys) {
                connection.get(keySerializer.serialize(s));
            }
            return null;
        });

        Object[] objects = list.toArray();
        int i = 0;
        for (String key : keys) {
            Object object = objects[i++];
            if (Objects.isNull(object)) {
                continue;
            }
            hashMap.put(key, object.toString());
        }
        return hashMap;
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
    @CachePut(value = EhcacheConstant.FINVE_SECOND_DEVICE_CACHE, key = "'members_'+#key", cacheManager = "ehCacheCacheManager")
    public Set<String> members(String key) {
        SetOperations<String, String> setOperations = redisTemplate.opsForSet();
        return setOperations.members(key);
    }

    @Override
    public Boolean isMember(String key, String value) {
        SetOperations<String, String> setOperations = redisTemplate.opsForSet();
        return setOperations.isMember(key, value);
    }

    @Override
    public void multiSet(Map<String, String> keys) {
        ValueOperations<String, String> valueOperations = redisTemplate.opsForValue();
        valueOperations.multiSet(keys);
    }

    @Override
    public Long scard(String key) {
        SetOperations<String, String> setOperations = redisTemplate.opsForSet();
        return setOperations.size(key);
    }

    @Override
    public Map<String, String> hgetMultiFields(String hashKey, List<String> fields) {
        HashOperations<String, String, String> hashOps = redisTemplateSlave.opsForHash();
        List<String> objects = hashOps.multiGet(hashKey, fields);

        Map<String, String> result = new HashMap<>();
        for (int i = 0; i < fields.size(); i++) {
            String val = objects.get(i);
            if (Objects.isNull(val)) {
                continue;
            }
            result.put(fields.get(i), val);
        }
        return result;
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
    public List<String> multiGet(List<String> keys) {
        return redisTemplate.opsForValue().multiGet(keys);
    }

    @Override
    public void zadd(String key, String value, double score) {
        ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
        zSetOperation.add(key, value, score);
    }

    @Override
    public void zrem(String key, String value) {
        ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
        zSetOperation.remove(key, value);
    }

    @Override
    public Set<String> getAllFiled(String hashId) {
        HashOperations<String, String, String> hashOperations = redisTemplate.opsForHash();
        return hashOperations.keys(hashId);
    }

    @Override
    public Set<String> scanTargetKeys(String key) {
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        return redisTemplate.execute((RedisCallback<Set<String>>) connection -> {
            Set<String> keysTmp = new HashSet<>();
            byte[] serializedKey = keySerializer.serialize(key + "*");
            String s = new String(serializedKey, StandardCharsets.UTF_8);
            Cursor<byte[]> cursor = connection.scan(
                    ScanOptions.scanOptions().match(s).count(2000).build()
            );

            while (cursor.hasNext()) {
                keysTmp.add(new String(cursor.next()));
            }

            return keysTmp;
        });
    }

    @Override
    public Map<String, String> hmGetPipeline(Set<String> keys, String field) {
        if (keys == null || keys.isEmpty()) {
            return Collections.emptyMap();
        }
        HashMap<String, String> hashMap = new HashMap<>();
        RedisSerializer hashKeySerializer = redisTemplate.getHashKeySerializer();
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        byte[] fieldBytes = hashKeySerializer.serialize(field);
        
        // 分批次处理键，避免一次性处理过多键
        int batchSize = 1000; // 每批次处理1000个键
        List<String> keysList = new ArrayList<>(keys);
        int totalSize = keysList.size();
        int startIndex = 0;
        
        while (startIndex < totalSize) {
            int endIndex = Math.min(startIndex + batchSize, totalSize);
            List<String> batchKeys = keysList.subList(startIndex, endIndex);
            
            List<Object> list = redisTemplate.executePipelined((RedisCallback<?>) connection -> {
                for (String s : batchKeys) {
                    connection.hGet(keySerializer.serialize(s), fieldBytes);
                }
                return null;
            });
            
            int i = 0;
            for (String s : batchKeys) {
                Object object = list.get(i++);
                if (Objects.isNull(object)) {
                    continue;
                }
                hashMap.put(s, object.toString());
            }
            
            startIndex = endIndex;
        }

        return hashMap;
    }

    @Override
    public void hSetPipeline(LinkedList<String> hashKeys, String field, LinkedList<String> values) {
        RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        RedisSerializer<String> hashKeySerializer = (RedisSerializer<String>) redisTemplate.getHashKeySerializer();
        RedisSerializer<String> hashValueSerializer = (RedisSerializer<String>) redisTemplate.getHashValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            for (int i = 0; i < hashKeys.size(); i++) {
                connection.hSet(keySerializer.serialize(hashKeys.get(i)),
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
    public void sResetPipeline(Map<String, List<String>> map) {
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        RedisSerializer valueSerializer = redisTemplate.getValueSerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            for (Map.Entry<String, List<String>> entry : map.entrySet()) {
                byte[] keyByteArr = keySerializer.serialize(entry.getKey());
                connection.del(keyByteArr);
                List<String> list = entry.getValue();
                if (!CollectionUtils.isEmpty(list)) {
                    byte[][] valueByteArr = new byte[list.size()][];
                    for (int i = 0; i < list.size(); i++) {
                        valueByteArr[i] = valueSerializer.serialize(list.get(i));
                    }
                    connection.sAdd(keyByteArr, valueByteArr);
                }
            }
            return null;
        });
    }

    @Override
    public Map<String, String> hGetFieldsPipeline(String key, List<String> fields) {
        Map<String, String> hashMap = new HashMap<>();
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        RedisSerializer hashKeySerializer = redisTemplate.getHashKeySerializer();
        List<Object> list = redisTemplate.executePipelined((RedisCallback<?>) connection -> {
            for (String field : fields) {
                connection.hGet(keySerializer.serialize(key), hashKeySerializer.serialize(field));
            }
            return null;
        });

        Object[] objects = list.toArray();
        int i = 0;
        for (String field : fields) {
            Object object = objects[i++];
            if (Objects.isNull(object)) {
                continue;
            }
            hashMap.put(field, object.toString());
        }

        return hashMap;
    }

    @Override
    public Set<String> getSet(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    @Override
    public void addSet(String key, Collection<String> value) {
        //TODO 批量插入
        for (String string : value) {
            redisTemplate.opsForSet().add(key, string);
        }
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

    /**
     * Hash
     *
     * @param key       Redis key
     * @param field     Hash field
     * @param increment 增量值（正数增加，负数减少）
     * @return 自增后的值
     */
    public Long hIncrBy(String key, String field, long increment) {
        return redisTemplate.opsForHash().increment(key, field, increment);
    }

    /**
     * 获取有序集合指定范围的成员
     *
     * @param key   键
     * @param start 开始位置
     * @param end   结束位置
     * @return 成员集合
     */
    @Override
    public Set<String> zrange(String key, long start, long end) {
        ZSetOperations<String, String> zSetOperations = redisTemplate.opsForZSet();
        return zSetOperations.range(key, start, end);
    }

    /**
     * 根据分数范围获取有序集合成员
     *
     * @param key    键
     * @param min    最小分数
     * @param max    最大分数
     * @param offset 偏移量
     * @param count  数量限制
     * @return 成员集合
     */
    @Override
    public Set<String> zrangeByScore(String key, double min, double max, long offset, long count) {
        ZSetOperations<String, String> zSetOperations = redisTemplate.opsForZSet();
        return zSetOperations.rangeByScore(key, min, max, offset, count);
    }


    /**
     * 按分数范围获取有序集合元素
     * @param key 键
     * @param minScore 最小分数
     * @param maxScore 最大分数
     * @param offset 偏移量
     * @param count 数量
     * @return 元素集合
     */
    @Override
    public Set<String> zRangeByScore(String key, double minScore, double maxScore, long offset, long count) {
        try {
            return redisTemplate.opsForZSet().rangeByScore(key, minScore, maxScore, offset, count);
        } catch (Exception e) {
            log.error("按分数范围获取有序集合元素异常：key={}", key, e);
            return null;
        }
    }

    /**
     * 批量移除有序集合元素
     * @param key 键
     * @param values 要移除的值列表
     */
    @Override
    public void zRemove(String key, List<String> values) {
        try {
            final RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
            redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                byte[] rawKey = keySerializer.serialize(key);
                for (String value : values) {
                    connection.zRem(rawKey, value.getBytes(StandardCharsets.UTF_8));
                }
                return null;
            });
        } catch (Exception e) {
            log.error("批量移除有序集合元素异常：key={}, size={}", key, values.size(), e);
        }
    }

    /**
     * 批量添加有序集合元素
     * @param key 键
     * @param items 元素列表，包含值和分数
     */
    @Override
    public void zAdd(String key, List<ZSetItem> items) {
        try {
            final RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
            redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                byte[] rawKey = keySerializer.serialize(key);
                for (ZSetItem item : items) {
                    connection.zAdd(rawKey, item.getScore(), item.getValue().getBytes(StandardCharsets.UTF_8));
                }
                return null;
            });
        } catch (Exception e) {
            log.error("批量添加有序集合元素异常：key={}, size={}", key, items.size(), e);
        }
    }

    /**
     * 获取有序集合大小
     * @param key 键
     * @return 集合大小
     */
    @Override
    public Long zSize(String key) {
        try {
            return redisTemplate.opsForZSet().size(key);
        } catch (Exception e) {
            log.error("获取有序集合大小异常：key={}", key, e);
            return 0L;
        }
    }

    /**
     * 按分数范围移除有序集合元素
     * @param key 键
     * @param minScore 最小分数
     * @param maxScore 最大分数
     */
    @Override
    public void zRemoveRangeByScore(String key, double minScore, double maxScore) {
        try {
            final RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
            redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
                byte[] rawKey = keySerializer.serialize(key);
                connection.zRemRangeByScore(rawKey, minScore, maxScore);
                return null;
            });
        } catch (Exception e) {
            log.error("按分数范围移除有序集合元素异常：key={}", key, e);
        }
    }

    /**
     * ZSet元素封装类
     */
    public static class ZSetItem {
        private final String value;
        private final double score;

        public ZSetItem(String value, double score) {
            this.value = value;
            this.score = score;
        }

        public String getValue() {
            return value;
        }

        public double getScore() {
            return score;
        }
    }


    @Override
    public Map<String, String> hGetMultiplePipeline(String carStatusHashKey,
                                                    String carStatusField,
                                                    String entTreeKey,
                                                    String entId) {
        RedisSerializer keySerializer = redisTemplate.getKeySerializer();
        RedisSerializer hashKeySerializer = redisTemplate.getHashKeySerializer();
        List<Object> results = redisTemplate.executePipelined((RedisCallback<?>) connection -> {
            connection.hGet(keySerializer.serialize(carStatusHashKey), hashKeySerializer.serialize(carStatusField));
            connection.hGet(keySerializer.serialize(entTreeKey), hashKeySerializer.serialize(entId));
            return null;
        });
        // 处理结果（自动转换为String类型）
        Map<String, String> resultMap = new HashMap<>(2);
        if (results != null && results.size() >= 2) {
            resultMap.put(carStatusHashKey, results.get(0) != null ? results.get(0).toString() : null);
            resultMap.put(entTreeKey, results.get(1) != null ? results.get(1).toString() : null);
        }
        return resultMap;
    }
}