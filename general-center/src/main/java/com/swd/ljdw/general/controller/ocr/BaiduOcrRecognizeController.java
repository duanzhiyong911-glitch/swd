package com.swd.ljdw.general.controller.ocr;

import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.pojo.ocr.*;
import com.swd.ljdw.general.service.AbstractOcrRecognize;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * @author ch
 * @since 2023年7月21日
 * 百度OCR识别
 */
@Api(tags = "百度OCR识别")
@RestController
@RequestMapping("/croRecognize")
public class BaiduOcrRecognizeController extends AbstractController {


    @Autowired
    private AbstractOcrRecognize baiduOcrRecognizeImpl;

    /**
     * 营业执照识别
     */
    @ApiOperation(value = "营业执照识别")
    @PostMapping("/getBusinessLicenseInfo")
    public JsonResult<BaiduBusinessLicenseVO> getBusinessLicenseInfo(BaiduBusinessLicenseDTO businessLicenseDTO) {
        BaiduBusinessLicenseVO ocrData = baiduOcrRecognizeImpl.businessLicenseRecognize(businessLicenseDTO);
        if (Objects.isNull(ocrData)){
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
        return JsonResponseUtil.succ(ocrData);
    }

    /**
     * 身份证识别
     */
    @ApiOperation(value = "身份证识别")
    @PostMapping("/getIdCardInfo")
    public JsonResult<BaiduIdCardVO> getIdCardInfo(BaiduIdCardDTO baiduIdCardDTO) {
        BaiduIdCardVO baiduIdCardVO = baiduOcrRecognizeImpl.idCardRecognize(baiduIdCardDTO);
        if (Objects.isNull(baiduIdCardVO)){
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
        return JsonResponseUtil.succ(baiduIdCardVO);

    }

    /**
     * 银行卡识别
     */
    @ApiOperation(value = "银行卡识别")
    @PostMapping("/getBankcardInfo")
    public JsonResult<BaiduBankcardVO> getBankcardInfo(BaiduBankcardDTO bankcardDTO) {
        BaiduBankcardVO baiduBankcardVO = baiduOcrRecognizeImpl.bankcardRecognize(bankcardDTO);
        if (Objects.isNull(baiduBankcardVO)){
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
        return JsonResponseUtil.succ(baiduBankcardVO);
    }

    /**
     * 发票识别
     */
    @ApiOperation(value = "增值发票识别")
    @PostMapping("/getVatInvoiceInfo")
    public JsonResult<BaiduVatInvoiceVO> vatInvoiceRecognize(BaiduVatInvoiceDTO vatInvoiceDTO) {
        BaiduVatInvoiceVO vatInvoiceVO = baiduOcrRecognizeImpl.vatInvoiceRecognize(vatInvoiceDTO);
        if (Objects.isNull(vatInvoiceVO)){
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
        return JsonResponseUtil.succ(vatInvoiceVO);
    }

    /**
     * 开户许可识别
     */
    @ApiOperation(value = "开户许可识别")
    @PostMapping("/getAccountOpeningPermitInfo")
    public JsonResult<BaiduAccountOpeningPermitVO> getAccountOpeningPermitInfo(BaiduAccountOpeningPermitDTO accountOpeningPermitDTO) {
        BaiduAccountOpeningPermitVO vatInvoiceVO = baiduOcrRecognizeImpl.accountOpeningPermitRecognize(accountOpeningPermitDTO);
        if (Objects.isNull(vatInvoiceVO)){
            return JsonResponseUtil.fail(SourceErrorType.SERVICE);
        }
        return JsonResponseUtil.succ(vatInvoiceVO);
    }

}
