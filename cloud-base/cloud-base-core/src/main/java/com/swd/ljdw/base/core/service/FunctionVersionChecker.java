package com.swd.ljdw.base.core.service;

import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.commons.pojo.TokenUser;
import org.aspectj.lang.JoinPoint;

import java.util.Map;

/**
 * url匹配校验器
 */
public interface FunctionVersionChecker {

    Map<String, FunctionVersionChecker> checkers = Maps.newHashMap();
    void check(JoinPoint joinPoint , TokenUser user, FunctionVersionCheck versionCheck, String uri);
}
