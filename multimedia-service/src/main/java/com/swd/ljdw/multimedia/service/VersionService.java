package com.swd.ljdw.multimedia.service;

import java.util.List;

public interface VersionService {

    List<Long> getVersionIdListByFunctionId(Long functionId);
}
