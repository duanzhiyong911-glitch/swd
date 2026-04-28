package com.swd.ljdw.general.controller.ocr;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.pojo.ocr.*;
import com.swd.ljdw.general.oss.AliOSSUtil;
import com.swd.ljdw.general.service.AbstractOcrRecognize;
import com.swd.ljdw.general.service.ImageCommonService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author zhangqin
 * @since 2023年8月2日
 * OCR识别封装
 */
@Api(tags = "OCR识别封装")
@RestController
@RequestMapping("/ocrCommon")
public class OcrCommonController extends AbstractController {

    @Autowired
    private AbstractOcrRecognize baiduOcrRecognizeImpl;

    @Autowired
    private ImageCommonService imageCommonService;

    @PostMapping("/getInfo")
    @ApiOperation(value = "OCR通用识别，filePath优先，如果没有，获取file")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "type", value = "OCR类型，1:营业执照, 2:身份证正面, 3:身份证背面, 4:银行卡, 5:增值发票, 6:开户许可", required = true, dataType = "int"),
            @ApiImplicitParam(name = "file", value = "文件", dataType = "__file"),
            @ApiImplicitParam(name = "filePath", value = "文件路径", dataType = "string")
    })
    public JsonResult ocrRecognize(@RequestParam("type") Integer type,
                                   @RequestParam(value = "file", required = false) MultipartFile file,
                                   @RequestParam(value = "filePath", required = false) String filePath) {
        if (null == file && CharSequenceUtil.isBlank(filePath)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        String url = null;
         if(CharSequenceUtil.isNotBlank(filePath) && AliOSSUtil.isFileExist(filePath)){
             String suffix = FileUtil.getSuffix(filePath);
             boolean isPDF = "PDF".equalsIgnoreCase(suffix);
             if(isPDF){
                 // pdf下载文件
                 file = AliOSSUtil.downloadAsMultipartFile(filePath);
             }else {
                 // 根据文件路径key获取链接
                 url = imageCommonService.getUrl(filePath);
                 file = null;
             }
         }
        String lang = getUser().getLang();
        JsonResult<?> result;
        switch (type) {
            // 1:营业执照
            case 1:
                BaiduBusinessLicenseDTO baiduBusinessLicenseDTO = new BaiduBusinessLicenseDTO();
                baiduBusinessLicenseDTO.setFile(file);
                baiduBusinessLicenseDTO.setUrl(url);
                BaiduBusinessLicenseVO businessLicenseVO = baiduOcrRecognizeImpl.businessLicenseRecognize(baiduBusinessLicenseDTO);
                // 企业名称英文括号转成中文
                if (null != businessLicenseVO){
                    businessLicenseVO.setBusinessName(replaceEnglishParentheses(businessLicenseVO.getBusinessName()));
                    result = JsonResponseUtil.succ(businessLicenseVO);
                }else {
                    result = JsonResponseUtil.fail(SourceErrorType.SERVICE);
                }
                break;
            // 2:身份证正面
            case 2:
                BaiduIdCardDTO baiduIdCardFrontDTO = new BaiduIdCardDTO();
                baiduIdCardFrontDTO.setFile(file);
                baiduIdCardFrontDTO.setUrl(url);
                baiduIdCardFrontDTO.setIdCardSide("front");
                BaiduIdCardVO idCardFrontVO = baiduOcrRecognizeImpl.idCardRecognize(baiduIdCardFrontDTO);
                if (ObjectUtil.isEmpty(idCardFrontVO.getIdCardNumber())){
                    // 身份证号为空则判断识别失败
                    result = JsonResponseUtil.fail(SourceErrorType.SERVICE);
                }else{
                    result = JsonResponseUtil.succ(idCardFrontVO);
                }
                break;
            //  3:身份证背面
            case 3:
                BaiduIdCardDTO baiduIdCardBackDTO = new BaiduIdCardDTO();
                baiduIdCardBackDTO.setFile(file);
                baiduIdCardBackDTO.setUrl(url);
                baiduIdCardBackDTO.setIdCardSide("back");
                BaiduIdCardVO idCardBackVO = baiduOcrRecognizeImpl.idCardRecognize(baiduIdCardBackDTO);
                if (ObjectUtil.isEmpty(idCardBackVO.getIssuingAuthority())){
                    // 签发机关为空则判断识别失败
                    result = JsonResponseUtil.fail(SourceErrorType.SERVICE);
                }else{
                    result = JsonResponseUtil.succ(idCardBackVO);
                }
                break;
            // 4:银行卡
            case 4:
                BaiduBankcardDTO baiduBankcardDTO = new BaiduBankcardDTO();
                baiduBankcardDTO.setFile(file);
                baiduBankcardDTO.setUrl(url);
                BaiduBankcardVO bankcardVO = baiduOcrRecognizeImpl.bankcardRecognize(baiduBankcardDTO);
                if (ObjectUtil.isEmpty(bankcardVO.getBankCardNumber()) || ObjectUtil.isEmpty(bankcardVO.getBankName())){
                    // 识别结果银行卡号为空或者银行名称为空则判定失败
                    result = JsonResponseUtil.fail(SourceErrorType.SERVICE);
                }else {
                    result = JsonResponseUtil.succ(bankcardVO);
                }
                break;
            // 5:增值发票
            case 5:
                BaiduVatInvoiceDTO baiduVatInvoiceDTO = new BaiduVatInvoiceDTO();
                baiduVatInvoiceDTO.setPdfFile(file);
                baiduVatInvoiceDTO.setUrl(url);
                BaiduVatInvoiceVO vatInvoiceVO = baiduOcrRecognizeImpl.vatInvoiceRecognize(baiduVatInvoiceDTO);
                // 发票名称、购买方名称英文括号转中文
                if (null != vatInvoiceVO){
                    vatInvoiceVO.setInvoiceName(replaceEnglishParentheses(vatInvoiceVO.getInvoiceName()));
                    vatInvoiceVO.setPurchaserName(replaceEnglishParentheses(vatInvoiceVO.getPurchaserName()));
                    vatInvoiceVO.setSellerName(replaceEnglishParentheses(vatInvoiceVO.getSellerName()));
                    result = JsonResponseUtil.succ(vatInvoiceVO);
                }else{
                    result = JsonResponseUtil.fail(SourceErrorType.SERVICE);
                }
                break;
            // 6:开户许可证
            case 6:
                BaiduAccountOpeningPermitDTO baiduAccountOpeningPermitDTO = new BaiduAccountOpeningPermitDTO();
                baiduAccountOpeningPermitDTO.setFile(file);
                baiduAccountOpeningPermitDTO.setUrl(url);
                BaiduAccountOpeningPermitVO accountOpeningPermitVO = baiduOcrRecognizeImpl.accountOpeningPermitRecognize(baiduAccountOpeningPermitDTO);
                // 提现账户名英文括号转中文
                if (null != accountOpeningPermitVO){
                    accountOpeningPermitVO.setWithdrawalAccountName(replaceEnglishParentheses(accountOpeningPermitVO.getWithdrawalAccountName()));
                    result = JsonResponseUtil.succ(accountOpeningPermitVO);
                }else{
                    result = JsonResponseUtil.fail(SourceErrorType.SERVICE);
                }
                break;
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return result;
    }

    private void validOcrImage(MultipartFile file){
        // 校验格式:bmp、jpg、jpeg、png、pdf
        String originalFilename = file.getOriginalFilename();
        if(!ValidatorUtils.validateImageFormat(originalFilename) && !ValidatorUtils.validPdf(originalFilename)){
            throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
        }
        // 最大上传文件大小：5MB
        if (!ValidatorUtils.checkFileSize(file.getSize(), 5, "M")) {
            throw new BaseException(DetailedErrorType.FILE_SIZE_ERROR);
        }
    }

    /**
     * 英文括号转成中文括号
     * @param input
     * @return
     */
    public static String replaceEnglishParentheses(String input) {
        return input.replaceAll("\\(", "（").replaceAll("\\)", "）");
    }

}
