package com.swd.ljdw.user.entity.pojo.withdraw;


import lombok.Data;

/**
 * @author ch
 * @since 2023年8月1日
 * 查询电子回单返回
 */
@Data
public class YunZhangHuReceiptFileResponse {
    /**
     * 链接失效时间
     */
    private String expireTime;

    /**
     * 回单名
     */
    private String fileName;

    /**
     * 下载链接
     */
    private String url;
}
