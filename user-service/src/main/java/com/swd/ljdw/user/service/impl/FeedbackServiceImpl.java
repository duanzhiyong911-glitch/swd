package com.swd.ljdw.user.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.alarm.RemoteAppPushService;
import com.swd.ljdw.api.feign.general.RemoteLanguageTransService;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MsgPushParamConstant;
import com.swd.ljdw.commons.constant.MsgPushTransConstant;
import com.swd.ljdw.commons.constant.MsgPushTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.AppPush;
import com.swd.ljdw.commons.pojo.AppPushMsgDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.ShardingIdHandlerUtil;
import com.swd.ljdw.commons.util.UserPushInfoUtils;
import com.swd.ljdw.user.constant.FeedBackConstant;
import com.swd.ljdw.user.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.user.entity.pojo.Feedback;
import com.swd.ljdw.user.entity.pojo.FeedbackLog;
import com.swd.ljdw.user.entity.pojo.FeedbackReply;
import com.swd.ljdw.user.entity.pojo.UserMsgDigest;
import com.swd.ljdw.user.entity.pojo.UserPushInfo;
import com.swd.ljdw.user.entity.pojo.business.ChartDto;
import com.swd.ljdw.user.entity.pojo.vo.FeedbackVo;
import com.swd.ljdw.user.mapper.core.FeedbackDao;
import com.swd.ljdw.user.mapper.core.FeedbackReplyDao;
import com.swd.ljdw.user.service.FeedbackLogService;
import com.swd.ljdw.user.service.FeedbackService;
import com.swd.ljdw.user.service.ImageService;
import com.swd.ljdw.user.service.LanguageTransService;
import com.swd.ljdw.user.service.RedisService;
import com.swd.ljdw.user.service.UserMsgDigestService;
import com.swd.ljdw.user.service.UserPerfenceService;
import com.swd.ljdw.user.service.UserPushInfoService;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service("feedbackService")
public class FeedbackServiceImpl implements FeedbackService {

	@Autowired 
    private FeedbackDao feedbackDao;
	@Autowired 
    private ImageService imageService;
	@Autowired
	private FeedbackLogService feedbackLogService;
	@Autowired
	private FeedbackReplyDao feedbackReplyDao;
	@Autowired
	private UserMsgDigestService userMsgDigestService;
	@Autowired
	private UserPerfenceService userPerfenceService;
	@Autowired
	private LanguageTransService languageTransService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private UserPushInfoService userPushInfoService;
	@Autowired
	private MQProducer mqProducer;
	@Autowired
	private RemoteLanguageTransService remoteLanguageTransService;
	@Autowired
	private RemoteAppPushService remoteAppPushService;

	@Override
	public void insert(Feedback feedback) {
		feedbackDao.insert(feedback);
	}

	@Override
	@Transactional
	public void addFeedback(Feedback feedback,MultipartFile[] imageFiles) {
		String imageIds = "";
		if(imageFiles!=null&&imageFiles.length>0) {
			for(int i=0;i<imageFiles.length;i++) {
				MultipartFile file = imageFiles[i];
				String imageType = "image/jpg";//图片类型
				if (!file.isEmpty()) {
					imageType = "image/"+FilenameUtils.getExtension(file.getOriginalFilename());
					byte[] image = null;
					try {
						InputStream input = file.getInputStream();
						image = new byte[input.available()];
						input.read(image, 0, input.available());
					} catch (IOException e) {
						throw new RuntimeException(e);
					}
					String imageId = imageService.add(imageType, file);
					if(i==0) {
						imageIds = imageId;
					}else {
						imageIds = imageIds+";"+imageId;
					}
				}
			}
		}
		feedback.setImageIds(imageIds);
		feedbackDao.insert(feedback);
	}

	@Override
	public Feedback selectById(Integer feedbackId) {
		return feedbackDao.selectById(feedbackId);
	}

    @Override
    public List<Feedback> getList(Map<String, Object> params) {
        return feedbackDao.getList(params);
    }

	@Override
	public Integer getListCount(Map<String, Object> params) {
		return feedbackDao.getListCount(params);
	}

    @Override
    public List<ChartDto> getPlatformOverview() {
		return feedbackDao.getPlatformOverview();
    }

	@Override
	public List<ChartDto> getStateOverview() {
		return feedbackDao.getStateOverview();
	}

	@Override
	public List<ChartDto> getFeedTypeOverview() {
		return feedbackDao.getFeedTypeOverview();
	}

	@Override
	public JsonResult addFeed(Feedback feedback){
		TokenUser userToken = UserContextHolder.getCurrentUser().get();
		String lang = userToken.getLang();
		/* 校验 */
//		Assert.notNull(feedback.getPlatform(), DetailedErrorType.PARAM_IS_NULL);
		if (StringUtil.isBlank(feedback.getContent()) || StringUtil.isBlank(feedback.getTitle())) {
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
		}
		if (feedback.getPlatform() == null) {
			//默认99 为 -- 定制平台或其他
			feedback.setPlatform(99);
		}
		if (feedback.getFeedType() == null) {
			//默认 问题咨询
			feedback.setFeedType(0);
		}
		feedback.setState(FeedBackConstant.StateEnum.UN_SOLVED.getCode());
		feedback.setFeedbackTime(DateTimeUtil.getUTCNowTime());
		feedback.setFkIdType(FkIdType.fromUserType(userToken.getUserType()));
		feedback.setFkId(userToken.getUserId());
		feedback.setUserName(userToken.getUserName());
		if(feedback.getContact()==null){
			feedback.setContact("");
		}
		this.insert(feedback);
		//  反馈发送邮件
		doSendEmail(userToken, feedback, lang);
		return JsonResponseUtil.succ();
	}

	private boolean doSendEmail(TokenUser user, Feedback feedback,String lang){
		String title = feedback.getTitle();
		String content = feedback.getContent();
		String imageIds = feedback.getImages();
		String contact = feedback.getContact();
		Integer feedType = feedback.getFeedType();
		List<Integer> coreList= Lists.newArrayList(30060, 30061, 30062, 30063, 30064, 30065, 30067, 30068);
		Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.COMMAND.getType(), coreList, lang);
		StringBuilder stringBuilder = new StringBuilder();
		if (feedType == 7) {
			stringBuilder.append(translate.get(30060)).append(": ").append(translate.get(30060+ feedType)).append("<br> ");
		} else {
			stringBuilder.append(translate.get(30060)).append(": ").append(translate.get(30060+ feedType + 3)).append("<br> ");
		}
		stringBuilder.append(translate.get(30061)).append(": ").append(content).append("<br> ");
		if(CharSequenceUtil.isNotEmpty(imageIds)){
			String[] split = imageIds.split(";");
			for (String s : split) {
				stringBuilder.append("<img src=\"").append(s).append("\" />").append("<br> ");
			}
		}
		stringBuilder.append(translate.get(30062)).append(": ").append(contact).append("<br> ");
		return userPerfenceService.sendEmailByPerfence(user, title,stringBuilder.toString());
	}

    @Override
	@Transactional
    public JsonResult handle(FeedbackVo vo, TokenUser user) {
		Integer feedbackId = vo.getFeedbackId();
		Feedback feedback = this.selectById(feedbackId);
		if (feedback == null) {
			return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
		}
		if (feedback.getState() >= 2) {
			return JsonResponseUtil.fail(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
		}
		String utcNowTime = DateTimeUtil.getUTCNowTime();

		Feedback feed = new Feedback();
		feed.setFeedbackId(feedbackId);
		feed.setHandleTime(utcNowTime);
		feed.setState(vo.getState());
		feedbackDao.handle(feed);

		FeedbackLog feedbackLog = new FeedbackLog();
		feedbackLog.setFkId(user.getUserId());
		feedbackLog.setFkIdType(FkIdType.fromUserType(user.getUserType()));
		feedbackLog.setUserName(user.getUserName());
		feedbackLog.setState(vo.getState());
		feedbackLog.setCreateTime(utcNowTime);
		feedbackLog.setFeedbackId(feedbackId);

		Integer replyId = null;
		//1. 处理/感谢反馈
		if (vo.getState() == FeedBackConstant.StateEnum.SOLVED.getCode() ||
				vo.getState() == FeedBackConstant.StateEnum.THANKS.getCode() ||
				vo.getState() == FeedBackConstant.StateEnum.SOLVING.getCode()) {
			FeedbackReply reply = new FeedbackReply();
			reply.setReceiverUserId(feedback.getFkId());
			reply.setReceiverUserType(feedback.getFkIdType());
			reply.setContent(vo.getContent());
			reply.setCreateTime(utcNowTime);
			reply.setReadFlag(Boolean.FALSE);
			reply.setTitle(feedback.getTitle());
			reply.setFeedbackId(feedbackId);
			reply.setType(vo.getState());
			reply.setCommitTime(feedback.getFeedbackTime());
			feedbackReplyDao.insert(reply);
			replyId = reply.getReplyId();

			//生成摘要信息
			UserMsgDigest msgDigest = new UserMsgDigest(utcNowTime, UserMsgDigestKindConstant.FEEDBACK, feedback.getFkId(), feedback.getFkIdType() );
			msgDigest.setMinorKind(vo.getState());
			//做兼容, 原先已定为自增pk
			msgDigest.setDetailId(String.format("%s-%d", StringUtil.getSimpleUUID(), replyId));
			msgDigest.setTitle(feedback.getTitle());
			msgDigest.setExData("");
			String s = ShardingIdHandlerUtil.genUserMsgDigestId(msgDigest.getFkId(), msgDigest.getFkIdType(), UserMsgDigestKindConstant.FEEDBACK);
			msgDigest.setDigestId(s);
			userMsgDigestService.insert(msgDigest);
			push2App(reply);
		}

		feedbackLog.setReplyId(replyId);
		feedbackLogService.insert(feedbackLog);
		return JsonResponseUtil.succ();
    }


	@Override
	public Integer queryPageCount(Integer state, String startTime, String endTime) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("state", state);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		
		return feedbackDao.queryPageCount(params);
	}

	@Override
	public List<Feedback> queryPage(Integer state, String startTime, String endTime, Integer rowCount, Integer pageNO) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("state", state);
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		
		return feedbackDao.queryPage(params);
	}

	private void push2App(FeedbackReply feedbackReply) {
		UserPushInfo userPushInfo = userPushInfoService.getPushInfo(feedbackReply.getReceiverUserType(), feedbackReply.getReceiverUserId());
		if (!UserPushInfoUtils.isOpen(userPushInfo.getSiteMsgPushFlag())) {
			return;
		}

		List<AppPush> appPushList = remoteAppPushService.getByFkIdDtos(
				Lists.newArrayList(new RemoteFkIdResDto(feedbackReply.getReceiverUserType(), feedbackReply.getReceiverUserId()))
		).getData();
		if (CollectionUtils.isEmpty(appPushList)) {
			return;
		}
		appPushList.forEach(appPush -> {
			AppPushMsgDto appPushMsgDto = buildAppPushMsg(feedbackReply, appPush, userPushInfo);
			mqProducer.send(RocketMQConstant.TOPIC_APP_PUSH_MSG, JSON.toJSONString(appPushMsgDto));
		});
	}

	private AppPushMsgDto buildAppPushMsg(FeedbackReply feedbackReply, AppPush appPush, UserPushInfo userPushInfo) {
		List<LanguageTransVo> languageTransVos = remoteLanguageTransService.getLanguageByCodes(RemoteGetLanguageByCodeReqDto.builder()
						.lang(appPush.getLang())
						.codes(Lists.newArrayList(MsgPushTransConstant.CODE_101005, MsgPushTransConstant.CODE_101006))
						.build())
				.getData();
		Map<Integer, String> code2Trans = languageTransVos.stream()
				.collect(Collectors.toMap(LanguageTransVo::getCode, LanguageTransVo::getTrans, (a, b) -> a));

		JSONObject param = new JSONObject();
		param.put(MsgPushParamConstant.MSG, MsgPushTypeConstant.REPLY_MESSAGE_PUSH);
		// 透传回复id
		param.put(MsgPushParamConstant.PARAM_A, feedbackReply.getReplyId());

		return AppPushMsgDto.builder()
				.clientType(appPush.getClientType())
				.registrationId(appPush.getClientId())
				.msgTitle(code2Trans.get(MsgPushTransConstant.CODE_101005))
				.msgContent(code2Trans.get(MsgPushTransConstant.CODE_101005))
				.alertContent(code2Trans.get(MsgPushTransConstant.CODE_101005))
				.extrasParams(param.toJSONString())
				.extrasParamMap(param)
				.ring(userPushInfo.getRing())
				.disturb(userPushInfo.getDisturb())
				.pushType(appPush.getPushType())
				.build();
	}

}  