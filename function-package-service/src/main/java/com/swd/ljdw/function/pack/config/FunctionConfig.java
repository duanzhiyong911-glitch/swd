package com.swd.ljdw.function.pack.config;

import lombok.Data;

import java.util.Map;

/**
 * @author LSY
 * @since 2023/6/29
 */
@Data
public class FunctionConfig {
    private String name;
    private Map<String, Object> param;
}
