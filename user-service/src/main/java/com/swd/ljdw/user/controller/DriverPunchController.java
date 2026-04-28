package com.swd.ljdw.user.controller;

import com.swd.ljdw.api.feign.user.RemoteDriverPunchService;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchDTO;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchVO;
import com.swd.ljdw.api.pojo.user.driverpunch.RemoteDriverPunchDTO;
import com.swd.ljdw.api.pojo.user.driverpunch.RemoteDriverPunchStaDTO;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.entity.pojo.RemoteDriverPunchVO;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.entity.pojo.RemoteDriverPunchStaVO;
import com.swd.ljdw.user.service.DriverPunchService;
import com.swd.ljdw.user.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Optional;

/**
 * @Description 司机打卡controller
 * @Author ZCone
 * @Since 2023/6/21 15:50
 */
@Api(tags = "司机打卡")
@RestController
@RequestMapping(RemoteDriverPunchService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class DriverPunchController extends AbstractController implements RemoteDriverPunchService {

    @Autowired
    private DriverPunchService driverPunchService;

    @ApiOperation("打卡明细")
    @GetMapping("/punchDetail")
    public JsonResult<List<DriverPunchVO>> punchDetail(@ApiParam(value = "司机打卡DTO") DriverPunchDTO driverPunchDTO) {
        TokenUser user = getTokenUser();
        // 20231027 修改 imei登录的时候 前端上传的为carid 需要转换为userid
//        doBelongUserIdConvert(driverPunchDTO, user);
//        driverPunchDTO.setBelongUserId(Optional.ofNullable(driverPunchDTO.getBelongUserId()).orElse(user.getUserId()));
        driverPunchDTO.setBelongUserId(Optional.ofNullable(driverPunchDTO.getBelongUserId()).orElse(user.getDeptId()));
        driverPunchDTO.setEntId(driverPunchDTO.getEntId()==null?user.getEntId():driverPunchDTO.getEntId());
        driverPunchDTO.setIsChild(Optional.ofNullable(driverPunchDTO.getIsChild()).orElse(1));
        return driverPunchService.punchDetail(driverPunchDTO, user);
    }



    @ApiOperation("打卡明细导出")
    @GetMapping("/punchDetailExport")
    @CommonRepeatRequestChecker
    public void punchDetailExport(@ApiParam(value = "司机打卡DTO") DriverPunchDTO driverPunchDTO, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        /** 体验用户判断 */
//        userService.demoCheck(user);
        // 20231027 修改 imei登录的时候 前端上传的为carid 需要转换为userid
//        doBelongUserIdConvert(driverPunchDTO, user);
        driverPunchDTO.setEntId(Optional.ofNullable(driverPunchDTO.getEntId()).orElse(user.getEntId()));
        driverPunchDTO.setIsChild(Optional.ofNullable(driverPunchDTO.getIsChild()).orElse(1));
        driverPunchService.punchDetailExportCursor(driverPunchDTO, user, response);
    }

    @ApiOperation("打卡汇总")
    @GetMapping("/punchSta")
    public JsonResult<List<DriverPunchStaVO>> punchSta(@ApiParam(value = "司机打卡DTO") DriverPunchStaDTO driverPunchStaDTO) {
        TokenUser user = getTokenUser();
        // 20231027 修改 imei登录的时候 前端上传的为carid 需要转换为userid
//        doBelongUserIdConvert(driverPunchStaDTO, user);
        driverPunchStaDTO.setEntId(Optional.ofNullable(driverPunchStaDTO.getEntId()).orElse(user.getEntId()));
        driverPunchStaDTO.setIsChild(Optional.ofNullable(driverPunchStaDTO.getIsChild()).orElse(1));
        return driverPunchService.punchSta(driverPunchStaDTO, user);
    }

    @ApiOperation("打卡汇总导出")
    @GetMapping("/punchStaExport")
    @CommonRepeatRequestChecker
    public void punchStaExport(@ApiParam(value = "司机打卡DTO") DriverPunchStaDTO driverPunchStaDTO, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        setUserPerfence(user);
        /** 体验用户判断 */
//        userService.demoCheck(user);
        // 20231027 修改 imei登录的时候 前端上传的为carid 需要转换为userid
//        doBelongUserIdConvert(driverPunchStaDTO, user);
        driverPunchStaDTO.setEntId(Optional.ofNullable(driverPunchStaDTO.getEntId()).orElse(user.getEntId()));
        driverPunchStaDTO.setIsChild(Optional.ofNullable(driverPunchStaDTO.getIsChild()).orElse(1));
        driverPunchService.punchStaExport(driverPunchStaDTO, user, response);
    }

//    private void doBelongUserIdConvert(DriverPunchStaDTO driverPunchStaDTO, TokenUser user) {
//        // 如果不是单车用户 或者 所属用户为空 则不用转换
//        if(user.getUserType() != 5 || driverPunchStaDTO.getBelongUserId() == null  ){
//            return;
//        }
//        driverPunchStaDTO.setBelongUserId(carService.getUserIdByCarId(driverPunchStaDTO.getBelongUserId()));
//    }

//    private void doBelongUserIdConvert(DriverPunchDTO driverPunchDTO, User user) {
//        // 如果不是单车用户 或者 所属用户为空 则不用转换
//        if(user.getUserType() != 5 || driverPunchDTO.getBelongUserId() == null  ){
//            return;
//        }
//        driverPunchDTO.setBelongUserId(carService.getUserIdByCarId(driverPunchDTO.getBelongUserId()));
//    }

    @Override
    @PostMapping("/punchDetailByCarId")
    public JsonResult<List<RemoteDriverPunchVO>> punchDetailByCarId(@RequestBody RemoteDriverPunchDTO dto) {
        List<DriverPunchVO> driverPunchVOS = driverPunchService.punchDetailByCarId(dto.getCarIdList(), dto.getStartTime(), dto.getEndTime(), dto.getMapType());
        return JsonResponseUtil.succ(BeanUtil.copyToList(driverPunchVOS, RemoteDriverPunchVO.class));
    }

    @Override
    @PostMapping("/punchStaByCarId")
    public JsonResult<List<RemoteDriverPunchStaVO>> punchStaByCarId(@RequestBody RemoteDriverPunchStaDTO dto) {
        List<DriverPunchStaVO> driverPunchStaVOS = driverPunchService.punchStaByCarId(dto.getCarIdList(), dto.getStartTime(), dto.getEndTime(), dto.getMapType(), dto.getUser());
        return JsonResponseUtil.succ(BeanUtil.copyToList(driverPunchStaVOS, RemoteDriverPunchStaVO.class));
    }

}
