package com.swd.ljdw.user.service.withdraw;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.user.entity.pojo.YzhCallBack;
import com.swd.ljdw.user.entity.pojo.withdraw.PlatformCallBackDTO;
import com.swd.ljdw.user.util.DesUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * @author ch
 * @since 2023年7月31日
 * 平台提现回调接口
 */
public interface PlatformWithdrawalCallBackStrategy<T extends PlatformCallBackDTO> {

    /**
     * 云账户参数解码
     *
     * @param param
     * @return
     */
    default YzhCallBack decode(String param) {
        String secretKey = "seeworld";
        String iv = "54b2d34e";
        try {
            String paramString = DesUtils.decrypt(param, secretKey, iv);
            // todo
//            log.info("云账户解码后的参数 ：{}", paramString);
            YzhCallBack yzhCallBack = JSONObject.parseObject(paramString, YzhCallBack.class);
            return yzhCallBack;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 雪花算法
     *
     * @return the string
     */
    default Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }

    /**
     * 回调通知接口
     *
     * @param t
     * @return
     */
    String callbackNotification(T t);
}
