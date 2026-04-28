package com.swd.ljdw.gateway.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 测试用户
 * @author ivanhuang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TestUser {

    private Long userTestId;

    private String userTestName;

    private Integer userTestAge;

    private String userTestDesc;

}
