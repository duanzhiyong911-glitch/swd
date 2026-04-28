package com.swd.ljdw.alarm.service;

import com.swd.ljdw.commons.pojo.SassFunction;

import java.util.List;

public interface SassFunctionService {

    List<SassFunction> getFunctionConfig(String url);
}
