package com.swd.ljdw.general.entity.pojo.third.oppo;

import lombok.Getter;
import lombok.Setter;

/**
 * OPPO推送回调统一响应对象
 */
@Getter
@Setter
public class OppoCallbackUnifiedResponseDTO {
    private String code;
    private String message;

    public OppoCallbackUnifiedResponseDTO(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static OppoCallbackUnifiedResponseDTO success() {
        return new OppoCallbackUnifiedResponseDTO("0", "success");
    }

    public static OppoCallbackUnifiedResponseDTO fail(String message) {
        return new OppoCallbackUnifiedResponseDTO("1", message);
    }
}
