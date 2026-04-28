package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.api.pojo.user.RemoteUserCountForSaleArchive;
import com.swd.ljdw.api.pojo.user.enterprise.EnterpriseInfoVo;
import com.swd.ljdw.api.pojo.user.enterprise.GetParentUserInfoResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseChangeInfoResDto;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.user.entity.dto.mid.ObjectDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntDetailInfoDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntInfoDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntSwitchDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.GetDirectlySubPageReqDto;
import com.swd.ljdw.user.entity.dto.res.GetEnterpriseOrAdminResDto;
import com.swd.ljdw.user.entity.dto.res.GetOwnerListResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseDetailInfoVo;
import com.swd.ljdw.user.entity.po.EmployeeEnterprise;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.EntServiceProviderUpdateDto;
import com.swd.ljdw.user.entity.pojo.vo.BelongCustomersVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Mapper
public interface EnterpriseDao {

    Enterprise getEnterpriseByEmployee(Long employeeId);

    void insert(Enterprise enterprise);

    void delete(@Param("entId") Long entId, @Param("updateTime") LocalDateTime updateTime);

    List<Enterprise> getAllSubBriefInfoList(String parentLink);

    IPage<Enterprise> getDirectlySubPage(Page<Enterprise> enterprisePage, @Param("reqDto") GetDirectlySubPageReqDto reqDto);

    void update(Enterprise enterprise);

    void transfer(@Param("list") List<Enterprise> list, @Param("updateTime") LocalDateTime updateTime);

    int hasSub(Long entId);

    String getParentLink(Long entId);

    Enterprise getLevelInfoById(Long entId);

    List<Enterprise> getAllSubLevelInfoList(String parentLink);

    void updateParent(Enterprise enterprise);

    Enterprise getById(Long entId);

    Integer exist(Long entId);

    List<Enterprise> getSubBriefInfoListByNoAdmin(@Param("parentLink") String parentLink, @Param("employeeId") Long employeeId);

    List<GetEnterpriseOrAdminResDto> getEnterpriseOrAdmin(@Param("entId") Long entId, @Param("parentLink") String parentLink,
                                                          @Param("queryStr") String queryStr,
                                                          @Param("subFlag") Boolean subFlag,
                                                          @Param("limitSize") Integer limitSize);

    RemoteEnterpriseChangeInfoResDto getEnterpriseChangeInfoById(Long entId);

    EnterpriseDetailInfoVo selectEnterpriseDetailInfo(EntDetailInfoDto entInfoDetailDto);

    Enterprise getEnterpriseByEntId(Long entId);

    void updateEntSwitch(EntSwitchDto switchDto);

    IPage<EnterpriseInfoVo> selectEnterpriseInfo(@Param("page") Page<EnterpriseInfoVo> page, @Param("params") EntInfoDto entInfoDto);

    void updateSubAlarm(@Param("subAlarm")Boolean subAlarm,@Param("entId") Long entId);

    List<Long> getAllChild(@Param("parentLink")String parentLink);

    void updateInfo(EntServiceProviderUpdateDto serviceDto);

    List<Enterprise> getEnterpriseByParent(@Param("entId")Long parentId);

    List<BelongCustomersVo> getEnterpriseByParentId(@Param("parentId")Long parentId);

    /**
     * 通过组织名称模糊查询指定entId下所有的组织
     * @param parentLink 当前用户所属组织父级链路
     * @param condition 组织名称
     * @param size 条目
     * @return List<Enterprise>
     */
    List<Enterprise> queryByEntName(@Param("parentLink") String parentLink, @Param("condition") String condition,@Param("size") Integer size);

    /**
     * 通过组织名称精确查询指定entId下所有的组织
     * @param parentLink 当前用户所属组织父级链路
     * @param condition 组织名称
     * @return Enterprise
     */
    Enterprise queryByEntNameOne(@Param("parentLink") String parentLink, @Param("condition") String condition);

    /**
     * 查询包含下级所有的组织
     * @param parentLink 父级链路
     * @return List<EnterpriseDto>
     */
    List<Enterprise> queryAllChildrenByEntId(@Param("parentLink") String parentLink);

    /**
     * 查询当前组织下级的组织
     * @param parentLink 父级链路
     * @return List<EnterpriseDto>
     */
    List<Enterprise> queryChildrenByEntId(@Param("parentLink") String parentLink);

    /**
     * 查询当前组织下级的组织
     * @param parentLink 父级链路
     * @return List<EnterpriseDto>
     */
    Long countQueryChildrenByCondition(@Param("parentLink") String parentLink, @Param("condition") String condition);

    /**
     * 统计直属下级数量
     * @param parentEntId 父级链路
     * @return List<EnterpriseDto>
     */
    Long countDirectChildNum(@Param("parentEntId") Long parentEntId);

    /**
     * 查询包含下级所有的组织
     * @param parentLink 父级链路
     * @return List<EmployeeEnterprise>
     */
    List<EmployeeEnterprise> queryChildrenByCondition(@Param("parentLink") String parentLink, @Param("condition") String condition, @Param("offset") int offset, @Param("pageSize") int pageSize);

    List<GetOwnerListResDto> getOwnerList(List<String> entIdList);

    List<Enterprise> getList(List<Long> entIds);

    /**
     * 通过企业id查询父级组织信息
     * @param entId 企业id
     * @return Enterprise
     */
    Enterprise getParentEnterpriseInfo(@Param("entId") Long entId);

    /**
     * 通过企业id查询父级企业id
     * @param entId 企业id
     * @return Long
     */
    Long getParentEntId(@Param("entId") Long entId);

    /**
     * 查询月增长量
     * @param parentLink 父级链路
     * @param firstDay 日期
     * @return 数量
     */
    Integer getChildInMonth(@Param("parentLink") String parentLink, @Param("firstDay") String firstDay);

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
    List<Enterprise> getByAccountManagerId(@Param("employeeId") Long employeeId);

    List<Enterprise> getEntIdAfterId(@Param("lastEntId") Long lastEntId, @Param("batchSize") Integer batchSize);

    List<Long> filterSubEnt(@Param("entId") Long entId, @Param("entIdList") List<Long> entIdList);

    void updateImageUrl(@Param("entId") Long entId, @Param("url") String url);

    List<Enterprise> getEnterpriseByParentIdList(@Param("parentIdList") List<Long> parentIdList);

    Integer getMaxEntLevel();

    List<Long> getEntIdOfEntLevel(@Param("entLevel") Integer entLevel);

    List<Enterprise> getEnterpriseByEntType(@Param("entType") Integer entType);

    List<RemoteEnterprise> getEntList(@Param("offset") int offset, @Param("pageSize") int pageSize);
    
    List<Long> getAdminAndBizUserIds(Map<String, Object> map);
    
    String getIndexParentLinkStr(@Param("entId") Long entId);
    
    List<Enterprise> getAllSubEntByParentLink(String parentLink);

    List<Enterprise> getAllSubBaseEntByParentLink(@Param("parentLink")String parentLink,@Param("entLevel") Integer entLevel);

    List<Long> getSubChild(@Param("entId") Long entId);
    
    List<EnterpriseJoin> getAllEnterpriseJoin();

    List<RemoteUserCountForSaleArchive> getUserCountList();

    GetParentUserInfoResDto getParentUserInfoForApi(@Param("entId") Long entId);
    Enterprise getEnterpriseByName (@Param("entName") String entName);

    Integer countChildren(@Param("parentLink")String parentLink,@Param("entId") Long entId,@Param("subFlag") Boolean subFlag);

    Long countAllChildrenDeviceByCreateTime(@Param("parentLink")String parentLink, @Param("createTime") String createTime);

    Integer countIncreaseCountThisMonth(@Param("entId") Long entId,@Param("firstDay") String firstDay,@Param("parentLink") String parentLink, @Param("subFlag") Boolean subFlag);
}
