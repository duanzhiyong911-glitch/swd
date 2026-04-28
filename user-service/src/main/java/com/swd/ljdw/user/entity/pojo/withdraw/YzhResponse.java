package com.swd.ljdw.user.entity.pojo.withdraw;

import com.google.gson.annotations.SerializedName;
import lombok.Data;


@Data
public class YzhResponse<T> extends WithdrawResponseVO{

    public static final String SUCCESS_CODE = "0000";
    public static final int STATUS_200 = 200;

    // http 返回码
    private int httpCode;

    // 返回码
    private String code;

    // 返回描述
    private String message;

    // 返回码
    @SerializedName(value = "request_id", alternate = "requestID")
    private String requestId;

    // 业务数据
    private YunZhangHuWithdrawResponseVO data;

    public boolean isSuccess() {
        return STATUS_200 == httpCode && SUCCESS_CODE.equals(code);
    }
}