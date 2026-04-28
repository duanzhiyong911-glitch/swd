package com.swd.ljdw.user.controller;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.constant.RealNameAuthConstant;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuth;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuthDTO;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuthPhoneDTO;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuthVO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.IRealNameAuthService;
import com.swd.ljdw.user.service.ImageCommonService;
import com.swd.ljdw.base.core.util.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * 实名认证表 接口
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Api(tags = "实名认证表")
@RestController
@RequestMapping("/realNameAuth")
@RequiredArgsConstructor
public class RealNameAuthController extends AbstractController {

	private final IRealNameAuthService realNameAuthService;

	@Autowired
	private ImageCommonService imageCommonService;


	/**
	 * 根据主键查询
	 *
	 * @param id 实名认证表id
	 * @return result 结果对象
	 */
	@ApiOperation("根据主键查询")
	@ApiImplicitParam(name = "id", value = "实名认证表id", dataType = "java.lang.String")
	@GetMapping("getById")
	public JsonResult<RealNameAuthDTO> getById(@RequestParam String id) {
		RealNameAuth realNameAuth = realNameAuthService.selectById(id);
		return JsonResponseUtil.succ(realNameAuthService.convert2DTO(realNameAuth));
	}

	/**
	 *根据服务商ID查询
	 * @param serviceProviderId 服务商ID
	 * @return result 结果对象
	 */
	@ApiOperation("根据服务商ID查询")
	@ApiImplicitParam(name = "serviceProviderId", value = "服务商ID", dataType = "Long")
	@GetMapping("getByServiceProviderId")
	public JsonResult<List<RealNameAuthDTO>> selectByServiceProviderId(@RequestParam Long serviceProviderId) {
		if(null == serviceProviderId){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		List<RealNameAuth> list = realNameAuthService.listByServiceProviderId(serviceProviderId);
		if(CollUtil.isEmpty(list)){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		ArrayList<RealNameAuthDTO> result = new ArrayList<>();
		for (RealNameAuth realNameAuth : list) {
			RealNameAuthDTO realNameAuthDTO = realNameAuthService.convert2DTO(realNameAuth);
			// 营业执照图片路径
			String businessLicenseUrl = realNameAuthDTO.getBusinessLicenseUrl();
			// 身份证正面图片路径
			String idcardFrontUrl = realNameAuthDTO.getIdcardFrontUrl();
			// 身份证背面图片路径
			String idcardBackUrl = realNameAuthDTO.getIdcardBackUrl();
			if (businessLicenseUrl != null && !businessLicenseUrl.isEmpty()){
				realNameAuthDTO.setBusinessLicenseFullUrl(imageCommonService.getUrl(businessLicenseUrl));
			}
			if (idcardFrontUrl != null && !idcardFrontUrl.isEmpty()) {
				realNameAuthDTO.setIdcardFrontFullUrl(imageCommonService.getUrl(idcardFrontUrl));
			}

			if (idcardBackUrl != null && !idcardBackUrl.isEmpty()) {
				realNameAuthDTO.setIdcardBackFullUrl(imageCommonService.getUrl(idcardBackUrl));
			}
			result.add(realNameAuthDTO);
		}
		return JsonResponseUtil.succ(result);
	}

	/**
	 * 新增记录
	 *
	 * @param realNameAuthDTO 实名认证表
	 * @return result 结果对象
	 */
	@ApiOperation("新增记录")
	@ApiParam(name = "realNameAuthDTO", value = "实名认证表入参")
	@PostMapping("insert")
	public JsonResult<RealNameAuthVO> insert(@RequestBody RealNameAuthDTO realNameAuthDTO) {
		// 不是服务商不能实名
		if (!UserConstant.ACCOUNT_CLIENT.equals(getUserType())){
			throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
		}
		//非空校验
		Integer type = realNameAuthDTO.getType();
		Assert.notNull(realNameAuthDTO.getUuid(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthDTO.getPhone(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthDTO.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthDTO.getServiceProviderId(),DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthDTO.getLegalRepresentative(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthDTO.getIdcardNumber(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(type, DetailedErrorType.PARAM_IS_NULL);
		if (RealNameAuthConstant.BUSINESS_REAL_NAME.equals(type)){
			// 企业实名非空校验
			Assert.notNull(realNameAuthDTO.getBusinessLicenseUrl(),DetailedErrorType.PARAM_IS_NULL);
			Assert.notNull(realNameAuthDTO.getBusinessName(), DetailedErrorType.PARAM_IS_NULL);
			Assert.notNull(realNameAuthDTO.getCreditCode(), DetailedErrorType.PARAM_IS_NULL);
		}
		realNameAuthDTO.setUserId(getUserId());
		RealNameAuthVO realNameAuthVO = realNameAuthService.insert(realNameAuthDTO);
		return JsonResponseUtil.succ(realNameAuthVO);
	}

	/**
	 * 修改实名认证 只能修改手机号
	 *
	 * @param realNameAuthPhoneDTO 实名认证表修改手机号入参
	 * @return result 结果对象
	 */
	@ApiOperation("修改实名认证 只能修改手机号")
	@ApiParam(name = "realNameAuthDTO", value = "实名认证表修改手机号入参")
	@PostMapping("update")
	public JsonResult<String> update(@RequestBody RealNameAuthPhoneDTO realNameAuthPhoneDTO) {
		//非空校验
		Assert.notNull(realNameAuthPhoneDTO.getId(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthPhoneDTO.getUuid(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthPhoneDTO.getNewUuid(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthPhoneDTO.getPhone(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthPhoneDTO.getNewPhone(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthPhoneDTO.getVerificationCode(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(realNameAuthPhoneDTO.getNewVerificationCode(), DetailedErrorType.PARAM_IS_NULL);

		realNameAuthService.update(realNameAuthPhoneDTO);
		return JsonResponseUtil.succ("修改成功");
	}
}
