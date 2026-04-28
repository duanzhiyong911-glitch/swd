/**
 * 
 */
package com.swd.ljdw.user.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.convertor.UserPreferenceConvertor;
import com.swd.ljdw.user.entity.dto.FeedBackConfigDto;
import com.swd.ljdw.user.entity.dto.mq.EmailPushDto;
import com.swd.ljdw.user.entity.dto.req.UserPreferenceAddBatchReqDto;
import com.swd.ljdw.user.entity.dto.req.UserPreferenceAddReqDto;
import com.swd.ljdw.user.entity.pojo.Userperfence;
import com.swd.ljdw.user.mapper.core.UserPerfenceDao;
import com.swd.ljdw.user.service.UserPerfenceService;
import com.swd.ljdw.user.service.mq.MQProducer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 *  @author gsb
 *
 * @date 2020年4月8日  
 */
@Slf4j
@Service("userPerfenceService")
public class UserPerfenceServiceImpl implements UserPerfenceService {
	
	@Autowired
	UserPerfenceDao userPerfenceDao;

	@Autowired
	private MQProducer mqProducer;

	@Override
	public void add(Userperfence perfence) {
         try {
			 userPerfenceDao.insert(perfence);
		 } catch (DuplicateKeyException e){
			 log.warn("userPerfenceService add warn perfence:{}", JSON.toJSONString(perfence), e);
			 throw new BaseException(ErrorTranslateCode.FEED_BACK_EXIT_ERRROR);
		 } catch (Exception e){
			 log.error("userPerfenceService add error perfence:{}", JSON.toJSONString(perfence), e);
			 throw new BaseException(ErrorTranslateCode.FEED_BACK_INSERT_ERRROR);
		 }
	}

	@Override
	public void update(Long fkId, Integer fkIdType, Long perfenceId,String perfenceString) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("fkId", fkId);
		map.put("fkIdType", fkIdType);
		map.put("perfenceId", perfenceId);
		map.put("perfenceString", perfenceString);
		userPerfenceDao.update(map);
       
	}

	@Override
	public void del(Long fkId, Integer fkIdType, Long perfenceId) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("fkId", fkId);
		map.put("fkIdType", fkIdType);
		map.put("perfenceId", perfenceId);
        userPerfenceDao.del(map);
	}

	@Override
	public Userperfence queryByUserIdAndPerfenceId(Long fkId, Integer fkIdType, Long perfenceId) {
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("fkId", fkId);
		map.put("fkIdType", fkIdType);
		map.put("perfenceId", perfenceId);
		return userPerfenceDao.queryByUserIdAndPerfenId(map);
	}

    @Override
	@Transactional(rollbackFor = Exception.class)
    public void addOrUpdateBatch(TokenUser user, UserPreferenceAddBatchReqDto userPreferenceAddBatchReqDto) {
		for (UserPreferenceAddReqDto userPreferenceAddReqDto : userPreferenceAddBatchReqDto.getUserPreferenceList()) {
			addOrUpdate(user, userPreferenceAddReqDto);
		}
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void addOrUpdate(TokenUser user, UserPreferenceAddReqDto userPreferenceAddReqDto) {
		if (Objects.isNull(userPreferenceAddReqDto.getFkId())) {
			userPreferenceAddReqDto.setFkId(user.getUserId());
		}
		userPreferenceAddReqDto.setFkIdType(FkIdType.fromUserType(user.getUserType()));
		Userperfence userperfence = UserPreferenceConvertor.INSTANCE.formUserPreferenceAddReqDto(userPreferenceAddReqDto);
		userPerfenceDao.replace(userperfence);
	}
    
    @Override
    public List<Userperfence> getByUserId(Long fkId, Integer fkIdType) {
		return userPerfenceDao.getByUserId(fkId, fkIdType);
    }

	@Override
	public boolean sendEmailByPerfence(TokenUser user, String title, String context) {
		Userperfence userperfence = this.queryByUserIdAndPerfenceId(user.getUserId(), FkIdType.fromUserType(user.getUserType()),UserPerfenceConstant.FEEDBACK_EMAIL);
		if(ObjectUtil.isEmpty(userperfence)){
			return true;
		}
		String perfenceString = userperfence.getPerfenceString();
		if(CharSequenceUtil.isEmpty(perfenceString)){
			return true;
		}
		FeedBackConfigDto feedBackConfigDto = JSON.parseObject(perfenceString, FeedBackConfigDto.class);
		sendEmail(title, context, feedBackConfigDto);
		return true;
	}

	@Override
	public void addFeedbackConfig(Boolean open, String emails){
		TokenUser user= UserContextHolder.getCurrentUser().get();
		emails = StringUtils.isEmpty(emails) ? "" : emails;
		if (open == null){
			open = false;
		}
		// 增加邮箱格式校验
		if (open) {
			if (emails.isEmpty()){
				throw new BaseException(ErrorTranslateCode.EMAIL_NULL);
			}
			String[] emailArray = emails.split(UserConstant.EMAIL_SPLIT);
			for (String email : emailArray) {
				boolean isEmail = ValidatorUtils.isEmail(email);
				if (!isEmail) {
					throw new BaseException(ErrorTranslateCode.EMAIL_INCORRECT);
				}
			}
		}
		FeedBackConfigDto dto = new FeedBackConfigDto();
		dto.setOpen(open);
		dto.setEmails(emails);
		String str = JSON.toJSONString(dto);
		Userperfence p = this.queryByUserIdAndPerfenceId(user.getUserId(), FkIdType.fromUserType(user.getUserType()), UserPerfenceConstant.FEEDBACK_EMAIL);
		if (p != null) {
			this.update(user.getUserId(),FkIdType.fromUserType(user.getUserType()), UserPerfenceConstant.FEEDBACK_EMAIL,str);
		}else {
			Userperfence userperfence = new Userperfence();
			userperfence.setFkId(user.getUserId());
			userperfence.setFkIdType(FkIdType.fromUserType(user.getUserType()));
			userperfence.setUserName(user.getUserName());
			userperfence.setPerfenceId(UserPerfenceConstant.FEEDBACK_EMAIL);
			userperfence.setPerfenceString(str);
			this.add(userperfence);
		}
	}

	@Override
	public String getUserMileagePerfence(Long fkId, Integer fkIdType) {
		Userperfence userperfence = queryByUserIdAndPerfenceId(fkId, fkIdType, Preference.Mileage.ID);
		if (Objects.isNull(userperfence)) {
			return Preference.Mileage.KM;
		}
		// 获取单位 0.公里 1.英里
		if (Preference.Mileage.KM.equals(userperfence.getPerfenceString())) {
			return MileageConstant.KILOMETRE;
		} else {
			return MileageConstant.MILE;
		}
	}

	private void sendEmail(String title, String context, FeedBackConfigDto feedBackConfigDto){
		// String fromAlias = "www.Neomtracker.app";
		if(feedBackConfigDto.isOpen()){
			String emails = feedBackConfigDto.getEmails();
			String[] split = emails.split(UserConstant.EMAIL_SPLIT);
			for (String s : split) {
				if(CharSequenceUtil.isNotEmpty(s)){
					EmailPushDto emailPushDto = new EmailPushDto(title, context, feedBackConfigDto.getEmails(), EmailChannelConstant.COMMON);
					mqProducer.send(RocketMQConstant.TOPIC_EMAIL_PUSH, JSON.toJSONString(emailPushDto));
				}
			}
		}
	}
    
}
