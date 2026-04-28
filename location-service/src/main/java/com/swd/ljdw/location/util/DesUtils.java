package com.swd.ljdw.location.util;

import com.sun.org.apache.xerces.internal.impl.dv.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * @Description des 加密解密工具类
 * @Author ZCone
 * @Since 2022/5/21 14:33
 */
public class DesUtils {

    private static final String algorithm = "DES";

    /**
     * 解密 带向量解密
     *
     * @param decryptString
     * @param decryptKey
     * @return
     * @throws Exception
     */
    public static String decrypt(String decryptString, String decryptKey, String iv) throws Exception {
        return decrypt(decryptString, decryptKey, iv.getBytes());
    }

    /**
     * 解密 带向量解密
     *
     * @param decryptString
     * @param decryptKey
     * @return
     * @throws Exception
     */
    public static String decrypt(String decryptString, String decryptKey, byte[] iv) throws Exception {
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
        SecretKeySpec key = new SecretKeySpec(decryptKey.getBytes(StandardCharsets.UTF_8), "DES");
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, key, ivParameterSpec);
        byte[] bytes = Base64.decode(decryptString);
        bytes = cipher.doFinal(bytes);
        String decryptedString = new String(bytes, StandardCharsets.UTF_8);
        return decryptedString;
    }

    /**
     * 加密 带向量
     *
     * @param encryptString
     * @param encryptKey
     * @return
     * @throws Exception
     */
    public static String encrypt(String encryptString, String encryptKey, String iv) throws Exception {
        return encrypt(encryptString, encryptKey, iv.getBytes());
    }

    /**
     * 加密 带向量
     *
     * @param encryptString
     * @param encryptKey
     * @return
     * @throws Exception
     */
    public static String encrypt(String encryptString, String encryptKey, byte[] iv) throws Exception {
        IvParameterSpec realIv = new IvParameterSpec(iv);
        DESKeySpec dks = new DESKeySpec(encryptKey.getBytes(StandardCharsets.UTF_8));
        SecretKeyFactory keyFactory = SecretKeyFactory.getInstance("DES");
        SecretKey key = keyFactory.generateSecret(dks);
        Cipher cipher = Cipher.getInstance("DES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, key, realIv);

        return Base64.encode(cipher.doFinal(encryptString.getBytes(StandardCharsets.UTF_8)));
    }

    public static void main(String[] args) throws Exception {
//        // 待加密内容
//        String data = "{\"imei\":\"351510091765134\",\"startTime\":\"2021-01-01 16:00:00\",\"endTime\":\"2021-01-30 15:59:59\"}";
//        // 密码，长度要是8的倍数
//        //加密
//        System.out.println("*************************************参数加密后*************************************");
//        String str = DesUtils.encrypt(data, "08124781", "U7loQcxG");
//        System.out.println(str);
        //解密
        System.out.println("*************************************参数解密后*************************************");
        System.out.println(DesUtils.decrypt("ih65M9Cb3nCc9OFlHq2NkqsyYlWRTwGjRS40o1mKMzHMza+A4EOeRFxHtGVXREsTvrBa+eg4P3QdxaKnmmSsOl9WQi54DA5DDFQCULfs2JHvt7QuXi91t3vtmWMlDrHZkD67lkw075utmCMNS2Cw9PKEBMFOqY+VIDR1mg24WZmYSyuL5Q/stsVb6dudtS5nd2B5I1WGoXw=", "PTx8n0b7", "UDiYM6KP"));

    }

}
