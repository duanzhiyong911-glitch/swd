package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.feign.user.RemotePointCarService;
import com.swd.ljdw.api.pojo.user.pointcar.RemotePointCardRespDto;
import com.swd.ljdw.api.pojo.user.pointcar.RemoteReduceNumAndRecordLogDto;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.PointCardConvertor;
import com.swd.ljdw.user.entity.dto.req.*;
import com.swd.ljdw.user.entity.dto.res.PointCardLogResDto;
import com.swd.ljdw.user.entity.dto.res.PointCardResDto;
import com.swd.ljdw.user.entity.dto.res.PointCardStatisticsResDto;
import com.swd.ljdw.user.entity.pojo.PointCardLog;
import com.swd.ljdw.user.service.AuthService;
import com.swd.ljdw.user.service.PointCardService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/11/25
 */
@Api(tags = "点卡")
@RestController
@RequestMapping(RemotePointCarService.PATH)
public class PointCardController extends AbstractController implements RemotePointCarService {
    @Autowired
    private AuthService authService;
    @Autowired
    private PointCardService pointCardService;

    @ApiOperation("获取点卡信息")
    @GetMapping("/getByEntId")
    public JsonResult<PointCardResDto> getByEntId(@RequestParam(value = "entId", required = false) Long entId) {
        TokenUser tokenUser = getTokenUser();

        if (Objects.isNull(entId)) {
            entId = tokenUser.getEntId();
        }

        authService.checkEntAuth(tokenUser, entId);

        return JsonResponseUtil.succ(PointCardConvertor.INSTANCE.toPointCardResDto(pointCardService.getOrInitByEntId(entId)));
    }

    @ApiOperation("点卡统计（月维度）")
    @PostMapping("/pointCardStatisticsByMonth")
    public JsonResult<List<PointCardStatisticsResDto>> pointCardStatisticsByMonth(@Valid @RequestBody PointCardStatisticsByMonthReqDto reqDto) {
        TokenUser tokenUser = getTokenUser();

        if (Objects.isNull(reqDto.getBelongEntId())) {
            reqDto.setBelongEntId(tokenUser.getEntId());
        }

        authService.checkEntAuth(tokenUser, reqDto.getBelongEntId());

        return JsonResponseUtil.succ(pointCardService.pointCardStatisticsByMonth(tokenUser, reqDto));
    }

    @ApiOperation("点卡统计")
    @PostMapping("/pointCardStatistics")
    public JsonResult<PointCardStatisticsResDto> pointCardStatistics(@Valid @RequestBody PointCardStatisticsReqDto reqDto) {
        TokenUser tokenUser = getTokenUser();

        if (Objects.isNull(reqDto.getBelongEntId())) {
            reqDto.setBelongEntId(tokenUser.getEntId());
        }

        authService.checkEntAuth(tokenUser, reqDto.getBelongEntId());

        return JsonResponseUtil.succ(pointCardService.pointCardStatistics(reqDto));
    }

    @ApiOperation("获取点卡记录")
    @PostMapping("/queryLog")
    public JsonResult<List<PointCardLogResDto>> queryLog(@Valid @RequestBody QueryPointCardLogReqDto reqDto) {
        TokenUser tokenUser = getTokenUser();

        if (Objects.isNull(reqDto.getBelongEntId())) {
            reqDto.setBelongEntId(tokenUser.getEntId());
        }

        authService.checkEntAuth(tokenUser, reqDto.getBelongEntId());

        IPage<PointCardLog> page = pointCardService.queryLog(reqDto);
        return JsonResponseUtil.succ(PointCardConvertor.INSTANCE.toPointCardLogResDto(page.getRecords()), Math.toIntExact(page.getTotal()));
    }

    @ApiOperation("导出点卡记录")
    @PostMapping("/exportLog")
    @CommonRepeatRequestChecker
    public void exportLog(@Valid @RequestBody ExportPointCardLogReqDto reqDto, HttpServletResponse response) {
        TokenUser tokenUser = getTokenUser();
        if (Objects.isNull(reqDto.getBelongEntId())) {
            reqDto.setBelongEntId(tokenUser.getEntId());
        } else {
            authService.checkEntAuth(tokenUser, reqDto.getBelongEntId());
        }

        setUserPerfence(tokenUser);

        pointCardService.exportLog(tokenUser, reqDto, response);
    }

//    @ApiOperation("点卡支付")
//    @Override
//    public JsonResult<Void> pay(@RequestBody RemotePointCarDto remotePointCarDto){
//        return pointCardService.pay(remotePointCarDto);
//    }

    @ApiOperation("查询支付账号")
    @Override
    @GetMapping("/getPointCardByEntId")
    public JsonResult<RemotePointCardRespDto> getPointCardByEntId(@RequestParam("entId") Long entId){
        return JsonResponseUtil.succ(BeanUtil.copyProperties(pointCardService.getByEntId(entId), RemotePointCardRespDto.class));
    }

    @ApiOperation("点卡扣减，记录日志")
    @Override
//    @PostMapping("/reduceNumAndRecordLog")
    public JsonResult<Void> reduceNumAndRecordLog(@RequestBody RemoteReduceNumAndRecordLogDto logDto){
        pointCardService.reduceNumAndRecordLog(logDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("生成点卡-仅限于管理员")
    @OperationLog(module = BusinessType.FINANCIAL_MANAGEMENT, action = OperationType.INSERT)
    @PostMapping("/generate")
    public JsonResult<Void> generate(@Valid @RequestBody ChangePointCardReqDto reqDto) {
        pointCardService.generate(getTokenUser(), reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("回收点卡-仅限于管理员")
    @OperationLog(module = BusinessType.FINANCIAL_MANAGEMENT, action = OperationType.TRANS)
    @PostMapping("/recycle")
    public JsonResult<Void> recycle(@Valid @RequestBody ChangePointCardReqDto reqDto) {
        pointCardService.recycle(getTokenUser(), reqDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("转移点卡")
    @OperationLog(module = BusinessType.FINANCIAL_MANAGEMENT, action = OperationType.TRANS)
    @PostMapping("/transfer")
    public JsonResult<Void> transfer(@Valid @RequestBody ChangePointCardReqDto reqDto) {
        pointCardService.transfer(getTokenUser(), reqDto);
        return JsonResponseUtil.succ();
    }


}
