package com.swd.ljdw.general.entity.pojo.third.honor;

import lombok.Getter;
import lombok.Setter;

/**
 * 荣耀推送回调统一响应对象
 */
@Getter
@Setter
public class HonorCallbackUnifiedResponseDTO {
    private String code;
    private String message;

    public HonorCallbackUnifiedResponseDTO(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public static HonorCallbackUnifiedResponseDTO success() {
        return new HonorCallbackUnifiedResponseDTO("0", "success");
    }

    public static HonorCallbackUnifiedResponseDTO fail(String message) {
        return new HonorCallbackUnifiedResponseDTO("1", message);
    }
}
