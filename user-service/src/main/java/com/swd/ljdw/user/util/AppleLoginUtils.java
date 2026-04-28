package com.swd.ljdw.user.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.HashMap;
import java.util.Map;

/**
 * apple苹果登录认证过程：
 * 1,需要逆向构造过程，decode出JWT的三个部分
 * 2,从 https://appleid.apple.com/auth/keys 中获取公钥，并将公钥 转换 为pem对JWT进行验证
 * 3,如identityToken通过验证，则可以根据其payload中的内容进行验证等操作
 */
@Slf4j
public class AppleLoginUtils {
    private static String appleIssuerUrl = "https://appleid.apple.com";
    private static String appleAuthUrl = "https://appleid.apple.com/auth/keys";
    private static String appleAud = "com.seeworld.gps";

    private static Map<String, Map<String, String>> map;
    private static String kty;

    static {
        try {
            String str = HttpClientUtils.doGet(appleAuthUrl);
            JSONObject data = JSONObject.parseObject(str);
            log.info("keys=====>" + JSONObject.toJSONString(data));
            JSONArray jsonArray = data.getJSONArray("keys");
            map = new HashMap<String, Map<String, String>>();
            for (int i = 0; i < jsonArray.size(); i++) {
                kty = jsonArray.getJSONObject(i).getString("kty");
                Map<String, String> m = new HashMap<String, String>();
                m.put("n", jsonArray.getJSONObject(i).getString("n"));
                m.put("e", jsonArray.getJSONObject(i).getString("e"));
                map.put(jsonArray.getJSONObject(i).getString("kid"), m);
            }
            log.info("Apple公钥获取成功");
        } catch (Exception ex) {
            log.error("Apple公钥获取失败!");
            ex.printStackTrace();
        }
    }

    /**
     * 获取苹果的公钥
     *
     * @param kid 密钥类型
     * @return
     * @throws Exception
     */
    public static PublicKey getPublicKey(String kid) {
        try {
            String n = map.get(kid).get("n");
            String e = map.get(kid).get("e");
            BigInteger modulus = new BigInteger(1, Base64.decodeBase64(n));
            BigInteger publicExponent = new BigInteger(1, Base64.decodeBase64(e));

            RSAPublicKeySpec spec = new RSAPublicKeySpec(modulus, publicExponent);
            //目前kty均为 "RSA"
            KeyFactory kf = KeyFactory.getInstance(kty);
            return kf.generatePublic(spec);
        } catch (Exception e) {
            System.err.println("getPublicKey error:{}" + e);
        }
        return null;
    }

    /**
     * 对前端传来的JWT字符串identityToken的第二部分进行解码
     * 主要获取其中的aud和sub，aud对应ios前端的包名，sub对应当前用户的授权openID
     *
     * @param identityToken
     * @return
     */
    public static Map<String, JSONObject> parserIdentityToken(String identityToken) {
        Map<String, JSONObject> map = new HashMap<String, JSONObject>();
        String[] arr = identityToken.split("\\.");
        String deHeader = new String(Base64.decodeBase64(arr[0]));
        JSONObject header = JSON.parseObject(deHeader);
        map.put("header", header);
        String dePayload = new String(Base64.decodeBase64(arr[1]));
        log.info("dePayload=" + dePayload);
        JSONObject payload = JSON.parseObject(dePayload);
        map.put("payload", payload);
        return map;
    }

    /**
     * 对前端传来的identityToken进行验证
     *
     * @param identityToken
     * @return openId
     */
    public static String verifyToken(String identityToken) {
        log.info("appleIssuerUrl:{}, appleAuthUrl:{}, appleAud:{}", appleIssuerUrl, appleAuthUrl, appleAud);
        try {
            // 1 解析
            Map<String, JSONObject> json = parserIdentityToken(identityToken);
            JSONObject header = json.get("header");
            log.info("token.header:" + JSONObject.toJSONString(header));
            String kid = json.get("header").getString("kid");
            // 2 生成publicKey
            PublicKey publicKey = getPublicKey(kid);
            if (publicKey == null) {
                log.error("获取苹果验证公钥失败");
                return null;
            }
            // 3 验证  https://developer.apple.com/documentation/sign_in_with_apple/generate_and_validate_tokens
            JwtParser jwtPaser = Jwts.parserBuilder()
                    .requireIssuer(appleIssuerUrl)
                    .requireAudience(appleAud)
                    .setSigningKey(publicKey).build();
            Jws<Claims> claim = jwtPaser.parseClaimsJws(identityToken);
            if (claim != null) {
                log.info("claim:" + claim);
                //sub,即用户的Apple的openId
                String sub = claim.getBody().get("sub").toString();
                String iss = claim.getBody().get("iss").toString();
                String aud = claim.getBody().get("aud").toString();
                //exp is second
                Long exp = Long.valueOf(claim.getBody().get("exp").toString()) * 1000;

                if (appleIssuerUrl.equals(iss) && appleAud.equals(aud) && System.currentTimeMillis() < exp) {
                    return sub;
                }
            }
            log.error("苹果登陆授权 idToken 验证失败");
            return null;
        } catch (ExpiredJwtException e) {
            log.error("苹果登陆授权 idToken 已过期");
            return null;
        } catch (Exception e) {
            log.error("非法的苹果登陆授权 idToken");
            return null;
        }
    }


    public static void main(String[] args) throws Exception {
        // 前端传来的 identityToken（base64编码的JWT）
        // String jwt =
        // "eyJraWQiOiI4NkQ4OEtmIiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwczovL2FwcGxlaWQuYXBwbGUuY29tIiwiYXVkIjoiY29tLmNoYW5nZGFvLnR0c2Nob29sIiwiZXhwIjoxNTg5MTg1Mjg1LCJpYXQiOjE1ODkxODQ2ODUsInN1YiI6IjAwMTk0MC43YTExNDFhYTAwMWM0NjllYTE1NjNjNmJhZTk5YzM3ZC4wMzA3IiwiY19oYXNoIjoiN1gzc2x2dHVBU0kwYmFSbU0wVGFrQSIsImVtYWlsIjoiYXEzMmsydnpjd0Bwcml2YXRlcmVsYXkuYXBwbGVpZC5jb20iLCJlbWFpbF92ZXJpZmllZCI6InRydWUiLCJpc19wcml2YXRlX2VtYWlsIjoidHJ1ZSIsImF1dGhfdGltZSI6MTU4OTE4NDY4NSwibm9uY2Vfc3VwcG9ydGVkIjp0cnVlfQ.S9wCOt6EeOoRrSMq4kUkPgJPyP1ruMXEcEZeeQEd1CDpcyVWLI8nTOqrl-l0sWYR-5nl2-1iJyiu77fRv8T7dBoV0EHT7GgM1l7qhnWsI9I8V-56rA9ArdJrLIBJbxu7j-xzQhZb6PZ5MSxPZ6WqZay0RpP9JiQ23ybssWQsMnqzvVZkye0iNtBGT1LnfT80XNxmj8L2uJZY08mXjjWWsYY_h0_IRvqOLyaW99w-F8T9KuDkWz2Z-DJX_tiKC0DOT03ypBv82H0v_v-8lFlp4rNRSB82CdgfYwEWElU7zKZfaHJOxT3wOvRXNpbj6_hENPdbtG2ozgdg2oVEiamz0g";
//        String jwt = "eyJraWQiOiJlWGF1bm1MIiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwczovL2FwcGxlaWQuYXBwbGUuY29tIiwiYXVkIjoiY29tLmNoYW5nZGFvLnR0c2Nob29sIiwiZXhwIjoxNTg5MjcwMzI3LCJpYXQiOjE1ODkyNjk3MjcsInN1YiI6IjAwMTk0MC43YTExNDFhYTAwMWM0NjllYTE1NjNjNmJhZTk5YzM3ZC4wMzA3IiwiY19oYXNoIjoienNIUW9xbTdjcDZOcmxrUHFhTmpGQSIsImVtYWlsIjoiYXEzMmsydnpjd0Bwcml2YXRlcmVsYXkuYXBwbGVpZC5jb20iLCJlbWFpbF92ZXJpZmllZCI6InRydWUiLCJpc19wcml2YXRlX2VtYWlsIjoidHJ1ZSIsImF1dGhfdGltZSI6MTU4OTI2OTcyNywibm9uY2Vfc3VwcG9ydGVkIjp0cnVlfQ.q5unOzswOjpRYmrVKVm3FRb_Th6kkhgEvoFfTEAIETwgTXZ7bYcQM8J8tCjkGGqtt2z74Z-wTW7Q3ia209xhmwrVDIup0jcQgNTvsCEMkfo9evPIDrNRNQw2Dzw2EBKma8004NL6THYlySoDnPRoW_VQCHP_m0HnjYuIc-wtREEClf-_tOFDPpTsvUFoETHNfhpsLhqj24-zm6MSOocYY3WbUaYJQVEFCz-x6AGko1XkMtms_-JU1xakNtjMZTIVj2XyUI5MO7_eo-D9i_c7Hj-OE9HNBEvFnPxOesDzXvEoYdb7uByXEfa-H1syJMecBMRa3tL76W_CYKsONRkU9Q";
        // String jwt =
        // "eyJraWQiOiJBSURPUEsxIiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwczovL2FwcGxlaWQuYXBwbGUuY29tIiwiYXVkIjoiY29tLnNreW1pbmcuYXBwbGVsb2dpbmRlbW8iLCJleHAiOjE1NjU2NjU1OTQsImlhdCI6MTU2NTY2NDk5NCwic3ViIjoiMDAwMjY2LmRiZTg2NWIwYWE3MjRlMWM4ODM5MDIwOWI5YzdkNjk1LjAyNTYiLCJhdF9oYXNoIjoiR0ZmODhlX1ptc0pqQ2VkZzJXem85ZyIsImF1dGhfdGltZSI6MTU2NTY2NDk2M30";
        // String jwt =
        // "eyJraWQiOiJlWGF1bm1MIiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwczovL2FwcGxlaWQuYXBwbGUuY29tIiwiYXVkIjoiY29tLmNoYW5nZGFvLnR0c2Nob29sIiwiZXhwIjoxNTg5MjgzMTc4LCJpYXQiOjE1ODkyODI1NzgsInN1YiI6IjAwMTk0MC43YTExNDFhYTAwMWM0NjllYTE1NjNjNmJhZTk5YzM3ZC4wMzA3IiwiY19oYXNoIjoiV1pLajM1LW44SDVDejBPWVRsWjFXQSIsImVtYWlsIjoiYXEzMmsydnpjd0Bwcml2YXRlcmVsYXkuYXBwbGVpZC5jb20iLCJlbWFpbF92ZXJpZmllZCI6InRydWUiLCJpc19wcml2YXRlX2VtYWlsIjoidHJ1ZSIsImF1dGhfdGltZSI6MTU4OTI4MjU3OCwibm9uY2Vfc3VwcG9ydGVkIjp0cnVlfQ.ZXTkeWDnVqJu2F3PPTYFBGEqYeRS7w2Xi2f1k7IBR0sLIlmcYRG2Wm5qIiXn1YXmWOXPc7B6fBHl4KdwG5oRewN0BplLQvuwrbonsIfbSG4GQKxxUdPvGObKLx19N9z8EKCeqNifrVvDXlHLZEDvT04t6U5tz-QWDYOce-yGFd8HjnG4hnKPu98pIwzQMTbCt-c3FTnAID42NBxwaY71DUth3JT5sk7WPY_WRcr0Q3WqX2WO7z_UZnIOWnSCNoLbHVboBPuomwZ_P3klnoQWFbNGHLlVJLroz89W7lMr_c_cxc_cbHexhdGykcxgRWsyW2GbZFdPBQVvbGmvw3beug";

        String jwt = "eyJraWQiOiJmaDZCczhDIiwiYWxnIjoiUlMyNTYifQ.eyJpc3MiOiJodHRwczovL2FwcGxlaWQuYXBwbGUuY29tIiwiYXVkIjoiY29tLnNlZXdvcmxkLmdwcyIsImV4cCI6MTY5NDg1OTE5NywiaWF0IjoxNjk0NzcyNzk3LCJzdWIiOiIwMDE0MjcuM2EwODBkZmIzNTNiNDY3NmJhMDNlODkzZGZkZTRiZDUuMDgyMSIsImNfaGFzaCI6ImlOdndFMVJPUUxhdzBxZUpjbWdXOEEiLCJhdXRoX3RpbWUiOjE2OTQ3NzI3OTcsIm5vbmNlX3N1cHBvcnRlZCI6dHJ1ZSwicmVhbF91c2VyX3N0YXR1cyI6Mn0.alMqIHVS59iL9eV_cASa4fM3wDsrePvvFP7IPeBhK3t2m7DknbQ-zkHhDZCKXPZXE3bbiwpkR8F4WbKVKdZjiSKPqZi3X2uk72YbRwZ1p9Lox72MVs6s6cVkG--a9aoILb5XdrvO-8eS2l__0BEOg7E8QEz1YQtxUTidgJpbptYnefMJpC6nzYKwUFuHQek-vLYIucEzOQIbB3bjLaJsRPmEO99307CoHGdqSUwDaCjCSXnWn_RfYpCRiC--ob6biNsL9So5SmxOClgmWmipXTmyw3_7odR4aTznJO1iGsGwIXm1uSiBbvh-nQJf2EKLt7GDdOPW-lKjh0ATCbTB9A";
        //System.err.println("parser: " + AppleLoginUtils.parserIdentityToken(jwt));
        System.err.println("verify: " + JSONObject.toJSONString(AppleLoginUtils.verifyToken(jwt)));
    }
}
