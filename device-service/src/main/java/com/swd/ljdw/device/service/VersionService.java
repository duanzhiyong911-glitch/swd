package com.swd.ljdw.device.service;

import java.util.List;

public interface VersionService {

    List<Long> getVersionIdListByFunctionId(Long functionId);
}
