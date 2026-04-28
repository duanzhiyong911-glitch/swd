package com.swd.ljdw.device.entity.pojo.openApi;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 对外api
 * @Author ZCone
 * @Since 2022/5/21 17:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class OpenApi {

    /**
     * 主键id
     */
    private String id;

    /**
     * 平台名称
     */
    private String platformName;

    /**
     * secretKey
     */
    private String secretKey;

    /**
     * 向量iv
     */
    private String iv;

    /**
     * 接口方法
     */
    private String method;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 更新时间
     */
    private String updateTime;
}
