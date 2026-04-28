package com.swd.ljdw.general.entity.pojo.third.xiaomi;

import lombok.Getter;
import lombok.Setter;

/**
 * 小米推送回调统一响应对象
 */
@Getter
@Setter
public class XiaomiCallbackUnifiedResponseDTO {
    private String code;
    private String message;

    public XiaomiCallbackUnifiedResponseDTO(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static XiaomiCallbackUnifiedResponseDTO success() {
        return new XiaomiCallbackUnifiedResponseDTO("0", "success");
    }

    public static XiaomiCallbackUnifiedResponseDTO fail(String message) {
        return new XiaomiCallbackUnifiedResponseDTO("1", message);
    }
}
