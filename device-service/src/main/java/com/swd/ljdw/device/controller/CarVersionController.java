package com.swd.ljdw.device.controller;

import cn.hutool.core.bean.BeanUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CoordinateDto;
import com.swd.ljdw.device.entity.po.SaasCarVersion;
import com.swd.ljdw.device.entity.pojo.CarCluster;
import com.swd.ljdw.device.entity.pojo.vo.CarClusterVo;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CalibrateService;
import com.swd.ljdw.device.service.CarClusterService;
import com.swd.ljdw.device.service.SaasCarVersionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 点聚合
 *
 * @author admin
 */

@Api(tags = "点聚合")
@RestController
@RequestMapping("/carVersion")
public class CarVersionController extends AbstractController {

    @Autowired
    private SaasCarVersionService saasCarVersionService;

    /**
     * 每个批次数据条目
     */
    private static final int BATCH_SIZE = 10;

    @ApiOperation("获取车辆点聚合")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "carId", required = false, dataType = "Long")
    })
    @GetMapping("/getCarVersionByCarId")
    public JsonResult<SaasCarVersion> getCarVersionByCarId(@RequestParam("carId") Long carId) {
        SaasCarVersion saasCarVersion = saasCarVersionService.getByCarId(carId);
        return JsonResponseUtil.succ(saasCarVersion);
    }


}
