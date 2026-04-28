package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.convertor.CarSaleConvertor;
import com.swd.ljdw.device.entity.dto.CarSaleDetailDto;
import com.swd.ljdw.device.entity.dto.CarSaleDetailReq;
import com.swd.ljdw.device.entity.dto.res.CarSaleResDto;
import com.swd.ljdw.device.entity.po.CarSale;
import com.swd.ljdw.device.entity.pojo.query.CarSaleReq;
import com.swd.ljdw.device.service.CarSaleDetailService;
import com.swd.ljdw.device.service.CarSaleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Api(tags = "车辆销售")
@RestController
@RequestMapping("/car/sale")
public class CarSaleController extends AbstractController {

    @Autowired
    private CarSaleService carSaleService;
    @Autowired
    private CarSaleDetailService carSaleDetailService;

    /**
     * 销售批次
     * @date 2021-01-29 21:51:02
     */
    @ApiOperation("获取车辆销售批次")
    @PostMapping("/list")
    // @RequiresPermissions("device:sale:record:list")
    public JsonResult<List<CarSaleResDto>> list(@RequestBody CarSaleReq req){
        IPage<CarSale> carSaleIPage = carSaleService.getList(getTokenUser(), req);
        return JsonResponseUtil.succ(CarSaleConvertor.INSTANCE.toCarSaleResDtoList(carSaleIPage.getRecords()), Math.toIntExact(carSaleIPage.getTotal()));
    }

    @ApiOperation("获取车辆销售总数")
    @PostMapping("/saleCount")
    // @RequiresPermissions("device:sale:record:list")
    public JsonResult<Long> saleCount(@RequestBody CarSaleReq req){
        return JsonResponseUtil.succ(carSaleService.getSaleCount(getTokenUser(), req));
    }

    /**
     * 批次详情
     * @date 2021-01-29 21:51:02
     */
    @ApiOperation(value = "批次详情")
    @PostMapping("/detail")
    public JsonResult<List<CarSaleDetailDto>> detail(@RequestBody CarSaleDetailReq req){
        Assert.notNull(req.getSaleId(), DetailedErrorType.PARAM_IS_NULL);
        IPage<CarSaleDetailDto> resPage = carSaleDetailService.getList(getTokenUser(), req);
        return JsonResponseUtil.succ(resPage.getRecords(), Math.toIntExact(resPage.getTotal()));
    }

}
