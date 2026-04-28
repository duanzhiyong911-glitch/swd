package com.swd.ljdw.commons.util;

import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.commons.pojo.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Date;

/**
 * Jwt工具类
 * @author ivanhuang
 */
@Slf4j
public class JwtUtil {

    /**
     * jwt有效期7天
     */
    public static final long JWT_TTL_DATE = 7 * 24 * 60 * 60 * 1000;

    /**
     * 设置秘钥明文
     */
    public static final String JWT_KEY = "seeworld_jwt_key_37ff228f285b4dc0aeb03c574e68ab5b";

    /**
     * 创建 jwt
     * @return
     */
    public static String createJWT(String payload) {
        return createJWT(payload, JWT_TTL_DATE);
    }

    /**
     * 创建 jwt
     * @return
     */
    public static String createJWT(String payload, Long ttlMillis) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        if (ttlMillis == null) {
            ttlMillis = JWT_TTL_DATE;
        }
        long expMillis = nowMillis + ttlMillis;
        Date expDate = new Date(expMillis);
        SecretKey secretKey = generalKey();

        /**
         * id:唯一的ID, payload:JSON数据, issuer: 签发者, now：签发时间,
         * 使用HS256对称加密算法签名, 第二个参数为秘钥
         * 设置过期时间
         */
        JwtBuilder builder = Jwts.builder()
                .setSubject(payload)
                .setIssuer("admin")
                .setIssuedAt(now)
                .signWith(secretKey, signatureAlgorithm)
                .setExpiration(expDate);
        return builder.compact();
    }

    private static SecretKey generalKey() {
        byte[] encodedKey = Base64.getMimeDecoder().decode(JWT_KEY);
        return new SecretKeySpec(encodedKey, SignatureAlgorithm.HS256.getJcaName());
    }

    /**
     * jwt解析
     * @return
     */
    public static Claims parseJWT(String jwt) throws Exception {
        SecretKey secretKey = generalKey();
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(jwt)
                .getBody();
    }

    public static void main(String[] args) {
        User testUser = new User();
        testUser.setUserId(Long.valueOf(1111));
        testUser.setUserName("testUser1");
        testUser.setName("testName1");
        testUser.setPerms("/user-service/testuser");
        String jwt = JwtUtil.createJWT(JacksonUtils.getBeanToJson(testUser), null);
        log.info("jwt: " + jwt);
        try {
            Claims claims = JwtUtil.parseJWT(jwt);
            User testUser1 = JacksonUtils.getJsonToBean(claims.getSubject(), User.class);
            log.info(testUser1.toString());
            log.info("过期日期： " + DateUtil.format(claims.getExpiration(), "yyyy-MM-dd HH:MM:ss"));
        } catch (Exception e) {
            log.error("jwt 解析失败" , e);
        }
    }

}
