package com.swd.ljdw.function.pack.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * HttpClient返回结果
 * @author ivanhuang
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class HttpResult {

    /**
     * 响应的状态码
     */
    private int code;

    /**
     * 响应的响应体
     */
    private String body;

}
