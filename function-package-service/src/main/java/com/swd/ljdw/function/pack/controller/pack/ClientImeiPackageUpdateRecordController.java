package com.swd.ljdw.function.pack.controller.pack;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.OrderFunctionPackageLogVO;
import com.swd.ljdw.function.pack.entity.pojo.car.*;
import com.swd.ljdw.function.pack.service.ClientImeiPackageUpdateRecordService;
import com.swd.ljdw.function.pack.service.ClientOrderPackageLogService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName ClientImeiPackageUpdateRecordController
 * @Description 财务管理-修改记录
 * @Author wuyz
 * @Date 2023/2/21 10:53
 **/
@Api(tags = "web端-套餐赠送记录（原财务管理-修改记录）")
@RestController
@RequestMapping("/financialManagement/updateRecord")
public class ClientImeiPackageUpdateRecordController extends AbstractController {

    @Autowired
    private ClientImeiPackageUpdateRecordService packageUpdateRecordService;

    @Autowired
    private ClientOrderPackageLogService clientOrderPackageLogService;


    @Value("${client.specialUserId}")
    private Long specialUserId;

    @ApiOperation("获取修改记录列表")
    @GetMapping(value = "/getList",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ClientImeiPackageUpdateRecordVo>> getList(ImeiPackageUpdateRecordDTO dto) {
        TokenUser userToken = getTokenUser();
        Integer userType = userToken.getUserType();
        Long userId = userToken.getUserId();
        // 管理员、财务角色可查看所有数据，服务商仅能查看操作账号为自己的数据
        if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
                && ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        // 如果是特殊用户或者服务商
        if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.USER_TYPE_SAAS, userType)) {
            if (CharSequenceUtil.isBlank(dto.getOperateAccount())
                    || CharSequenceUtil.equals(userToken.getUserName(), dto.getOperateAccount())){
                // 设置操作账户为自己
                dto.setOperateAccount(userToken.getUserName());
            }else {
                return JsonResponseUtil.succ(new ArrayList<>(0));
            }
        }
        List<ClientImeiPackageUpdateRecordVo> list = packageUpdateRecordService.getList(dto);
        Integer count = packageUpdateRecordService.getListCount(dto);
        JsonResult<List<ClientImeiPackageUpdateRecordVo>> result = JsonResponseUtil.succ(list);
        result.setTotal(count);
        return result;
    }

    @ApiOperation("导出修改记录列表")
    @GetMapping(value = "/exportList")
    public void exportList(ImeiPackageUpdateRecordDTO dto, HttpServletResponse response) {
        TokenUser userToken = getTokenUser();
        Integer userType = userToken.getUserType();
        Long userId = userToken.getUserId();
        // 管理员、财务角色可查看所有数据，服务商仅能查看操作账号为自己的数据
        if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
                && ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        /*导出标题*/
        List<String[]> result=new ArrayList<>();
        String lang=userToken.getLang().toUpperCase();
        if (lang.contains(LangConstant.Chinese.toUpperCase())) {
            String[] titles = {"批次号", "设备数量", "套餐类型", "套餐名称", "操作用户", "操作账号", "订单号", "操作时间"};
            result.add(titles);
        }
        // 如果是特殊用户或者服务商
        if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.USER_TYPE_SAAS, userType)) {
            if (CharSequenceUtil.isBlank(dto.getOperateAccount())
                    || CharSequenceUtil.equals(userToken.getUserName(), dto.getOperateAccount())){
                // 设置操作账户为自己
                dto.setOperateAccount(userToken.getUserName());
            }else {
                ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
                return;
            }
        }
        List<ClientImeiPackageUpdateRecord> list = packageUpdateRecordService.getExportList(dto);
        if (list != null && !list.isEmpty()) {
            List<ImeiPackageUpdateRecordVo> voList =  packageUpdateRecordService.dtoToVO(list);
            for (ImeiPackageUpdateRecordVo vo : voList) {
                //UTC 转客户本地时间
                String createTime = DateTimeUtil.convertUtc0ToLocalTime(vo.getCreateTime(), userToken.getTimeZone());
                String[] item = {
                        String.valueOf(vo.getBatchNum())
                        ,vo.getEquipmentCount().toString()
                        ,vo.getPackType()
                        ,vo.getPackName()
                        ,vo.getOperateUser()
                        ,vo.getOperateAccount()
//                        ,vo.getGiveOrderId().toString()
                        ,vo.getBusTradeNo()
                        ,createTime
                };
                result.add(item);
            }
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @ApiOperation("历史套餐详情")
    @GetMapping(value = "/selectHistoryPackageDetail",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<OrderFunctionPackageLogVO> selectHistoryPackageDetail(Long packLogId) {
        OrderFunctionPackageLogVO detail = clientOrderPackageLogService.detail(packLogId);
        return JsonResponseUtil.succ(detail);
    }

    @ApiOperation("根据关联订单号查询套餐赠送详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "giveOrderId", value = "服务商订单号id", dataType = "String", dataTypeClass = String.class, required = true),
            @ApiImplicitParam(name = "imei", value = "imei", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "machineType", value = "设备类型", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "machineName", value = "设备名称", dataType = "String", dataTypeClass = String.class)
    })
    @GetMapping(value = "/getDetailByGiveOrderId", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<MachineDetail>> getDetailByGiveOrderId(ImeiPackageUpdateRecordDetailDTO dto){
        TokenUser userToken = getTokenUser();
        Integer userType = userToken.getUserType();
        Long userId = userToken.getUserId();
        // 关联订单号不能为空
        String giveOrderId = dto.getGiveOrderId();
        if (CharSequenceUtil.isBlank(giveOrderId)){
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        // 管理员、财务角色可查看所有数据，服务商仅能查看操作账号为自己的数据
        if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
                && ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        // 如果是特殊用户或者服务商
        if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.USER_TYPE_SAAS, userType)) {
            // 设置操作账户为自己
            dto.setUserId(userId);
        }
        List<MachineDetail> machineDetails = packageUpdateRecordService.getDetailByGiveOrderId(dto);
        Integer total = packageUpdateRecordService.countDetailByGiveOrderId(dto);
        JsonResult<List<MachineDetail>> result = JsonResponseUtil.succ(machineDetails);
        result.setTotal(total);
        return result;
    }

    @ApiOperation("根据批次号查询套餐赠送详情")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "batchNum", value = "批次号", dataType = "String", dataTypeClass = String.class, required = true),
            @ApiImplicitParam(name = "imei", value = "imei", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "machineType", value = "设备类型", dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "machineName", value = "设备名称", dataType = "String", dataTypeClass = String.class)
    })
    @GetMapping(value = "/getDetailByBatchNum", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<MachineDetail>> getDetailByBatchNum(ImeiPackageUpdateRecordDetailDTO dto){
        TokenUser userToken = getTokenUser();
        Integer userType = userToken.getUserType();
        Long userId = userToken.getUserId();
        // 关联订单号不能为空
        String batchNum = dto.getBatchNum();
        if (CharSequenceUtil.isBlank(batchNum)){
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        // 管理员、财务角色可查看所有数据，服务商仅能查看操作账号为自己的数据
        if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
                && ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        // 如果是特殊用户或者服务商
        if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.USER_TYPE_SAAS, userType)) {
            // 设置操作账户为自己
            dto.setUserId(userId);
        }
        List<MachineDetail> machineDetails = packageUpdateRecordService.getDetailByBatchNum(dto);
        Integer total = packageUpdateRecordService.countDetailByBatchNum(dto);
        JsonResult<List<MachineDetail>> result = JsonResponseUtil.succ(machineDetails);
        result.setTotal(total);
        return result;
    }

}
