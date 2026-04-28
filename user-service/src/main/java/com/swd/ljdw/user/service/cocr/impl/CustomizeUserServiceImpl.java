package com.swd.ljdw.user.service.cocr.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.CommonUtil;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JwtUtil;
import com.swd.ljdw.user.config.CustomizedConfig;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.controller.UserController;
import com.swd.ljdw.user.entity.po.SaasUser;
import com.swd.ljdw.user.entity.po.UserRole;
import com.swd.ljdw.user.entity.pojo.business.EmailUser;
import com.swd.ljdw.user.entity.pojo.cocr.*;
import com.swd.ljdw.user.entity.vo.AccountEmailVo;
import com.swd.ljdw.user.mapper.cocr.CustomizeUserMapper;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.SaasUserService;
import com.swd.ljdw.user.service.UserRoleService;
import com.swd.ljdw.user.service.cocr.CustomizeUserService;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.JacksonUtils;
import com.swd.ljdw.user.util.MD5PasswordUtil;
import com.swd.ljdw.user.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * CustomizeUserServiceImpl : 定制用户表 服务接口实现
 * <p>
 * ps：代码生成器默认使用实例类，根据实际需要修改成dto或者其他：CustomizeUserDTO customizeUserDTO
 *
 * @author : icxx
 * @since 2023-08-22
 * @version 1.0
 */
@Slf4j
@Service
public class CustomizeUserServiceImpl extends ServiceImpl<CustomizeUserMapper, CustomizeUser> implements CustomizeUserService {
	@Autowired
	private CustomizeUserMapper customizeUserMapper;

	@Autowired
	private RedisService redisService;

	@Autowired
	private UserController userController;

	@Autowired
	private UserRoleService userRoleService;

	@Autowired
	private SaasUserService saasUserService;

	@Autowired
	private CustomizedConfig customizedConfig;

	@Autowired
	private MQProducer mqProducer;

	/**
	* 雪花算法
	*
	* @return the string
	*/
	private  Long snowflakeId(){
		return IdUtil.getSnowflake(0L, 0L).nextId();
	}

	@Override
	public EmailUser sendEmailCode(SendEmailDTO sendEmailDTO) {
		String email = sendEmailDTO.getEmail();
		String uuid = sendEmailDTO.getUuid();
		// 校验邮箱格式
		if (!Validator.isEmail(email)){
			throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
		}
		// 60s内只能发送一次邮箱验证码
		String emailLimit=redisService.get(RedisConstant.REDIS_EMAIL_LIMIT+email);
		if(!StrUtil.isBlankIfStr(emailLimit)){
			throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
		}
		// 添加60s限制到redis缓存
		redisService.add( RedisConstant.REDIS_EMAIL_LIMIT+email, email, 60);
		// 生成验证码
		String captcha = RandomUtil.randomNumbers(6);
		// 生成redis缓存key
		String emailUuidKey = RedisUtil.getEmailUuidKey(email, uuid);
		// 邮箱验证码有效期 30分钟
		redisService.add(emailUuidKey, captcha, RedisConstant.REDIS_EXPIRE_30_MIN);
		// 设置EmailUser
		EmailUser emailUser = new EmailUser();
		emailUser.setCode(captcha);
		emailUser.setLang(LangConstant.English);
		emailUser.setEmail(email);
		emailUser.setName(email);
		emailUser.setUserName(email);
		//发送邮箱验证码
		mqProducer.sendDataToAppPushMsgQueue(RocketMQConstant.TOPIC_EMAIL_PUSH_CAPTCHA + ":" + RocketMQConstant.TAG_EMAIL_PUSH_CAPTCHA_ELHALCON, JSON.toJSONString(emailUser));
		return emailUser;
	}

	@Override
	public CustomizeUser selectById(Long userId) {
		CustomizeUser customizeUser = customizeUserMapper.select(userId);
		if (ObjectUtil.isNotEmpty(customizeUser)) {
			return customizeUser;
		}
		return null;
	}

	@Override
	public CustomizeUser selectOne(CustomizeUser customizeUser) {
		QueryWrapper<CustomizeUser> queryWrapper = new QueryWrapper<>();
		queryWrapper.setEntity(customizeUser);
		CustomizeUser customizeUserDo = customizeUserMapper.selectOne(queryWrapper);
		if (ObjectUtil.isNotEmpty(customizeUserDo)) {
			return customizeUserDo;
		}
		return null;
	}

	@Override
	public CustomizeUser getByEmail(String email) {
		// 根据邮箱查询 customize_user
		LambdaQueryWrapper<CustomizeUser> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(CustomizeUser::getUserName, email)
				.eq(CustomizeUser::getDeleted, YesOrNoConstant.NO);
		return customizeUserMapper.selectOne(queryWrapper);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public CustomizeUserDTO register(CustomizeUserRegisterDTO customizeUserRegisterDTO) {
		String email = customizeUserRegisterDTO.getEmail();
		String uuid = customizeUserRegisterDTO.getUuid();
		String password = customizeUserRegisterDTO.getPassword();
		String verificationCode = customizeUserRegisterDTO.getVerificationCode();
		// 校验邮箱格式
		if (!Validator.isEmail(email)){
			throw new BaseException(ErrorTranslateCode.EMAIL_INCORRECT);
		}
		// 验证码校验
		checkVerificationCode(uuid, email, verificationCode);
		// 根据邮箱查询 customize_user 是否已经有数据
		CustomizeUser customizeUser = getByEmail(email);
		if (ObjectUtil.isNotEmpty(customizeUser)) {
			throw new BaseException(ErrorTranslateCode.EMAIL_ALREADY_REGISTERED);
		}
		// 构建数据插入 customize_user 表
		customizeUser = insert(email, password);
		// 赋予权限
		UserRole userRole = new UserRole();
		userRole.setId(SnowFlakeComponent.getInstance().nextId());
		userRole.setUserId(customizeUser.getUserId());
		userRole.setRoleId(RoleConstant.Role.TOB_EMAIL_LOGIN_USERS.getRoleId());
		userRoleService.insert(userRole);
		return BeanUtil.copyProperties(customizeUser, CustomizeUserDTO.class);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public SaasUser login(CustomizeUserLoginDTO customizeUserLoginDTO, HttpServletRequest request) {
		String name = customizeUserLoginDTO.getName();
		String password = customizeUserLoginDTO.getPassword();
		Integer timeZoneSecond = customizeUserLoginDTO.getTimeZoneSecond();
		String lang = customizeUserLoginDTO.getLang();
		String clientType = CommonUtil.getHeader(request, CommonUtil.CLIENT_TYPE);
		/** 时区秒数,相对于UTC时间 */
		if (timeZoneSecond == null) {
			timeZoneSecond = 8 * 3600;
		}
		/** 语言，默认简体中文 */
		if (lang == null) {
			lang = "cn";
		}
		// 根据用户名查询 customize_user表判断用户是否是邮箱注册用户
		CustomizeUser customizeUser = getByEmail(name);
		if(ObjectUtil.isNotEmpty(customizeUser)){
			// 校验密码是否一致
			if (ObjectUtil.notEqual(MD5PasswordUtil.MD5(password), customizeUser.getPassword())) {
				throw new BaseException(ErrorTranslateCode.INCORRECT_ACCOUNT_OR_PASSWORD);
			}
			// 增加用户是否停用判断
			if (YesOrNoConstant.NO.equals(customizeUser.getAvailable())) {
				throw new BaseException(DetailedErrorType.USER_DISABLE);
			}
			// 更新时区和语言
			customizeUser.setTimeZoneSecond(timeZoneSecond);
			customizeUser.setLang(LangConstant.getLanCode(lang));
			this.updateTimeAndLang(customizeUser);
			log.info("[" + name + "]登陆成功");
			SaasUser saasUser = com.swd.ljdw.user.util.BeanUtil.copyToEntity(customizeUser, SaasUser.class);
			saasUser.setPassword(null);
			saasUser.setTimeZone(timeZoneSecond);
			saasUser.setLang(lang);
			saasUser.setNickName(customizeUser.getName());
			saasUser.setPhone(customizeUser.getLinkPhone());
			saasUser.setImageUrl(customizeUser.getImageURL());
			saasUser.setEntId(customizedConfig.getEntId());
			saasUser.setDeptId(null);
			saasUser.setBuzType(UserConstant.USER_BUZ_TOB);
			saasUser.setRoleId(RoleConstant.Role.TOB_EMAIL_LOGIN_USERS.getRoleId());
			saasUser.setRootEntEmployee(Boolean.FALSE);
			saasUser.setClientType(ClientTypeConstant.getClientType(clientType));
			saasUser.setObjectType(ObjectTypeEnum.PERSONAL.getType());
			String jwtToken = JwtUtil.createJWT(JacksonUtils.getBeanToJson(saasUser));
			saasUser.setToken(jwtToken);
			String mapStatus = redisService.get(RedisConstant.MAP_STATUS);
			saasUser.setMapStatus(mapStatus != null ? mapStatus : MapConstant.MAPSTATUS_YES);
			// 删除定位监控列表缓存
			saasUserService.delTheLocationWatchlistCache(saasUser);
			return saasUser;
		}
		return userController.login(name, password, timeZoneSecond, lang, request).getData();
	}

	@Override
	public AccountEmailVo findAccount(String userNameOrImei) {
		// 根据用户名查询 customize_user表判断用户是否是邮箱注册用户
		CustomizeUser customizeUser = getByEmail(userNameOrImei);
		if (ObjectUtil.isNotEmpty(customizeUser)) {
			AccountEmailVo accountEmailVo = new AccountEmailVo();
			accountEmailVo.setUserNameOrImei(userNameOrImei);
			accountEmailVo.setEntEmail(userNameOrImei);
			accountEmailVo.setEntEmailSensitive(userNameOrImei.replace(userNameOrImei.substring(2, 5), "****"));
			return accountEmailVo;
		} else {
			return userController.findAccount2(userNameOrImei).getData();
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void resetPwdByEmail(CustomizeUserRegisterDTO customizeUserRegisterDTO) {
		String email = customizeUserRegisterDTO.getEmail();
		String uuid = customizeUserRegisterDTO.getUuid();
		String password = customizeUserRegisterDTO.getPassword();
		String verificationCode = customizeUserRegisterDTO.getVerificationCode();
		// 验证码校验
		checkVerificationCode(uuid, email, verificationCode);
		// 根据用户名查询 customize_user表判断用户是否是邮箱注册用户
		CustomizeUser customizeUser = getByEmail(email);
		if(ObjectUtil.isNotEmpty(customizeUser)) {
			// 更新密码
			customizeUser.setPassword(MD5PasswordUtil.MD5(password));
			update(customizeUser);
		}else {
			userController.resetPwdByEmail(uuid, verificationCode, email, password);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int updateTimeAndLang(CustomizeUser customizeUser) {
		LambdaUpdateWrapper<CustomizeUser> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(CustomizeUser::getUserName, customizeUser.getUserName())
						.eq(CustomizeUser::getDeleted, YesOrNoConstant.NO);
		return customizeUserMapper.update(customizeUser, updateWrapper);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public CustomizeUser insert(String email, String password) {
		CustomizeUser customizeUser = new CustomizeUser();
		Date nowDate = DateTimeUtil.getUTCDate();
		customizeUser.setUserId(snowflakeId());
		customizeUser.setUserType(UserConstant.ACCOUNT_CUSTOMIZED_USER);
		customizeUser.setUserName(email);
		customizeUser.setPassword(MD5PasswordUtil.MD5(password));
		customizeUser.setName(email);
		customizeUser.setEmail(email);
		customizeUser.setAvailable(YesOrNoConstant.YES);
		customizeUser.setUpdateTime(nowDate);
		customizeUser.setCreateTime(nowDate);
		int insert = customizeUserMapper.insert(customizeUser);
		if (insert <= 0){
			throw new BaseException(SourceErrorType.SERVICE);
		}
		return customizeUser;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public int update(CustomizeUser customizeUser) {
		if (ObjectUtil.isEmpty(customizeUser)) {
			return -1;
		}
		LambdaUpdateWrapper<CustomizeUser> updateWrapper = new LambdaUpdateWrapper<>();
		updateWrapper.eq(CustomizeUser::getUserId,customizeUser.getUserId());
	    customizeUser.setUpdateTime(DateTimeUtil.getUTCDate());
		return customizeUserMapper.update(customizeUser, updateWrapper);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<CustomizeUser> customizeUserList) {
		if (CollUtil.isNotEmpty(customizeUserList)) {
			Date nowDate = DateTimeUtil.getUTCDate();
			for (CustomizeUser customizeUser : customizeUserList) {
				customizeUser.setUserId(snowflakeId());
				customizeUser.setCreateTime(nowDate);
				customizeUser.setUpdateTime(nowDate);
			}
			saveBatch(customizeUserList);
		}
	}

	@Override
	public List<CustomizeUser> getByEmailList(List<String> emailList) {
		if (CollUtil.isEmpty(emailList)) {
			return new ArrayList<>();
		}
		return customizeUserMapper.getByEmailList(emailList);
	}

	/**
	 * 校验邮箱验证码
	 * @param uuid
	 * @param email
	 * @param verificationCode
	 */
	public void checkVerificationCode(String uuid, String email, String verificationCode) {
		// 生成redis缓存key
		String emailUuidKey = RedisUtil.getEmailUuidKey(email, uuid);
		String cacheVerificationCode = redisService.get(emailUuidKey);
		// 缓存验证码保存30分钟，查不到返回验证码失效
		if (StrUtil.isBlankIfStr(cacheVerificationCode)) {
			throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
		}
		// 入参验证码与缓存验证码不同
		if (!CharSequenceUtil.equals(cacheVerificationCode, verificationCode)) {
			throw new BaseException(DetailedErrorType.VERIFIED_CODE_ERROR);
		}
	}

}
