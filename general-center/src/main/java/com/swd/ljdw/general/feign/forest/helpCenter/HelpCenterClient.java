package com.swd.ljdw.general.feign.forest.helpCenter;

import com.dtflys.forest.annotation.*;
import com.swd.ljdw.general.feign.forest.helpCenter.req.*;
import com.swd.ljdw.general.feign.forest.helpCenter.resp.*;
import com.swd.ljdw.general.feign.forest.helpCenter.result.HelpCenterResult;

import java.util.List;

/**
 * 帮助中心远程调用客户端
 * @author xJh
 * @since  2026/1/15
 */
@ForestClient
@BaseRequest(
        baseURL = "${helpCenter.api.baseUrl}/",
        headers = {
                "Accept-Charset: utf-8",
                "Content-Type: charset=UTF-8",
                "Accept: application/json",
                "X-Request-Source: ${helpCenter.api.target}"
        }
)
public interface HelpCenterClient {

        /**
         * 根据菜单获取文章列表
         * 
         * @param req 菜单查询请求参数，包含菜单ID、语言、客户端类型等信息
         * @return 包含文章列表的响应结果
         */
        @Post(url = "/v1/helpCenter/articleManage/getArticleByMenu")
        HelpCenterResult<ArticleByMenuResp> getArticleByMenu(@JSONBody ArticleByMenuReq req);

        /**
         * 获取文章详情
         * 
         * @param req 文章详情请求参数，包含文章ID、语言、客户端类型等信息
         * @return 包含文章详细内容的响应结果
         */
        @Post(url = "/v1/helpCenter/articleManage/getArticleById")
        HelpCenterResult<ArticleDetailResp> getArticleDetail(@JSONBody ArticleDetailReq req);

        /**
         * 获取标题总览（树形结构）
         * 
         * @param req 通用请求参数，包含语言、客户端类型等信息
         * @return 包含标题树形结构的响应结果
         */
        @Post(url = "/v1/helpCenter/articleManage/overview")
        HelpCenterResult<List<TitleOverviewResp>> getTitleOverview(@JSONBody HelpCenterComReq req);

        /**
         * 获取标题列表
         * 
         * @param req 通用请求参数，包含语言、客户端类型等信息
         * @return 包含标题列表的响应结果
         */
        @Post(url = "/v1/helpCenter/titleManage/getAppTitle")
        HelpCenterResult<List<TitleListResp>> getAppTitle(@JSONBody HelpCenterComReq req);

        /**
         * 搜索文章
         * 
         * @param req 文章搜索请求参数，包含搜索关键词、语言、客户端类型等信息
         * @return 包含搜索结果的响应结果
         */
        @Post(url = "/v1/helpCenter/articleManage/getArticleByTitle")
        HelpCenterResult<List<ArticleSearchResp>> getArticleByTitle(@JSONBody ArticleSearchReq req);

        /**
         * 添加用户已读记录
         *
         * @param req 添加用户已读记录Req
         * @return 添加用户已读记录响应结果
         */
        @Post(url = "/v1/helpCenter/articleManage/addUserReadRecord")
        HelpCenterResult<Object> addUserReadRecord(@JSONBody UserReadRecordReq req);

        /**
         * 查询功能介绍文章
         *
         * @param req 查询功能介绍文章Req
         * @return 查询功能介绍文章响应结果
         */
        @Post(url = "/v1/helpCenter/articleManage/getFunctionIntroductionArticle")
        HelpCenterResult<IntroductionArticleResp> getFunctionIntroductionArticle(@JSONBody IntroductionArticleReq req);
}
