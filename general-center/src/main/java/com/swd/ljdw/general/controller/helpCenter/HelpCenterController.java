package com.swd.ljdw.general.controller.helpCenter;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.NormalizeTransUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.feign.forest.helpCenter.HelpCenterClient;
import com.swd.ljdw.general.feign.forest.helpCenter.enums.ErrorCode;
import com.swd.ljdw.general.feign.forest.helpCenter.req.*;
import com.swd.ljdw.general.feign.forest.helpCenter.resp.*;
import com.swd.ljdw.general.feign.forest.helpCenter.result.HelpCenterResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * 帮助中心控制器
 *
 * @author xJh
 * @since  2026/1/16
 */
@Api(tags = "帮助中心接口")
@RestController
@RequestMapping("/helpCenter")
public class HelpCenterController extends AbstractController {

    @Resource
    private  HelpCenterClient helpCenterClient;


    /**
     * 根据菜单获取文章列表
     *
     * @param req 菜单查询请求参数
     * @return 文章列表响应
     */
    @ApiOperation(value = "根据菜单获取文章列表", notes = "根据指定的菜单ID获取该菜单下的所有文章列表")
    @PostMapping("/getArticleByMenu")
    public JsonResult<List<ArticleByMenuResp.ArticleByMenuDto>> getArticleByMenu(
            @ApiParam(value = "菜单查询请求参数", required = true) @RequestBody ArticleByMenuReq req) {
        fillCommonParams(req);
        req.setPageNum(req.getPageIndex());
        HelpCenterResult<ArticleByMenuResp> result = helpCenterClient.getArticleByMenu(req);
        if (result.isSuccess()) {
            return JsonResponseUtil.succ(result.getData().getList(),result.getData().getTotal());
        }
        ErrorCode errorCode = ErrorCode.getByCode(result.getResultCode());
        return JsonResponseUtil.fail(
                errorCode.getCodeSaaS(),
                errorCode.getTransCode(),
                errorCode.getDescription()
        );
    }

    /**
     * 获取文章详情
     *
     * @param req 文章详情请求参数
     * @return 文章详情响应
     */
    @ApiOperation(value = "获取文章详情", notes = "根据文章ID获取文章的详细内容")
    @PostMapping("/getArticleById")
    public JsonResult<ArticleDetailResp> getArticleById(
            @ApiParam(value = "文章详情请求参数", required = true) @RequestBody ArticleDetailReq req) {
        return processHelpCenterResult(() -> helpCenterClient.getArticleDetail(req));
    }

    /**
     * 获取标题总览（树形结构）
     *
     * @return 标题总览响应
     */
    @ApiOperation(value = "获取标题总览", notes = "获取帮助中心的标题树形结构总览")
    @PostMapping("/overview")
    public JsonResult<List<TitleOverviewResp>> getTitleOverview() {
        HelpCenterComReq req = buildCommonRequest();
        return processHelpCenterResult(() -> helpCenterClient.getTitleOverview(req));
    }

    /**
     * 获取标题列表
     *
     * @return 标题列表响应
     */
    @ApiOperation(value = "获取标题列表", notes = "获取帮助中心的所有标题列表")
    @PostMapping("/getAppTitle")
    public JsonResult<List<TitleListResp>> getAppTitle() {
        HelpCenterComReq req = new HelpCenterComReq();
        //只能传 cn / en
        String lang = getLang();
        lang = NormalizeTransUtil.normalizeLang(lang);
        if ("hk".equals(lang)){
            lang="cn";
        }
        if (!"cn".equals(lang)&&!"en".equals(lang)){
            lang="en";
        }
        req.setLang(lang);
        return processHelpCenterResult(() -> helpCenterClient.getAppTitle(req));
    }

    /**
     * 搜索文章
     *
     * @param req 文章搜索请求参数
     * @return 文章搜索结果响应
     */
    @ApiOperation(value = "搜索文章", notes = "根据关键词搜索帮助中心的文章")
    @PostMapping("/getArticleByTitle")
    public JsonResult<List<ArticleSearchResp>> getArticleByTitle(
            @ApiParam(value = "文章搜索请求参数", required = true) @RequestBody ArticleSearchReq req) {
        fillCommonParams(req);
        return processHelpCenterResult(() -> helpCenterClient.getArticleByTitle(req));
    }

    /**
     * 添加用户已读记录
     *
     * @param req 添加用户已读记录请求参数
     * @return 添加用户已读记录结果响应
     */
    @ApiOperation(value = "添加用户已读记录", notes = "添加用户已读记录")
    @PostMapping("/addUserReadRecord")
    public JsonResult<Object> addUserReadRecord(
            @ApiParam(value = "添加用户已读记录请求参数", required = true) @RequestBody UserReadRecordReq req) {
        TokenUser tokenUser = getTokenUser();
        req.setUserId(String.valueOf(tokenUser.getUserId()));
        return processHelpCenterResult(() -> helpCenterClient.addUserReadRecord(req));
    }

    /**
     * 查询功能介绍文章
     *
     * @param req 查询功能介绍文章请求参数
     * @return 查询功能介绍文章结果响应
     */
    @ApiOperation(value = "查询功能介绍文章", notes = "查询功能介绍文章")
    @PostMapping("/getFunctionIntroductionArticle")
    public JsonResult<IntroductionArticleResp> getFunctionIntroductionArticle(
            @ApiParam(value = "查询功能介绍文章请求参数", required = true) @RequestBody IntroductionArticleReq req) {
        fillCommonParams(req);
        TokenUser tokenUser = getTokenUser();
        req.setUserId(String.valueOf(tokenUser.getUserId()));
        return processHelpCenterResult(() -> helpCenterClient.getFunctionIntroductionArticle(req));
    }

    /**
     * 填充通用请求参数（语言和客户端类型）
     *
     * @param req 帮助中心通用请求对象
     */
    private void fillCommonParams(HelpCenterComReq req) {
        //只能传 cn / en
        String lang = getLang();
        lang = NormalizeTransUtil.normalizeLang(lang);
        if ("hk".equals(lang)){
            lang="cn";
        }
        if (!"cn".equals(lang)&&!"en".equals(lang)){
            lang="en";
        }
        req.setLang(lang);
        Integer clientType = getTokenUser().getClientType();
        //ios 跟安卓 统一为 2
        if (clientType ==2 || clientType ==3){
            clientType=2;
        }
        req.setClientType(clientType);
    }

    /**
     * 构建通用请求对象
     *
     * @return 帮助中心通用请求对象
     */
    private HelpCenterComReq buildCommonRequest() {
        HelpCenterComReq req = new HelpCenterComReq();
        fillCommonParams(req);
        return req;
    }

    /**
     * 处理帮助中心结果；非分页情况
     */
    private <T> JsonResult<T> processHelpCenterResult(Supplier<HelpCenterResult<T>> supplier) {
        HelpCenterResult<T> result = supplier.get();
        if (result.isSuccess()) {
            return JsonResponseUtil.succ(result.getData());
        }
        ErrorCode errorCode = ErrorCode.getByCode(result.getResultCode());
        return JsonResponseUtil.fail(
                errorCode.getCodeSaaS(),
                errorCode.getTransCode(),
                errorCode.getDescription()
        );
    }

}
