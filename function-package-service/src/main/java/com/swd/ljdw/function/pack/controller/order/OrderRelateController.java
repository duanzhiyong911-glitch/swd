package com.swd.ljdw.function.pack.controller.order;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.entity.pojo.Package.OrderRelate;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.OrderRelateDTO;
import com.swd.ljdw.function.pack.service.IOrderRelateService;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 *
 * OrderRelateController 控制层
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Api(tags = "订单关联")
@RestController
@RequestMapping("/orderRelate")
@RequiredArgsConstructor
public class OrderRelateController {

	private final IOrderRelateService orderRelateService;

	/**
	 * 分页查询
	 *
	 * @param pageNo 页码
	 * @param pageSize 行数
	 * @return result 结果对象
	 */
	@ApiImplicitParams(value = {@ApiImplicitParam(name = "pageNo", value = "页码", dataType = "int", dataTypeClass = Integer.class, example = "1"),
	@ApiImplicitParam(name = "pageSize", value = "行数", dataType = "int", dataTypeClass = Integer.class, example = "10")})
	@ApiOperation("分页查询")
	@GetMapping("selectPage")
	public JsonResult<PageVO<OrderRelate>> selectPage(@RequestParam int pageNo, @RequestParam int pageSize) {
		OrderRelateDTO orderRelateDTO = new OrderRelateDTO();
		//自行填充查询条件
		PageVO<OrderRelate> pagePo = orderRelateService.selectPage(pageNo, pageSize, convert2Po(orderRelateDTO));
		return JsonResponseUtil.succ(pagePo);
	}

	/**
	 * 将DTO转换成PO
	 *
	 * @param orderRelateDTO DTO实体
	 * @return DTO
	 */
	private OrderRelate convert2Po(OrderRelateDTO orderRelateDTO){
		if(ObjectUtil.isEmpty(orderRelateDTO)){
			return null;
		}
		//拷贝属性
		OrderRelate po = BeanUtil.copyProperties(orderRelateDTO,OrderRelate.class);
		//todo 展示字段需要自行转换
		return po;
	}

	/**
	 * 将DTO列表转换成PO列表
	 *
	 * @param orderRelateDTOList DTO实体列表
	 * @return List
	 */
	private List<OrderRelate> convert2PoList(List<OrderRelateDTO> orderRelateDTOList){
		if(CollUtil.isEmpty(orderRelateDTOList)){
			return Collections.emptyList();
		}
		List<OrderRelate> results = new ArrayList<>();
		orderRelateDTOList.forEach(e-> {
			OrderRelate po = convert2Po(e);
			if(ObjectUtil.isNotNull(po)){
				results.add(po);
			}
		});

		return results;
	}

	/**
	 * 将PO转换成DTO
	 *
	 * @param orderRelate DTO实体
	 * @return DTO
	 */
	private OrderRelateDTO convert2DTO(OrderRelate orderRelate){
		if(ObjectUtil.isEmpty(orderRelate)){
			return null;
		}
		//拷贝属性
		OrderRelateDTO dto = BeanUtil.copyProperties(orderRelate,OrderRelateDTO.class);
		//todo 展示字段需要自行转换
		return dto;
	}

	/**
	 * 将PO列表转换成DTO列表
	 *
	 * @param orderRelateList DTO实体列表
	 * @return List
	 */
	private List<OrderRelateDTO> convert2DTOList(List<OrderRelate> orderRelateList){
		if(CollUtil.isEmpty(orderRelateList)){
			return Collections.emptyList();
		}
		List<OrderRelateDTO> results = new ArrayList<>();
		orderRelateList.forEach(e-> {
			OrderRelateDTO dto = convert2DTO(e);
			if(ObjectUtil.isNotNull(dto)){
				results.add(dto);
			}
		});

		return results;
	}

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return result 结果对象
	 */
	@ApiImplicitParams(value = {@ApiImplicitParam(name = "id", value = "主键id", dataType = "java.lang.String", dataTypeClass = String.class)})
	@ApiOperation("根据主键查询")
	@GetMapping("get/{id}")
	public JsonResult<OrderRelateDTO> selectById(@PathVariable String id) {
		OrderRelate orderRelate = orderRelateService.selectById(id);
		return JsonResponseUtil.succ(convert2DTO(orderRelate));
	}

	/**
	 * 批量删除
	 *
	 * @param ids 主键id，多个都好分隔
	 * @return result 结果对象
	 */
	@ApiImplicitParams({
			@ApiImplicitParam(name = "ids", value = "主键id，多个逗号分隔", dataType = "String[]", dataTypeClass = String[].class)
	})
	@ApiOperation("批量删除")
	@GetMapping("delete/{ids}")
	public JsonResult<Integer> deleteBatchIds(@PathVariable("ids") String[] ids) {
		List<String> list = Arrays.asList(ids);
		int i = orderRelateService.deleteBatchIds(list);
		return JsonResponseUtil.succ(i);
	}

	/**
	 * 新增或修改记录
	 *
	 * @param orderRelateDTO 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("新增或修改记录")
	@PostMapping("saveOrUpdate")
	public JsonResult<Integer> saveOrUpdate(@ApiParam(name = "orderRelateDTO", value = "实体VO") @RequestBody OrderRelateDTO orderRelateDTO) {
		Long id = orderRelateDTO.getId();
		OrderRelate orderRelate = convert2Po(orderRelateDTO);
		if(id==null){
			return JsonResponseUtil.succ(orderRelateService.insert(orderRelate));
		}else{
			return JsonResponseUtil.succ(orderRelateService.update(orderRelate));
		}
	}


	/**
	 * 新增记录
	 *
	 * @param orderRelateDTO 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("新增记录")
	@PostMapping("insert")
	public JsonResult<Integer> insert(@ApiParam(name = "orderRelateDTO", value = "实体VO") @RequestBody OrderRelateDTO orderRelateDTO) {
		int i = orderRelateService.insert(convert2Po(orderRelateDTO));
		return JsonResponseUtil.succ(i);
	}

	/**
	 * 修改记录
	 *
	 * @param orderRelateDTO 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("修改记录")
	@PostMapping("update")
	public JsonResult<Integer> update(@ApiParam(name = "orderRelateDTO", value = "实体VO") @RequestBody OrderRelateDTO orderRelateDTO) {
		int i = orderRelateService.update(convert2Po(orderRelateDTO));
		return JsonResponseUtil.succ(i);
	}

	/**
	 * 批量新增
	 *
	 * @param orderRelateDTOList 实体DTO
	 * @return result 结果对象
	 */
@ApiOperation("批量新增")
	@PostMapping("insertBatch")
	public JsonResult<String> insertBatch(@ApiParam(name = "orderRelateDTO", value = "实体列表") @RequestBody List<OrderRelateDTO> orderRelateDTOList) {
		orderRelateService.insertBatch(convert2PoList(orderRelateDTOList));
		return JsonResponseUtil.succ("success");
	}

	/**
	 * 批量更新
	 *
	 * @param orderRelateDTOList 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("批量更新")
	@PostMapping("updateBatch")
	public JsonResult<String> updateBatch(@ApiParam(name = "orderRelateDTO", value = "实体列表") @RequestBody List<OrderRelateDTO> orderRelateDTOList) {
		orderRelateService.updateBatch(convert2PoList(orderRelateDTOList));
		return JsonResponseUtil.succ("success");
	}
}
