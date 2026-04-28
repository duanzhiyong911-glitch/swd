package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.controller.helpCenter.HelpCenterController;
import com.swd.ljdw.general.feign.forest.helpCenter.HelpCenterClient;
import com.swd.ljdw.general.feign.forest.helpCenter.enums.ErrorCode;
import com.swd.ljdw.general.feign.forest.helpCenter.req.*;
import com.swd.ljdw.general.feign.forest.helpCenter.resp.*;
import com.swd.ljdw.general.feign.forest.helpCenter.result.HelpCenterResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.annotation.Resource;
import java.util.List;
import java.util.function.Supplier;

/**
 * @author xJh
 * @date 2026/1/19
 **/
@Slf4j
@SpringBootTest
@ActiveProfiles("test")
public class HelpCenterTest extends AbstractController {


    @Autowired
    HelpCenterController helpCenterController;

    @Resource
    private HelpCenterClient helpCenterClient;


    @Test
    public void test() {
        HelpCenterComReq req = buildCommonRequest();
        JsonResult<List<TitleOverviewResp>> listJsonResult = processHelpCenterResult(() -> helpCenterClient.getTitleOverview(req));
        log.info("listJsonResult:{}", listJsonResult);
    }

    @Test
    public void testgetArticleById() {
        ArticleDetailReq req = new ArticleDetailReq();
        req.setArticleId(1);
        JsonResult<ArticleDetailResp> articleDetailRespJsonResult = processHelpCenterResult(() -> helpCenterClient.getArticleDetail(req));
        log.info("articleDetailRespJsonResult:{}",articleDetailRespJsonResult.getData());
    }

    @Test
    public void testgetAppTitle() {
        HelpCenterComReq helpCenterComReq = buildCommonRequest();
        JsonResult<List<TitleListResp>> articleDetailRespJsonResult = processHelpCenterResult(() -> helpCenterClient.getAppTitle(helpCenterComReq));
        log.info("articleDetailRespJsonResult:{}",articleDetailRespJsonResult.getData());
    }

    @Test
    public void testgetArticleByTitle() {
        ArticleSearchReq req = new ArticleSearchReq();
        fillCommonParams(req);
//        req.setArticleTitle("Test Article");
//        req.setType(1);
        req.setTitleId(3);
        JsonResult<List<ArticleSearchResp>> articleDetailRespJsonResult = processHelpCenterResult(() -> helpCenterClient.getArticleByTitle(req));
        log.info("articleDetailRespJsonResult:{}",articleDetailRespJsonResult.getData());
    }

    @Test
    public void testaddUserReadRecord() {
        UserReadRecordReq req = new UserReadRecordReq();
        req.setUserId("1");
        JsonResult<Object> articleDetailRespJsonResult = processHelpCenterResult(() -> helpCenterClient.addUserReadRecord(req));
        log.info("articleDetailRespJsonResult:{}",articleDetailRespJsonResult.getData());
    }

    @Test
    public void testgetArticleByMenu(){
        ArticleByMenuReq req = new ArticleByMenuReq();
        fillCommonParams(req);
        req.setMenuId(2);
        req.setParentMenuId(1);
        req.setPageNum(1);
        req.setPageIndex(0);
        req.setPageSize(10);
        req.setType(1);
        HelpCenterResult<ArticleByMenuResp> result = helpCenterClient.getArticleByMenu(req);
        if (result.isSuccess()) {
            JsonResult<List<ArticleByMenuResp.ArticleByMenuDto>> succ = JsonResponseUtil.succ(result.getData().getList(), result.getData().getTotal());
            log.info("xxx{}",succ);
        }
        ErrorCode errorCode = ErrorCode.getByCode(result.getResultCode());
         JsonResponseUtil.fail(
                errorCode.getCodeSaaS(),
                errorCode.getTransCode(),
                errorCode.getDescription()
        );
    }

    /**
     * 填充通用请求参数（语言和客户端类型）
     *
     * @param req 帮助中心通用请求对象
     */
    private void fillCommonParams(HelpCenterComReq req) {
        req.setLang("en");
//        req.setClientType(1);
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
     * 处理帮助中心结果
     */
    private <T> JsonResult<T> processHelpCenterResult(Supplier<HelpCenterResult<T>> supplier) {
        HelpCenterResult<T> result = supplier.get();
        if (result.isSuccess()) {
            //处理分页total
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
