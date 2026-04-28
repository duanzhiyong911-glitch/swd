package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigLog;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigLogDTO;
import com.swd.ljdw.user.service.IProfitSharingConfigLogService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 *
 * 分账配置日志表 接口
 * @author : icxx
 * @since 2023-01-26
 * @version 1.0
 */
@Api(tags = "分账配置日志表")
@RestController
@RequestMapping("toClient/profitSharingConfigLog")
@RequiredArgsConstructor
public class ProfitSharingConfigLogController {

	private final IProfitSharingConfigLogService profitSharingConfigLogService;

	/**
	 * 分页查询
	 *
	 * @param pageNo 页码
	 * @param pageSize 行数
	 * @return result 结果对象
	 */
	@ApiImplicitParams({
			@ApiImplicitParam(name = "pageNo", value = "页码", dataType = "int", dataTypeClass = Integer.class, example = "1"),
			@ApiImplicitParam(name = "pageSize", value = "行数", dataType = "int", dataTypeClass = Integer.class, example = "10")
	})
	@ApiOperation("分页查询")
	@GetMapping("selectPage")
	public JsonResult<PageVO<ProfitSharingConfigLogDTO>> selectPage(@RequestParam int pageNo, @RequestParam int pageSize) {
		ProfitSharingConfigLogDTO profitSharingConfigLogDTO = new ProfitSharingConfigLogDTO();
		PageVO<ProfitSharingConfigLogDTO> pagePo = profitSharingConfigLogService.selectPage(pageNo, pageSize, convert2Po(profitSharingConfigLogDTO));
		return JsonResponseUtil.succ(pagePo);
	}

	/**
	 * 将DTO转换成PO
	 *
	 * @param profitSharingConfigLogDTO DTO实体
	 * @return DTO
	 */
	private ProfitSharingConfigLog convert2Po(ProfitSharingConfigLogDTO profitSharingConfigLogDTO){
		if(ObjectUtil.isEmpty(profitSharingConfigLogDTO)){
			return null;
		}
		ProfitSharingConfigLog po = BeanUtil.copyProperties(profitSharingConfigLogDTO,ProfitSharingConfigLog.class);
		return po;
	}

	/**
	 * 将DTO列表转换成PO列表
	 *
	 * @param profitSharingConfigLogDTOList DTO实体列表
	 * @return List
	 */
	private List<ProfitSharingConfigLog> convert2PoList(List<ProfitSharingConfigLogDTO> profitSharingConfigLogDTOList){
		if(CollUtil.isEmpty(profitSharingConfigLogDTOList)){
			return Collections.emptyList();
		}
		List<ProfitSharingConfigLog> results = new ArrayList<>();
		profitSharingConfigLogDTOList.forEach(e-> {
			ProfitSharingConfigLog po = convert2Po(e);
			if(ObjectUtil.isNotNull(po)){
				results.add(po);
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
	@ApiImplicitParams(value = {@ApiImplicitParam(name = "id", value = "主键id", dataType = "java.lang.Long", dataTypeClass = Long.class)})
	@ApiOperation("根据主键查询")
	@GetMapping("get")
	public JsonResult<ProfitSharingConfigLogDTO> selectById(@RequestParam Long id) {
		ProfitSharingConfigLogDTO profitSharingConfigLog = profitSharingConfigLogService.selectById(id);
		return JsonResponseUtil.succ(profitSharingConfigLog);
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
		profitSharingConfigLogService.deleteBatchIds(list);
		return JsonResponseUtil.succ();
	}

	/**
	 * 新增记录
	 *
	 * @param profitSharingConfigLogDTO 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("新增记录")
	@PostMapping("insert")
	public JsonResult<Integer> insert(@ApiParam(name = "profitSharingConfigLogDTO", value = "实体DTO") @RequestBody ProfitSharingConfigLogDTO profitSharingConfigLogDTO) {
		int i = profitSharingConfigLogService.insert(convert2Po(profitSharingConfigLogDTO));
		return JsonResponseUtil.succ(i);
	}


	/**
	 * 批量新增
	 *
	 * @param profitSharingConfigLogDTOList 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("批量新增")
	@PostMapping("insertBatch")
	public JsonResult<String> insertBatch(@ApiParam(name = "profitSharingConfigLogDTO", value = "实体列表") @RequestBody List<ProfitSharingConfigLogDTO> profitSharingConfigLogDTOList) {
		profitSharingConfigLogService.insertBatch(convert2PoList(profitSharingConfigLogDTOList));
		return JsonResponseUtil.succ("success");
	}
}
