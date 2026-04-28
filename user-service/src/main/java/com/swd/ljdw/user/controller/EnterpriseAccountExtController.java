package com.swd.ljdw.user.controller;

import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.profit.EnterpriseAccountExt;
import com.swd.ljdw.user.entity.pojo.profit.EnterpriseAccountExtDTO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.IEnterpriseAccountExtService;
import com.swd.ljdw.user.service.ImageCommonService;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 *
 * 账户扩展信息企业账号 接口
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Api(tags = "账户扩展信息企业账号")
@RestController
@RequestMapping("/enterpriseAccountExt")
@RequiredArgsConstructor
public class EnterpriseAccountExtController extends AbstractController {

	private final IEnterpriseAccountExtService enterpriseAccountExtService;

	@Autowired
	private ImageCommonService imageCommonService;

	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return result 结果对象
	 */
	@ApiOperation("根据主键id查询变更记录")
	@ApiImplicitParam(name = "id", value = "主键id", dataType = "java.lang.Long")
	@GetMapping("getById")
	public JsonResult<EnterpriseAccountExtDTO> getById(@RequestParam Long id) {
		EnterpriseAccountExt enterpriseAccountExt = enterpriseAccountExtService.selectById(id);
		if (null == enterpriseAccountExt){
			return JsonResponseUtil.succ(null);
		}
		EnterpriseAccountExtDTO enterpriseAccountExtDTO = enterpriseAccountExtService.convert2DTO(enterpriseAccountExt);
		// 开户许可证路径
		String accountOpeningPermitUrl = enterpriseAccountExtDTO.getAccountOpeningPermitUrl();
		if (accountOpeningPermitUrl != null && !accountOpeningPermitUrl.isEmpty()) {
			enterpriseAccountExtDTO.setAccountOpeningPermitFullUrl(imageCommonService.getUrl(accountOpeningPermitUrl));
		}
		return JsonResponseUtil.succ(enterpriseAccountExtDTO);
	}

	/**
	 * 根据服务商id查询
	 * @param serviceProviderId 服务商id
	 * @return
	 */
	@ApiImplicitParams(value = {@ApiImplicitParam(name = "serviceProviderId", value = "服务商ID", dataType = "java.lang.Long")})
	@ApiOperation("根据服务商id查询")
	@GetMapping("getByServiceProviderId")
	public JsonResult<EnterpriseAccountExtDTO> selectByServiceProviderId(@RequestParam Long serviceProviderId) {
		if(null == serviceProviderId){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		EnterpriseAccountExtDTO enterpriseAccountExtDTO = enterpriseAccountExtService.selectByServiceProviderId(serviceProviderId);
		// 开户许可证路径
		String accountOpeningPermitUrl = enterpriseAccountExtDTO.getAccountOpeningPermitUrl();
		if (accountOpeningPermitUrl != null && !accountOpeningPermitUrl.isEmpty()) {
			enterpriseAccountExtDTO.setAccountOpeningPermitFullUrl(imageCommonService.getUrl(accountOpeningPermitUrl));
		}
		return JsonResponseUtil.succ(enterpriseAccountExtDTO);
	}


	/**
	 * 新增或修改记录
	 *
	 * @param enterpriseAccountExtDTO 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("新增或修改记录")
	@ApiParam(name = "enterpriseAccountExtDTO", value = "实体VO")
	@PostMapping("insertOrUpdate")
	public JsonResult<String> insertOrUpdate(@RequestBody EnterpriseAccountExtDTO enterpriseAccountExtDTO) {
		Assert.notNull(enterpriseAccountExtDTO.getServiceProviderId(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getAccountOpeningPermitUrl(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getWithdrawalAccountName(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getBankName(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getReceivingAccount(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getPurchaserName(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getPurchaserTaxNumber(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getSellerName(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getSellerTaxNumber(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getUuid(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getPhone(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(enterpriseAccountExtDTO.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
		// 设置b端用户id
		Long userId = getUserId();
		enterpriseAccountExtDTO.setBisUserId(userId);
		int i = enterpriseAccountExtService.insertOrUpdate(enterpriseAccountExtDTO);
		Long id = enterpriseAccountExtDTO.getId();
		if (i <= 0){
			return JsonResponseUtil.fail(SourceErrorType.SERVICE);
		}
		if(null == id){
			return JsonResponseUtil.succ("新增成功");
		}else{
			return JsonResponseUtil.succ("修改成功");
		}

	}

//	/**
//	 * 修改记录
//	 *
//	 * @param enterpriseAccountExtDTO 实体DTO
//	 * @return result 结果对象
//	 */
//	@ApiOperation("修改记录")
//	@ApiParam(name = "enterpriseAccountExtDTO", value = "实体VO")
//	@PostMapping("update")
//	public JsonResult<String> update(EnterpriseAccountExtDTO enterpriseAccountExtDTO) {
//		if(null == enterpriseAccountExtDTO.getId()){
//			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
//		}
//		// 设置b端用户id
//		Long userId = getUserId();
//		enterpriseAccountExtDTO.setBisUserId(userId);
//		enterpriseAccountExtService.update(enterpriseAccountExtDTO);
//		return JsonResponseUtil.succ("更新成功");
//	}

}
