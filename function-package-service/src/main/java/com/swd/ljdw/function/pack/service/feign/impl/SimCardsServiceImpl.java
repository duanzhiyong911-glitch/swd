package com.swd.ljdw.function.pack.service.feign.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.function.pack.entity.dto.feign.CardFeeVO;
import com.swd.ljdw.function.pack.service.feign.SimCardsService;
import com.swd.ljdw.function.pack.util.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author zcone
 */
@Slf4j
@Service
public class SimCardsServiceImpl implements SimCardsService {

    @Value("${iot.loginName:ljdw}")
    private String loginName;

    @Value("${iot.queryCardInfoUrl:http://prerelease.simcards.cn/saas/getCardInfo}")
    private String queryCardInfoUrl;

    @Value("${iot.calcCardFeeUrl:http://prerelease.simcards.cn/saas/getCardFee}")
    private String calcCardFeeUrl;

    @Value("${iot.renewCardUrl:http://prerelease.simcards.cn/saas/renew}")
    private String renewCardUrl;

    @Override
    public void batchRenewSimCards(List<String> iccIds, String tradeNo) {
        if (CollUtil.isEmpty(iccIds) || Objects.isNull(tradeNo)) {
            return;
        }
        try {
            JSONObject params = new JSONObject();
            params.put("userName", loginName);
            params.put("iccIds", StrUtil.join(StrPool.COMMA, iccIds));
            params.put("tradeNo", tradeNo);
            String responseMsg = HttpClientUtil.doHttpPost(JSON.toJSONString(params), renewCardUrl, null);
            if (CharSequenceUtil.isBlank(responseMsg)) {
                log.warn("调用cmp批量卡续费接口,返回为空，iccIds={}，tradeNo={}", iccIds, tradeNo);
                return;
            }
            JSONObject res = JSONObject.parseObject(responseMsg);
            if (!Objects.equals(res.getString("code"), "0")) {
                log.warn("调用cmp批量卡续费接口,返回失败，iccIds={}，tradeNo={}", iccIds, tradeNo);
                return;
            }
            JSONObject jsonObject = JSONObject.parseObject(res.getString("data"));
            String absentIccIds = jsonObject.getString("absentIccIds");
            String limitIccIds = jsonObject.getString("limitIccIds");
            String operationFailIccIds = jsonObject.getString("operationFailIccIds");
            String successIccIds = jsonObject.getString("successIccIds");
            log.info("续费成功的卡={}，卡平台不存在的卡={}，续费受限制的卡={}，操作失败的卡={}", successIccIds, absentIccIds, limitIccIds, operationFailIccIds);
        } catch (Exception e) {
            log.error("调用cmp批量卡续费接口异常，iccIds={},tradeNo={}", iccIds, tradeNo, e);
        }
    }

    @Override
    public List<CardFeeVO> calcCardFee(List<String> iccIds) {
        if (CollUtil.isEmpty(iccIds)) {
            return Collections.emptyList();
        }
        List<CardFeeVO> cardFeeVOS = new ArrayList<>();
        try {
            JSONObject params = new JSONObject();
            params.put("userName", loginName);
            params.put("iccIds", StrUtil.join(StrPool.COMMA, iccIds));
            String responseMsg = HttpClientUtil.doHttpPost(JSON.toJSONString(params), calcCardFeeUrl, null);
            if (CharSequenceUtil.isBlank(responseMsg)) {
                log.error("调用cmp批量计算卡费用接口,返回为空，iccIds={}, responseMsg:{}", iccIds, responseMsg);
                throw new BaseException(SourceErrorType.SERVICE);
//                return Collections.emptyList();
            }
            JSONObject res = JSONObject.parseObject(responseMsg);
            if (!Objects.equals(res.getString("code"), "0")) {
                log.error("调用cmp批量计算卡费用接口,返回失败，iccIds={}", iccIds);
                throw new BaseException(SourceErrorType.SERVICE);
//                return Collections.emptyList();
            }
            JSONObject jsonObject = JSONObject.parseObject(res.getString("data"));
            String absentIccIds = jsonObject.getString("absentIccIds");
            String cardFeeVOs = jsonObject.getString("cardFeeVOs");
            log.info("卡费用列表={}，卡平台不存在的卡={}", cardFeeVOs, absentIccIds);
            cardFeeVOS = JSONArray.parseArray(cardFeeVOs, CardFeeVO.class);
        } catch (Exception e) {
            log.error("调用cmp批量计算卡费用接口异常，iccIds={}", iccIds, e);
        }
        return cardFeeVOS;
    }


    public static void main(String[] args) {
        String queryCardInfoUrl = "http://prerelease.simcards.cn/saas/getCardInfo";
        String calcCardFeeUrl = "http://prerelease.simcards.cn/saas/getCardFee";
        String renewCardUrl = "http://prerelease.simcards.cn/saas/renew";

        JSONObject params = new JSONObject();
        params.put("userName", "ljdw");
        params.put("iccIds", "444489812604953");
        params.put("tradeNo", "1f92c8d0deae42d633cdac9e973f6de2");
        System.out.println("调用cmp批量卡续费接口，发起==========");
        String responseMsg = HttpClientUtil.doHttpPost(JSON.toJSONString(params), renewCardUrl, null);
        if (CharSequenceUtil.isBlank(responseMsg)) {
            return;
        }
        log.info("调用cmp批量卡续费接口，返回信息：{}", responseMsg);
        JSONObject res = JSONObject.parseObject(responseMsg);
        if (!Objects.equals(res.getString("code"), "0")) {
            System.out.println("调用失败");
        }
        JSONObject jsonObject = JSONObject.parseObject(res.getString("data"));
        String absentIccIds = jsonObject.getString("absentIccIds");
        String limitIccIds = jsonObject.getString("limitIccIds");
        String operationFailIccIds = jsonObject.getString("operationFailIccIds");
        String successIccIds = jsonObject.getString("successIccIds");

        System.out.println("absentIccIds：" + absentIccIds);
        System.out.println("limitIccIds：" + limitIccIds);
        System.out.println("operationFailIccIds：" + operationFailIccIds);
        System.out.println("successIccIds：" + successIccIds);
    }


}
