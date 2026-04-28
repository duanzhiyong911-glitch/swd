package com.swd.ljdw.user.controller;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.util.CommonUtil;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.TopicDelReqDto;
import com.swd.ljdw.user.entity.pojo.Topic;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.query.TopicReq;
import com.swd.ljdw.user.service.TopicService;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;


/**
 *
 *
 * @author saiuna
 * @date 2020-12-14 09:00:10
 */
@Slf4j
@Api(tags = "热点信息")
@RestController
@RequestMapping("/topic")
public class TopicController extends AbstractController {
    @Autowired
    private TopicService topicService;

    /**
     * 列表
     */
    @ApiOperation("获取热点问题列表 返回所有热点问题列表（不包含富文本）富文本从详情获取")
    @ApiImplicitParam(name = "req", value = "TopicReq", dataType = "TopicReq", dataTypeClass = TopicReq.class)
    @GetMapping("/list")
   // @RequiresPermissions("topic:list")
    public JsonResult list(TopicReq req){
        // 20211008 APP和PC端中文lang不统一
        log.info("===="+req.getLang());
        String lang = StringUtil.isBlank(req.getLang()) ? getTokenUser().getLang() : req.getLang();
        if("zh_CN".equalsIgnoreCase(lang)){
            lang = "cn";
        }else if("tw".equalsIgnoreCase(lang) || "zh_HK".equalsIgnoreCase(lang) || "zh_TW".equalsIgnoreCase(lang)){
            lang = "hk";
        }else if ("pt-BR".equalsIgnoreCase(lang)){
            lang = "pt";
        }
        req.setLang(lang);
        Map<String,Object> params = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);

        Integer count = topicService.getListCount(params);
        List<Topic> topics = new ArrayList<>(req.getPageSize());
        if (count == 0) {
            return JsonResponseUtil.succ(Collections.emptyList(), count, req);
        }
       topics.addAll( topicService.getList(params));
        return JsonResponseUtil.succ(topics, count, req);
    }

    @ApiOperation("获取详情url")
    @GetMapping("/detailUrl")
    public JsonResult<String> detailUrl(@ApiParam(value = "语言", required = true, defaultValue = "{{ACCEPT_LANGUAGE}}") @RequestHeader("Accept-Language") String acceptLanguage,
                                        @ApiParam(value = "token", required = true) @RequestHeader("token") String token,
                                        @RequestParam("topicId") Long topicId) {
        return JsonResponseUtil.succ(topicService.detailUrl(topicId, CommonUtil.getLangForPCUrl(acceptLanguage), token));
    }

    /**
     * 首页热点罗列
     */
    @ApiOperation(value = "首页热点罗列", notes = "获取首页热点问题列表")
    @ApiImplicitParam(name = "lang", value = "语言", dataType = "String", dataTypeClass = String.class, paramType = "query")
    @GetMapping("/listHot")
    // @RequiresPermissions("topic:list")
    public JsonResult listByClick(String lang){
        if (StringUtil.isBlank(lang)){
           lang=getUser().getLang();
        }
        List<Topic> topics = topicService.getListByClick(lang);
        return JsonResponseUtil.succ(topics);
    }


    /**
     * 信息
     */
    @ApiOperation("信息")
    @ApiImplicitParam(name = "topicId", value = "topicId", dataType = "Long", dataTypeClass = Long.class)
    @GetMapping("/info")
   // @RequiresPermissions("topic:info")
    public JsonResult info(@RequestParam("topicId") Long topicId){
        Topic topic = topicService.selectById(topicId);
        return JsonResponseUtil.succ(topic);
    }

    /**
     * 保存
     */
    @ApiOperation("保存话题")
    @PostMapping("/save")
    @ApiImplicitParam(name = "topic", value = "话题对象", dataType = "Topic", dataTypeClass = Topic.class, paramType = "body")
   // @RequiresPermissions("topic:save")
    public JsonResult save(@RequestBody Topic topic){
        User user = getUser();
        String lang = user.getLang();
        if (StringUtil.isBlank(topic.getContent()) || StringUtil.isBlank(topic.getTitle()) || StringUtil.isBlank(topic.getLang())) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }

        if (topic.getOrderNum() == null) {
            topic.setOrderNum(0);
        }

        String nowTime = DateTimeUtil.getNowTime();
        topic.setUserId(user.getUserId());
        topic.setUserType(user.getUserType());
        topic.setCreateTime(nowTime);
        topic.setUpdateTime(nowTime);

        topic.setUserId(user.getUserId());
        topic.setUserType(user.getUserType());
        if (topic.getShowStatu() == null) {
            topic.setShowStatu(Boolean.TRUE);
        }
        topic.setLang(LangConstant.getLanCode(topic.getLang()));
		topicService.insert(topic);

        return JsonResponseUtil.succ();
    }

    /**
     * 修改
     */
    @ApiOperation(value = "修改话题", notes = "修改话题对象的接口")
    @ApiImplicitParam(name = "topic", value = "话题对象", dataType = "Topic", dataTypeClass = Topic.class, paramType = "body")
    @PutMapping("/update")
   // @RequiresPermissions("topic:update")
    public JsonResult update(@RequestBody Topic topic){
        topic.setUpdateTime(DateTimeUtil.getNowTime());
		topicService.update(topic);
        return JsonResponseUtil.succ();
    }

    /**
     * 删除
     */
    @ApiOperation(value = "删除话题", notes = "根据话题ID数组删除话题")
    @ApiImplicitParam(name = "topicids", value = "话题ID数组", dataType = "Long[]", dataTypeClass = Long[].class, example = "[1, 2, 3]")
    @DeleteMapping("/delete")
   // @RequiresPermissions("topic:delete")
    public JsonResult delete(@RequestBody TopicDelReqDto dto){
		topicService.removeByIds(Arrays.asList(dto.getTopicids()));
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新是否有帮助")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "topicId", value = "热点编号", required = true, dataType = "Long", dataTypeClass = Long.class),
            @ApiImplicitParam(name = "useful", value = "是否有帮助：true为有帮助 +1 ， false： 无帮助", required = true, dataType = "Boolean", dataTypeClass = Boolean.class)
    })
    @RequestMapping(value = "/increase", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult increaseUseFul(@RequestParam("topicId") Long topicId, Boolean useful){
        if (useful == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }

        if (useful) {
            topicService.increaseUseFul(topicId);
        } else {
            topicService.increaseUseless(topicId);
        }
        return JsonResponseUtil.succ();
    }

    @ApiOperation("增加点击数")
    @ApiImplicitParam(name = "topicId", value = "话题ID", required = true, dataType = "Long", dataTypeClass = Long.class)
    @PostMapping("/click")
    public JsonResult increaseClickNum(@RequestParam("topicId") Long topicId){
        topicService.increaseClickNum(topicId);
        return JsonResponseUtil.succ();
    }



    public static void main(String[] args) {
        String code = LangConstant.getLanCode("tw");
        System.out.println(code);
    }


}
