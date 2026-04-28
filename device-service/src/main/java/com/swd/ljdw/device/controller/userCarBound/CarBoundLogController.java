package com.swd.ljdw.device.controller.userCarBound;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.controller.AbstractController;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLog;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogDTO;
import com.swd.ljdw.device.entity.pojo.userCarBound.CarBoundLogReqDTO;
import com.swd.ljdw.device.service.ICarBoundLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * 设备绑定日志 接口
 * @author : icxx
 * @since 2023-09-14
 * @version 1.0
 */
@Api(tags = "设备绑定日志")
@RestController
@RequestMapping("/toClient/carBoundLog")
@RequiredArgsConstructor
public class CarBoundLogController extends AbstractController {

	private final ICarBoundLogService carBoundLogService;

//	/**
//	 * 新增记录
//	 *
//	 * @param insertDTO 实体DTO
//	 * @return result 结果对象
//	 */
//	@ApiOperation("新增记录(V1.7)")
//	@ApiParam(name = "CarBoundLogInsertDTO", value = "实体VO")
//	@PostMapping("/insert")
//	public JsonResult<Integer> insert(@RequestBody CarBoundLogInsertDTO insertDTO) {
//		ToClientUser userToken = getToClientUser();
//		if (CharSequenceUtil.isBlank(insertDTO.getImei())
//				|| CharSequenceUtil.isBlank(insertDTO.getMachineName())
//				|| CharSequenceUtil.isBlank(insertDTO.getMachineType())
//				|| ObjectUtil.isEmpty(insertDTO.getOperateType())){
//			throw new ClientBaseException(ClientErrorType.MISS_REQUIRED_PARAMETERS);
//		}
//		int i = carBoundLogService.insert(insertDTO, userToken);
//		return JsonResponseUtil.succ(i);
//	}

	/**
	 * 分页查询
	 *
	 * @return result 结果对象
	 */
	@ApiOperation("绑定记录分页查询(V1.7)")
	@ApiParam(name = "CarBoundLogReqDTO", value = "设备绑定日志查询dto")
	@GetMapping("/selectPage")
	public JsonResult<PageVO<CarBoundLogDTO>> selectPage(CarBoundLogReqDTO dto) {
		//自行填充查询条件
		PageVO<CarBoundLogDTO> pagePo = carBoundLogService.selectPage(getTokenUser(), dto);
		return JsonResponseUtil.succ(pagePo);
	}

//	/**
//	 * 批量删除
//	 *
//	 * @return result 结果对象
//	 */
//	@ApiImplicitParam(name = "imei", value = "设备号", dataType = "String")
//	@ApiOperation("批量删除(V1.7)")
//	@PostMapping("/deleteBatchByImei")
//	public JsonResult<String> deleteBatchByImei(String imei) {
//		int i = carBoundLogService.deleteBatchByImei(imei);
//		if (i > 0){
//			return JsonResponseUtil.succ("删除成功");
//		}else {
//			return JsonResponseUtil.fail(ClientErrorType.UPDATE_FAIL);
//		}
//	}

	/**
	 * 将PO转换成DTO
	 *
	 * @param carBoundLog DTO实体
	 * @return DTO
	 */
	private CarBoundLogDTO convert2DTO(CarBoundLog carBoundLog){
		if(ObjectUtil.isEmpty(carBoundLog)){
			return null;
		}
		//拷贝属性
		CarBoundLogDTO dto = BeanUtil.copyProperties(carBoundLog,CarBoundLogDTO.class);
		//todo 展示字段需要自行转换
		return dto;
	}

	/**
	 * 将PO列表转换成DTO列表
	 *
	 * @param carBoundLogList DTO实体列表
	 * @return List
	 */
	private List<CarBoundLogDTO> convert2DTOList(List<CarBoundLog> carBoundLogList){
		if(CollUtil.isEmpty(carBoundLogList)){
			return Collections.emptyList();
		}
		List<CarBoundLogDTO> results = new ArrayList<>();
		carBoundLogList.forEach(e-> {
			CarBoundLogDTO dto = convert2DTO(e);
			if(ObjectUtil.isNotNull(dto)){
				results.add(dto);
			}
		});

		return results;
	}
}
