package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 16:33
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarAddResDto {

    /** 错误代码 */
    private String code;
    /** 错误消息 */
    private String msg;
    /** 结果 */
    private Object data;

}
