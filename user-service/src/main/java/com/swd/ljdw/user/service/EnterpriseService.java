package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.pojo.device.EnterpriseDeviceCountResDto;
import com.swd.ljdw.api.pojo.device.RemoteUserTreeDto;
import com.swd.ljdw.api.pojo.user.RemoteUserCountForSaleArchive;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.api.pojo.user.enterprise.EnterpriseInfoVo;
import com.swd.ljdw.api.pojo.user.enterprise.GetParentUserInfoResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseChangeInfoResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteTreeUser;
import com.swd.ljdw.api.pojo.user.enterprise.UpdateEnterpriseReqDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.user.entity.dto.EmployeeEnterpriseDto;
import com.swd.ljdw.user.entity.dto.EnterpriseDto;
import com.swd.ljdw.user.entity.dto.mid.ObjectDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.CreateReqDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntDetailInfoDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntInfoDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntSwitchDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntUpdatePwDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.GetDirectlySubPageReqDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.TransferReqDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.UpdateReqDto;
import com.swd.ljdw.user.entity.dto.res.GetEnterpriseOrAdminResDto;
import com.swd.ljdw.user.entity.dto.res.GetOwnerListResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseBriefInfoResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseDetailInfoVo;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.StatisticResDto;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.EntServiceProviderUpdateDto;
import com.swd.ljdw.user.entity.pojo.ServiceProviderAddUserVo;
import com.swd.ljdw.user.entity.pojo.ServiceProviderCreateDto;
import com.swd.ljdw.user.entity.pojo.vo.BelongCustomersVo;
import com.swd.ljdw.user.entity.pojo.vo.ServiceProviderInfoVo;
import com.swd.ljdw.user.entity.vo.CustomerOverviewVo;
import com.swd.ljdw.user.entity.vo.ResetPasswordVo;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/11/21
 */
public interface EnterpriseService {
    /**
     * 创建企业
     *
     * @param tokenUser
     * @param reqDto
     */
    ResDto create(TokenUser tokenUser, CreateReqDto reqDto);

    /**
     * 删除企业
     *
     * @param tokenUser
     * @param entId
     */
    void delete(TokenUser tokenUser, Long entId);

    /**
     * 查询所有下级企业列表
     * @param entId
     * @return
     */
    StatisticResDto getAllSubStatistcInfoList(Long entId);

    /**
     * 查询直属下级(分页)
     *
     * @param reqDto
     * @return
     */
    IPage<ResDto> getDirectlySubPage(GetDirectlySubPageReqDto reqDto);

    /**
     * 更新企业信息
     *
     * @param tokenUser
     * @param reqDto
     */
    void update(TokenUser tokenUser, UpdateReqDto reqDto);

    /**
     * 更新服务商信息
     *
     * @param reqDto
     * @param tokenUser
     */
    void updateServiceProvider(TokenUser tokenUser, EntServiceProviderUpdateDto serviceProviderUpdateDto);

    /**
     * 转移下级
     *
     * @param tokenUser
     * @param reqDto
     */
    void transfer(TokenUser tokenUser, TransferReqDto reqDto, Boolean isTransferAll);

    ResDto get(Long entId);
    
    ResDto getBaseEnt(Long entId);
    
    boolean exist(Long entId);

//    EnterpriseTreeResDto getEnterpriseTree(TokenUser tokenUser);

    List<Enterprise> getEnterpriseListByUser(Long entId, TokenUser user, boolean subFlag);
    
    List<GetEnterpriseOrAdminResDto> getEnterpriseOrAdmin(TokenUser tokenUser, String queryStr, Boolean subFlag, Integer limitSize);

    List<Long> getEntIdListByUser(TokenUser user, Long entId, boolean subFlag);

    List<RemoteEnterpriseDto> getEntListByUser(TokenUser user);

    List<EnterpriseBriefInfoResDto> getEnterpriseList(TokenUser tokenUser);

    RemoteEnterpriseChangeInfoResDto getEnterpriseChangeInfoById(Long entId);

    EnterpriseDetailInfoVo selectEnterpriseDetailInfo(TokenUser tokenUser, EntDetailInfoDto entInfoDetailDto);

    void enterpriseSwitch(TokenUser tokenUser, EntSwitchDto switchDto);

    IPage<EnterpriseInfoVo> selectEnterpriseInfo(TokenUser tokenUser, EntInfoDto entInfoDto);

    void selectEnterpriseInfoExport(TokenUser tokenUser, EntInfoDto entInfoDto, HttpServletResponse response);

    Enterprise getEnterpriseByEntId(Long entId);

    void updateSubAlarm(Boolean subAlarm, Long entId);

    List<Long> getAllChildId(Long voEntId);

    ServiceProviderAddUserVo addServiceProvider(TokenUser tokenUser, ServiceProviderCreateDto serviceProviderCreateDto);

    ServiceProviderInfoVo selectServiceProvider(TokenUser tokenUser, Long entId);

    List<BelongCustomersVo> belongCustomer(TokenUser tokenUser, Long entId);

    void updatePassword(TokenUser tokenUser, EntUpdatePwDto entUpdatePwDto);
    
    ResetPasswordVo resetPassword(TokenUser tokenUser, Long entId);

    /**
     *  模糊查询组织
     * @param entId 当前用户所属组织id
     * @param condition 组织名称
     * @param size 返回条目
     * @return List<RemoteEnterprise>
     */
    List<EnterpriseDto> queryByEntName(Long entId, String condition, Integer size);

    /**
     *  精确查询组织
     * @param entId 当前用户所属组织id
     * @param condition 组织名称
     * @return List<RemoteEnterprise>
     */
    EnterpriseDto queryByEntName(Long entId, String condition);

    /**
     * 根据组织id查询，包含自己
     * @param entId 组织id
     * @param subFlag 是否包含下级
     * @return List<RemoteEnterprise>
     */
    List<EnterpriseDto> queryChildrenByEntId(Long entId, Boolean subFlag);

    /**
     * 根据组织id查询，包含自己
     * @param entId 组织id
     * @param subFlag 是否包含下级
     * @return List<RemoteEnterprise>
     */
    Long countQueryChildrenByCondition(Long entId, String condition);


    /**
     * 根据组织id查询，包含自己
     * @param entId 组织id
     * @param subFlag 是否包含下级
     * @return List<EmployeeEnterpriseDto>
     */
    List<EmployeeEnterpriseDto> queryChildrenByCondition(Long entId, String condition, Integer pageIndex, Integer pageSize);

    /**
     * 根据组织id查询
     *
     * @param entId    组织id
     * @param subFlag  是否包含下级
     * @param selfFlag 是否包含所属组织
     * @return List<RemoteEnterprise>
     */
    List<Long> queryChildrenIdList(Long entId, Boolean subFlag, Boolean selfFlag);

    /**
     * 根据组织id查询
     *
     * @param entId    组织id
     * @param subFlag  是否包含下级
     * @param selfFlag 是否包含所属组织
     * @return List<RemoteEnterprise>
     */
    Integer countChildren(Long entId, Boolean subFlag, Boolean selfFlag);

    /**
     * 根据企业id查询父级链路企业
     * @param entId 企业id
     * @param selfFlag list是否包含自身
     * @return List<EnterpriseDto>
     */
    List<EnterpriseDto> queryParentByEntId(Long entId, Boolean selfFlag);

    /**
     * 根据企业id查询父级链路企业id
     * @param entId 企业id
     * @param selfFlag list是否包含自身
     * @return List<Long>
     */
    List<Long> queryParentEntIdByEntId(Long entId, Boolean selfFlag);

    /**
     * 通过企业id查询父级组织信息
     * @param entId 企业id
     * @return EnterpriseDto
     */
    EnterpriseDto getParentEnterpriseInfo(Long entId);

    /**
     * 获取父级经销商
     * @param entId 企业id
     * @return EnterpriseDto
     */
    EnterpriseDto getParentDistributorEnterpriseInfo(Long entId);

    ResDto getParentEnt(TokenUser tokenUser, Long entId);

    /**
     * 获取父级经销商
     * @param tokenUser
     * @param entId
     * @return
     */
    ResDto getParentDistributorEnt(TokenUser tokenUser, Long entId);

    List<GetOwnerListResDto> getOwnerList(TokenUser tokenUser, Long carId);

    List<Enterprise> getEnterpriseList(List<Long> entIds);
    CustomerOverviewVo getBaseSub(TokenUser user, Long targetEntId);

    /**
     * 查询全部组织id
     * @return 组织id列表
     */
    List<Long> getALlEntId();

    /**
     * 查询全部组织id
     * @return 组织id列表
     */
    List<ObjectDto> getAllObjectDto();

    /**
     * 查询关联组织
     * @param employeeId 成员id
     * @return 关联组织id列表
     */
    List<Long> getByAccountManagerId(Long employeeId);

    List<Enterprise> getEntIdAfterId(Long lastEntId, Integer batchSize);

    List<Long> filterSubEnt(Long entId, List<Long> entIdList);

    void updateImageUrl(Long entId, String url);
    
    List<EnterpriseTreeResDto> getEnterpriseTree(TokenUser tokenUser, Long entId, Boolean isSelf, Integer expirTimeStatus, Integer expirStatus);

    void refreshEntSubCache(List<Long> entIdList);

    void refreshEntAllCache(List<Long> entIdList);

    Integer getMaxEntLevel();

    List<Long> getEntIdOfEntLevel(Integer entLevel);

    List<Enterprise> getEnterpriseByEntType(Integer entType);

    List<RemoteEnterprise> getEntList(int pageIndex, int pageSize);

    List<Long> getEntIdListParentLink(Long entId);
    
    List<Long> getAdminAndBizUserIds(Map<String, Object> map);

    InformationCard getServiceInformation(Long entId, String appRemark, String pcRemark);
    
    List<RemoteEntResDto> getAllParentEnt(Long entId);
    
    Boolean isSwdAdmin(Long entId);
    
    String getIndexParentLinkStr(Long entId);

    /**
     * 构建搜索反转路径：从当前企业向上到根企业
     *
     * @param entId
     */
    List<Long> buildReversePath(Long entId);

    Boolean hasChild(Long targetEntId);
    
    List<EnterpriseJoin> getAllEnterpriseJoin();

    List<RemoteUserCountForSaleArchive> getUserCountList();
    
    List<RemoteUserResDto> getByParentId(TokenUser user, Long parentId);

    List<RemoteTreeUser> getChildStructureApi(TokenUser tokenUser, Long targetEntId);

    /**
     * 根据企业名称获取企业信息
     *
     * @param entName 企业名称
     * @return 匹配的企业实体对象，如果未找到则返回null
     */
    Enterprise getEnterpriseByName(String entName);

    /**
     * 获取用户子结构树
     *
     * @param tokenUser 当前登录用户信息
     * @param targetUserId 目标用户ID
     * @return 用户树结构列表
     */
    List<RemoteUserTreeDto> getChildStruct (TokenUser tokenUser, Long targetUserId);

    IPage<RemoteUserResDto> getByParentIdPageApi(TokenUser tokenUser, Long parentId, Integer rowCount, Integer pageNO);

    RemoteExportResDto getByParentIdForExport(Long parentId);

    void updateForApi(TokenUser tokenUser, UpdateEnterpriseReqDto updateEnterpriseReqDto);

    void resetPasswordForApi(Long id, String password);

    GetParentUserInfoResDto getParentUserInfoForApi();

    void transferBatchForApi(String userIds, Long targetUserId);

    /**
     * 统计所有子组织设备数
     * @param parentLink
     */
    void countAllChildrenDeviceByEntId(Long entId, List<Long> refreshEntIdList, Boolean needRefreshDeviceCount);

    Map<Long, EnterpriseDeviceCountResDto> getEnterpriseDeviceCount(List<Enterprise> enterpriseList, Boolean needRefreshDeviceCount);

    /**
     * 统计所有子组织设备数
     * @param parentLink
     * @param createTime
     */
    Long countAllChildrenDeviceByCreateTime(String parentLink, String createTime);
}
