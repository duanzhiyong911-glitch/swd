package com.swd.ljdw.device.controller;


import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarUpgradeDetailDto;
import com.swd.ljdw.device.entity.dto.CarUpgradeDetailListVO;
import com.swd.ljdw.device.service.CarUpgradeDetailService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Api(tags = "升级记录详情")
@Slf4j
@RestController
@RequestMapping("/upgrade/detail")
public class CarUpgradeDetailController extends AbstractController{
	
	@Autowired
	private CarUpgradeDetailService carUpgradeDetailService;



	@ApiOperation(value = "列表")
	@PostMapping("/list")
	public JsonResult<CarUpgradeDetailListVO> list(@RequestBody CarUpgradeDetailDto carUpgradeDetailDto) {

		CarUpgradeDetailListVO carUpgradeDetailVOList = carUpgradeDetailService.select(carUpgradeDetailDto);
		return JsonResponseUtil.succ(carUpgradeDetailVOList);
	}
}