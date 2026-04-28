package com.swd.ljdw.user.controller;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.req.SearchHistoryRecordReqDto;
import com.swd.ljdw.user.entity.dto.req.UpdateSearchRecordDto;
import com.swd.ljdw.user.entity.vo.UserSearchHistoryRecordVO;
import com.swd.ljdw.user.service.UserSearchHistoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 用户搜索历史记录
 * @author: yanliang
 * @create: 2026-01-14 13:36
 **/

@Api ("用户历史搜索记录")
@RestController
@RequestMapping ("/search/history")
public class UserSearchHistoryController extends AbstractController {

	@Resource
	private UserSearchHistoryService userSearchHistoryService;



	@ApiOperation ("查询用户历史搜索记录")
	@ApiImplicitParam (name = "targetEntId", value = "目标客户id，不填则默认当前调用接口客户id", required = false, dataType = "Long")
	@GetMapping ("/listUserSearchHistory")
	public JsonResult<UserSearchHistoryRecordVO> listUserSearchHistory (@RequestParam (value = "targetEntId", required = false) Long targetEntId) {

		return JsonResponseUtil.succ(userSearchHistoryService.listUserSearchHistory(targetEntId, getTokenUser()));
	}


	@PostMapping ("/saveSearchHistoryRecord")
	@ApiOperation ("保存用户搜索记录")
	public JsonResult<Void> saveSearchHistoryRecord (@RequestBody SearchHistoryRecordReqDto recordReqDto) {

		userSearchHistoryService.saveSearchHistoryRecord(recordReqDto, getTokenUser());
		return JsonResponseUtil.succ();
	}

	@PutMapping("/updateHistoryRecord")
	@ApiOperation("更新用户搜索记录")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "搜索记录id", required = true, dataType = "String"),
			@ApiImplicitParam(name = "isCollected", value = "是否收藏，0-否，1-是 不填则默认否", required = false, dataType = "Integer")
	})
	public JsonResult<Void> updateSearchRecord (@RequestBody UpdateSearchRecordDto updateSearchRecordDto) {

		userSearchHistoryService.updateSearchRecord(updateSearchRecordDto.getId(), updateSearchRecordDto.getIsCollected(), getTokenUser());
		return JsonResponseUtil.succ();
	}
}
