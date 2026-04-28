package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.device.RemoteUserTreeDto;
import com.swd.ljdw.api.pojo.user.RemoteUserCountForSaleArchive;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.CreateEnterpriseReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.CreateEnterpriseResDto;
import com.swd.ljdw.api.pojo.user.enterprise.GetEnterpriseByEntIdListReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.GetParentUserInfoResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseChangeInfoResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseTreeResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteTreeUser;
import com.swd.ljdw.api.pojo.user.enterprise.UpdateEnterpriseReqDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/4
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteEnterpriseService.PATH)
public interface RemoteEnterpriseService {
    String PATH = "/enterprise";
    
    @PostMapping("/getEntIdListByUser")
    JsonResult<List<Long>> getEntIdListByUser(@RequestBody TokenUser user, @RequestParam("entId") Long entId);
    
    @PostMapping("/getEntListByUser")
    JsonResult<List<RemoteEnterpriseDto>> getEntListByUser(@RequestBody TokenUser user);
    
    @GetMapping("/getEnterpriseSaleInfoById")
    JsonResult<RemoteEnterpriseChangeInfoResDto> getEnterpriseChangeInfoById(@RequestParam("entId") Long entId);
    
    @GetMapping("/getEnterpriseById")
    JsonResult<RemoteEnterpriseBriefInfoDto> getEnterpriseById(@RequestParam("entId") Long entId);
    
    @GetMapping("/getParentEnt")
    JsonResult<RemoteEntResDto> getParentEnt(@RequestParam("entId") Long entId);
    
    @GetMapping("/getServiceInformation")
    JsonResult<InformationCard> getServiceInformation(@RequestParam("entId") Long entId,
                                                      @RequestParam("appRemark") String appRemark,
                                                      @RequestParam("pcRemark") String pcRemark);
    
    @GetMapping("/getEnterpriseByEntId")
    JsonResult<RemoteEnterprise> getEnterpriseByEntId(@RequestParam("entId") Long entId);
    
    @GetMapping("/getEnterpriseByEntType")
    JsonResult<List<RemoteEnterprise>> getEnterpriseByEntType(@RequestParam("entType") Integer entType);
    
    @GetMapping("/updateSubAlarm")
    void updateSubAlarm(@RequestParam("subAlarm") Boolean subAlarm, @RequestParam("entId") Long entId);
    
    /**
     * 模糊查询组织
     *
     * @param entId     当前用户所属组织id
     * @param condition 组织名称
     * @param size      返回条目
     * @return List<RemoteEnterprise>
     */
    @GetMapping("/queryByEntName")
    JsonResult<List<RemoteEnterprise>> queryByEntName(@RequestParam("entId") Long entId, @RequestParam("condition") String condition, @RequestParam("size") Integer size);
    
    /**
     * 精确查询组织
     *
     * @param entId     当前用户所属组织id
     * @param condition 组织名称
     * @return List<RemoteEnterprise>
     */
    @GetMapping("/queryByEntNameOne")
    JsonResult<RemoteEnterprise> queryByEntNameOne(@RequestParam("entId") Long entId, @RequestParam("condition") String condition);
    
    /**
     * 根据组织id查询
     *
     * @param entId   组织id
     * @param subFlag 是否包含下级
     * @return List<RemoteEnterprise>
     */
    @GetMapping("/queryChildrenByEntId")
    JsonResult<List<RemoteEnterprise>> queryChildrenByEntId(@RequestParam("entId") Long entId, @RequestParam("subFlag") Boolean subFlag);

    /**
     * 根据组织id查询
     *
     * @param entId   组织id
     * @return List<RemoteEnterprise>
     */
    @GetMapping("/countQueryChildrenByCondition")
    JsonResult<Long> countQueryChildrenByCondition(@RequestParam("entId")Long entId,@RequestParam("condition") String condition);

    /**
     * 根据组织id查询
     *
     * @param entId   组织id
     * @param subFlag 是否包含下级
     * @return List<RemoteEmployeeEnterprise>
     */
    @GetMapping("/queryChildrenByCondition")
    JsonResult<List<RemoteEmployeeEnterprise>> queryChildrenByCondition(@RequestParam("entId") Long entId,
                                                                        @RequestParam("condition") String condition,
                                                                        @RequestParam("pageIndex") Integer pageIndex,
                                                                        @RequestParam("pageSize") Integer pageSize);
    
    /**
     * 根据组织id查询，包含自己
     *
     * @param entId   组织id
     * @param subFlag 是否包含下级
     * @return 组织id列表
     */
    @GetMapping("/queryChildrenIdList")
    JsonResult<List<Long>> queryChildrenIdList(@RequestParam("entId") Long entId, @RequestParam("subFlag") Boolean subFlag);
    
    /**
     * 根据企业id查询父级链路企业
     *
     * @param entId    企业id
     * @param selfFlag list是否包含自身
     * @return List<EnterpriseDto>
     */
    @GetMapping("/queryParentByEntId")
    JsonResult<List<RemoteEnterprise>> queryParentByEntId(@RequestParam("entId") Long entId, @RequestParam("selfFlag") Boolean selfFlag);
    
    /**
     * 根据企业id查询父级链路企业id
     *
     * @param entId    企业id
     * @param selfFlag list是否包含自身
     * @return List<Long>
     */
    @GetMapping("/queryParentEntIdByEntId")
    JsonResult<List<Long>> queryParentEntIdByEntId(@RequestParam("entId") Long entId, @RequestParam("selfFlag") Boolean selfFlag);
    
    /**
     * 根据企业id查询父级链路企业id
     *
     * @param entId    企业id
     * @param selfFlag list是否包含自身
     * @return List<Long>
     */
    @GetMapping("/queryChildrenIdListByEntIdAndSelf")
    JsonResult<List<Long>> queryChildrenIdListByEntIdAndSelf(@RequestParam("entId") Long entId, @RequestParam("subFlag") Boolean subFlag, @RequestParam("selfFlag") Boolean selfFlag);
    
    @GetMapping("/getEnterpriseByEntIdList")
    JsonResult<List<RemoteEnterpriseBriefInfoDto>> getEnterpriseByEntIdList(@RequestBody GetEnterpriseByEntIdListReqDto reqDto);
    
    @GetMapping("/filterSubEnt")
    JsonResult<List<Long>> filterSubEnt(@RequestParam("entId") Long entId, @RequestBody List<Long> entIdList);
    
    @GetMapping("/getEntList")
    JsonResult<List<RemoteEnterprise>> getEntList(@RequestParam("pageIndex") int pageIndex, @RequestParam("pageSize") int pageSize);

    @PostMapping("/getEntListByEntIds")
    JsonResult<List<RemoteEnterpriseDto>> getEntListByEntIds(@RequestBody List<Long> entIds);
    
    @GetMapping("/getEntIdListParentLink")
    JsonResult<List<Long>> getEntIdListParentLink(@RequestParam("entId") Long entId);
    
    @GetMapping("/getAdminAndBizUserIds")
    JsonResult<List<Long>> getAdminAndBizUserIds(@RequestParam("pageIndex") int pageIndex, @RequestParam("pageSize") int pageSize);
    
    @GetMapping("/getDeviceCountFeign")
    JsonResult<RemoteEnterpriseTreeResDto> getDeviceCountFeign(@RequestParam(value = "entId", required = false) Long entId);
    
    @GetMapping("/getEntIdAfterId")
    JsonResult<List<RemoteEnterprise>> getEntIdAfterId(@RequestParam(value = "lastEntId", required = false) Long lastEntId, @RequestParam("batchSize") Integer batchSize);
    
    @GetMapping("/getAllParentEnt")
    JsonResult<List<RemoteEntResDto>> getAllParentEnt(@RequestParam(value = "entId") Long entId);
    
    @GetMapping("isSwdAdminFegin")
    JsonResult<Boolean> isSwdAdmin(@RequestParam(value = "entId") Long entId);
    
    @GetMapping("deleteRedisTree")
    JsonResult<Void> deleteRedisTree(@RequestParam(value = "entId") Long entId);
    
    @GetMapping("/getBaseEntById")
    JsonResult<RemoteEnterpriseBriefInfoDto> getBaseEntById(@RequestParam(value = "entId") Long entId);
    
    @GetMapping("/hasChild")
    JsonResult<Boolean> hasChild(@RequestParam("targetEntId") Long targetEntId);
    
    @GetMapping("/getAllSyncEnterpriseJoinMsgFeign")
    JsonResult<List<EnterpriseJoin>> getAllSyncEnterpriseJoinMsgFeign();

    @GetMapping("/getUserCountList")
    JsonResult<List<RemoteUserCountForSaleArchive>> getUserCountList();
    
    @GetMapping("/getByParentIdFeign")
    JsonResult<List<RemoteUserResDto>> getByParentId(TokenUser user, @RequestParam("parentId") Long parentId);

    @GetMapping("/queryByUserNameOrNameTypeApi")
    List<String> queryByUserNameOrNameType(@RequestParam("isAdmin") Boolean isAdmin,
                                           @RequestParam("entId") Long entId,
                                           @RequestParam("condition") String condition,
                                           @RequestParam(value = "size", required = false) Integer size);

    @GetMapping("/queryByUserNameOrNamePageAndCountApi")
    JsonResult<List<User>> queryByUserNameOrNamePageAndCount(@RequestParam("entId")Long entId,
                                                             @RequestParam("condition") String condition,
                                                             @RequestParam("rowCount") Integer rowCount,
                                                             @RequestParam("pageNO") Integer pageNO);

    @GetMapping("/getChildStructureApi")
    JsonResult<List<RemoteTreeUser>> getChildStructureApi(@RequestParam(required = false, value = "targetUserId") Long targetUserId);

    /**
     * 获取用户子结构树
     *
     * @param targetUserId 目标用户ID
     * @return 用户树结构列表
     */
    @GetMapping("/getChildStruct")
    JsonResult<List<RemoteUserTreeDto>> getChildStruct (@RequestParam(value = "targetUserId",required = false) Long targetUserId);

    @GetMapping("/getByParentIdPageApi")
    JsonResult<List<RemoteUserResDto>> getByParentIdPageApi(@RequestParam("parentId") Long parentId, @RequestParam("rowCount") Integer rowCount, @RequestParam("pageNO") Integer pageNO);

    @GetMapping("/getByParentIdForExport")
    JsonResult<RemoteExportResDto> getByParentIdForExport(@RequestParam("parentId") Long parentId);

    @PostMapping("/createForApi")
    JsonResult<CreateEnterpriseResDto> createForApi(@RequestBody CreateEnterpriseReqDto createEnterprise);

    @PostMapping("/updateForApi")
    JsonResult<Void> updateForApi(@RequestBody UpdateEnterpriseReqDto updateEnterpriseReqDto);

    @PostMapping("/delForApi")
    JsonResult<Void> delForApi( @RequestParam("userId") Long userId);

    @PostMapping("/resetPasswordForApi")
    JsonResult<Void> resetPasswordForApi(@RequestParam("id") Long id, @RequestParam("password") String password);

    @GetMapping("/getParentUserInfoForApi")
    JsonResult<GetParentUserInfoResDto> getParentUserInfoForApi();

    @PostMapping("/tranUserBatchForApi")
    JsonResult<Void> tranUserBatchForApi(@RequestParam("userIds") String userIds, @RequestParam("targetUserId") Long targetUserId);
}
