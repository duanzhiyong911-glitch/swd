package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteCarUpgradeService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteUpgradeLogRequest;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.CarUpgradeListDto;
import com.swd.ljdw.device.entity.dto.CarUpgradeListVO;
import com.swd.ljdw.device.service.CarUpgradeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Api(tags = "升级记录")
@Slf4j
@RestController
@RequestMapping(RemoteCarUpgradeService.PATH)
public class CarUpgradeController extends AbstractController implements RemoteCarUpgradeService {
	
	@Autowired
	private CarUpgradeService carUpgradeService;
	
	@ApiOperation(value = "列表")
	@PostMapping("/list")
	public JsonResult<CarUpgradeListVO> list(@RequestBody CarUpgradeListDto carUpgradeListDto) {
		TokenUser userToken = getTokenUser();
		if (carUpgradeListDto.getOperateEntId() == null){
			carUpgradeListDto.setOperateEntId(userToken.getEntId());
		}
		CarUpgradeListVO carUpgradeVOList = carUpgradeService.select(carUpgradeListDto);
		return JsonResponseUtil.succ(carUpgradeVOList);
	}
	
	@Override
	public void saveUpgradeLog(RemoteUpgradeLogRequest upgradeLogRequest) {
		Assert.notNull(upgradeLogRequest, DetailedErrorType.PARAM_IS_NULL);
		List<RemoteCarResDto> carDtoList = upgradeLogRequest.getCarDtoList();
		RemoteSaasOrderResDto saasOrder = upgradeLogRequest.getSaasOrder();
		Assert.notEmptyCollect(carDtoList, DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(saasOrder, DetailedErrorType.PARAM_IS_NULL);
		carUpgradeService.saveUpgradeLog(carDtoList, saasOrder);
	}
}