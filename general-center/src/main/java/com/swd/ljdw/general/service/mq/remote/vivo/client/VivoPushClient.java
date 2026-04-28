package com.swd.ljdw.general.service.mq.remote.vivo.client;


import com.swd.ljdw.general.constant.ErrorCodeConstant;
import com.swd.ljdw.general.exception.ApiInvocationException;
import com.swd.ljdw.general.service.mq.remote.service.ApiClient;
import com.swd.ljdw.general.service.mq.remote.vivo.config.VivoConfig;
import com.swd.ljdw.general.service.mq.remote.vivo.request.BaseVivoRequestDTO;
import com.vivo.push.sdk.notofication.Message;
import com.vivo.push.sdk.notofication.Result;
import com.vivo.push.sdk.server.Sender;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

/**
 * VIVO调用服务客户端
 */
@Slf4j
@Getter
public class VivoPushClient implements ApiClient<VivoConfig> {
    private final int appid;
    private final String appKey;
    private final String appSecret;
    private final String callbackId;
    private final Sender sender;

    public VivoPushClient(int appid, String appKey, String appSecret, String callbackId, Sender sender) {
        this.appid = appid;
        this.appKey = appKey;
        this.appSecret = appSecret;
        this.callbackId = callbackId;
        this.sender = sender;
    }

    public <T extends BaseVivoRequestDTO> Result invoke(T request, Message message) {
        Result result;
        try {
            result = sender.sendSingle(message);//发送单推请求
        } catch (Exception e) {
            log.error("调用API接口时出现异常: {}", e.getMessage(), e);
            throw new ApiInvocationException(ErrorCodeConstant.IO_ERROR, "调用API接口时候出现异常：" + e.getMessage());
        }

        //处理错误码
        int resultCode = result.getResult(); //获取服务器返回的状态码，0成功，非0失败
        String errDesc = result.getDesc();//获取服务器返回的调用情况文字描述
        //todo 过滤无效用户
//        result.getTaskId();//如单推请求发送成功，将获得该条单推消息的消息ID，即taskId
//        result.getInvalidUser();//非法用户信息，包括status和userid
//        result.getInvalidUser().getStatus();//非法用户信息状态，包括3种情况:  1.userid不存在(userid与appId绑定，该userid无法在当前应用中找到)；2.卸载, 或主动触发解订阅, 或用户清除数据(用户清除数据会使客户端SDK触发解订阅);  4.非测试用户;
//        result.getInvalidUser().getUserid();//非法的用户信息，即接入方传的regId或者alias

        if (resultCode != 0) {
            throw new ApiInvocationException(String.valueOf(resultCode), errDesc);
        }

        return result;
    }
}
