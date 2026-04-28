package com.swd.ljdw.function.pack.util;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 分布式锁
 * @author ivanhuang
 */
@Slf4j
@Component
public class RedissonUtils {

    @Value("${redisson.lockTimeOut}")
    private Integer lockTimeOut;

    @Value("${redisson.lockWaitTime}")
    private Integer lockWaitTime;

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 加锁带看门狗
     */
    public Boolean tryLockWithDog(String lockName) {
        if (redissonClient == null) {
            log.info("redissonClient is null");
            return false;
        }
        try {
            RLock lock = redissonClient.getLock(lockName);
            // 锁30秒后自动释放，并开启看门狗
            boolean isGet = lock.tryLock(lockTimeOut, TimeUnit.SECONDS);
            if(isGet == true){
                log.info("Thread [{}] redisson lock [{}] success", Thread.currentThread().getName(), lockName);
                // 加锁成功
                return true;
            }else {
                log.warn("Thread [{}] redisson lock [{}] fail", Thread.currentThread().getName(), lockName);
                // 加锁失败
                return false;
            }
        } catch (Exception e) {
            log.error("lock [{}] Exception:", lockName, e);
            return false;
        }
    }

    /**
     * 加锁不带看门狗，加最长等待锁时间
     */
    public Boolean tryLockWithoutDog(String lockName) {
        if (redissonClient == null) {
            log.info("redissonClient is null");
            return false;
        }
        try {
            RLock lock = redissonClient.getLock(lockName);
            //锁30秒后自动释放，且最长等待时间100秒，不开启看门狗
            boolean isGet = lock.tryLock(lockWaitTime,lockTimeOut, TimeUnit.SECONDS);
            if(isGet == true){
                log.info("Thread [{}] redisson lock [{}] success", Thread.currentThread().getName(), lockName);
                // 加锁成功
                return true;
            }else {
                log.info("Thread [{}] redisson lock [{}] fail", Thread.currentThread().getName(), lockName);
                // 加锁失败
                return false;
            }
        } catch (Exception e) {
            log.error("lock [{}] Exception:", lockName, e);
            return false;
        }
    }


    /**
     * 加锁不带看门狗，加最长等待锁时间
     */
    public Boolean tryLockWithoutDog(String lockName, Integer lockWaitTime) {
        if (redissonClient == null) {
            log.info("redissonClient is null");
            return false;
        }
        try {
            RLock lock = redissonClient.getLock(lockName);
            //锁30秒后自动释放，且最长等待时间100秒，不开启看门狗
            boolean isGet = lock.tryLock(lockWaitTime,lockTimeOut, TimeUnit.SECONDS);
            if(isGet == true){
                log.info("Thread [{}] redisson lock [{}] success", Thread.currentThread().getName(), lockName);
                // 加锁成功
                return true;
            }else {
                log.info("Thread [{}] redisson lock [{}] fail", Thread.currentThread().getName(), lockName);
                // 加锁失败
                return false;
            }
        } catch (Exception e) {
            log.error("lock [{}] Exception:", lockName, e);
            return false;
        }
    }

    // 释放锁
    public Boolean unlock(String lockName) {
        if (redissonClient == null) {
            log.info("redissonClient is null");
            return false;
        }
        try {
            RLock lock = redissonClient.getLock(lockName);
            lock.unlock();
            log.info("Thread [{}] unlock [{}] success", Thread.currentThread().getName(), lockName);
            // 释放锁成功
            return true;
        } catch (Exception e) {
            log.error("unlock [{}] Exception:", lockName, e);
            return false;
        }
    }

    public RLock getLock(String lockName) {
        return redissonClient.getLock(lockName);
    }
}
