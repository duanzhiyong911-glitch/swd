package com.swd.ljdw.general.entity.pojo.third.vivo;

import lombok.Getter;
import lombok.Setter;

/**
 * VIVO推送回调统一响应对象
 */
@Getter
@Setter
public class VivoCallbackUnifiedResponseDTO {
    private String code;
    private String message;

    public VivoCallbackUnifiedResponseDTO(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static VivoCallbackUnifiedResponseDTO success() {
        return new VivoCallbackUnifiedResponseDTO("0", "success");
    }

    public static VivoCallbackUnifiedResponseDTO fail(String message) {
        return new VivoCallbackUnifiedResponseDTO("1", message);
    }
}
