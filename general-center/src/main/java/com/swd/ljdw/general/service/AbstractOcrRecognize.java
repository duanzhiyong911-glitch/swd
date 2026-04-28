package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.pojo.ocr.*;

/**
 * @author ch
 * @since 2023年7月21日
 * OCR抽象
 */
public interface AbstractOcrRecognize {
    /***
     * 营业执照识别
     * @return
     */
    public BaiduBusinessLicenseVO businessLicenseRecognize(BaiduBusinessLicenseDTO businessLicenseDTO);

    /***
     * 身份证识别
     * @return
     */
    public BaiduIdCardVO idCardRecognize(BaiduIdCardDTO idCardDTO);

    /***
     * 银行卡识别
     * @return
     */
    public BaiduBankcardVO bankcardRecognize(BaiduBankcardDTO bankcardDTO);

    /***
     * 发票识别
     * @return
     */
    public BaiduVatInvoiceVO vatInvoiceRecognize(BaiduVatInvoiceDTO vatInvoiceDTO);


    /***
     * 开户许可识别
     * @return
     */
    public BaiduAccountOpeningPermitVO accountOpeningPermitRecognize(BaiduAccountOpeningPermitDTO accountOpeningPermitDTO);


}
