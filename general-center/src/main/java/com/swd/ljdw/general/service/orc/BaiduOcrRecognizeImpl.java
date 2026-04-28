package com.swd.ljdw.general.service.orc;


import cn.hutool.core.net.URLEncodeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.general.entity.pojo.ocr.*;
import com.swd.ljdw.general.service.AbstractOcrRecognize;
import com.swd.ljdw.general.util.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class BaiduOcrRecognizeImpl implements AbstractOcrRecognize {

    @Value("${ocr.baidu.businessLicenseUrl:https://aip.baidubce.com/rest/2.0/ocr/v1/business_license}")
    private String businessLicenseUrl;
    @Value("${ocr.baidu.idCardUrl:https://aip.baidubce.com/rest/2.0/ocr/v1/idcard}")
    private String idCardUrl;
    @Value("${ocr.baidu.bankcardUrl:https://aip.baidubce.com/rest/2.0/ocr/v1/bankcard}")
    private String bankcardUrl;
    @Value("${ocr.baidu.vatInvoiceUrl:https://aip.baidubce.com/rest/2.0/ocr/v1/vat_invoice}")
    private String vatInvoiceUrl;
    @Value("${ocr.baidu.accountOpeningPermitUrl:https://aip.baidubce.com/rest/2.0/solution/v1/iocr/recognise}")
    private String accountOpeningPermitUrl;
    @Value("${ocr.baidu.templateId:adef135776a36f7e366d123cdb07f9c4}")
    private String templateId;

    @Autowired
    private BaiduOcrAuthService baiduOcrAuthService;

    @Override
    public BaiduBusinessLicenseVO businessLicenseRecognize(BaiduBusinessLicenseDTO businessLicenseDTO) {

        BaiduBusinessLicenseVO baiduBusinessLicenseVO = new BaiduBusinessLicenseVO();
        // 获取访问token
        String accessToken = baiduOcrAuthService.getAccessToken();
        // 组装参数
        HashMap<String, String> params = new HashMap<>();
        if (StrUtil.isNotEmpty(businessLicenseDTO.getImage())) {
            params.put("image", businessLicenseDTO.getImage());
        }
        String url = businessLicenseDTO.getUrl();
        if (StrUtil.isEmpty(businessLicenseDTO.getImage()) && StrUtil.isNotEmpty(url)) {
            if (url.contains("/")) {
                url = URLEncodeUtil.encodeAll(url);
            }
            params.put("url", url);
        }
        try {
            String result = HttpUtil.post(businessLicenseUrl, accessToken, params);
            // 判断是否为空
            if (StrUtil.isEmpty(result)) {
                return baiduBusinessLicenseVO;
            }
            JSONObject jsonObject = JSONObject.parseObject(result);
            // 错误日志打印
            if (StrUtil.isNotEmpty(jsonObject.getString("error_msg")) || StrUtil.isNotEmpty(jsonObject.getString("error_code"))) {
                log.error("OCR解析失败：{}", jsonObject);
                return null;
            }
            JSONObject words_result = jsonObject.getJSONObject("words_result");
            if (!words_result.isEmpty()) {
                WordResult legalPersonRes = JSONObject.parseObject(words_result.getString("法人"), WordResult.class);
                WordResult companyNameRes = JSONObject.parseObject(words_result.getString("单位名称"), WordResult.class);
                WordResult socialCreditCodeRes = JSONObject.parseObject(words_result.getString("社会信用代码"), WordResult.class);
                Optional.ofNullable(legalPersonRes).ifPresent(item -> {
                    baiduBusinessLicenseVO.setLegalRepresentative(legalPersonRes.getWords());
                });
                Optional.ofNullable(companyNameRes).ifPresent(item -> {
                    baiduBusinessLicenseVO.setBusinessName(companyNameRes.getWords());
                });
                Optional.ofNullable(socialCreditCodeRes).ifPresent(item -> {
                    baiduBusinessLicenseVO.setCreditCode(socialCreditCodeRes.getWords());
                });
            }
        } catch (Exception e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        return baiduBusinessLicenseVO;
    }

    @Override
    public BaiduIdCardVO idCardRecognize(BaiduIdCardDTO idCardDTO) {
        BaiduIdCardVO baiduIdCardVO = new BaiduIdCardVO();
        // 获取访问token
        String accessToken = baiduOcrAuthService.getAccessToken();

        // 组装参数
        HashMap<String, String> params = new HashMap<>();
        if (StrUtil.isNotEmpty(idCardDTO.getImage())) {
            params.put("image", idCardDTO.getImage());
        }
        String url = idCardDTO.getUrl();
        if (StrUtil.isEmpty(idCardDTO.getImage()) && StrUtil.isNotEmpty(url)) {
            if (url.contains("/")) {
                url = URLEncodeUtil.encodeAll(url);
            }
            params.put("url", url);
        }
        params.put("id_card_side", idCardDTO.getIdCardSide());
        try {
            long begin = System.currentTimeMillis();
            String resultStr = HttpUtil.post(idCardUrl, accessToken, params);
            long end = System.currentTimeMillis();
            log.info("===》调用百度请求时间：" + (end - begin));
            JSONObject jsonObject = JSONObject.parseObject(resultStr);
            // 错误日志打印
            if (StrUtil.isNotEmpty(jsonObject.getString("error_msg"))
                    || StrUtil.isNotEmpty(jsonObject.getString("error_code"))) {
                log.error("OCR解析失败：{}", jsonObject);
                return null;
            }
            JSONObject wordsResult = jsonObject.getJSONObject("words_result");
            Optional.ofNullable(wordsResult).ifPresent(idCardInfo -> {
                if (idCardDTO.getIdCardSide().equals("front")) {
                    WordResult address = JSONObject.parseObject(wordsResult.getString("住址"), WordResult.class);
                    WordResult idCardNumber = JSONObject.parseObject(wordsResult.getString("公民身份号码"), WordResult.class);
                    WordResult sex = JSONObject.parseObject(wordsResult.getString("性别"), WordResult.class);
                    WordResult name = JSONObject.parseObject(wordsResult.getString("姓名"), WordResult.class);

                    if (!Objects.isNull(address)) {
                        baiduIdCardVO.setAddress(address.getWords());
                    }
                    if (!Objects.isNull(idCardNumber)) {
                        baiduIdCardVO.setIdCardNumber(idCardNumber.getWords());
                    }
                    if (!Objects.isNull(name)) {
                        baiduIdCardVO.setName(name.getWords());
                    }
                    if (!Objects.isNull(sex)) {
                        baiduIdCardVO.setSex(sex.getWords());
                    }
                }
                if (idCardDTO.getIdCardSide().equals("back")) {
                    WordResult expiryDate = JSONObject.parseObject(wordsResult.getString("失效日期"), WordResult.class);
                    WordResult issuingAuthority = JSONObject.parseObject(wordsResult.getString("签发机关"), WordResult.class);
                    WordResult dateOfIssue = JSONObject.parseObject(wordsResult.getString("签发日期"), WordResult.class);
                    if (!Objects.isNull(expiryDate)) {
                        baiduIdCardVO.setExpiryDate(expiryDate.getWords());
                    }
                    if (!Objects.isNull(issuingAuthority)) {
                        baiduIdCardVO.setIssuingAuthority(issuingAuthority.getWords());
                    }
                    if (!Objects.isNull(dateOfIssue)) {
                        baiduIdCardVO.setDateOfIssue(dateOfIssue.getWords());
                    }
                }
            });
            baiduIdCardVO.setImageStatus(jsonObject.getString("image_status"));

        } catch (Exception e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        return baiduIdCardVO;
    }

    @Override
    public BaiduBankcardVO bankcardRecognize(BaiduBankcardDTO bankcardDTO) {
        BaiduBankcardVO baiduBankcardVO = new BaiduBankcardVO();
        // 获取访问token
        String accessToken = baiduOcrAuthService.getAccessToken();
        // 组装参数
        HashMap<String, String> params = new HashMap<>();
        if (StrUtil.isNotEmpty(bankcardDTO.getImage())) {
            params.put("image", bankcardDTO.getImage());
        }
        String url = bankcardDTO.getUrl();
        if (StrUtil.isEmpty(bankcardDTO.getImage()) && StrUtil.isNotEmpty(url)) {
            if (url.contains("/")) {
                url = URLEncodeUtil.encodeAll(url);
            }
            params.put("url", url);
        }
        try {
            String resultStr = HttpUtil.post(bankcardUrl, accessToken, params);

            JSONObject jsonObject = JSONObject.parseObject(resultStr);
            // 错误日志打印
            if (StrUtil.isNotEmpty(jsonObject.getString("error_msg")) || StrUtil.isNotEmpty(jsonObject.getString("error_code"))) {
                log.error("OCR解析失败：{}", jsonObject);
                return null;
            }

            JSONObject resultObject = JSONObject.parseObject(resultStr);
            JSONObject result = resultObject.getJSONObject("result");
            Optional.ofNullable(result).ifPresent(resultItem -> {
                baiduBankcardVO.setBankName(resultItem.getString("bank_name"));
                baiduBankcardVO.setBankCardNumber(resultItem.getString("bank_card_number"));
                baiduBankcardVO.setValidDate(resultItem.getString("valid_date"));
                baiduBankcardVO.setBankCardType(resultItem.getString("bank_card_type"));
                baiduBankcardVO.setHolderName(resultItem.getString("holder_name"));
            });
        } catch (Exception e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        return baiduBankcardVO;
    }

    @Override
    public BaiduVatInvoiceVO vatInvoiceRecognize(BaiduVatInvoiceDTO vatInvoiceDTO) {
        BaiduVatInvoiceVO vatInvoiceVO = new BaiduVatInvoiceVO();
        // 获取访问token
        String accessToken = baiduOcrAuthService.getAccessToken();
        // 组装参数
        HashMap<String, String> params = new HashMap<>();
        if (StrUtil.isNotEmpty(vatInvoiceDTO.getImage())) {
            params.put("image", vatInvoiceDTO.getImage());
        }
        String url = vatInvoiceDTO.getUrl();
        if (StrUtil.isEmpty(vatInvoiceDTO.getImage()) && StrUtil.isNotEmpty(url)) {
            if (url.contains("/")) {
                url = URLEncodeUtil.encodeAll(url);
            }
            params.put("url", url);
        }
        if (StrUtil.isNotEmpty(vatInvoiceDTO.getPdfFileData())) {
            params.put("pdf_file", vatInvoiceDTO.getPdfFileData());
        }
        try {
            String resultStr = HttpUtil.post(vatInvoiceUrl, accessToken, params);

            JSONObject jsonObject = JSONObject.parseObject(resultStr);
            // 错误日志打印
            if (StrUtil.isNotEmpty(jsonObject.getString("error_msg")) || StrUtil.isNotEmpty(jsonObject.getString("error_code"))) {
                log.error("OCR解析失败：{}", jsonObject);
                return null;
            }

            JSONObject wordsResult = jsonObject.getJSONObject("words_result");
            Optional.ofNullable(wordsResult).ifPresent(resultItem -> {
                vatInvoiceVO.setInvoiceName(resultItem.getString("InvoiceTypeOrg"));
                vatInvoiceVO.setPurchaserName(resultItem.getString("PurchaserName"));
                vatInvoiceVO.setPurchaserTaxNumber(resultItem.getString("PurchaserRegisterNum"));
                vatInvoiceVO.setSellerName(resultItem.getString("SellerName"));
                vatInvoiceVO.setSellerTaxNumber(resultItem.getString("SellerRegisterNum"));
                vatInvoiceVO.setAmountInFiguers(resultItem.getString("AmountInFiguers"));
                JSONArray commodityTaxRate = resultItem.getJSONArray("CommodityTaxRate");
                Optional.ofNullable(commodityTaxRate).ifPresent(taxRates -> {
                    String word = taxRates.getJSONObject(0).getString("word");
                    vatInvoiceVO.setTaxRate(word);
                });
            });
        } catch (Exception e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        return vatInvoiceVO;
    }

    @Override
    public BaiduAccountOpeningPermitVO accountOpeningPermitRecognize(BaiduAccountOpeningPermitDTO accountOpeningPermitDTO) {
        accountOpeningPermitDTO.setTemplateSign(templateId);
        BaiduAccountOpeningPermitVO accountOpeningPermitVO = new BaiduAccountOpeningPermitVO();
        // 获取访问token
        String accessToken = baiduOcrAuthService.getAccessToken();
        // 组装参数
        HashMap<String, String> params = new HashMap<>();
        if (StrUtil.isNotEmpty(accountOpeningPermitDTO.getImage())) {
            params.put("image", accountOpeningPermitDTO.getImage());
        }
        String url = accountOpeningPermitDTO.getUrl();
        if (StrUtil.isEmpty(accountOpeningPermitDTO.getImage()) && StrUtil.isNotEmpty(url)) {
            if (url.contains("/")) {
                url = URLEncodeUtil.encodeAll(url);
            }
            params.put("url", url);
        }
        params.put("templateSign", accountOpeningPermitDTO.getTemplateSign());
        try {
            String resultStr = HttpUtil.post(accountOpeningPermitUrl, accessToken, params);
            JSONObject jsonObject = JSONObject.parseObject(resultStr);
            // 错误日志打印
            if (StrUtil.isNotEmpty(jsonObject.getString("error_code"))
                    && !jsonObject.getString("error_code").equals("0")
                    && !jsonObject.getString("error_msg").isEmpty()) {
                log.error("OCR解析失败：{}", jsonObject);
                return null;
            }
            JSONObject data = jsonObject.getJSONObject("data");
            JSONArray ret = data.getJSONArray("ret");
            for (int i = 0; i < ret.size(); i++) {
                JSONObject obj = ret.getJSONObject(i);
                if ("法定代表人".equals(obj.getString("word_name"))) {
                    accountOpeningPermitVO.setWithdrawalAccountName(obj.getString("word"));
                }
                if ("账号".equals(obj.getString("word_name"))) {
                    accountOpeningPermitVO.setReceivingAccount(obj.getString("word"));
                }
                if ("开户银行".equals(obj.getString("word_name"))) {
                    accountOpeningPermitVO.setBankName(obj.getString("word"));
                }
                if ("开户名称".equals(obj.getString("word_name"))) {
                    accountOpeningPermitVO.setAccountName(obj.getString("word"));
                }
            }
        } catch (Exception e) {
            throw new BaseException(SourceErrorType.SERVICE);
        }
        return accountOpeningPermitVO;
    }
}
