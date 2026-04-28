-- 判断锁是否是自己的
if redis.call("exists",KEYS[1]) == 0 then
    -- 不是自己的直接返回
    return false;
else
    -- 释放锁
    redis.call("del",KEYS[1]);
    return true;
end;

-- 可重入锁demo
--local threadId = ARGV[1]
--local lockTime = ARGV[2]
--
-- 判断锁是否是自己的
--if (redis.call("hexists",KEYS[1],threadId) == 0) then
--    -- 不是自己的直接返回
--    return false;
--end;
--
-- 说明锁是自己的计数器-1
--local count = redis.call("hincrby",KEYS[1],threadId,-1);
--
-- 判断计数器是否为0
--if (count > 0) then
--    -- 还有别的线程占用，不能释放锁，重置有效期
--    redis.call("expire",KEYS[1],lockTime);
--    return false;
--else
--    -- 释放锁
--    redis.call("del",KEYS[1]);
--end;