local lockTime = ARGV[1]

if redis.call("exists", KEYS[1]) == 0 then
    -- 不存在，获取锁
    redis.call("setnx", KEYS[1], "1");
    -- 设置ttl
    redis.call("expire", KEYS[1], lockTime);
    return true;
end;
return false;

-- 可重入锁demo
--local threadId = ARGV[1]
--local lockTime = ARGV[2]

-- 判断锁是否存在
--if redis.call("exists", KEYS[1]) == 0 then
--    -- 不存在，获取锁
--    redis.call("hset", KEYS[1], threadId, "1");
--    -- 设置ttl
--    redis.call("expire", KEYS[1], lockTime);
--    return true;
--end;

-- 锁存在判断是否属于自己
--if redis.call("hexists", KEYS[1], threadId) == 1 then
--    -- 属于自己计数器自增
--    redis.call("hincrby", KEYS[1], threadId, "1");
--    -- 重置ttl
--    redis.call("expire", KEYS[1], lockTime);
--    return true;
--end;
-- 此时说明锁不是自己的，获取失败
--return false;
