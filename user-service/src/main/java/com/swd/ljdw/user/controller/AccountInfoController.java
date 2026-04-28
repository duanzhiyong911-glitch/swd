package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.api.feign.user.RemoteAccountInfoService;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfo;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfoDTO;
import com.swd.ljdw.user.entity.pojo.profit.RemoteAccountInfoDTO;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.user.service.IAccountInfoService;
import com.swd.ljdw.user.service.IServiceProviderService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 *
 * 账号信息表 接口
 * @author : icxx
 * @since 2023-01-26
 * @version 1.0
 */
@Api(tags = "账号信息表")
@RestController
@RequestMapping(RemoteAccountInfoService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class AccountInfoController extends AbstractController implements RemoteAccountInfoService {

	@Autowired
	private IAccountInfoService accountInfoService;
	@Autowired
	IServiceProviderService serviceProviderService;


	/**
	 * 分页查询
	 *
	 * @param pageNo 页码
	 * @param pageSize 行数
	 * @return result 结果对象
	 */
	@ApiImplicitParams({
			@ApiImplicitParam(name = "pageNo", value = "页码", dataType = "int", dataTypeClass = Integer.class, required = true, example = "1"),
			@ApiImplicitParam(name = "pageSize", value = "行数", dataType = "int", dataTypeClass = Integer.class, required = true,example = "10")
	})
	@ApiOperation("分页查询")
	@GetMapping("selectPage")
	public JsonResult<PageVO<AccountInfoDTO>> selectPage(@RequestParam int pageNo, @RequestParam int pageSize) {
		TokenUser user = getTokenUser();
//		ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
//		if (serviceProviderDTO == null) {
//			return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
//		}
//		Long serviceProviderId = serviceProviderDTO.getId();
		AccountInfoDTO accountInfoDTO = new AccountInfoDTO();
		accountInfoDTO.setEntId(user.getEntId());
		PageVO<AccountInfoDTO> pagePo = accountInfoService.selectPage(pageNo, pageSize, convert2Po(accountInfoDTO));
		return JsonResponseUtil.succ(pagePo);
	}

	/**
	 * 将DTO转换成PO
	 *
	 * @param accountInfoDTO DTO实体
	 * @return DTO
	 */
	private AccountInfo convert2Po(AccountInfoDTO accountInfoDTO){
		if(ObjectUtil.isEmpty(accountInfoDTO)){
			return null;
		}
		//拷贝属性
		AccountInfo po = BeanUtil.copyProperties(accountInfoDTO,AccountInfo.class);
		//todo 展示字段需要自行转换
		return po;
	}



	/**
	 * 根据主键查询
	 *
	 * @param id 主键id
	 * @return result 结果对象
	 */
	@ApiImplicitParams(value = {@ApiImplicitParam(name = "id", value = "主键id", required = true,dataType = "java.lang.Long", dataTypeClass = Long.class)})
	@ApiOperation("根据主键查询")
	@GetMapping("get")
	public JsonResult<AccountInfoDTO> selectById(@RequestParam long id) {
		AccountInfo accountInfo = accountInfoService.getById(id);
		return JsonResponseUtil.succ(BeanUtil.copyProperties(accountInfo, AccountInfoDTO.class));
	}

	/**
	 * 批量删除
	 *
	 * @param ids 主键id，多个都好分隔
	 * @return result 结果对象
	 */
	@ApiImplicitParams(value = {@ApiImplicitParam(name = "ids", value = "主键id，多个逗号分隔",required = true, dataType = "java.lang.Long[]", dataTypeClass = Long[].class)})
	@ApiOperation("批量删除")
	@GetMapping("delete")
	public JsonResult<Integer> deleteBatchIds(@RequestParam("ids") Long[] ids) {
		List<Long> list = Arrays.asList(ids);
		accountInfoService.deleteBatchIds(list);
		return JsonResponseUtil.succ();
	}

	/**
	 * 新增记录
	 *
	 * @param accountInfoDTO 实体DTO
	 * @return result 结果对象
	 */
	@ApiOperation("新增记录")
	@PostMapping("insert")
	public JsonResult<Integer> insert(@ApiParam(name = "accountInfoDTO", value = "实体DTO") @RequestBody AccountInfoDTO accountInfoDTO) {
		boolean flag = accountInfoService.save(convert2Po(accountInfoDTO));
		return JsonResponseUtil.succ(flag ? YesOrNoConstant.YES : YesOrNoConstant.NO);
	}

	@Override
	@GetMapping("/getAvailableAccount")
	public JsonResult<RemoteAccountInfoDTO> getAvailableAccount(@RequestParam("entId") Long entId, @RequestParam("currency") String currency) {
		AccountInfoDTO accountInfoDTO = accountInfoService.selectProfitAccount(entId, currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
		RemoteAccountInfoDTO remoteAccountInfoDTO = new RemoteAccountInfoDTO();
		BeanUtils.copyProperties(accountInfoDTO, remoteAccountInfoDTO);
		return JsonResponseUtil.succ(remoteAccountInfoDTO);
	}

	@Override
	@GetMapping("/getBlockedAccount")
	public JsonResult<RemoteAccountInfoDTO> getBlockedAccount(Long serviceProviderId, String currency) {
		AccountInfoDTO accountInfoDTO = accountInfoService.selectProfitAccount(serviceProviderId, currency, AccountTypeEnum.ACCOUNT_TYPE_FREEZE);
		RemoteAccountInfoDTO remoteAccountInfoDTO = new RemoteAccountInfoDTO();
		BeanUtils.copyProperties(accountInfoDTO, remoteAccountInfoDTO);
		return JsonResponseUtil.succ(remoteAccountInfoDTO);
	}


	@Override
	@GetMapping("/subBalanceByAccountId")
	public JsonResult<Integer> subBalanceByAccountId(Long accountId, BigDecimal amount) {
		int i = accountInfoService.subBalance(accountId, amount);
		return JsonResponseUtil.succ(i);
	}

	@Override
	@PostMapping("/addBalanceByAccountId")
	public JsonResult<Integer> addBalanceByAccountId(Long accountId, BigDecimal amount) {
		AccountInfoDTO accountInfoDTO = new AccountInfoDTO();
		accountInfoDTO.setId(accountId);
		int i = accountInfoService.addBalance(accountInfoDTO, amount);
		return JsonResponseUtil.succ(i);
	}

}
