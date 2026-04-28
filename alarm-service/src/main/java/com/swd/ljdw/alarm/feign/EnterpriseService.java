package com.swd.ljdw.alarm.feign;

import com.swd.ljdw.alarm.entity.dto.mid.EnterpriseDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;

import java.util.List;

/**
 * @author zcone
 */
public interface EnterpriseService {

    List<EnterpriseDto> queryParentByEntId(Long entId, Boolean selfFlag);

    List<Long> queryParentEntIdByEntId(Long entId, Boolean selfFlag);

    EnterpriseDto getEnterpriseById(Long entId);

    List<EnterpriseDto> getEnterpriseByIds(List<Long> entIds);

    RemoteEntResDto getParentEnt(Long entId);

    List<RemoteEnterprise> queryChildrenByEntId(Long entId, Boolean subFlag);
}
