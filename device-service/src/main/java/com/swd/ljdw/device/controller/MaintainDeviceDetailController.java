package com.swd.ljdw.device.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.EntType;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetailDTO;
import com.swd.ljdw.device.entity.dto.MaintainDeviceDetailReqDTO;
import com.swd.ljdw.device.entity.dto.ServiceProviderDTO;
import com.swd.ljdw.device.entity.pojo.vo.MaintainDeviceDetailVO;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.IMaintainDeviceDetailService;
import com.swd.ljdw.device.service.ServiceProviderService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 *
 * 运维-设备详情 接口
 * @author : icxx
 * @since 2023-10-13
 * @version 1.0
 */
@Api(tags = "运维-设备详情")
@RestController
@RequestMapping("/deviceDetail")
@RequiredArgsConstructor
public class MaintainDeviceDetailController extends AbstractController {

	private final IMaintainDeviceDetailService maintainDeviceDetailService;

	@Autowired
	private ServiceProviderService serviceProviderService;
	@Autowired
	private UserService userService;

	/**
	 * 分页查询
	 *
	 * @return result 结果对象
	 */
	@ApiOperation("分页查询")
	@PostMapping("/selectPage")
	public JsonResult<List<MaintainDeviceDetailVO>> selectPage(@RequestBody MaintainDeviceDetailReqDTO dto) {
		String startTime = dto.getStartTime();
		String endTime = dto.getEndTime();
		Integer type = dto.getType();
		if (null == type || CharSequenceUtil.isBlank(startTime) || CharSequenceUtil.isBlank(endTime)){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		// 查询跨度不能超过32天
		DateTime start = DateUtil.parse(startTime);
		DateTime end = DateUtil.parse(endTime);
		long between = DateUtil.between(start, end, DateUnit.DAY);
		if (between > 32L){
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
		}

		TokenUser tokenUser = getTokenUser();
		// 如果当前登录用户是服务商，且没有传服务商id，查自己本级
		if (Objects.equals(tokenUser.getUserType(), UserConstant.USER_TYPE_SAAS) && CollUtil.isEmpty(dto.getServiceProviderIdList())){
			if (EntType.SERVICE_PROVIDER.getValue().equals(tokenUser.getEntType())){
				// 查询自己的服务商id
				ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(tokenUser.getUserId());
				Long myServiceProviderId = serviceProviderDTO.getId();
				dto.setServiceProviderIdList(ListUtil.toList(myServiceProviderId));
			}
		}

		PageVO<MaintainDeviceDetailDTO> pageVO = maintainDeviceDetailService.selectPage(dto);
		List<MaintainDeviceDetailDTO> data = pageVO.getData();
		List<MaintainDeviceDetailVO> voList = convert2VOList(data);
		JsonResult<List<MaintainDeviceDetailVO>> result = JsonResponseUtil.succ(voList);
		result.setTotal((int)pageVO.getTotal());
		return result;
	}

	/**
	 * 导出Excel
	 *
	 * @return result 结果对象
	 */
	@ApiOperation("导出Excel")
	@PostMapping("/exportExcel")
	public void exportExcel(@RequestBody MaintainDeviceDetailReqDTO dto, HttpServletResponse response) {
		String startTime = dto.getStartTime();
		String endTime = dto.getEndTime();
		Integer type = dto.getType();
		if (null == type || CharSequenceUtil.isBlank(startTime) || CharSequenceUtil.isBlank(endTime)){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		// 查询跨度不能超过32天
		DateTime start = DateUtil.parse(dto.getStartTime());
		DateTime end = DateUtil.parse(dto.getEndTime());
		long between = DateUtil.between(start, end, DateUnit.DAY);
		if (between > 32L){
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}

		TokenUser tokenUser = getTokenUser();
		// 如果当前登录用户是服务商，且没有传服务商id，查自己本级
		if (Objects.equals(tokenUser.getUserType(), UserConstant.USER_TYPE_SAAS) && CollUtil.isEmpty(dto.getServiceProviderIdList())){
			if (EntType.SERVICE_PROVIDER.getValue().equals(tokenUser.getEntType())){
				// 查询自己的服务商id
				ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(tokenUser.getUserId());
				Long myServiceProviderId = serviceProviderDTO.getId();
				dto.setServiceProviderIdList(ListUtil.toList(myServiceProviderId));
			}
		}

		/*导出标题*/
		List<String[]> result=new ArrayList<>();
		String lang=tokenUser.getLang().toUpperCase();
		// 为空默认中文语言
		lang = CharSequenceUtil.isBlank(lang) ? LangConstant.Chinese.toUpperCase() : lang;
		String[] titles = getExportTitles(lang);
		result.add(titles);
		// 查数据
		List<MaintainDeviceDetailDTO> list = maintainDeviceDetailService.selectList(dto);
		if (CollUtil.isEmpty(list)){
			ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
			return;
		}
		Integer timeZoneSecond = tokenUser.getTimeZone();
		// DTO转VO列表
		List<MaintainDeviceDetailVO> voList = convert2VOList(list);
		if (ArrayUtil.isNotEmpty(voList)) {
			for (MaintainDeviceDetailVO vo : voList) {
				// Excel列表数据
				String[] item = mapVOToExportItem(vo, timeZoneSecond);
				result.add(item);
			}
		}
		ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	private List<MaintainDeviceDetailVO> convert2VOList(List<MaintainDeviceDetailDTO> list) {
		if (ArrayUtil.isEmpty(list)){
			return Collections.emptyList();
		}
		ArrayList<MaintainDeviceDetailVO> voList = new ArrayList<>(list.size());
		int no = 1;
		for (MaintainDeviceDetailDTO dto : list) {
			MaintainDeviceDetailVO vo = convert2VO(dto);
			vo.setNo(no++);
			voList.add(vo);
		}
		return voList;
	}

	private MaintainDeviceDetailVO convert2VO(MaintainDeviceDetailDTO dto) {
		if (null == dto){
			return null;
		}
		MaintainDeviceDetailVO vo = BeanUtil.copyProperties(dto, MaintainDeviceDetailVO.class);
		// 是否有取消订单，0，没有，1有
		if (null == dto.getOrderStatus() || 0 == dto.getOrderStatus()){
			vo.setOrderStatusStr("无");
		}else {
			vo.setOrderStatusStr("有");
		}
		// 服务是否已激活
		if (null == dto.getServiceStatus() || 2 == dto.getServiceStatus()){
			vo.setServiceStatusStr("否");
		}else {
			vo.setServiceStatusStr("是");
		}
		return vo;
	}

	private String[] getExportTitles(String lang) {
		String[] titles;
		if (lang.contains(LangConstant.Chinese.toUpperCase())) {
			titles = new String[]{"序号", "设备号", "设备服务商", "最近绑定手机号", "最近绑定时间", "是否购买套餐", "激活时间", "设备导入时间", "更新时间"};
		} else if (lang.contains(LangConstant.HongKong.toUpperCase()) || lang.contains("TW")) {
			titles = new String[]{"序號", "設備號", "設備服務商", "最近綁定手機號", "最近綁定時間", "是否購買套餐", "啟動時間", "設備導入時間", "更新時間"};
		} else {
			titles = new String[]{"No", "Device Number", "Device Service Provider", "Latest Bound Phone Number", "Latest Bound Time", "Purchased Package (Yes/No)", "Activation Time", "Device Import Time", "Update Time"};
		}
		return titles;
	}

	private String[] mapVOToExportItem(MaintainDeviceDetailVO vo, Integer timeZoneSecond) {
		// UTC时间转换客户本地时间
		String boundTime = "";
		String serviceTime = "";
		String importTime = "";
		String updateTime = "";
		if (ObjectUtil.isNotEmpty(vo.getBoundTime())) {
			boundTime = DateTimeUtil.converUtC0ToLoaclTime(DateUtil.formatDateTime(vo.getBoundTime()), timeZoneSecond);
		}
		if (ObjectUtil.isNotEmpty(vo.getServiceTime())) {
			serviceTime = DateTimeUtil.converUtC0ToLoaclTime(DateUtil.formatDateTime(vo.getServiceTime()), timeZoneSecond);
		}
		if (ObjectUtil.isNotEmpty(vo.getImportTime())) {
			importTime = DateTimeUtil.converUtC0ToLoaclTime(DateUtil.formatDateTime(vo.getImportTime()), timeZoneSecond);
		}
		if (ObjectUtil.isNotEmpty(vo.getUpdateTime())) {
			updateTime = DateTimeUtil.converUtC0ToLoaclTime(DateUtil.formatDateTime(vo.getUpdateTime()), timeZoneSecond);
		}
		return new String[]{
				vo.getNo().toString(),
				vo.getImei(),
				vo.getName(),
				vo.getPhone(),
				boundTime,
				vo.getServiceStatusStr(),
				serviceTime,
				importTime,
				updateTime
		};
	}

	@ApiOperation("触发定时任务")
	@GetMapping("/triggerTask")
	public void selectPage(String time) {
		maintainDeviceDetailService.handleAndUpdate(time);
	}
}
