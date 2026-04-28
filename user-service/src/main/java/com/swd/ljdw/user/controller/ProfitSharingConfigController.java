package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfig;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigDTO;
import com.swd.ljdw.user.service.IProfitSharingConfigService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 *
 * ProfitSharingConfigController 控制层
 * @author : icxx
 * @since 2023-01-26
 * @version 1.0
 */
@Api(tags = "分账配置")
@RestController
@RequestMapping("toClient/profitSharingConfig")
public class ProfitSharingConfigController {

	@Autowired
	private IProfitSharingConfigService profitSharingConfigService;



	/**
	 * 将DTO转换成PO
	 *
	 * @param profitSharingConfigDTO DTO实体
	 * @return DTO
	 */
	private ProfitSharingConfig convert2Po(ProfitSharingConfigDTO profitSharingConfigDTO){
		if(ObjectUtil.isEmpty(profitSharingConfigDTO)){
			return null;
		}
		//拷贝属性
		ProfitSharingConfig po = BeanUtil.copyProperties(profitSharingConfigDTO,ProfitSharingConfig.class);
		//todo 展示字段需要自行转换
		return po;
	}

	/**
	 * 将DTO列表转换成PO列表
	 *
	 * @param profitSharingConfigDTOList DTO实体列表
	 * @return List
	 */
	private List<ProfitSharingConfig> convert2PoList(List<ProfitSharingConfigDTO> profitSharingConfigDTOList){
		if(CollUtil.isEmpty(profitSharingConfigDTOList)){
			return Collections.emptyList();
		}
		List<ProfitSharingConfig> results = new ArrayList<>();
		profitSharingConfigDTOList.forEach(e-> {
			ProfitSharingConfig po = convert2Po(e);
			if(ObjectUtil.isNotNull(po)){
				results.add(po);
			}
		});

		return results;
	}

	/**
	 * 将PO转换成DTO
	 *
	 * @param profitSharingConfig DTO实体
	 * @return DTO
	 */
	private ProfitSharingConfigDTO convert2DTO(ProfitSharingConfig profitSharingConfig){
		if(ObjectUtil.isEmpty(profitSharingConfig)){
			return null;
		}
		//拷贝属性
		ProfitSharingConfigDTO dto = BeanUtil.copyProperties(profitSharingConfig,ProfitSharingConfigDTO.class);
		//todo 展示字段需要自行转换
		return dto;
	}

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return result 结果对象
	 */
	@ApiImplicitParams(value = {@ApiImplicitParam(name = "id", value = "主键id", dataType = "java.lang.Long", dataTypeClass = Long.class)})
	@ApiOperation("根据主键查询")
	@GetMapping("get")
	public JsonResult<ProfitSharingConfigDTO> selectById(@RequestParam Long id) {
		ProfitSharingConfigDTO profitSharingConfig = profitSharingConfigService.selectById(id);
		return JsonResponseUtil.succ(profitSharingConfig);
	}

	/**
	 * 批量删除
	 *
	 * @param ids 主键id，多个都好分隔
	 * @return result 结果对象
	 */
	@ApiImplicitParams(value = {@ApiImplicitParam(name = "ids", value = "主键id，多个逗号分隔", dataType = "java.lang.Long[]", dataTypeClass = Long[].class)})
	@ApiOperation("批量删除")
	@GetMapping("delete")
	public JsonResult<Integer> deleteBatchIds(@RequestParam("ids") Long[] ids) {
		List<Long> list = Arrays.asList(ids);
		  profitSharingConfigService.deleteBatchIds(list);
		return JsonResponseUtil.succ();
	}

	/**
	 * 新增记录
	 *
	 * @param profitSharingConfigDTO 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("新增记录")
	@PostMapping("insert")
	public JsonResult<Integer> insert(@ApiParam(name = "profitSharingConfigDTO", value = "实体DTO") @RequestBody ProfitSharingConfigDTO profitSharingConfigDTO) {
		int i = profitSharingConfigService.insert(convert2Po(profitSharingConfigDTO));
		return JsonResponseUtil.succ(i);
	}

	/**
	 * 修改记录
	 *
	 * @param profitSharingConfigDTO 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("修改记录")
	@PostMapping("update")
	public JsonResult<Integer> update(@ApiParam(name = "profitSharingConfigDTO", value = "实体DTO") @RequestBody ProfitSharingConfigDTO profitSharingConfigDTO) {
		int i = profitSharingConfigService.update(convert2Po(profitSharingConfigDTO));
		return JsonResponseUtil.succ(i);
	}

	/**
	 * 批量新增
	 *
	 * @param profitSharingConfigDTOList 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("批量新增")
	@PostMapping("insertBatch")
	public JsonResult<String> insertBatch(@ApiParam(name = "profitSharingConfigDTO", value = "实体列表") @RequestBody List<ProfitSharingConfigDTO> profitSharingConfigDTOList) {
		profitSharingConfigService.insertBatch(convert2PoList(profitSharingConfigDTOList));
		return JsonResponseUtil.succ("success");
	}


}
