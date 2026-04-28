package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.convertor.CarTransferConvertor;
import com.swd.ljdw.device.entity.dto.CarTransferDetailReqDto;
import com.swd.ljdw.device.entity.dto.res.CarTransferResDto;
import com.swd.ljdw.device.entity.po.CarTransfer;
import com.swd.ljdw.device.entity.po.CarTransferDetail;
import com.swd.ljdw.device.entity.pojo.query.CarTransferReq;
import com.swd.ljdw.device.service.CarTransferDetailService;
import com.swd.ljdw.device.service.CarTransferService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
@Api(tags = "车辆转移")
@RestController
@RequestMapping("/car/transfer")
public class CarTransferController extends AbstractController {

    @Autowired
    private CarTransferService carTransferService;
    @Autowired
    private CarTransferDetailService carTransferDetailService;

    /**
     * 列表
     * @author saiuna
     * @date 2021-01-22 20:33:20
     */
    @ApiOperation("获取车辆转移记录")
    @PostMapping("/list")
    // @RequiresPermissions("device:transfer:record:list")
    public JsonResult<List<CarTransferResDto>> list(@RequestBody CarTransferReq req){
        IPage<CarTransfer> carImportIPage = carTransferService.getList(getTokenUser(), req);
        return JsonResponseUtil.succ(CarTransferConvertor.INSTANCE.toCarTransferResDtoList(carImportIPage.getRecords()), Math.toIntExact(carImportIPage.getTotal()));
    }

    /**
     * 批次详情
     *
     * @author saiuna
     * @date 2021-01-22 20:33:20
     */
    @ApiOperation(value = "批次详情")
    @PostMapping("/detail")
    public JsonResult<List<CarTransferDetail>> detail(@RequestBody CarTransferDetailReqDto req) {
        Assert.notNull(req.getTransferId(), DetailedErrorType.PARAM_IS_NULL);
        IPage<CarTransferDetail> resPage = carTransferDetailService.getList(getTokenUser(), req);
        return JsonResponseUtil.succ(resPage.getRecords(), Math.toIntExact(resPage.getTotal()));
    }

}
