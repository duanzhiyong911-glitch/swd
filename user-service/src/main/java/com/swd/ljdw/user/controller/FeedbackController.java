package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.constant.EnterpriseConstant;
import com.swd.ljdw.user.constant.FeedBackConstant;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.entity.dto.FeedbackDTO;
import com.swd.ljdw.user.entity.dto.res.FeedbackResDto;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.Feedback;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.business.ChartDto;
import com.swd.ljdw.user.entity.pojo.vo.FeedbackVo;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.util.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 反馈
 * 
 * @author Leon 2017年2月24日 下午5:51:05
 */

@Api(tags = "反馈")
@RestController
@RequestMapping("/feedback")
public class FeedbackController extends AbstractController{

	@Autowired
	private FeedbackService feedbackService;
	@Autowired
	private EmployeeService employeeService;
	@Autowired
	private EnterpriseService enterpriseService;


	/**
	 * @param params :基础分页信息 +
	 * @author: saiuna
	 * @Date: 2020/12/17  13:49
	 */
	@ApiOperation(value = "获取反馈列表")
	@ApiImplicitParam(name = "params", value = "基础分页信息", dataType = "Map", dataTypeClass = Map.class)
	@GetMapping(value = "/list")
	// todo shiro
	public JsonResult<List<FeedbackResDto>> list(@RequestParam Map<String, Object> params){
		QueryUtil.getPage(params,true);
		String userName = (String) params.get("userName");
		// 0.经销商 1.服务商 2.政企 3:普通用户 4：终端用户 5 B端管理
		String entType = (String) params.get("entType");
		if (StringUtil.isNotEmpty(userName)) {
			params.put("userName", userName.trim());
		}
		// B端管理
		List<Employee> allEmployee = employeeService.getAllEmployee(1L);
		List<Long> fkIdList = Lists.newArrayList();
		if (StringUtils.isNotBlank(entType) && entType.equals("5")){
			if (CollectionUtils.isEmpty(allEmployee)){
				return JsonResponseUtil.succ(Collections.emptyList());
			}
			fkIdList = allEmployee.stream().map(Employee::getEmployeeId).collect(Collectors.toList());
			params.put("fkIdList", fkIdList);
		}
		Integer count = feedbackService.getListCount(params);
		if (count == 0) {
			return JsonResponseUtil.succ(Collections.emptyList());
		}
		List<Feedback> feedbackList = feedbackService.getList(params);
		List<Long> userIds=feedbackList.stream().filter(feedback -> !feedback.getFkIdType().equals(4)).map(Feedback::getFkId).collect(Collectors.toList());
		Map<Long /** 用户ID*/, Long /**组织ID*/> userIdEntIdMap = Maps.newHashMap();
		List<Enterprise> enterpriseList = Lists.newArrayList();
		if (CollectionUtils.isNotEmpty(userIds)){
			List<Employee> employeeList = employeeService.getByIds(userIds);
			List<Long> entIds = employeeList.stream().map(employee -> {
				userIdEntIdMap.put(employee.getEmployeeId(), employee.getEntId());
				return employee.getEntId();
			}).collect(Collectors.toList());
			enterpriseList = enterpriseService.getEnterpriseList(entIds);
		}
		List<FeedbackResDto> feedbackDtoList = Lists.newArrayList();
		for (Feedback feedback : feedbackList) {
			FeedbackResDto feedbackResDto = BeanUtil.copyProperties(feedback, FeedbackResDto.class);
			if (StringUtils.isNotBlank(feedback.getImages()) && feedback.getImages().contains(";")){
				String[] split = feedback.getImages().split(";");
				List<String> images = Arrays.asList(split);
				feedbackResDto.setImages(images);
			} else {
				feedbackResDto.setImages(Lists.newArrayList(feedback.getImages()));
			}
			if (StringUtils.isNotBlank(entType)){
				feedbackResDto.setEntType(Integer.valueOf(entType));
			} else {
				// 4：终端用户
				if (feedback.getFkIdType().equals(4)){
					feedbackResDto.setEntType(feedback.getFkIdType());
				} else {
					// 0.经销商 1.服务商 2.政企 3:普通用户 5 B端管理
					Long entId = userIdEntIdMap.get(feedback.getFkId());
					Enterprise enterprise = enterpriseList.stream().filter(en -> en.getEntId().equals(entId)).findFirst().orElse(null);
					if (fkIdList.contains(feedback.getFkId())){
						feedbackResDto.setEntType(5);
					} else {
						feedbackResDto.setEntType(Objects.nonNull(enterprise)?enterprise.getEntType():0);
					}
				}
			}
			feedbackDtoList.add(feedbackResDto);
		}
		JsonResult result = JsonResponseUtil.succ(feedbackDtoList);
		QueryUtil.setPage(result, params, count);
		return result;
	}

	@ApiOperation(value = "获取反馈信息")
	@ApiImplicitParam(name = "feedbackId", value = "反馈ID", dataType = "Integer", dataTypeClass = Integer.class)
	@GetMapping(value = "/info")
	public JsonResult<FeedbackDTO> info(@RequestParam("feedbackId") Integer feedbackId){
		Feedback feedback = feedbackService.selectById(feedbackId);
		FeedbackDTO feedbackDTO = BeanUtil.copyProperties(feedback, FeedbackDTO.class);
		if (StringUtils.isNotBlank(feedback.getImages())){
			String[] split = feedback.getImages().split(";");
			feedbackDTO.setImages(Arrays.asList(split));
		}
		if (feedback.getFkIdType().equals(4)){
			feedbackDTO.setEntType(4);
		} else {
			Employee employee = employeeService.get(feedback.getFkId());
			Enterprise enterprise = enterpriseService.getEnterpriseByEntId(employee.getEntId());
			feedbackDTO.setEntType(Objects.nonNull(enterprise)?enterprise.getEntType():0);
		}
		return JsonResponseUtil.succ(feedbackDTO);
	}

	/**
	 *平台类型统计
	 * @author: saiuna
	 * @Date: 2020/12/17  14:18
	 */
	@ApiOperation(value = "获取平台概览统计")
	@GetMapping("/platform/overview")
	public JsonResult<List<ChartDto>> getPlatformOverview(){
		List<ChartDto> overview = feedbackService.getPlatformOverview();
		return JsonResponseUtil.succ(overview);
	}


	/**
	 *状态统计
	 * @author: saiuna
	 * @Date: 2020/12/17  14:18
	 */
	@ApiOperation("状态统计")
	@GetMapping("/state/overview")
	public JsonResult<List<ChartDto>> getStateOverview(){
		List<ChartDto> overview = feedbackService.getStateOverview();
		return JsonResponseUtil.succ(overview);
	}

	/**
	 *反馈类型统计
	 * @author: saiuna
	 * @Date: 2020/12/17  14:18
	 */
	@ApiOperation("反馈类型统计")
	@GetMapping("/feedtype/overview")
	public JsonResult getFeedTypeOverview(){
		List<ChartDto> overview = feedbackService.getFeedTypeOverview();
		return JsonResponseUtil.succ(overview);
	}



	/* 添加 废弃 by qqh 2020-12-10*/
//	@Deprecated
//	@ApiOperation(value = "添加", notes = "已废弃")
//	@RequestMapping(value = "/add", method = {RequestMethod.GET, RequestMethod.POST})
//	@ApiImplicitParams({
//			@ApiImplicitParam(name = "feedback", value = "反馈", required = true, dataType = "Feedback", dataTypeClass = Feedback.class),
//			@ApiImplicitParam(name = "imageFiles", value = "图片文件", required = true, dataType = "MultipartFile[]", dataTypeClass = MultipartFile.class)
//	})
//	public JsonResult add(Feedback feedback, @RequestParam("imageFiles") MultipartFile[] imageFiles) {
//		TokenUser userToken = getTokenUser();
//		/* 校验 */
//		Assert.hasLength(feedback.getTitle(), DetailedErrorType.PARAM_IS_NULL);
//		Assert.hasLength(feedback.getContent(), DetailedErrorType.PARAM_IS_NULL);
//		Assert.notNull(feedback.getPlatform(), DetailedErrorType.PARAM_IS_NULL);
//
//		feedback.setState(0);
//		feedback.setFeedbackTime(DateTimeUtil.getUTCNowTime());
//
//		feedback.setFkIdType(FkIdType.fromUserType(userToken.getUserType()));
//		feedback.setFkId(userToken.getUserId());
//		feedback.setUserName(userToken.getUserName());
//
//		if(feedback.getContact()==null){
//			feedback.setContact("");
//		}
//
//		if (feedback.getPlatform() == null) {
//			//默认为 -- 定制平台或其他
//			feedback.setPlatform(99);
//		}
//		if (feedback.getFeedType() == null) {
//			//默认 问题咨询
//			feedback.setFeedType(0);
//		}
//
//		feedbackService.addFeedback(feedback, imageFiles);
//
//		return JsonResponseUtil.succ();
//	}

	@ApiOperation(value = "添加反馈")
	@ApiImplicitParam(name = "feedback", value = "反馈对象", dataType = "Feedback", dataTypeClass = Feedback.class)
	@PostMapping("/addFeed")
	public JsonResult addFeed(@RequestBody Feedback feedback) {
		return feedbackService.addFeed(feedback);
	}

	/* 处理 */
	@ApiOperation(value = "处理反馈")
	@ApiImplicitParam(name = "feedback", value = "反馈视图对象", dataType = "Feedback", dataTypeClass = Feedback.class)
	@PostMapping(value = "/handle")
	public JsonResult handle(FeedbackVo feedback) {
		TokenUser user = getTokenUser();
		/* 校验 */
		Assert.notNull(feedback.getFeedbackId(), DetailedErrorType.PARAM_IS_NULL);
		Assert.notNull(feedback.getState(), DetailedErrorType.PARAM_IS_NULL);
		return feedbackService.handle(feedback, user);
	}

	/* 分页查询 */
	@ApiOperation(value = "分页查询", notes = "已废弃")
	@Deprecated
	@ApiImplicitParams({
			@ApiImplicitParam(name = "state", value = "状态", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "startTime", value = "开始时间", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "rowCount", value = "每页显示数量", dataType = "Integer", dataTypeClass = Integer.class),
			@ApiImplicitParam(name = "pageNO", value = "页码", dataType = "Integer", dataTypeClass = Integer.class)
	})
	@RequestMapping(value = "/queryPage", method = {RequestMethod.GET, RequestMethod.POST})

	public JsonResult getByCarIdPage(Integer state, String startTime, String endTime,
									 @RequestParam(required = false,defaultValue = "20") Integer rowCount,
									 @RequestParam(required = false,defaultValue = "1") Integer pageNO) {
		/** 总数 */
		Integer count = feedbackService.queryPageCount(state, startTime, endTime);
		List<Feedback> feedbacks = feedbackService.queryPage(state, startTime, endTime, rowCount, pageNO);
		JsonResult result = JsonResponseUtil.succ(feedbacks);
		result.setTotal(count);
		return result;
	}

}