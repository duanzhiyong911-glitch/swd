package com.swd.ljdw.location.entity.pojo.openApi;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiSimResponseVo {

    /** 返回状态码 */
    private String return_code;
    /** 返回信息 */
    private String return_msg;
    /** 上传结果 */
    private Integer err_code;
    /** 上传结果信息 */
    private String err_msg;
    /** 随机字符串 */
    private String nonce_str;
    /** 签名 */
    private String sign;

}
