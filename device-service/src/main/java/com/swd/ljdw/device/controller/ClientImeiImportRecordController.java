package com.swd.ljdw.device.controller;


import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.ClientImeiImportRecordDTO;
import com.swd.ljdw.device.entity.dto.ClientImeiImportRecordQueryDTO;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.entity.pojo.vo.ClientImeiImportRecordVo;
import com.swd.ljdw.device.enums.CustomPackageTypeEnum;
import com.swd.ljdw.device.service.ClientImeiImportRecordService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import io.swagger.annotations.Api;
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
 * @ClassName ClientImeiImportRecordController
 * @Author wuyz
 * @Date 2023/2/21 17:32
 **/
@Api(tags = "web端-导入记录")
@RestController
@RequestMapping("/financialManagement/importRecord")
public class ClientImeiImportRecordController extends AbstractController {

    @Autowired
    private ClientImeiImportRecordService imeiImportRecordService;

    @Value("${client.specialUserId}")
    private Long specialUserId;

    @ApiOperation("获取导入记录列表")
    @GetMapping(value = "/getList",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ClientImeiImportRecordVo>> getList(ClientImeiImportRecordDTO dto) {
        ToClientUser userToken = getToClientUser();
        if (!UserConstant.ACCOUNT_ADMIN.equals(userToken.getUserType()) && !specialUserId.equals(userToken.getUserId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        if (specialUserId.equals(userToken.getUserId())) {
            dto.setUserId(userToken.getUserId());
        }
        List<ClientImeiImportRecordVo> list = imeiImportRecordService.getList(dto);
        Integer count = imeiImportRecordService.getListCount(dto);
        JsonResult result = JsonResponseUtil.succ(list);
        result.setTotal(count);
        return result;
    }

    @ApiOperation("根据批次号查询导入记录详情")
    @GetMapping("/getByBatchNum")
    public JsonResult<List<ClientImeiImportRecordQueryDTO>> getByBatchNum(ClientImeiImportRecordQueryDTO queryDTO){
        List<ClientImeiImportRecordQueryDTO> detailByBatchNum = imeiImportRecordService.getDetailByBatchNum(queryDTO);
        Integer detailCount = imeiImportRecordService.getDetailCount(queryDTO);
        JsonResult<List<ClientImeiImportRecordQueryDTO>> result = JsonResponseUtil.succ(detailByBatchNum);
        result.setTotal(detailCount);
        return result;
    }

    @ApiOperation("导出导入记录列表")
    @GetMapping(value = "/exportList")
    public void exportList(ClientImeiImportRecordDTO dto, HttpServletResponse response) {
        ToClientUser userToken = getToClientUser();
        if (!UserConstant.ACCOUNT_ADMIN.equals(userToken.getUserType()) && !specialUserId.equals(userToken.getUserId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        if (specialUserId.equals(userToken.getUserId())) {
            dto.setUserId(userToken.getUserId());
        }
        /*导出标题*/
        List<String[]> result=new ArrayList<>();
        String lang=userToken.getLang().toUpperCase();
        if (lang.contains("CN")) {
            String[] titles = {"批次号", "设备总数", "设备服务商", "套餐类型", "套餐名称", "操作用户", "操作账号", "操作时间"};
            result.add(titles);
        }
        List<ClientImeiImportRecordVo> list = imeiImportRecordService.getExportList(dto);
        if (list != null && !list.isEmpty()) {
            for (ClientImeiImportRecordVo vo : list) {
                //UTC 转客户本地时间
                String createTime = DateTimeUtil.converUtC0ToLoaclTime(vo.getCreateTime(), userToken.getTimeZoneSecond());
                vo.setPackType(CustomPackageTypeEnum.map.get(Integer.valueOf(vo.getPackType())));
                String[] item = {
                        String.valueOf(vo.getBatchNum())
                        ,vo.getDeviceNums().toString()
                        ,vo.getServiceProviderAccount() + vo.getServiceProviderName()
                        ,vo.getPackType()
                        ,vo.getPackName()
                        ,vo.getOperateUser()
                        ,vo.getOperateAccount()
                        ,createTime
                };
                result.add(item);
            }
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }
}
