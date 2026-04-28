package com.swd.ljdw.protocol.util;

/**
 * 获取hash值
 * @author LiuYadai 2022/03/08
 */
public class HashUtil {

    /**
     * FNV算法用于散列的质数
     */
    private static final int PRIME = 16777619;

    /**
     * FNV算法的初始的Hash值
     */
    private static final int OFFSET_BASIS = (int)2166136261L;

    /**
     * 计算Hash值, 使用FNV1_32_HASH算法
     * @param str   参与hash计算的字符串
     * @return      Hash值
     */
    public static int getHash(String str) {
        int hash = OFFSET_BASIS;
        for (int i = 0; i < str.length(); i++) {
            hash = (hash ^ str.charAt(i)) * PRIME;
        }
        hash += hash << 13;
        hash ^= hash >> 7;
        hash += hash << 3;
        hash ^= hash >> 17;
        hash += hash << 5;

        if (hash < 0) {
            hash = Math.abs(hash);
        }
        return hash;
    }

    private HashUtil() {
    }
}
