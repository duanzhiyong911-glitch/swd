package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.RealNameAuthConstant;
import com.swd.ljdw.user.constant.WithdrawalInvoiceConstant;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.mapper.core.EnterpriseAccountExtMapper;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.IEnterpriseAccountExtService;
import com.swd.ljdw.user.service.IRealNameAuthService;
import com.swd.ljdw.user.util.RedisUtil;
import com.swd.ljdw.user.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * EnterpriseAccountExtServiceImpl : 账户扩展信息企业账号 服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：EnterpriseAccountExtDTO enterpriseAccountExtDTO
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnterpriseAccountExtServiceImpl extends ServiceImpl<EnterpriseAccountExtMapper,EnterpriseAccountExt> implements IEnterpriseAccountExtService {

	@Value("${yzh.enableSmsVerify}")
	private Boolean enableSmsVerify;

	@Autowired
	private RedisService redisService;

	@Autowired
	private IRealNameAuthService iRealNameAuthService;


	/**
	 * mapper接口
	 */
	private final EnterpriseAccountExtMapper enterpriseAccountExtMapper;

	public EnterpriseAccountExt convert2Po(EnterpriseAccountExtDTO enterpriseAccountExtDTO){
		if(ObjectUtil.isEmpty(enterpriseAccountExtDTO)){
			return null;
		}
		//拷贝属性
		EnterpriseAccountExt po = BeanUtil.copyProperties(enterpriseAccountExtDTO,EnterpriseAccountExt.class);
		po.setCurrentPhone(enterpriseAccountExtDTO.getPhone());
		return po;
	}

	public EnterpriseAccountExtDTO convert2DTO(EnterpriseAccountExt enterpriseAccountExt){
		if(ObjectUtil.isEmpty(enterpriseAccountExt)){
			return null;
		}
		//拷贝属性
		EnterpriseAccountExtDTO dto = BeanUtil.copyProperties(enterpriseAccountExt,EnterpriseAccountExtDTO.class);
		dto.setPhone(enterpriseAccountExt.getCurrentPhone());
		return dto;
	}

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	@Override
	public EnterpriseAccountExt selectById(Long id) {
		EnterpriseAccountExt enterpriseAccountExt = enterpriseAccountExtMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(enterpriseAccountExt)) {
			return enterpriseAccountExt;
		}
		return null;
	}
	
	@Override
	public EnterpriseAccountExt selectOne(EnterpriseAccountExt enterpriseAccountExt) {
		QueryWrapper<EnterpriseAccountExt> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(enterpriseAccountExt);
		EnterpriseAccountExt enterpriseAccountExtDo = enterpriseAccountExtMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(enterpriseAccountExtDo)) {
			return enterpriseAccountExtDo;
		}
		return null;
	}

	@Override
	public EnterpriseAccountExtDTO selectByServiceProviderId(Long serviceProviderId) {
		EnterpriseAccountExt query = new EnterpriseAccountExt();
		query.setServiceProviderId(serviceProviderId);
		query.setDeleted(0);
		EnterpriseAccountExt enterpriseAccountExt = selectOne(query);
		if (ObjectUtil.isNotEmpty(enterpriseAccountExt)) {
			return convert2DTO(enterpriseAccountExt);
		}
		// 如果查询为空，需要返回提现账户名、购买方名称、购买方税号、销售方名称、销售方税号
		RealNameAuth realNameAuth = iRealNameAuthService.getByServiceProviderIdAndType(serviceProviderId, RealNameAuthConstant.BUSINESS_REAL_NAME);
		if (null == realNameAuth){
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}
		enterpriseAccountExt = new EnterpriseAccountExt();
		// 提现账户名 = 实名企业名
		enterpriseAccountExt.setWithdrawalAccountName(realNameAuth.getBusinessName());
		// 购买方 = 斯沃德
		enterpriseAccountExt.setPurchaserName(WithdrawalInvoiceConstant.purchaserName);
		enterpriseAccountExt.setPurchaserTaxNumber(WithdrawalInvoiceConstant.purchaserTaxNumber);
		// 销售方
		enterpriseAccountExt.setSellerName(realNameAuth.getBusinessName());
		enterpriseAccountExt.setSellerTaxNumber(realNameAuth.getCreditCode());
		// 手机号
		enterpriseAccountExt.setCurrentPhone(realNameAuth.getPhoneNumber());
		return convert2DTO(enterpriseAccountExt);
	}

	@Override
	public int insertOrUpdate(EnterpriseAccountExtDTO enterpriseAccountExtDTO) {
		// 校验账户扩展信息企业账号 client_enterprise_account_ext
		validEnterpriseAccount(enterpriseAccountExtDTO);
		Long id = enterpriseAccountExtDTO.getId();
		if (null != id){
			// 查询是否有数据，是否已经逻辑删除
			EnterpriseAccountExt enterpriseAccountExt = enterpriseAccountExtMapper.selectById(id);
			if(null == enterpriseAccountExt){
				throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
			}
			if(enterpriseAccountExt.getDeleted() == 1){
				throw new BaseException(SourceErrorType.SERVICE);
			}
			// id不为空说明是修改企业账号，将原本的数据逻辑删除，然后插入新数据
			// 旧数据不能覆盖，业务需要查看账户变更记录，接口：/toClient/serviceProvider/getAccountChangeRecords
			LambdaUpdateWrapper<EnterpriseAccountExt> updateWrapper = new LambdaUpdateWrapper<>();
			updateWrapper.eq(EnterpriseAccountExt::getId, id)
					.set(EnterpriseAccountExt::getUpdateTime, DateTimeUtil.getUTCDate())
					.set(EnterpriseAccountExt::getDeleted, 1);
			update(updateWrapper);
		}
		// 类型转换
		EnterpriseAccountExt enterpriseAccountExt = convert2Po(enterpriseAccountExtDTO);
		Date nowDate = DateTimeUtil.getUTCDate();
		enterpriseAccountExt.setId(snowflakeId());
		enterpriseAccountExt.setCreateTime(nowDate);
		enterpriseAccountExt.setUpdateTime(nowDate);
		// 插入到账户扩展信息企业账号client_enterprise_account_ext
		return enterpriseAccountExtMapper.insert(enterpriseAccountExt);
	}

	/**
	 * 校验账户扩展信息企业账号 client_enterprise_account_ext
	 * @param enterpriseAccountExtDTO
	 */
	public void validEnterpriseAccount(EnterpriseAccountExtDTO enterpriseAccountExtDTO){
		// 服务商id
		Long serviceProviderId = enterpriseAccountExtDTO.getServiceProviderId();
		// 提现账户名
		String withdrawalAccountName = enterpriseAccountExtDTO.getWithdrawalAccountName();
		// 购买方名称
		String purchaserName = enterpriseAccountExtDTO.getPurchaserName();
		// 购买方税号
		String purchaserTaxNumber = enterpriseAccountExtDTO.getPurchaserTaxNumber();
		// 销售方名称
		String sellerName = enterpriseAccountExtDTO.getSellerName();
		// 短信验证3件套
		String uuid = enterpriseAccountExtDTO.getUuid();
		String phone = enterpriseAccountExtDTO.getPhone();
		String verificationCode = enterpriseAccountExtDTO.getVerificationCode();
		if (withdrawalAccountName.length() > 50) {
			throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
		}
		// 购买方名称和纳税人识别号不正确：广州斯沃德科技有限公司  9144011655059785XY
		if(!purchaserName.equals(WithdrawalInvoiceConstant.purchaserName) || !purchaserTaxNumber.equals(WithdrawalInvoiceConstant.purchaserTaxNumber)){
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		//校验手机短信验证码
		smsVerify(uuid, phone, verificationCode);
		// 根据服务商id查询实名认证表client_real_name_auth，查询是否已经企业实名
		RealNameAuth realNameAuth = iRealNameAuthService.getByServiceProviderIdAndType(serviceProviderId, RealNameAuthConstant.BUSINESS_REAL_NAME);
		if(null == realNameAuth){
			throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
		}
		// 企业名称
		String businessName = realNameAuth.getBusinessName();
		// 提现账户名和实名企业名称不一致
		if (!businessName.equals(withdrawalAccountName)){
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}
		// 销售方名称和实名企业名称不一致
		if (!businessName.equals(sellerName)){
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}
		// 提现账户名和销售方名称不一致
		if (!withdrawalAccountName.equals(sellerName)){
			throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}
	}

	public List<AccountChangeRecordsVO> getAccountChangeRecords(AccountChangeRecordsDTO accountChangeRecordsDTO){
		List<AccountChangeRecordsVO> accountChangeRecordsVOS = enterpriseAccountExtMapper.getAccountChangeRecords(accountChangeRecordsDTO);
		// 设置类型为企业账号
		for (AccountChangeRecordsVO vo : accountChangeRecordsVOS) {
			vo.setType(1);
			vo.setCreateTime(DateUtil.format(DateUtil.parseDateTime(vo.getCreateTime()), "yyyy-MM-dd HH:mm:ss"));
		}
		return accountChangeRecordsVOS;
	}

	@Override
	public Long getAccountChangeRecordsCount(AccountChangeRecordsDTO accountChangeRecordsDTO) {
		return enterpriseAccountExtMapper.getAccountChangeRecordsCount(accountChangeRecordsDTO);
	}

	/**
	 * 校验短信验证码
	 * @param uuid
	 * @param phone
	 * @param verificationCode
	 */
	public void smsVerify(String uuid, String phone, String verificationCode){
		if (enableSmsVerify){
			String cacheVerificationCode = redisService.get(RedisUtil.getSmsUuidKey(uuid, phone));
			if (StringUtil.isBlank(cacheVerificationCode) || !cacheVerificationCode.equals(verificationCode)) {
				throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
			}
		}
	}

}
