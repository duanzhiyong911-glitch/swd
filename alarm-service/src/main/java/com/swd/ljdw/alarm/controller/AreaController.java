package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.entity.dto.req.AreaDto;
import com.swd.ljdw.alarm.entity.dto.req.AreaListDto;
import com.swd.ljdw.alarm.entity.po.Area;
import com.swd.ljdw.alarm.service.AreaService;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 区域
 * @author: saiuna
 * @Date: 2020/12/1  9:45
 */
@Api(tags = "区域")
@RestController
@RequestMapping("/area")
public class AreaController extends AbstractController{
	@Autowired
	AreaService areaService;

	/* 根据状态和时间查询 */
	@ApiOperation(value = "导入区域", notes = "根据状态和时间查询")
	@ApiImplicitParam(name = "params", value = "区域DTO")
	@PostMapping("/import")
	public JsonResult<Void> importArea(@RequestBody AreaListDto params) {
		TokenUser tokenUser = getTokenUser();
		if (params == null || params.getAreaVos() == null || params.getAreaVos().size() == 0) {
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
		}
		Long first = System.currentTimeMillis();
		List<AreaDto> voList = params.getAreaVos();
		for (AreaDto vo : voList) {
			Area area = new Area();
			BeanUtils.copyProperties(vo, area);
			area.setLon(vo.getLng());
			Integer level;
			//country 0 , province 1， city 2,   district 3,
			if (vo.getLevel().equals("district")) {
				level = 3;
			} else if (vo.getLevel().equals("city")) {
				level = 2;
			} else if (vo.getLevel().equals("province")) {
				level = 1;
			} else {
				level = 0;
			}
			area.setLevel(level);
			areaService.insert(area);
		}
		Long last = System.currentTimeMillis();
		System.out.println("耗时：--------  " + ( first - last) + "     一共插入数据：  "  + voList.size() + "  条" );
		return JsonResponseUtil.succ();
	}

	@ApiOperation("根据level 获取区域数据")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "level", value = "0： 国家 ，1: 省， 2: 市， 3: 县 （特殊区域除外， 例如北京下只有区，算level为3。其余参数为空时必填）"),
			@ApiImplicitParam(name = "parent", value = "父级区域code。其余参数为空时必填")
	})
	@GetMapping("/base/data")
	public JsonResult<List<Area>> getBaseData(Integer level, String parent) {
		TokenUser tokenUser = getTokenUser();
		if (level == null && StringUtils.isBlank(parent)) {
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
		}
		Map<String, Object> map =new HashMap<>();
		map.put("level", level);
		map.put("parent", parent);
		List<Area> list = areaService.getBaseByMap(map);
		list.sort(Comparator.comparing(Area::getInitial));
		return JsonResponseUtil.succ(list);
	}
}