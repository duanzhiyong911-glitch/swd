package com.swd.ljdw.location.feign.service;


import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface EnterpriseService {
    RemoteEnterprise getEnterpriseByEntId(Long entId);

    List<RemoteEnterprise> getEnterpriseByEntType(Integer entType);

    List<RemoteEnterprise> queryChildrenByEntId(Long entId, Boolean subFlag);
    
    List<RemoteEnterprise> getEntList(Integer pageIndex, Integer pageSize);

    RemoteEntResDto getParentEnt(Long entId);
    
    List<Long> getChildEntIdList(Long entId, Boolean subFlag);
}
