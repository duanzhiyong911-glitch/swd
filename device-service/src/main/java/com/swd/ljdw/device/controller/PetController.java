package com.swd.ljdw.device.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.PetDTO;
import com.swd.ljdw.device.entity.po.Pet;
import com.swd.ljdw.device.service.IPetService;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * PetController 控制层
 *
 * @author : icxx
 * @version 1.0
 * @since 2023 -08-23
 */
@Api(tags = "寻宠信息")
@RestController
@RequestMapping("/pet")
@RequiredArgsConstructor
public class PetController {

	private final IPetService petService;

	private final String PET_DEFAULT_ICON = "https://seeworld-internal-gn.oss-cn-beijing.aliyuncs.com/client/pet/pet_default.png";
	/**
	 * 将DTO转换成PO
	 *
	 * @param petDTO DTO实体
	 * @return DTO
	 */
	private Pet convert2Po(PetDTO petDTO){
		if(ObjectUtil.isEmpty(petDTO)){
			return null;
		}
		return BeanUtil.copyProperties(petDTO,Pet.class);
	}


	/**
	 * 将PO转换成DTO
	 *
	 * @param pet DTO实体
	 * @return DTO
	 */
	private PetDTO convert2DTO(Pet pet){
		if(ObjectUtil.isEmpty(pet)){
			return null;
		}
		//拷贝属性
		return BeanUtil.copyProperties(pet,PetDTO.class);
	}

	/**
	 * 根据主键查询
	 *
	 * @param imei imie
	 * @return JsonResult 结果对象
	 */
	@ApiImplicitParams(value = {@ApiImplicitParam(name = "imei", value = "imei", dataType = "java.lang.String")})
	@ApiOperation("根据imei查询(V1.6)")
	@GetMapping("selectByImei")
	public JsonResult<PetDTO> selectByImei(@RequestParam String imei) {
		Pet pet = petService.selectByImei(imei);
		if(pet == null){
			pet = new Pet();
			pet.setImei(imei);
			pet.setImageUrl(PET_DEFAULT_ICON);
		}
		if(CharSequenceUtil.isBlank(pet.getImageUrl())){
			pet.setImageUrl(PET_DEFAULT_ICON);
		}
		return JsonResponseUtil.succ(convert2DTO(pet));
	}


	/**
	 * 新增或修改记录
	 *
	 * @param petDTO 实体DTO
	 * @return JsonResult 结果对象
	 */
	@ApiOperation("新增或修改记录(V1.6)")
	@PostMapping("saveOrUpdate")
	public JsonResult<Integer> saveOrUpdate(@ApiParam(name = "petDTO", value = "实体VO") @RequestBody PetDTO petDTO) {
		String name = petDTO.getName();
		if(CharSequenceUtil.isNotBlank(name)&& name.length()>12){
			throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
		}
		Pet petDb = petService.selectByImei(petDTO.getImei());
		Pet pet = convert2Po(petDTO);
		if(petDb==null){
			return JsonResponseUtil.succ(petService.insert(pet));
		}else{
			Long id = petDb.getId();
			pet.setId(id);
			return JsonResponseUtil.succ(petService.update(pet));
		}
	}


}
