package com.swd.ljdw.protocol.service.impl;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.Tracer;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.config.SaasRedisConfig;
import com.swd.ljdw.protocol.config.ToCRedisConfig;
import com.swd.ljdw.protocol.config.ToCVoiceRedisConfig;
import com.swd.ljdw.protocol.constant.PlatformFlag;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Slf4j
@Service("redisService")  
public class RedisServiceImpl implements RedisService {
	@Autowired
	@Qualifier(SaasRedisConfig.TEMPLATE)
	private RedisTemplate<String, String> saasRedisTemplate;
	@Autowired
	@Qualifier(ToCRedisConfig.TEMPLATE)
	private RedisTemplate<String, String> toCRedisTemplate;
    @Autowired(required = false)
	@Qualifier(ToCVoiceRedisConfig.TEMPLATE)
    private RedisTemplate<String, String> toCVoiceRedisTemplate;

	private static final ScanOptions SET_SCAN_OPTIONS = ScanOptions.scanOptions().count(20).build();

    private static final Map<RedisTemplate<String, String>, String> RESOURCE_MAP = new HashMap<>();

    @PostConstruct
    private void init() {
        if (Objects.nonNull(saasRedisTemplate)) {
            RESOURCE_MAP.put(saasRedisTemplate, SaasRedisConfig.TEMPLATE);
        }
        if (Objects.nonNull(toCRedisTemplate)) {
            RESOURCE_MAP.put(toCRedisTemplate, ToCRedisConfig.TEMPLATE);
        }
        if (Objects.nonNull(toCVoiceRedisTemplate)) {
            RESOURCE_MAP.put(toCVoiceRedisTemplate, ToCVoiceRedisConfig.TEMPLATE);
        }
    }

    private void warp(RedisTemplate<String, String> redisTemplate, Runnable runnable) {
        String resource = RESOURCE_MAP.get(redisTemplate);
        if (StringUtils.isBlank(resource)) {
            runnable.run();
            return;
        }

        Entry entry = null;
        try {
            entry = SphU.entry(resource);
            runnable.run();
        } catch (Throwable t) {
            if (!BlockException.isBlockException(t)) {
                Tracer.trace(t);
                log.error("Redis异常{}", t.getMessage());
            }
            throw new RuntimeException(t);
        } finally {
            if (entry != null) {
                entry.exit();
            }
        }
    }

    private <R> R warp(RedisTemplate<String, String> redisTemplate, Supplier<R> supplier) {
        String resource = RESOURCE_MAP.get(redisTemplate);
        if (StringUtils.isBlank(resource)) {
            return supplier.get();
        }

        Entry entry = null;
        try {
            entry = SphU.entry(resource);
            return supplier.get();
        } catch (Throwable t) {
            if (!BlockException.isBlockException(t)) {
                Tracer.trace(t);
                log.error("Redis异常{}", t.getMessage());
            }
            throw new RuntimeException(t);
        } finally {
            if (entry != null) {
                entry.exit();
            }
        }
    }

	@Override
	public void add(String key,String value) {
        RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
            valueOperation.set(key, value);
        });
	}

	@Override
	public Long increOne(String key) {
        RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        return warp(redisTemplate, () -> {
            ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
            return valueOperation.increment(key, 1);
        });
	}
	
	@Override
	public String get(String key) {
        RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        return warp(redisTemplate, () -> {
            ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
            return valueOperation.get(key);
        });
	}

	@Override
	public String get(String hashId, String key) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        return warp(redisTemplate, () -> {
            HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
            return hashOperations.get(hashId, key);
        });
	}

    @Override
    public String hgetByPlatform(Integer platformFlag, String hashId, String key) {
        if(Objects.isNull(platformFlag)){
            platformFlag =PlatformFlag.SAAS;
        }
        RedisTemplate<String, String> redisTemplate = getRedisTemplate(platformFlag);
        return warp(redisTemplate, () -> {
            HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
            return hashOperations.get(hashId, key);
        });
    }

	@Override
	public Map<String, String> getAll(String hashId) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        return warp(redisTemplate, () -> {
            HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
            return hashOperations.entries(hashId);
        });
	}

	@Override
	public void add(String key, String value, Integer seconds) {
        RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
            valueOperation.set(key, value, seconds, TimeUnit.SECONDS);
        });
	}
	
	@Override
	public void del(String key) {
        RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            redisTemplate.delete(key);
        });
	}

	@Override
	public void del(String hashId, String key) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
            hashOperations.delete(hashId, key);
        });
	}

    @Override
    @SuppressWarnings("unchecked")
    public void hset(List<String> hashIds, Map<String,String> keyValues){
        Map<byte[], byte[]> hashes = new HashMap<>();
        for (String key : keyValues.keySet()) {
            hashes.put(key.getBytes(StandardCharsets.UTF_8), keyValues.get(key).getBytes(StandardCharsets.UTF_8));
        }
        RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        final RedisSerializer<String> serializer = (RedisSerializer<String>) redisTemplate.getKeySerializer();
        redisTemplate.executePipelined((RedisCallback<String>) connection -> {
            for (String hashId : hashIds) {
                connection.hMSet(serializer.serialize(hashId), hashes);
            }
            return null;
        });
    }
	@Override
	public void set(String hashId, String key, String value) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
            hashOperations.put(hashId, key, value);
        });
	}

	@Override
	public void setAll(String hashId, Map<String,String> keyValues) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
            hashOperations.putAll(hashId, keyValues);
        });
	}

	@Override
	public List<String> getList(String key) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        return warp(redisTemplate, () -> {
            ListOperations<String, String>  listOperations=redisTemplate.opsForList();
            return listOperations.range(key, 0, -1);
        });
	}

	@Override
	public void zadd(String key,String value, double score) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
            zSetOperation.add(key, value, score);
        });
	}

	@Override
	public void sadd(String key, String value) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            SetOperations<String, String> setOperations = redisTemplate.opsForSet();
            setOperations.add(key, value);
        });
	}

	@Override
	public Set<String> getSet(String key) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        return warp(redisTemplate, () -> {
            SetOperations<String, String> setOperations = redisTemplate.opsForSet();
            Set<String> resSet = new HashSet<>();
            try (Cursor<String> scan = setOperations.scan(key, SET_SCAN_OPTIONS)) {
                while (scan.hasNext()) {
                    resSet.add(scan.next());
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            return resSet;
        });
	}

	@Override
	public List<Integer> getSupplementList(String fileId, int chunkNum) {
		Set<String> receivedSet = getSet(RedisConstant.ATTACH_FILE_SET_KEY_PREFIX + fileId);
		log.debug("receivedSet {}", JSON.toJSONString(receivedSet));
		List<Integer> supplementList = new ArrayList<>(chunkNum);
		for (int index = 0; index < chunkNum; index++) {
			if (!receivedSet.contains(Objects.toString(index))) {
				supplementList.add(index);
			}
		}
		return supplementList;
	}

	@Override
	public void setAll(String hashId, Map<String, String> keyValues, Integer seconds) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            HashOperations<String,String,String> hashOperations = redisTemplate.opsForHash();
            hashOperations.putAll(hashId, keyValues);
            redisTemplate.expire(hashId, seconds, TimeUnit.SECONDS);
        });
	}

	@Override
	public void addVoice(String key, String value, Integer seconds) {
		RedisTemplate<String, String> template = getVoiceRedisTemplate();
		template = Objects.isNull(template) ? getRedisTemplate() : template;
        RedisTemplate<String, String> finalTemplate = template;
        warp(finalTemplate, () -> {
            ValueOperations<String, String> valueOperation = finalTemplate.opsForValue();
            valueOperation.set(key, value, seconds, TimeUnit.SECONDS);
        });
	}

	@Override
	public Long getListLength(String key) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        return warp(redisTemplate, () -> {
            ListOperations<String, String>  listOpreations=redisTemplate.opsForList();
            return listOpreations.size(key);
        });
	}

	@Override
	public Double zScore(String key, String value) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        return warp(redisTemplate, () -> {
            ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
            return zSetOperation.score(key, value);
        });
	}

	@Override
	public void rightPush(String key, String value) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            ListOperations<String, String>  listOpreations = redisTemplate.opsForList();
            listOpreations.rightPush(key, value);
        });
	}

	@Override
	public void zrem(String key, String value) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            ZSetOperations<String, String> zSetOperation = redisTemplate.opsForZSet();
            zSetOperation.remove(key, value);
        });
	}

    @Override
	public String getInPlatform(String key, Integer platformFlag) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate(platformFlag);
        return warp(redisTemplate, () -> {
            ValueOperations<String, String> valueOperation = redisTemplate.opsForValue();
            return valueOperation.get(key);
        });
    }

    @Override
    public boolean hasKeyInPlatform(String key, Integer platformFlag) {
        RedisTemplate<String, String> redisTemplate = getRedisTemplate(platformFlag);
        return warp(redisTemplate, () -> redisTemplate.hasKey(key));
	}

	@Override
	public void expire(String key, Integer seconds) {
		RedisTemplate<String, String> redisTemplate = getRedisTemplate();
        warp(redisTemplate, () -> {
            redisTemplate.expire(key, seconds, TimeUnit.SECONDS);
        });
	}

	private RedisTemplate<String, String> getRedisTemplate() {
		Integer platformFlag = PlatformFlagContext.get();
		return getRedisTemplate(platformFlag);
	}

	private RedisTemplate<String, String> getRedisTemplate(Integer platformFlag) {
		if (Objects.equals(platformFlag, PlatformFlag.SAAS)) {
			return saasRedisTemplate;
		}
		if (Objects.equals(platformFlag, PlatformFlag.TO_C)) {
			return toCRedisTemplate;
		}
		throw new UnsupportedOperationException(String.format("暂不支持PlatformFlag[%s]相关操作", platformFlag));
	}

	private RedisTemplate<String, String> getVoiceRedisTemplate() {
		Integer platformFlag = PlatformFlagContext.get();
		if (Objects.equals(platformFlag, PlatformFlag.SAAS)) {
			return null;
		}
		if (Objects.equals(platformFlag, PlatformFlag.TO_C)) {
			return toCVoiceRedisTemplate;
		}
		throw new UnsupportedOperationException(String.format("暂不支持PlatformFlag[%s]相关操作", platformFlag));
	}
}