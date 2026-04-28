package com.swd.ljdw.location.service;

import java.util.List;

public interface VersionService {

    List<Long> getVersionIdListByFunctionId(Long functionId);
}
