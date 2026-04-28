package com.swd.ljdw.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteUserTreeDto;
import com.swd.ljdw.api.pojo.user.RemoteUserCountForSaleArchive;
import com.swd.ljdw.api.pojo.user.api.RemoteExportResDto;
import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.CreateEnterpriseReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.CreateEnterpriseResDto;
import com.swd.ljdw.api.pojo.user.enterprise.EnterpriseInfoVo;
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
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.InvalidateToken;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.EnterpriseConvertor;
import com.swd.ljdw.user.convertor.EnterpriseTreeResConvertor;
import com.swd.ljdw.user.entity.dto.EnterpriseDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.CreateReqDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntDetailInfoDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntInfoDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntSwitchDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.EntUpdatePwDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.GetDirectlySubPageReqDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.TransferReqDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.UpdateReqDto;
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
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.vo.BelongCustomersVo;
import com.swd.ljdw.user.entity.pojo.vo.ServiceProviderInfoVo;
import com.swd.ljdw.user.entity.vo.ResetPasswordVo;
import com.swd.ljdw.user.service.AuthService;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.UserService;
import com.swd.ljdw.user.util.BeanUtil;
import com.swd.ljdw.user.util.EnterpriseTreeDelUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/11/20
 */
@Slf4j
@Api("企业管理")
@RestController
@RequestMapping(RemoteEnterpriseService.PATH)
public class EnterpriseController extends AbstractController implements RemoteEnterpriseService {

    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private AuthService authService;
    @Autowired
    private UserService userService;

    private static final int LINK_MAN_LENGTH = 50;
    private static final int PHONE_LENGTH = 50;
    private static final int ADDRESS_LENGTH = 200;
    private static final int EMAIL_LENGTH = 50;
    private static final int REMARK_LENGTH = 50;

    @ApiOperation("创建企业")
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.INSERT)
    @PostMapping("/create")
    @CommonRepeatRequestChecker
    public JsonResult<ResDto> create(@RequestBody CreateReqDto reqDto) {
        Assert.notNull(reqDto.getParentId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getEntName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getEntType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getUserName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getPassword(), DetailedErrorType.PARAM_IS_NULL);
        if (Objects.nonNull(reqDto.getLinkMan()) && reqDto.getLinkMan().length() > LINK_MAN_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (Objects.nonNull(reqDto.getPhone()) && reqDto.getPhone().length() > PHONE_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (Objects.nonNull(reqDto.getAddress()) && reqDto.getAddress().length() > ADDRESS_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (Objects.nonNull(reqDto.getEmail()) && reqDto.getEmail().length() > EMAIL_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (Objects.nonNull(reqDto.getRemark()) && reqDto.getRemark().length() > REMARK_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        return JsonResponseUtil.succ(enterpriseService.create(getTokenUser(), reqDto));
    }

    @InvalidateToken(isEnterprise = true)
    @ApiOperation("删除企业")
    @ApiImplicitParam(name = "entId", value = "指定企业id")
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.DELETE)
    @GetMapping("/delete")
    public JsonResult delete(Long entId) {
        Assert.notNull(entId, DetailedErrorType.PARAM_IS_NULL);
        enterpriseService.delete(getTokenUser(), entId);
        return JsonResponseUtil.succ(entId);
    }

    @ApiOperation("所属客户")
    @GetMapping("/belongCustomer")
    public JsonResult<List<BelongCustomersVo>> belongCustomer(Long entId) {
        Assert.notNull(entId, DetailedErrorType.PARAM_IS_NULL);
        List<BelongCustomersVo> belongCustomersVoList = enterpriseService.belongCustomer(getTokenUser(), entId);
        return JsonResponseUtil.succ(belongCustomersVoList);
    }

    @ApiOperation("查询所有下级企业统计信息列表")
    @ApiImplicitParam(name = "entId", value = "指定企业id")
    @GetMapping("/getAllSubStatisticInfoList")
    public JsonResult<StatisticResDto> getAllSubStatisticInfoList(Long entId) {
        return JsonResponseUtil.succ(enterpriseService.getAllSubStatistcInfoList(entId));
    }

    @ApiOperation("查询直属下级(分页)")
    @GetMapping("/getDirectlySubPage")
    public JsonResult<List<ResDto>> getDirectlySubPage(GetDirectlySubPageReqDto reqDto) {
        IPage<ResDto> directlySubPage = enterpriseService.getDirectlySubPage(reqDto);
        return JsonResponseUtil.succ(directlySubPage.getRecords(), (int) directlySubPage.getTotal(), (int) directlySubPage.getCurrent(), (int) directlySubPage.getSize());
    }

    /**
     * 获取上级组织信息
     * @see com.swd.ljdw.user.controller.fleet.FleetEnterpriseController#getParentEnt(Long)
     * @param entId 指定企业id（不传默认当前用户所属企业id）
     * @return 上级企业信息
     */
    @ApiOperation("获取上级组织信息")
    @ApiImplicitParam(name = "entId", value = "指定企业id（对于Saas用户不传默认当前用户所属企业id）", required = false)
    @GetMapping("/getParentEnt")
    @Override
    public JsonResult<RemoteEntResDto> getParentEnt(@RequestParam(value = "entId", required = false) Long entId) {
        return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyProperties(enterpriseService.getParentDistributorEnt(getTokenUser(), entId),RemoteEntResDto.class));
    }

    /**
     * 查询经销商信息卡
     * @param entId 指定企业id（不传默认当前用户所属企业id）
     * @return 上级企业信息
     */
    @ApiOperation("查询经销商信息卡")
    @ApiImplicitParam(name = "entId", value = "指定企业id（对于Saas用户不传默认当前用户所属企业id）", required = false)
    @GetMapping("/getServiceInformation")
    @Override
    public JsonResult<InformationCard> getServiceInformation(@RequestParam("entId") Long entId,
                                                      @RequestParam("appRemark") String appRemark,
                                                      @RequestParam("pcRemark") String pcRemark) {
        return JsonResponseUtil.succ(enterpriseService.getServiceInformation(entId, appRemark, pcRemark));
    }

    /**
     * 查询单个企业信息
     *
     * @see com.swd.ljdw.user.controller.fleet.FleetEnterpriseController#get(Long)
     * @param entId 指定企业id（不传默认当前用户所属企业id）
     * @return 企业信息
     */
    @ApiOperation("查询单个企业信息")
    @ApiImplicitParam(name = "entId", value = "指定企业id（不传默认当前用户所属企业id）", required = false)
    @GetMapping("/get")
    public JsonResult<ResDto> get(@RequestParam(value = "entId", required = false) Long entId) {
        if (Objects.isNull(entId)) {
            entId = getTokenUser().getEntId();
        }
        return JsonResponseUtil.succ(enterpriseService.get(entId));
    }

    /**
     * 更新企业信息
     *
     * @see com.swd.ljdw.user.controller.fleet.FleetEnterpriseController#update(UpdateReqDto)
     *
     * @param reqDto 更新企业信息请求实体
     * @return 通用响应
     */
    @ApiOperation("更新企业信息")
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/update")
    public JsonResult<Void> update(@RequestBody UpdateReqDto reqDto) {
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        if (Objects.nonNull(reqDto.getLinkMan()) && reqDto.getLinkMan().length() > LINK_MAN_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (Objects.nonNull(reqDto.getPhone()) && reqDto.getPhone().length() > PHONE_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (Objects.nonNull(reqDto.getAddress()) && reqDto.getAddress().length() > ADDRESS_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (Objects.nonNull(reqDto.getEmail()) && reqDto.getEmail().length() > EMAIL_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (Objects.nonNull(reqDto.getRemark()) && reqDto.getRemark().length() > REMARK_LENGTH) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        enterpriseService.update(getTokenUser(), reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("转移下级")
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.TRANS)
    @PostMapping("/transfer")
    @CommonRepeatRequestChecker
    public JsonResult<Void> transfer(@RequestBody TransferReqDto reqDto) {
        Assert.notNull(reqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(reqDto.getNewParentId(), DetailedErrorType.PARAM_IS_NULL);
        enterpriseService.transfer(getTokenUser(), reqDto, false);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("企业树接口(包含对应设备数量)")
    @GetMapping("/getEnterpriseTree")
    @ApiImplicitParam(name = "targetEntId", value = "组织id", dataType = "Long")
    public JsonResult<List<EnterpriseTreeResDto>> getEnterpriseTree(Long targetEntId) {
        TokenUser tokenUser = getTokenUser();
        boolean isSelf = targetEntId == null;
        targetEntId = isSelf ? tokenUser.getEntId() : targetEntId;
        if (Objects.isNull(targetEntId)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return JsonResponseUtil.succ(enterpriseService.getEnterpriseTree(tokenUser, targetEntId, isSelf, 4, 1));
    }

    @ApiOperation("企业列表接口")
    @GetMapping("/getEnterpriseList")
    public JsonResult<List<EnterpriseBriefInfoResDto>> getEnterpriseList() {
        TokenUser tokenUser = getTokenUser();
        Long entId = tokenUser.getEntId();
        if (Objects.isNull(entId)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return JsonResponseUtil.succ(enterpriseService.getEnterpriseList(tokenUser));
    }

    @Override
    @PostMapping("/getEntIdListByUser")
    public JsonResult<List<Long>> getEntIdListByUser(TokenUser user, Long entId) {
        return JsonResponseUtil.succ(enterpriseService.getEntIdListByUser(user, entId, true));
    }

    @Override
    @PostMapping("/getEntListByUser")
    public JsonResult<List<RemoteEnterpriseDto>> getEntListByUser(TokenUser user) {
        return JsonResponseUtil.succ(enterpriseService.getEntListByUser(user));
    }

    @Override
    @GetMapping("/getEnterpriseSaleInfoById")
    public JsonResult<RemoteEnterpriseChangeInfoResDto> getEnterpriseChangeInfoById(Long entId) {
        return JsonResponseUtil.succ(enterpriseService.getEnterpriseChangeInfoById(entId));
    }

    @Override
    @GetMapping("/getEnterpriseById")
    public JsonResult<RemoteEnterpriseBriefInfoDto> getEnterpriseById(Long entId) {
        ResDto resDto = enterpriseService.get(entId);
        return JsonResponseUtil.succ(EnterpriseConvertor.INSTANCE.resDtoToRemoteEnterpriseBriefInfoDto(resDto));
    }

    @ApiOperation("企业组织信息详情（所属客户）")
    @PostMapping("/selectEnterpriseDetailInfo")
    public JsonResult<EnterpriseDetailInfoVo> selectEnterpriseDetailInfo(@RequestBody EntDetailInfoDto entInfoDetailDto) {
        EnterpriseDetailInfoVo list = enterpriseService.selectEnterpriseDetailInfo(getTokenUser(), entInfoDetailDto);
        return JsonResponseUtil.succ(list);
    }

    @InvalidateToken(isEnterprise = true)
    @ApiOperation("企业组织启用/禁用")
    @OperationLog(module = BusinessType.CUSTOMER_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/switch")
    public JsonResult enterpriseSwitch(@RequestBody EntSwitchDto switchDto) {
        enterpriseService.enterpriseSwitch(getTokenUser(), switchDto);
        return JsonResponseUtil.succ(switchDto.getEntId());
    }

    @ApiOperation("企业组织信息查询")
    @PostMapping("/selectEnterpriseInfo")
    public JsonResult<List<EnterpriseInfoVo>> selectEnterpriseInfo(@RequestBody EntInfoDto entInfoDto) {
        IPage<EnterpriseInfoVo> page = enterpriseService.selectEnterpriseInfo(getTokenUser(), entInfoDto);
        if (Objects.nonNull(page)) {
            return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
        } else {
            return JsonResponseUtil.succ(Collections.emptyList(), 0);
        }
    }

    @ApiOperation("企业组织信息导出")
    @PostMapping("/selectEnterpriseInfoExport")
    public void selectEnterpriseInfoExport(@RequestBody EntInfoDto entInfoDto, HttpServletResponse response) {
        TokenUser tokenUser = getTokenUser();
        setUserPerfence(tokenUser);
        enterpriseService.selectEnterpriseInfoExport(tokenUser, entInfoDto, response);
    }

    @InvalidateToken(isEnterprise = true)
    @ApiOperation("修改密码")
    @OperationLog(module = BusinessType.MEMBER_MANAGEMENT, action = OperationType.UPDATE)
    @PostMapping("/updatePassWord")
    public JsonResult enterpriseUpdatePassWord(@RequestBody EntUpdatePwDto entUpdatePwDto) {
        Assert.notNull(entUpdatePwDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(entUpdatePwDto.getUpdatePassword(), DetailedErrorType.PARAM_IS_NULL);
        enterpriseService.updatePassword(getTokenUser(), entUpdatePwDto);
        return JsonResponseUtil.succ(entUpdatePwDto.getEntId());
    }


    @InvalidateToken(isUser = true)
    @ApiOperation("重置密码")
    @OperationLog(module = BusinessType.MEMBER_MANAGEMENT, action = OperationType.UPDATE)
    @GetMapping("/resetPassword")
    public JsonResult<ResetPasswordVo> resetPassword(Long entId) {
        Assert.notNull(entId, DetailedErrorType.PARAM_IS_NULL);
        return JsonResponseUtil.succ(enterpriseService.resetPassword(getTokenUser(), entId));
    }

    @Override
    public JsonResult<Void> resetPasswordForApi(Long id, String password) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        authService.checkEntAuth(tokenUser, id);
        enterpriseService.resetPasswordForApi(id, password);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<GetParentUserInfoResDto> getParentUserInfoForApi() {
        return JsonResponseUtil.succ(enterpriseService.getParentUserInfoForApi());
    }

    @Override
    public JsonResult<Void> tranUserBatchForApi(String userIds, Long targetUserId) {
        Assert.isNotBank(userIds, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(targetUserId, DetailedErrorType.PARAM_IS_NULL);
        enterpriseService.transferBatchForApi(userIds, targetUserId);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("新增服务商配置信息")
    @PostMapping("serviceProvider/add")
    public JsonResult<ServiceProviderAddUserVo> add(@ApiParam(name = "ServiceProviderCreateDto", value = "创建实体VO") @RequestBody ServiceProviderCreateDto serviceProviderCreateDto) {
        ServiceProviderAddUserVo serviceProviderAddVo = enterpriseService.addServiceProvider(getTokenUser(), serviceProviderCreateDto);
        return JsonResponseUtil.succ(serviceProviderAddVo);

    }

    @ApiOperation("编辑服务商信息")
    @PostMapping("serviceProvider/update")
    public JsonResult<Void> update(@ApiParam(name = "ServiceProviderCreateDto", value = "编辑实体VO") @RequestBody EntServiceProviderUpdateDto entServiceProviderUpdateDto) {
        //现在是User  到时候employee
        enterpriseService.updateServiceProvider(getTokenUser(), entServiceProviderUpdateDto);
        return JsonResponseUtil.succ();

    }

    @ApiOperation("查询服务商信息")
    @GetMapping("serviceProvider/select")
    public JsonResult<ServiceProviderInfoVo> select(Long entId) {
        ServiceProviderInfoVo serviceProviderInfoVo = enterpriseService.selectServiceProvider(getTokenUser(), entId);
        return JsonResponseUtil.succ(serviceProviderInfoVo);

    }
    @ApiOperation("查询设备所属用户")
    @GetMapping("/getOwnerList")
    public JsonResult<List<GetOwnerListResDto>> getOwnerList(@RequestParam("carId") Long carId) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(enterpriseService.getOwnerList(tokenUser, carId));
    }

    @Override
    @GetMapping("/getEnterpriseByEntId")
    public JsonResult<RemoteEnterprise> getEnterpriseByEntId(@RequestParam Long entId) {
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(enterpriseService.getEnterpriseByEntId(entId),RemoteEnterprise.class));
    }

    @Override
    @GetMapping("/updateSubAlarm")
    public void updateSubAlarm(@RequestParam("subAlarm")Boolean subAlarm, @RequestParam("entId")Long entId) {
        enterpriseService.updateSubAlarm(subAlarm,entId);
    }

    @Override
    @GetMapping("/queryByEntName")
    public JsonResult<List<RemoteEnterprise>> queryByEntName(@RequestParam("entId") Long entId,@RequestParam("condition") String condition,@RequestParam("size") Integer size) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(enterpriseService.queryByEntName(entId, condition, size), RemoteEnterprise.class));
    }

    @Override
    @GetMapping("/queryChildrenByEntId")
    public JsonResult<List<RemoteEnterprise>> queryChildrenByEntId(@RequestParam("entId") Long entId,@RequestParam("subFlag") Boolean subFlag){
        return JsonResponseUtil.succ(BeanUtil.copyToList(enterpriseService.queryChildrenByEntId(entId, subFlag), RemoteEnterprise.class));
    }

    @Override
    @GetMapping("/queryChildrenByCondition")
    public JsonResult<List<RemoteEmployeeEnterprise>> queryChildrenByCondition(@RequestParam("entId") Long entId,
                                                                               @RequestParam("condition") String condition,
                                                                               @RequestParam("pageIndex") Integer pageIndex,
                                                                               @RequestParam("pageSize") Integer pageSize){
        return JsonResponseUtil.succ(BeanUtil.copyToList(enterpriseService.queryChildrenByCondition(entId, condition, pageIndex, pageSize), RemoteEmployeeEnterprise.class));
    }

    @Override
    @GetMapping("/countQueryChildrenByCondition")
    public JsonResult<Long> countQueryChildrenByCondition(@RequestParam("entId") Long entId,@RequestParam("condition") String condition){
        return JsonResponseUtil.succ(enterpriseService.countQueryChildrenByCondition(entId, condition));
    }

    @Override
    @GetMapping("/queryChildrenIdList")
    public JsonResult<List<Long>> queryChildrenIdList(@RequestParam("entId") Long entId,@RequestParam("subFlag") Boolean subFlag){
        return JsonResponseUtil.succ(enterpriseService.queryChildrenIdList(entId, subFlag, true));
    }

    @Override
    @GetMapping("/queryParentByEntId")
    public JsonResult<List<RemoteEnterprise>> queryParentByEntId(@RequestParam("entId") Long entId, @RequestParam("selfFlag") Boolean selfFlag) {
        List<EnterpriseDto> enterpriseDtoList = enterpriseService.queryParentByEntId(entId, selfFlag);
        return JsonResponseUtil.succ(BeanUtil.copyToList(enterpriseDtoList, RemoteEnterprise.class));
    }

    @Override
    @GetMapping("/queryParentEntIdByEntId")
    public JsonResult<List<Long>> queryParentEntIdByEntId(@RequestParam("entId") Long entId, @RequestParam("selfFlag") Boolean selfFlag) {
        List<Long> parentEntIdList = enterpriseService.queryParentEntIdByEntId(entId, selfFlag);
        return JsonResponseUtil.succ(parentEntIdList);
    }
    
    @Override
    @GetMapping("/queryChildrenIdListByEntIdAndSelf")
    public JsonResult<List<Long>> queryChildrenIdListByEntIdAndSelf(@RequestParam("entId") Long entId,@RequestParam("subFlag") Boolean subFlag, @RequestParam("selfFlag") Boolean selfFlag) {
        List<Long> parentEntIdList = enterpriseService.queryChildrenIdList(entId, subFlag, selfFlag);
        return JsonResponseUtil.succ(parentEntIdList);
    }
    
    @Override
    @GetMapping("/getEnterpriseByEntIdList")
    public JsonResult<List<RemoteEnterpriseBriefInfoDto>> getEnterpriseByEntIdList(@RequestBody GetEnterpriseByEntIdListReqDto reqDto) {
        return JsonResponseUtil.succ(EnterpriseConvertor.INSTANCE.toRemoteEnterpriseBriefInfoDtoList(enterpriseService.getEnterpriseList(reqDto.getEntIds())));
    }

    @Override
    @GetMapping("/filterSubEnt")
    public JsonResult<List<Long>> filterSubEnt(@RequestParam("entId") Long entId, @RequestBody List<Long> entIdList) {
        return JsonResponseUtil.succ(enterpriseService.filterSubEnt(entId, entIdList));
    }

    @Override
    @GetMapping("/getEntList")
    public JsonResult<List<RemoteEnterprise>> getEntList(@RequestParam("pageIndex") int pageIndex,@RequestParam("pageSize") int pageSize) {
        return JsonResponseUtil.succ(enterpriseService.getEntList(pageIndex, pageSize));
    }
    
    @Override
    @PostMapping("/getEntListByEntIds")
    public JsonResult<List<RemoteEnterpriseDto>> getEntListByEntIds(@RequestBody List<Long> entIds) {
        List<RemoteEnterpriseDto> remoteEnterpriseDtoList = EnterpriseConvertor.INSTANCE.toRemoteEnterpriseDtoList(enterpriseService.getEnterpriseList(entIds));
        return JsonResponseUtil.succ(remoteEnterpriseDtoList);
    }
    
    @Override
    @GetMapping("/getEntIdListParentLink")
    public JsonResult<List<Long>> getEntIdListParentLink(@RequestParam("entId") Long entId) {
        return JsonResponseUtil.succ(enterpriseService.getEntIdListParentLink(entId));
    }
    
    @Override
    @GetMapping("/getAdminAndBizUserIds")
    public JsonResult<List<Long>> getAdminAndBizUserIds(@RequestParam("pageIndex") int pageIndex,@RequestParam("pageSize") int pageSize) {
        Map<String, Object> map = new HashMap<>();
        if (Objects.nonNull(pageIndex) && Objects.nonNull(pageSize)) {
            map.put("offset", pageSize * (pageIndex - 1));
            map.put("pageSize", pageSize);
        }
        return JsonResponseUtil.succ(enterpriseService.getAdminAndBizUserIds(map));
    }
    
    @Override
    @GetMapping("/getDeviceCountFeign")
    public JsonResult<RemoteEnterpriseTreeResDto> getDeviceCountFeign(@RequestParam(value = "entId", required = false) Long entId) {
        JsonResult<EnterpriseTreeResDto> deviceCount = this.getDeviceCount(entId);
        return JsonResponseUtil.succ(EnterpriseTreeResConvertor.INSTANCE.dto2Remote(deviceCount.getData()));
    }

    @Override
    @GetMapping("/getEntIdAfterId")
    public JsonResult<List<RemoteEnterprise>> getEntIdAfterId(@RequestParam(value = "lastEntId", required = false) Long lastEntId, @RequestParam("batchSize") Integer batchSize) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(enterpriseService.getEntIdAfterId(lastEntId, batchSize), RemoteEnterprise.class));
    }
    
    @Override
    @GetMapping("/getAllParentEnt")
    public JsonResult<List<RemoteEntResDto>> getAllParentEnt(@RequestParam(value = "entId") Long entId) {
        return JsonResponseUtil.succ(enterpriseService.getAllParentEnt(entId));
    }
    
    @Override
    @GetMapping("isSwdAdminFegin")
    public JsonResult<Boolean> isSwdAdmin(@RequestParam(value = "entId") Long entId) {
        return JsonResponseUtil.succ(enterpriseService.isSwdAdmin(entId));
    }
    
    @Override
    @GetMapping("/queryByEntNameOne")
    public JsonResult<RemoteEnterprise> queryByEntNameOne(@RequestParam("entId") Long entId,@RequestParam("condition") String condition) {
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(enterpriseService.queryByEntName(entId, condition), RemoteEnterprise.class));
    }

    @ApiOperation("获取指定客户设备数")
    @ApiImplicitParam(value = "组织id(不传时默认当前用户能看到的最顶级节点)", name = "entId")
    @GetMapping("/getDeviceCount")
    public JsonResult<EnterpriseTreeResDto> getDeviceCount(Long entId) {
        List<EnterpriseTreeResDto> enterpriseTree = enterpriseService.getEnterpriseTree(getTokenUser(), entId, true, 4, 1);
        if (CollectionUtils.isEmpty(enterpriseTree)) {
            return JsonResponseUtil.succ(new EnterpriseTreeResDto());
        }
        return JsonResponseUtil.succ(enterpriseTree.get(0));
    }

    @Override
    @GetMapping("/getEnterpriseByEntType")
    public JsonResult<List<RemoteEnterprise>> getEnterpriseByEntType(@RequestParam Integer entType) {
        return JsonResponseUtil.succ(BeanUtil.copyToList(enterpriseService.getEnterpriseByEntType(entType),RemoteEnterprise.class));
    }
    
    @Override
    @GetMapping("deleteRedisTree")
    public JsonResult<Void> deleteRedisTree(@RequestParam(value = "entId") Long entId) {
        Assert.notNull(entId, DetailedErrorType.PARAM_IS_NULL);
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(entId);
        Assert.notNull(enterprise, DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        EnterpriseTreeDelUtil.deleteRedisTree(enterprise.getParentLink(), null);
        return JsonResponseUtil.succ();
    }
    
    @Override
    public JsonResult<RemoteEnterpriseBriefInfoDto> getBaseEntById(Long entId) {
        ResDto resDto = enterpriseService.getBaseEnt(entId);
        return JsonResponseUtil.succ(EnterpriseConvertor.INSTANCE.resDtoToRemoteEnterpriseBriefInfoDto(resDto));
    }

    @Override
    public JsonResult<Boolean> hasChild(Long targetEntId) {
        return JsonResponseUtil.succ(enterpriseService.hasChild(targetEntId));
    }
    
    @Override
    public JsonResult<List<EnterpriseJoin>> getAllSyncEnterpriseJoinMsgFeign() {
        return JsonResponseUtil.succ(enterpriseService.getAllEnterpriseJoin());
    }

    @Override
    public JsonResult<List<RemoteUserCountForSaleArchive>> getUserCountList() {
        return JsonResponseUtil.succ(enterpriseService.getUserCountList());
    }
    
    @Override
    public JsonResult<List<RemoteUserResDto>> getByParentId(TokenUser user, Long parentId) {
        return JsonResponseUtil.succ(enterpriseService.getByParentId(user, parentId));
    }
    @Override
    public List<String> queryByUserNameOrNameType(Boolean isAdmin,Long entId,String condition,Integer size) {
        List<User> users = userService.queryByUserNameOrNameType(entId, condition, size);
        return users.stream().map(User::getName).collect(Collectors.toList());
    }

    @Override
    public JsonResult<List<com.swd.ljdw.commons.pojo.User>> queryByUserNameOrNamePageAndCount(Long entId, String condition, Integer rowCount, Integer pageNO) {
        JsonResult<List<User>> listJsonResult = userService.queryByUserNameOrNamePageAndCount(entId, condition, rowCount, pageNO);
        return JsonResponseUtil.succ(cn.hutool.core.bean.BeanUtil.copyToList(listJsonResult.getData(), com.swd.ljdw.commons.pojo.User.class),  listJsonResult.getTotal());
    }

    @Override
    public JsonResult<List<RemoteTreeUser>> getChildStructureApi(@RequestParam(required = false) Long targetUserId){
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(enterpriseService.getChildStructureApi(tokenUser, targetUserId));
    }


    @Override
    @GetMapping (value = "/getChildStruct")
    public JsonResult<List<RemoteUserTreeDto>> getChildStruct (@RequestParam (value = "targetUserId",required = false) Long targetUserId) {
        TokenUser tokenUser = getTokenUser();
        return JsonResponseUtil.succ(enterpriseService.getChildStruct(tokenUser, targetUserId));
    }

    @Override
    public JsonResult<List<RemoteUserResDto>> getByParentIdPageApi(Long parentId, Integer rowCount, Integer pageNO) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        IPage<RemoteUserResDto> page = enterpriseService.getByParentIdPageApi(tokenUser, parentId, rowCount, pageNO);
        return JsonResponseUtil.succ(page.getRecords(), Math.toIntExact(page.getTotal()));
    }

    @Override
    public JsonResult<RemoteExportResDto> getByParentIdForExport(Long parentId) {
        RemoteExportResDto resDto = enterpriseService.getByParentIdForExport(parentId);
        return JsonResponseUtil.succ(resDto);
    }

    @Override
    public JsonResult<CreateEnterpriseResDto> createForApi(CreateEnterpriseReqDto createEnterprise) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        ResDto resDto = enterpriseService.create(tokenUser, EnterpriseConvertor.INSTANCE.createReqDtoFromCreateEnterpriseReqDto(createEnterprise));
        return JsonResponseUtil.succ(EnterpriseConvertor.INSTANCE.resDtoToCreateEnterpriseResDto(resDto));
    }

    @Override
    public JsonResult<Void> updateForApi(UpdateEnterpriseReqDto updateEnterpriseReqDto) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        Assert.notNull(updateEnterpriseReqDto.getEntId(), DetailedErrorType.PARAM_IS_NULL);
        enterpriseService.updateForApi(tokenUser, updateEnterpriseReqDto);
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<Void> delForApi(Long userId) {
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        /* 校验 */
        Assert.notNull(userId, DetailedErrorType.PARAM_IS_NULL, tokenUser.getLang());
        enterpriseService.delete(tokenUser, userId);
        return JsonResponseUtil.succ();
    }

}
