package com.swd.ljdw.alarm.service;

import java.util.List;

public interface VersionService {

    List<Long> getVersionIdListByFunctionId(Long functionId);
}
