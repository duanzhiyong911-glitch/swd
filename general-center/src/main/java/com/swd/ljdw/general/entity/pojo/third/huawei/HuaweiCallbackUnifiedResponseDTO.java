package com.swd.ljdw.general.entity.pojo.third.huawei;

import lombok.Getter;
import lombok.Setter;

/**
 * 华为推送回调统一响应对象
 */
@Getter
@Setter
public class HuaweiCallbackUnifiedResponseDTO {
    private String code;
    private String message;

    public HuaweiCallbackUnifiedResponseDTO(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static HuaweiCallbackUnifiedResponseDTO success() {
        return new HuaweiCallbackUnifiedResponseDTO("0", "success");
    }

    public static HuaweiCallbackUnifiedResponseDTO fail(String message) {
        return new HuaweiCallbackUnifiedResponseDTO("1", message);
    }
}
