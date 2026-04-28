package com.swd.ljdw.pay.util;

import com.sun.org.apache.xerces.internal.impl.dv.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.StandardCharsets;

/**
 * @ClassName DesUtils
 * @Author wuyz
 * @Date 2022/11/14 16:18
 **/
public class DesUtils {
    /**
     * 加密 带向量
     *
     * @param encryptString
     * @param encryptKey
     * @return
     * @throws Exception
     */
    public static String encrypt(String encryptString, String encryptKey,String iv) throws Exception {
        return encrypt(encryptString,encryptKey,iv.getBytes());
    }

    /**
     * 加密 带向量
     *
     * @param encryptString
     * @param encryptKey
     * @return
     * @throws Exception
     */
    public static String encrypt(String encryptString, String encryptKey,byte[] iv) throws Exception {
        IvParameterSpec realIv = new IvParameterSpec(iv);
        DESKeySpec dks = new DESKeySpec(encryptKey.getBytes(StandardCharsets.UTF_8));
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
        SecretKey key = keyFactory.generateSecret(dks);
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, realIv);

        return Base64.encode(cipher.doFinal(encryptString.getBytes(StandardCharsets.UTF_8)));
    }
}
