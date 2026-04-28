package com.swd.ljdw.user.entity.pojo.withdraw;

import lombok.Data;

@Data
public class ApiUserSignContractResponse {
    // 预览跳转 URL
    private String url;

    // 协议名称
    private String title;
}
