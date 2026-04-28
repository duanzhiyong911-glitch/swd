package com.swd.ljdw.commons.enums;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * dev,test,pre-release,internal,dev-abroad,test-abroad
 */
public enum Env {

    INTERNAL_DEV("dev"),
    INTERNAL_TEST("test"),
    INTERNAL_PRE("pre-release"),
    INTERNAL_PROD("internal"),
    ABROAD_DEV("dev-abroad"),
    ABROAD_TEST("test-abroad"),
    ABROAD_PRE("abroad-pre-release"),
    ABROAD_PROD("abroad"),
    ;

    private String env;

    Env(String env) {
        this.env = env;
    }


    public String getEnv() {
        return env;
    }

    // 所有国内环境
    private static final List<String> ALL_INTERNAL_ENVS = Collections.unmodifiableList(Arrays.asList(
            INTERNAL_DEV.getEnv(),
            INTERNAL_TEST.getEnv(),
            INTERNAL_PRE.getEnv(),
            INTERNAL_PROD.getEnv()
    ));

    // 所有国外环境
    private static final List<String> ALL_ABROAD_ENVS = Collections.unmodifiableList(Arrays.asList(
            ABROAD_DEV.getEnv(),
            ABROAD_TEST.getEnv(),
            ABROAD_PRE.getEnv(),
            ABROAD_PROD.getEnv()
    ));

    public static List<String> getAllInternalEnvs() {
        return ALL_INTERNAL_ENVS;
    }

    public static List<String> getAllAbroadEnvs() {
        return ALL_ABROAD_ENVS;
    }
}
