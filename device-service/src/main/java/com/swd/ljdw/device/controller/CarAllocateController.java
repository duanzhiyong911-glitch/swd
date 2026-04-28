package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.convertor.CarAllocateConvertor;
import com.swd.ljdw.device.entity.dto.req.CarAllocateDetailReq;
import com.swd.ljdw.device.entity.dto.req.CarAllocateReq;
import com.swd.ljdw.device.entity.dto.res.CarAllocateDetailDto;
import com.swd.ljdw.device.entity.dto.res.CarAllocateResDto;
import com.swd.ljdw.device.entity.po.CarAllocate;
import com.swd.ljdw.device.service.CarAllocateDetailService;
import com.swd.ljdw.device.service.CarAllocateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Api(tags = "车辆分配")
@RestController
@RequestMapping("/car/allocate")
public class CarAllocateController extends AbstractController {
    @Autowired
    private CarAllocateService carAllocateService;
    @Autowired
    private CarAllocateDetailService carAllocateDetailService;

    @ApiOperation("获取车辆分配批次")
    @PostMapping("/list")
    public JsonResult<List<CarAllocateResDto>> list(@RequestBody CarAllocateReq req) {
        IPage<CarAllocate> page = carAllocateService.getList(getTokenUser(), req);
        return JsonResponseUtil.succ(CarAllocateConvertor.INSTANCE.toCarAllocateResDtoList(page.getRecords()), Math.toIntExact(page.getTotal()));
    }

    @ApiOperation(value = "批次详情")
    @PostMapping("/detail")
    public JsonResult<List<CarAllocateDetailDto>> detail(@RequestBody CarAllocateDetailReq req) {
        Assert.notNull(req.getAllocateId(), DetailedErrorType.PARAM_IS_NULL);
        IPage<CarAllocateDetailDto> resPage = carAllocateDetailService.getList(getTokenUser(), req);
        return JsonResponseUtil.succ(resPage.getRecords(), Math.toIntExact(resPage.getTotal()));
    }

}
