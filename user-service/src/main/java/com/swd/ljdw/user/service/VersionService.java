package com.swd.ljdw.user.service;

import java.util.List;

public interface VersionService {

    List<Long> getVersionIdListByFunctionId(Long functionId);
}
