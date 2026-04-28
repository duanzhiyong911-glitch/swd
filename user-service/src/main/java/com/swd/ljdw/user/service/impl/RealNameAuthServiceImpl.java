package com.swd.ljdw.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.CreditCodeUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.IdcardUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.constant.RealNameAuthConstant;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuth;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuthDTO;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuthPhoneDTO;
import com.swd.ljdw.user.entity.pojo.profit.RealNameAuthVO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.RealNameAuthMapper;
import com.swd.ljdw.user.oss.AliOSSUtil;
import com.swd.ljdw.user.service.IPresionalAuthAuditService;
import com.swd.ljdw.user.service.IRealNameAuthService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.util.PhoneNumberUtil;
import com.swd.ljdw.user.util.RedisUtil;
import com.swd.ljdw.user.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * RealNameAuthServiceImpl : 实名认证表 服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：RealNameAuthDTO realNameAuthDTO
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RealNameAuthServiceImpl extends ServiceImpl<RealNameAuthMapper,RealNameAuth> implements IRealNameAuthService {

	@Value("${yzh.enableSmsVerify}")
	private Boolean enableSmsVerify;

	@Autowired
	private RedisService redisService;

	@Autowired
	private IPresionalAuthAuditService iPresionalAuthAuditService;

	/**
	 * mapper接口
	 */
	private final RealNameAuthMapper realNameAuthMapper;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	@Override
	public RealNameAuth convert2Po(RealNameAuthDTO realNameAuthDTO){
		if(ObjectUtil.isEmpty(realNameAuthDTO)){
			return null;
		}
		//拷贝属性
		RealNameAuth po = BeanUtil.copyProperties(realNameAuthDTO,RealNameAuth.class);
		po.setPhoneNumber(realNameAuthDTO.getPhone());
		//todo 展示字段需要自行转换
		return po;
	}

	@Override
	public List<RealNameAuth> convert2PoList(List<RealNameAuthDTO> realNameAuthDTOList){
		if(CollUtil.isEmpty(realNameAuthDTOList)){
			return Collections.emptyList();
		}
		List<RealNameAuth> results = new ArrayList<>();
		realNameAuthDTOList.forEach(e-> {
			RealNameAuth po = convert2Po(e);
			po.setPhoneNumber(e.getPhone());
			if(ObjectUtil.isNotNull(po)){
				results.add(po);
			}
		});

		return results;
	}

	@Override
	public RealNameAuthDTO convert2DTO(RealNameAuth realNameAuth){
		if(ObjectUtil.isEmpty(realNameAuth)){
			return null;
		}
		//拷贝属性
		RealNameAuthDTO dto = BeanUtil.copyProperties(realNameAuth,RealNameAuthDTO.class);
		dto.setPhone(realNameAuth.getPhoneNumber());
		return dto;
	}

	@Override
	public List<RealNameAuthDTO> convert2DTOList(List<RealNameAuth> realNameAuthList){
		if(CollUtil.isEmpty(realNameAuthList)){
			return Collections.emptyList();
		}
		List<RealNameAuthDTO> results = new ArrayList<>();
		realNameAuthList.forEach(e-> {
			RealNameAuthDTO dto = convert2DTO(e);
			dto.setPhone(e.getPhoneNumber());
			if(ObjectUtil.isNotNull(dto)){
				results.add(dto);
			}
		});

		return results;
	}
	
	@Override
	public RealNameAuth selectById(String id) {
		RealNameAuth realNameAuth = realNameAuthMapper.selectById(id);
		if (ObjectUtil.isNotEmpty(realNameAuth)) {
			return realNameAuth;
		}
		return null;
	}
	
	@Override
	public RealNameAuth selectOne(RealNameAuth realNameAuth) {
		QueryWrapper<RealNameAuth> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(realNameAuth);
		RealNameAuth realNameAuthDo = realNameAuthMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(realNameAuthDo)) {
			return realNameAuthDo;
		}
		return null;
	}

	@Override
	public List<RealNameAuth> listByServiceProviderId(Long serviceProviderId) {
		ArrayList<RealNameAuth> result = new ArrayList<>();
		LambdaQueryWrapper<RealNameAuth> queryPerson = new LambdaQueryWrapper<>();
		queryPerson.eq(RealNameAuth::getServiceProviderId, serviceProviderId)
				.eq(RealNameAuth::getType, RealNameAuthConstant.PERSONAL_REAL_NAME)
				.eq(RealNameAuth::getDeleted, 0)
				.orderByDesc(RealNameAuth::getCreateTime)
				.last("LIMIT 1");
		RealNameAuth person = realNameAuthMapper.selectOne(queryPerson);
		if (null !=  person){
			result.add(person);
		}
		LambdaQueryWrapper<RealNameAuth> queryEnterprise = new LambdaQueryWrapper<>();
		queryEnterprise.eq(RealNameAuth::getServiceProviderId, serviceProviderId)
				.eq(RealNameAuth::getType, RealNameAuthConstant.BUSINESS_REAL_NAME)
				.eq(RealNameAuth::getDeleted, 0)
				.orderByDesc(RealNameAuth::getCreateTime);
		RealNameAuth enterprise = realNameAuthMapper.selectOne(queryEnterprise);
		if (null != enterprise){
			result.add(enterprise);
		}
		return result;
	}

	@Override
	public RealNameAuth getByServiceProviderIdAndType(Long serviceProviderId, Integer type) {
		LambdaQueryWrapper<RealNameAuth> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(RealNameAuth::getServiceProviderId, serviceProviderId)
				.eq(RealNameAuth::getType, type)
				.eq(RealNameAuth::getDeleted, 0)
				.orderByDesc(RealNameAuth::getCreateTime)
				.last("limit 1");
		return realNameAuthMapper.selectOne(queryWrapper);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public RealNameAuthVO insert(RealNameAuthDTO realNameAuthDTO) {
		String uuid = realNameAuthDTO.getUuid();
		String phone = realNameAuthDTO.getPhone();
		String verificationCode = realNameAuthDTO.getVerificationCode();
		Integer type = realNameAuthDTO.getType();
		// 统一社会信用代码格式不正确
		if (RealNameAuthConstant.BUSINESS_REAL_NAME.equals(type)
				&& !CreditCodeUtil.isCreditCode(realNameAuthDTO.getCreditCode())) {
			throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
		}
		// 身份证号码格式不正确
		if (!IdcardUtil.isValidCard(realNameAuthDTO.getIdcardNumber())) {
			throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
		}
		// 手机号码不合法
		if (!PhoneNumberUtil.checkPhoneNumber(realNameAuthDTO.getPhone())) {
			throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
		}
		//校验手机短信验证码
		smsVerify(uuid, phone, verificationCode);
		// 入参获取营业执照、身份证正反面图片路径
		String businessLicenseUrl = realNameAuthDTO.getBusinessLicenseUrl();
		String idcardFrontUrl = realNameAuthDTO.getIdcardFrontUrl();
		String idcardBackUrl = realNameAuthDTO.getIdcardBackUrl();
		// 检查图片是否存在阿里云
		checkImage(businessLicenseUrl);
		checkImage(idcardFrontUrl);
		checkImage(idcardBackUrl);
		// 判断数据库是否已经有该实名信息
		RealNameAuth data = getByServiceProviderIdAndType(realNameAuthDTO.getServiceProviderId(), type);
		if (data != null){
			if (RealNameAuthConstant.BUSINESS_REAL_NAME.equals(data.getType())){
				// 数据是企业实名
				throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
			}
			if (RealNameAuthConstant.PERSONAL_REAL_NAME.equals(data.getType())){
				// 数据是个人实名
				Integer status = data.getStatus();
				// 认证中
				if (RealNameAuthConstant.AUTHING.equals(status)){
					throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
				}
				// 已认证
				if (RealNameAuthConstant.ALREADY_AUTH.equals(status)){
					throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
				}
			}
		}
		// 插入到实名认证表client_real_name_auth
		RealNameAuth realNameAuth = convert2Po(realNameAuthDTO);
		Date nowDate = DateTimeUtil.getUTCDate();
		realNameAuth.setId(snowflakeId());
		realNameAuth.setBusinessLicenseUrl(businessLicenseUrl);
		realNameAuth.setIdcardFrontUrl(idcardFrontUrl);
		realNameAuth.setIdcardBackUrl(idcardBackUrl);
		realNameAuth.setType(type);
		if (RealNameAuthConstant.PERSONAL_REAL_NAME.equals(type)){
			// 如果是个人实名还需要插入到审核表 client_presional_auth_audit
			iPresionalAuthAuditService.insert(realNameAuthDTO);
			realNameAuth.setStatus(RealNameAuthConstant.AUTHING);
		}else {
			realNameAuth.setStatus(RealNameAuthConstant.ALREADY_AUTH);
		}
		realNameAuth.setUpdateTime(nowDate);
		realNameAuth.setCreateTime(nowDate);
		realNameAuthMapper.insert(realNameAuth);
		// 转换类型返回前端
		return BeanUtil.copyProperties(realNameAuth, RealNameAuthVO.class);
	}


	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(RealNameAuthPhoneDTO realNameAuthPhoneDTO) {
		Long id = realNameAuthPhoneDTO.getId();
		String uuid = realNameAuthPhoneDTO.getUuid();
		String newUuid = realNameAuthPhoneDTO.getNewUuid();
		String phone = realNameAuthPhoneDTO.getPhone();
		String verificationCode = realNameAuthPhoneDTO.getVerificationCode();
		String newPhone = realNameAuthPhoneDTO.getNewPhone();
		String newVerificationCode = realNameAuthPhoneDTO.getNewVerificationCode();
		// 新手机号码不合法
		if (!PhoneNumberUtil.checkPhoneNumber(newPhone)) {
			throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
		}
		// 新旧手机号不能相同
		if (phone.equals(newPhone)){
			throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
		}
		//校验旧手机短信验证码
		smsVerify(uuid, phone, verificationCode);
		//校验新手机短信验证码
		smsVerify(newUuid, newPhone, newVerificationCode);
		// 更新到实名认证表client_real_name_auth
		RealNameAuth realNameAuth = new RealNameAuth();
		realNameAuth.setId(id);
		realNameAuth.setPhoneNumber(newPhone);
		LambdaUpdateWrapper<RealNameAuth> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(RealNameAuth::getId,realNameAuth.getId());
	    realNameAuth.setUpdateTime(DateTimeUtil.getUTCDate());
		return realNameAuthMapper.update(realNameAuth, updateWrapper);
	}

	@Override
	public int updateAfterAudit(Long serviceProviderId, Integer auditResult) {
		RealNameAuth realNameAuth = getByServiceProviderIdAndType(serviceProviderId, RealNameAuthConstant.PERSONAL_REAL_NAME);
		// 审核同意
		if (RealNameAuthConstant.AUDIT_AGREE.equals(auditResult)){
			realNameAuth.setStatus(RealNameAuthConstant.ALREADY_AUTH);
		}else {
			// 审核不同意
			realNameAuth.setStatus(RealNameAuthConstant.AUTH_FAIL);
		}
		realNameAuth.setUpdateTime(DateTimeUtil.getUTCDate());
		LambdaUpdateWrapper<RealNameAuth> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(RealNameAuth::getServiceProviderId, realNameAuth.getServiceProviderId())
				.eq(RealNameAuth::getType, RealNameAuthConstant.PERSONAL_REAL_NAME)
				.eq(RealNameAuth::getDeleted, 0);
		return realNameAuthMapper.update(realNameAuth, updateWrapper);
	}

	@Override
	public List<RealNameAuth> listAuthedByServiceProviderIds(List<Long> serviceIds){
		LambdaQueryWrapper<RealNameAuth> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.in(RealNameAuth::getServiceProviderId,serviceIds)
				.eq(RealNameAuth::getStatus, RealNameAuthConstant.ALREADY_AUTH)
				.eq(RealNameAuth::getDeleted, 0);
		return realNameAuthMapper.selectList(queryWrapper);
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

	/**
	 * 判断图片是否存在阿里云
	 */
	public void checkImage(String imagePath){
		if (CharSequenceUtil.isNotBlank(imagePath) ){
			// 根据图片路径查询阿里云OSS判断图片是否存在
			if(!AliOSSUtil.isFileExist(imagePath)){
				// 图片不存在抛出异常：图片路径错误
				throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
			}
		}
	}

}
