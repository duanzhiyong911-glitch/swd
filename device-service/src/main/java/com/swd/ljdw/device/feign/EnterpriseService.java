package com.swd.ljdw.device.feign;

import com.swd.ljdw.api.pojo.user.enterprise.*;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.EmployeeEnterpriseDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Description
 * @Author Jaffer
 */
public interface EnterpriseService {

    /***
     * 根据组织名称模糊查询
     * @param entId 企业id
     * @param condition 组织名
     * @param size 返回条目
     * @return 组织列表
     */
    List<EnterpriseDto> queryByEntName(Long entId, String condition, Integer size);

    /***
     * 根据组织名称精确查询
     * @param entId 企业id
     * @param condition 组织名
     * @return 组织
     */
    EnterpriseDto queryByEntName(Long entId, String condition);

    /**
     * 根据组织id查询下级组织
     * @param entId 当前用户的组织id
     * @param subFlag 是否包含全部下级
     * @return List<EnterpriseDto>
     */
    List<EnterpriseDto> queryChildrenByEntId(Long entId, Boolean subFlag);

    /**
     * 根据组织id查询下级组织
     * @param entId 当前用户的组织id
     * @return List<EnterpriseDto>
     */
    Long countQueryChildrenByCondition(Long entId, String condition);

    List<EmployeeEnterpriseDto> queryChildrenByCondition(Long entId, String condition, Integer pageIndex, Integer pageSize);

    List<Long> queryChildrenIdsByEntId(Long entId, Boolean subFlag);
    List<Long> queryChildrenIdsByEntId(Long entId, Boolean subFlag, Boolean selfFlag);

    /**
     * 根据企业id查询
     * @param entId 企业id
     * @return EnterpriseDto
     */
    EnterpriseDto getEnterpriseById(Long entId);
    
    EnterpriseDto getBaseEntById(Long entId);
    
    /**
     * 根据企业id查询
     * @param entId 企业id
     * @return EnterpriseDto
     */
    RemoteEntResDto getParentEnt(Long entId);
    
    List<Long> getAdminAndBizEntIds(int pageIndex, int pageSize);
    
    JsonResult<RemoteEnterpriseTreeResDto> getDeviceCount(Long entId);

    List<RemoteEnterprise> getChildrenEntIdList(Long entId, boolean subFlag);
    
    List<RemoteEnterpriseDto> getEnterpriseByEntIdList(List<Long> entIds);

    void deleteRedisTree(Long entId);
    
    void deleteRedisTreeBatch(List<Long> entIds);
}
