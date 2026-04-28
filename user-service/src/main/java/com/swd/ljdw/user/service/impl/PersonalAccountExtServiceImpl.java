package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.RealNameAuthConstant;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuBankcardVerifyDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuUserSignDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.YunZhangHuUserSignVO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.PersonalAccountExtMapper;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.withdraw.YunZhangHuWithdrawImpl;
import com.swd.ljdw.user.util.*;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * PersonalAccountExtServiceImpl : 账号信息扩展个人账号 服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：PersonalAccountExtDTO personalAccountExtDTO
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonalAccountExtServiceImpl extends ServiceImpl<PersonalAccountExtMapper,PersonalAccountExt> implements IPersonalAccountExtService {

	@Value("${yzh.enableSmsVerify}")
	private Boolean enableSmsVerify;

	@Value("${yzh.enableBankCardThreeEleVerify}")
	private Boolean enableBankCardThreeEleVerify;

	/**
	 * mapper接口
	 */
	private final PersonalAccountExtMapper personalAccountExtMapper;

	@Autowired
	private RedisService redisService;

	@Autowired
	private IPersionalFinancialAccountService iPersionalFinancialAccountService;

	@Autowired
	private YunZhangHuWithdrawImpl yunZhangHuWithdrawImpl;

	@Autowired
	private ImageCommonService imageCommonService;

	@Autowired
	private IRealNameAuthService iRealNameAuthService;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	public PersonalAccountExt convert2Po(PersonalAccountExtDTO personalAccountExtDTO) {
		if (ObjectUtil.isEmpty(personalAccountExtDTO)) {
			return null;
		}
		//拷贝属性
		PersonalAccountExt po = BeanUtil.copyProperties(personalAccountExtDTO, PersonalAccountExt.class);
		//todo 展示字段需要自行转换
		po.setCurrentPhone(personalAccountExtDTO.getPhone());
		return po;
	}


	public List<PersonalAccountExt> convert2PoList(List<PersonalAccountExtDTO> personalAccountExtDTOList) {
		if (CollUtil.isEmpty(personalAccountExtDTOList)) {
			return Collections.emptyList();
		}
		List<PersonalAccountExt> results = new ArrayList<>();
		personalAccountExtDTOList.forEach(e -> {
			PersonalAccountExt po = convert2Po(e);
			if (ObjectUtil.isNotNull(po)) {
				results.add(po);
			}
		});

		return results;
	}

	public PersonalAccountExtDTO convert2DTO(PersonalAccountExt personalAccountExt) {
		if (ObjectUtil.isEmpty(personalAccountExt)) {
			return null;
		}
		//拷贝属性
		PersonalAccountExtDTO dto = BeanUtil.copyProperties(personalAccountExt, PersonalAccountExtDTO.class);
		//todo 展示字段需要自行转换
		dto.setPhone(personalAccountExt.getCurrentPhone());
		return dto;
	}

	public List<PersonalAccountExtDTO> convert2DTOList(List<PersonalAccountExt> personalAccountExtList) {
		if (CollUtil.isEmpty(personalAccountExtList)) {
			return Collections.emptyList();
		}
		List<PersonalAccountExtDTO> results = new ArrayList<>();
		personalAccountExtList.forEach(e -> {
			PersonalAccountExtDTO dto = convert2DTO(e);
			if (ObjectUtil.isNotNull(dto)) {
				results.add(dto);
			}
		});

		return results;
	}

	@Override
	public PersonalAccountExtDTO selectById(String id) {
		PersonalAccountExt personalAccountExt = personalAccountExtMapper.selectById(id);
		if (null == personalAccountExt){
			return null;
		}
		// 根据个人账号id查询个人金融账号表（银行卡、支付宝）client_persional_financial_account
		List<PersionalFinancialAccount> financialAccounts = iPersionalFinancialAccountService.selectChangeRecords(personalAccountExt.getId());
		if (financialAccounts.isEmpty()){
			return null;
		}
		// 转换类型、填充数据
		PersonalAccountExtDTO personalAccountExtDTO = convert2DTO(personalAccountExt);
		List<PersionalFinancialAccountDTO> accountDTOList = iPersionalFinancialAccountService.convert2DTOList(financialAccounts);
		for (PersionalFinancialAccountDTO accountDTO : accountDTOList) {
			String bankCardUrl = accountDTO.getBankCardUrl();
			if(bankCardUrl != null && "" != bankCardUrl){
				accountDTO.setBankCardFullUrl(imageCommonService.getUrl(bankCardUrl));
			}
		}

		personalAccountExtDTO.setFinancialAccountDTOList(accountDTOList);

		return personalAccountExtDTO;
	}

	@Override
	public PersonalAccountExt selectOne(PersonalAccountExt personalAccountExt) {
		QueryWrapper<PersonalAccountExt> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(personalAccountExt);
		PersonalAccountExt personalAccountExtDo = personalAccountExtMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(personalAccountExtDo)) {
			return personalAccountExtDo;
		}
		return null;
	}

	@Override
	public PersonalAccountExtDTO selectByServiceProviderId(Long serviceProviderId) {
		PersonalAccountExt query = new PersonalAccountExt();
		query.setServiceProviderId(serviceProviderId);
		query.setDeleted(0);
		// 查询账号信息扩展个人账号client_personal_account_ext
		PersonalAccountExt personalAccountExt = selectOne(query);
		if (null == personalAccountExt){
			RealNameAuth realNameAuth = iRealNameAuthService.getByServiceProviderIdAndType(serviceProviderId, RealNameAuthConstant.PERSONAL_REAL_NAME);
			personalAccountExt = new PersonalAccountExt();
			personalAccountExt.setReceiver(realNameAuth.getLegalRepresentative());
			personalAccountExt.setIdcardNumber(realNameAuth.getIdcardNumber());
			personalAccountExt.setIdcardFrontUrl(realNameAuth.getIdcardFrontUrl());
			personalAccountExt.setIdcardBackUrl(realNameAuth.getIdcardBackUrl());
			personalAccountExt.setCurrentPhone(realNameAuth.getPhoneNumber());
			return convert2DTO(personalAccountExt);
		}
		// 根据个人账号id查询个人金融账号表（银行卡、支付宝）client_persional_financial_account
		List<PersionalFinancialAccount> financialAccounts = iPersionalFinancialAccountService.selectByPersionalAccountId(personalAccountExt.getId());
		if (financialAccounts.isEmpty()){
			throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
		}
		// 转换类型、填充数据
		PersonalAccountExtDTO personalAccountExtDTO = convert2DTO(personalAccountExt);
		List<PersionalFinancialAccountDTO> accountDTOList = iPersionalFinancialAccountService.convert2DTOList(financialAccounts);
		for (PersionalFinancialAccountDTO accountDTO : accountDTOList) {
			String bankCardUrl = accountDTO.getBankCardUrl();
			if(CharSequenceUtil.isNotBlank(bankCardUrl)){
				accountDTO.setBankCardFullUrl(imageCommonService.getUrl(bankCardUrl));
			}
		}
		personalAccountExtDTO.setFinancialAccountDTOList(accountDTOList);
		return personalAccountExtDTO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int insertOrUpdate(PersonalAccountExtDTO personalAccountExtDTO) {
		// 校验个人账号
		validPersonalAccount(personalAccountExtDTO);
		Long personalAccountId = personalAccountExtDTO.getId();
		// id为空说明是新增
		if (null == personalAccountId){
			// 云账户签约
			YunZhangHuUserSignDTO yunZhangHuUserSignDTO = new YunZhangHuUserSignDTO();
			// 设置姓名
			yunZhangHuUserSignDTO.setRealName(personalAccountExtDTO.getReceiver());
			// 设置身份证号码
			yunZhangHuUserSignDTO.setIdCard(personalAccountExtDTO.getIdcardNumber());
			YunZhangHuUserSignVO apiUserSignResponse = yunZhangHuWithdrawImpl.signAContract(yunZhangHuUserSignDTO);
			if (Objects.isNull(apiUserSignResponse)){
				if (apiUserSignResponse.getCode().equals("5288")){
					log.info("云账户已签约，姓名：{},身份证:{}",yunZhangHuUserSignDTO.getRealName(),yunZhangHuUserSignDTO.getIdCard());
				}
				if (!apiUserSignResponse.getCode().equals("0000") && !apiUserSignResponse.getCode().equals("5288")){
					// 云账户签约失败
					throw new BaseException(SourceErrorType.SERVICE);
				}
			}
		}
		if(null != personalAccountId){
			// 查询数据是否存在，是否已经逻辑删除
			PersonalAccountExt personalAccountExt = personalAccountExtMapper.selectById(personalAccountId);
			if (null == personalAccountExt){
				throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
			}
			if(personalAccountExt.getDeleted() == 1){
				throw new BaseException(SourceErrorType.SERVICE); // todo 修改类型 该用户已经设置逻辑删除
			}
			// id不为空说明是修改个人账号，将原本数据逻辑删除，然后插入新数据
			// 旧数据不能覆盖，业务需要查看账户变更记录，接口：/toClient/serviceProvider/getAccountChangeRecords
			LambdaUpdateWrapper<PersonalAccountExt> updateWrapper = new LambdaUpdateWrapper<>();
			updateWrapper.eq(PersonalAccountExt::getId, personalAccountId)
					.set(PersonalAccountExt::getUpdateTime, DateTimeUtil.getUTCDate())
					.set(PersonalAccountExt::getDeleted, 1);
			update(updateWrapper);
		}
		// 转换类型，填充数据
		PersonalAccountExt personalAccountExt = convert2Po(personalAccountExtDTO);
		Date nowDate = DateTimeUtil.getUTCDate();
		Long newPersonalAccountId = snowflakeId();
		personalAccountExt.setId(newPersonalAccountId);
		personalAccountExt.setUpdateTime(nowDate);
		personalAccountExt.setCreateTime(nowDate);
		// 插入数据账号信息扩展个人账号client_personal_account_ext
		int i = personalAccountExtMapper.insert(personalAccountExt);
		// 插入失败抛出异常
		if (i <= 0){
			throw new BaseException(SourceErrorType.SERVICE); // todo 修改错误类型
		}
		// 插入数据个人金融账号表（银行卡、支付宝）client_persional_financial_account
		List<PersionalFinancialAccountDTO> financialDTOList = personalAccountExtDTO.getFinancialAccountDTOList();
		if(financialDTOList.isEmpty()){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		for (PersionalFinancialAccountDTO financialDTO : financialDTOList) {
			// 校验个人资金账号client_persional_financial_account
			validFinancial(financialDTO, personalAccountExtDTO.getReceiver(), personalAccountExtDTO.getIdcardNumber());
			if (null != financialDTO.getId()){
				// 将原本的数据逻辑删除
				LambdaUpdateWrapper<PersionalFinancialAccount> updateFinancial = new LambdaUpdateWrapper<>();
				updateFinancial.eq(PersionalFinancialAccount::getId, financialDTO.getId())
						.set(PersionalFinancialAccount::getUpdateTime, DateTimeUtil.getUTCDate())
						.set(PersionalFinancialAccount::getDeleted, 1);
				boolean update = iPersionalFinancialAccountService.update(updateFinancial);
				if (!update){
					throw new BaseException(SourceErrorType.SERVICE); // todo 修改错误类型
				}
			}
			// 设置个人账号id
			financialDTO.setPersionalAccountId(newPersonalAccountId.toString());
			// 插入新的数据
			int insert = iPersionalFinancialAccountService.insert(financialDTO);
			if (insert <= 0){
				throw new BaseException(SourceErrorType.SERVICE); // todo 修改错误类型
			}
		}
		return i;
	}

	public List<AccountChangeRecordsVO> getAccountChangeRecords(AccountChangeRecordsDTO accountChangeRecordsDTO){
		List<AccountChangeRecordsVO> accountChangeRecordsVOS = personalAccountExtMapper.getAccountChangeRecords(accountChangeRecordsDTO);
		// 设置类型为个人账号
		for (AccountChangeRecordsVO vo : accountChangeRecordsVOS) {
			vo.setType(2);
			vo.setCreateTime(DateUtil.format(DateUtil.parseDateTime(vo.getCreateTime()), "yyyy-MM-dd HH:mm:ss"));
		}
		return accountChangeRecordsVOS;
	}

	@Override
	public Long getAccountChangeRecordsCount(AccountChangeRecordsDTO accountChangeRecordsDTO) {
		return personalAccountExtMapper.getAccountChangeRecordsCount(accountChangeRecordsDTO);
	}

	/**
	 * 账号信息扩展个人账号client_personal_account_ext校验数据
	 * @param personalAccountExtDTO
	 */
	private void validPersonalAccount(PersonalAccountExtDTO personalAccountExtDTO){
		// 收款人最多50个字符
		String receiver = personalAccountExtDTO.getReceiver();
		if(receiver.length() > 50){
			throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
		}
		// 身份证号校验
		String idcardNumber = personalAccountExtDTO.getIdcardNumber();
		if(!IdcardUtil.isValidCard(idcardNumber)){
			throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
		}
		// 短信验证3件套
		String uuid = personalAccountExtDTO.getUuid();
		String phone = personalAccountExtDTO.getPhone();
		String verificationCode = personalAccountExtDTO.getVerificationCode();
		//校验手机短信验证码
		smsVerify(uuid, phone, verificationCode);
	}

	/**
	 * 校验个人资金账号client_persional_financial_account
	 * @param accountDTO
	 */
	private void validFinancial(PersionalFinancialAccountDTO accountDTO, String receiver, String idcardNumber){
		// 非空校验
		Assert.notNull(accountDTO.getPersionalAccountId(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(accountDTO.getType(),DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(accountDTO.getAccountNumber(),DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(accountDTO.getIsDefaultPayment(),DetailedErrorType.PARAM_IS_NULL);
		// 账号信息（银行卡号，支付宝账号，微信账号）
		String accountNumber = accountDTO.getAccountNumber();
		// 类型，1为银行卡，2为支付宝，3为微信（暂不实现）
		Integer type = accountDTO.getType();
		switch (type) {
			case 1:
				// 银行卡三要素校验
				if (enableBankCardThreeEleVerify) {
					YunZhangHuBankcardVerifyDTO bankcardVerifyDTO = new YunZhangHuBankcardVerifyDTO();
					bankcardVerifyDTO.setCardNo(accountNumber);
					bankcardVerifyDTO.setRealName(receiver);
					bankcardVerifyDTO.setIdCard(idcardNumber);
					yunZhangHuWithdrawImpl.threeFactorCheck(bankcardVerifyDTO);
				}
				break;
			case 2:
				// 校验accountNumber是否是手机号或邮箱
				if (!PhoneNumberUtil.checkPhone(accountNumber) && !ValidatorUtils.isEmail(accountNumber)) {
					throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
				}
				break;
			case 3:
				// 微信暂不实现
				break;
			default:
				throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
		}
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
