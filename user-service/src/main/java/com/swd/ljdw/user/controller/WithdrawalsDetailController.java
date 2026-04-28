package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.constant.*;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.user.enums.CurrencyEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.withdraw.EnterpriseWithdrawalStrategyImpl;
import com.swd.ljdw.user.service.withdraw.WithdrawContext;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.user.util.PhoneNumberUtil;
import io.swagger.annotations.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 提现明细表 接口
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-07-20
 */
@Api(tags = "提现明细表")
@RestController
@RequestMapping("/withdrawalsDetail")
@RequiredArgsConstructor
public class WithdrawalsDetailController extends AbstractController {

    @Autowired
    private WithdrawContext withdrawContext;

    @Autowired
    private IAccountInfoService iAccountInfoService;

    private final IWithdrawalsDetailService withdrawalsDetailService;

    @Autowired
    private IServiceProviderService iServiceProviderService;

    @Autowired
    private ImageCommonService imageCommonService;

    @Autowired
    private EnterpriseWithdrawalStrategyImpl enterpriseWithdrawalStrategyImpl;

    @Autowired
    private UserService userService;

    @Autowired
    private IRealNameAuthService iRealNameAuthService;

    /**
     * 分页查询
     *
     * @param queryDTO   提现明细查询参数DTO
     * @return result 结果对象
     */
    @ApiOperation("提现明细分页查询")
    @ApiParam(name = "withdrawalsDetailQueryDTO", value = "提现明细查询参数DTO")
    @PostMapping("selectPage")
    public JsonResult<PageVO<WithdrawalsDetailListVO>> selectPage(@RequestBody WithdrawalsDetailQueryDTO queryDTO) {
        // 获取当前登录用户
        User userToken = getUser();
        // 入参获取服务商id
        Long serviceProviderId = queryDTO.getServiceProviderId();
        // 币种
        String currency = queryDTO.getCurrency();
        if (CharSequenceUtil.isBlank(currency)){
            currency = CurrencyEnum.CNY.getCurrency();
        }
        // 搜索情况判断
        Long accountId = searchJudge(userToken, serviceProviderId, currency);
        queryDTO.setAccountId(accountId);

        PageVO<WithdrawalsDetailListDTO> page = withdrawalsDetailService.selectPage(queryDTO);
        // 获取列表数据
        List<WithdrawalsDetailListDTO> data = page.getData();
        // 转换成VO列表
        List<WithdrawalsDetailListVO> list = convert2VOList(data, currency);
        PageVO<WithdrawalsDetailListVO> pageVO = new PageVO<>();
        pageVO.setTotal(page.getTotal());
        pageVO.setData(list);
        return JsonResponseUtil.succ(pageVO);
    }

    /**
     * 分页查询
     *
     * @param queryDTO   提现明细查询参数DTO
     * @return result 结果对象
     */
    @ApiOperation("提现审核分页查询")
    @ApiParam(name = "queryDTO", value = "提现明细查询参数DTO")
    @PostMapping("selectReviewPage")
    public JsonResult<PageVO<WithdrawalsDetailListVO>> selectReviewPage(@RequestBody WithdrawalsDetailQueryDTO queryDTO) {
        // 判断当前用户是否是管理员
        User userToken = getUser();
        if (!UserConstant.ACCOUNT_ADMIN.equals(userToken.getUserType())) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        // 币种默认人民币
        String currency = queryDTO.getCurrency();
        if (CharSequenceUtil.isBlank(currency)){
            currency = ProfitSharingConstant.CURRENCY_TYPE_CNY;
        }
        PageVO<WithdrawalsDetailListDTO> page = withdrawalsDetailService.selectReviewPage(queryDTO);
        // 获取列表数据
        List<WithdrawalsDetailListDTO> data = page.getData();
        // 转换成VO列表
        List<WithdrawalsDetailListVO> list = convert2VOList(data, currency);
        PageVO<WithdrawalsDetailListVO> pageVO = new PageVO<>();
        pageVO.setTotal(page.getTotal());
        pageVO.setData(list);
        return JsonResponseUtil.succ(pageVO);
    }



    @ApiOperation("获取合计提现金额")
    @GetMapping("getWithdrawalsTotalAmount")
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "serviceProviderId", value = "服务商id", dataType = "Long"),
            @ApiImplicitParam(name = "currency", value = "币种（人民币：CNY，美元：USD），默认人民币", dataType = "String"),
            @ApiImplicitParam(name = "startTime", value = "开始日期"),
            @ApiImplicitParam(name = "endTime", value = "结束日期"),
            @ApiImplicitParam(name = "status", value = "状态(0提现中，1提现成功，2提现失败，3退汇）", dataType = "Integer"),
            @ApiImplicitParam(name = "type", value = "类型（1企业账号，2个人账号）", dataType = "Integer"),
            @ApiImplicitParam(name = "busTradeNo", value = "业务订单号", dataType = "String")
    })
    public JsonResult<OrderSumAmountVO> getWithdrawalsTotalAmount(@RequestParam(required = false) Long serviceProviderId,
                                                                  @RequestParam(required = false) String currency,
                                                                  @RequestParam(required = false) String startTime,
                                                                  @RequestParam(required = false) String endTime,
                                                                  @RequestParam(required = false) Integer status,
                                                                  @RequestParam(required = false) Integer type,
                                                                  @RequestParam(required = false) String busTradeNo
                                                                  ) {
        // 获取当前登录用户
        User userToken = getUser();
        if (null == currency || currency.isEmpty()){
            // 默认币种为人民币
            currency = CurrencyEnum.CNY.getCurrency();
        }
        // 搜索情况判断
        Long accountId = searchJudge(userToken, serviceProviderId, currency);

        BigDecimal bigDecimal = new BigDecimal(0);
        // 状态不为提现成功或全部，直接返回0
        if (null != status && !status.equals(WithdrawalStatusEnum.SUCCESSFUL_WITHDRAWAL.getStatus())){
            String withdrawalsTotalAmountStr = transferBigDecimal(bigDecimal, currency, false);
            return JsonResponseUtil.succ(new OrderSumAmountVO(withdrawalsTotalAmountStr,null,currency));
        }

        // 查询提现明细表提现成功总额
        BigDecimal withdrawalsTotalAmount = withdrawalsDetailService.getWithdrawalsTotalAmount(accountId, startTime, endTime, type, busTradeNo);
        bigDecimal = withdrawalsTotalAmount == null ? bigDecimal : withdrawalsTotalAmount;
        // 金额添加￥或＄符号
        String withdrawalsTotalAmountStr = transferBigDecimal(bigDecimal, currency, false);
        OrderSumAmountVO orderSumAmountVO = new OrderSumAmountVO(withdrawalsTotalAmountStr,null, currency);

        return JsonResponseUtil.succ(orderSumAmountVO);
    }

    private String transferBigDecimal(BigDecimal bigDecimal, String currency,boolean showSign) {
        String sign = "";
        if (showSign && bigDecimal.compareTo(BigDecimal.valueOf(0)) < 0 ) {
            sign = "-";
        } else if(showSign && bigDecimal.compareTo(BigDecimal.valueOf(0)) >= 0) {
            sign = "+";
        }
        if (ProfitSharingConstant.CURRENCY_TYPE_CNY.equals(currency)) {
            return sign + "￥" + bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).abs();
        } else {
            return sign + "$" + bigDecimal.setScale(2, BigDecimal.ROUND_DOWN).abs();
        }
    }

    /**
     * 根据主键查询
     *
     * @param id 主键id
     * @return result 结果对象
     */
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "id", value = "主键id", dataType = "java.lang.String")})
    @ApiOperation("根据主键id查询，提现明细详情查询")
    @GetMapping("getById")
    public JsonResult<WithdrawalsDetailVO> getById(@RequestParam String id) {
        WithdrawalsDetail withdrawalsDetail = withdrawalsDetailService.selectById(id);
        WithdrawalsDetailVO withdrawalsDetailVO = convert2DetailVO(withdrawalsDetail);
        if (null == withdrawalsDetailVO){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 设置审核账户的名称
        Long reviewAccountId = withdrawalsDetailVO.getReviewAccountId();
        if(reviewAccountId!=null){
            User byUserId = userService.getByUserId(reviewAccountId);
            if(byUserId!=null){
                withdrawalsDetailVO.setReviewAccountName(byUserId.getUserName());
            }
        }
        // 提现成功回单
        String withdrawalsSuccessReceiptUrl = withdrawalsDetailVO.getWithdrawalsSuccessReceiptUrl();
        if (null != withdrawalsSuccessReceiptUrl && !withdrawalsSuccessReceiptUrl.isEmpty()){
            withdrawalsDetailVO.setWithdrawalsSuccessReceiptFullUrl(imageCommonService.getUrl(withdrawalsSuccessReceiptUrl));
        }
        // 发票链接
        String invoiceUrl = withdrawalsDetailVO.getInvoiceUrl();
        if (null != invoiceUrl && !invoiceUrl.isEmpty()){
            // 获取完整链接
            withdrawalsDetailVO.setInvoiceFullUrl(imageCommonService.getUrl(invoiceUrl));
            // 提取文件名称
            withdrawalsDetailVO.setInvoiceFileName(this.extractFileName(invoiceUrl));
        }
        return JsonResponseUtil.succ(withdrawalsDetailVO);
    }

    /**
     * 图片路径提取文件名
     * 图片路径规则：images/年份月份/uuid-文件名 ImageCommonServiceImpl.upload
     * @param input
     * @return
     */
    private String extractFileName(String input) {
        // 匹配uuid的正则表达式
        String regex = "([a-fA-F0-9]{8}(?:-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12})";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);

        if (matcher.find()) {
            // 获取整个匹配的字符串（即UUID）
            String uuid = matcher.group();
            // 获取下标，+1是因为uuid后面有横杠-
            int index = matcher.end();
            // 获取UUID后面的文件名部分
            String fileName = input.substring(index);
            //如果开始时-，去掉
            if(fileName.startsWith("-")){
                fileName = fileName.substring(1);
            }
            return fileName;
        }
        return "";
    }

    /**
     *
     * @param withdrawalsDetailDTO
     * @return
     */
    @ApiOperation("提现")
    @ApiParam(name = "withdrawalsDetailDTO", value = "提现DTO")
    @PostMapping("/withdraw")
    public JsonResult<String> withdraw(@RequestBody WithdrawalsDetailDTO withdrawalsDetailDTO) {
        //非空校验
        Assert.notNull(withdrawalsDetailDTO.getReceivingAccount(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getReceiver(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getWithdrawalsAmount(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getReceivedAmount(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getDeductionAmount(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getServiceCharge(),DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(withdrawalsDetailDTO.getType(),DetailedErrorType.PARAM_IS_NULL);
        // 若税率大于6%，则提示“请上传符合规则的专票”
        BigDecimal taxRate = withdrawalsDetailDTO.getTaxRate();
        if (null != taxRate && taxRate.compareTo(BigDecimal.valueOf(6)) > 0){
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 企业提现校验
        if(WithdrawalTypeEnum.ENTERPRISE_WITHDRAWAL.getType().equals(withdrawalsDetailDTO.getType())){
            validEnterprise(withdrawalsDetailDTO);
        }
        JsonResult withdraw = withdrawContext.withdraw(withdrawalsDetailDTO);
        return withdraw;
    }

    /**
     * 企业提现修改记录
     *
     * @param withdrawalsDetailUpdateDTO 实体DTO
     * @return result 结果对象
     */
    @ApiOperation("企业提现修改记录")
    @ApiParam(name = "withdrawalsDetailUpdateDTO", value = "实体VO")
    @PostMapping("enterpriseUpdate")
    public JsonResult<String> enterpriseUpdate(@RequestBody WithdrawalsDetailUpdateDTO withdrawalsDetailUpdateDTO) {
        if(null == withdrawalsDetailUpdateDTO.getStatus()){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        // 获取当前B端用户的登录名
        User user = getUser();
        Long userId = user.getUserId();
        withdrawalsDetailUpdateDTO.setReviewAccountId(userId);
        enterpriseWithdrawalStrategyImpl.enterpriseUpdate(withdrawalsDetailUpdateDTO);
        return JsonResponseUtil.succ("修改成功");
    }

    @ApiOperation("导出Excel")
    @PostMapping("explore")
    @ApiParam(name = "withdrawalsDetailQueryDTO", value = "提现明细查询dto")
    public void explore(HttpServletResponse response, @RequestBody(required = false) WithdrawalsDetailQueryDTO queryDTO) {
        if (null == queryDTO){
            queryDTO = new WithdrawalsDetailQueryDTO();
        }
        // 获取当前登录用户
        User userToken = getUser();
        // 入参获取服务商id
        Long serviceProviderId = queryDTO.getServiceProviderId();
        // 币种
        String currency = queryDTO.getCurrency();
        if (CharSequenceUtil.isBlank(currency)){
            currency = CurrencyEnum.CNY.getCurrency();
        }
        // 搜索情况判断
        Long accountId = searchJudge(userToken, serviceProviderId, currency);
        queryDTO.setAccountId(accountId);
        /*导出标题,国际化*/
        List<String[]> result = new ArrayList<>();
        // 获取当前登录用户的语言
        String lang = userToken.getLang().toUpperCase();
        if (lang.contains(LangConstant.Chinese.toUpperCase())) {
            String[] titles = {"序号", "提现单号", "收款账户", "收款人", "提现金额", "提现账号","税率", "补差额(税)", "费率", "手续费", "扣除金额", "关联单号", "状态", "类型", "申请时间"};
            result.add(titles);
        } else if (lang.contains(LangConstant.HongKong.toUpperCase()) || lang.contains("TW")) {
            String[] titles = {"序號", "提現單號", "收款賬戶", "收款人", "提現金額", "提現賬號", "稅率", "補差額(稅)", "費率", "手續費", "扣除金額", "關聯單號", "狀態", "類型", "申請時間"};

            result.add(titles);
        } else {
            String[] titles = {"NO", "Withdrawal Number", "Receiving Account", "Payee", "Withdrawal Amount", "Withdrawal Account", "Tax Rate", "Tax Diff", "Charge Rate", "Service Charge", "Deduction Amount", "Withdrawals Order", "Status", "Type", "Application Time"};
            result.add(titles);
        }

        // 查询提现明细表 client_withdrawals_detail
        List<WithdrawalsDetailListDTO> dtoList = withdrawalsDetailService.selectList(queryDTO);
        // 转换成VO列表
        List<WithdrawalsDetailListVO> voList = convert2VOList(dtoList, currency);
        if (dtoList != null && !dtoList.isEmpty()) {
            for (WithdrawalsDetailListVO vo : voList) {
                // 数据库UTC时间转本地时间
                String utcTime = vo.getApplyTime();
                String applyTime = DateTimeUtil.convertUtc0ToLocalTime(utcTime, userToken.getTimeZoneSecond());
                String status = WithdrawalStatusEnum.getDescByStatus(vo.getStatus());
                if (null == status){
                    throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
                }
                // 添加到excel表
                String[] item = {String.valueOf(vo.getNo()), vo.getBusTradeNo(), vo.getReceivingAccount(),
                        vo.getReceiver(), vo.getWithdrawalsAmount(), vo.getWithdrawalsAccount(), vo.getTaxRate(),
                        vo.getTaxDiff(), vo.getChargeRate(), vo.getServiceCharge(), vo.getDeductionAmount(),
                        vo.getWithdrawalsOrderId(), status, WithdrawalTypeEnum.getDescByType(vo.getType()), applyTime};
                result.add(item);
            }
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    /**
     * 提现明细搜索情况判断
     * @param userToken 缓存token
     * @param serviceProviderId 服务商id
     * @param currency 币种
     * @return 可用账户id
     */
    public Long searchJudge(User userToken, Long serviceProviderId, String currency){
        if (null == serviceProviderId){
            // 前端不传服务商id，且登录用户不是管理员，说明是当前登录用户查看自己的数据
            if (ObjectUtil.notEqual(userToken.getUserType(), UserConstant.ACCOUNT_ADMIN)){
                Long userId = userToken.getUserId();
                ServiceProviderDTO serviceProviderDTO = iServiceProviderService.selectByBisUserId(userId);
                // 设置为登录用户的服务商id
                serviceProviderId = serviceProviderDTO.getId();
            }else {
                // 前端不传服务商id，且登录用户是管理员，说明是管理员查看所有人数据
                return null;
            }
        }else {
            // 前端传服务商id，且登录用户不是管理员，权限不足
            if (ObjectUtil.notEqual(userToken.getUserType(), UserConstant.ACCOUNT_ADMIN)){
                throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
            }
            // 前端传服务商id，且登录用户是管理员，说明是管理员查看某人的数据
        }
        // 根据服务商id和币种查询账户信息表client_account_info
        AccountInfoDTO accountInfoDTO = iAccountInfoService.selectProfitAccount(serviceProviderId, currency, AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE);
        if(null == accountInfoDTO){
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        // 返回自己的or某人的可用账户id
        return accountInfoDTO.getId();
    }

    /**
     * 企业提现校验
     * @param withdrawalsDetailDTO
     */
    public void validEnterprise(WithdrawalsDetailDTO withdrawalsDetailDTO){
        // 服务商id
        Long serviceProviderId = withdrawalsDetailDTO.getServiceProviderId();
        // 发票名称
        String invoiceName = withdrawalsDetailDTO.getInvoiceName();
        // 收款人
        String receiver = withdrawalsDetailDTO.getReceiver();
        // 购买方名称
        String purchaserName = withdrawalsDetailDTO.getPurchaserName();
        // 购买方税号
        String purchaserTaxNumber = withdrawalsDetailDTO.getPurchaserTaxNumber();
        // 销售方名称
        String sellerName = withdrawalsDetailDTO.getSellerName();
        // 销售方税号
        String sellerTaxNumber = withdrawalsDetailDTO.getSellerTaxNumber();
        if (receiver.length() > 50) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        if (!WithdrawalInvoiceConstant.invoiceName.equals(invoiceName)){
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 购买方名称不正确：广州斯沃德科技有限公司
        if(!purchaserName.equals(WithdrawalInvoiceConstant.purchaserName)){
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 购买方纳税人识别号不正确：  9144011655059785XY
        if(!purchaserTaxNumber.equals(WithdrawalInvoiceConstant.purchaserTaxNumber)){
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 根据服务商id查询实名认证表client_real_name_auth，查询是否已经企业实名
        RealNameAuth realNameAuth = iRealNameAuthService.getByServiceProviderIdAndType(serviceProviderId, RealNameAuthConstant.BUSINESS_REAL_NAME);
        if(null == realNameAuth){
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        // 企业名称
        String businessName = realNameAuth.getBusinessName();
        // 社会统一信用码
        String creditCode = realNameAuth.getCreditCode();
        // 销售方名称和实名企业名称不一致
        if (!businessName.equals(sellerName)){
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 销售方税号与实名同意社会信用码不一致
        if (!creditCode.equals(sellerTaxNumber)){
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
    }

    /**
     * 截取银行名字：中国工商银行股份有限公司广州萝岗支行 ——> 中国工商银行
     * @param input
     * @return
     */
    public static String extractBankName(String input) {
        if (ObjectUtil.isEmpty(input)){
            return input;
        }
        int endIndex = input.indexOf("银行");
        if (endIndex != -1) {
            return input.substring(0, endIndex + 2);
        }
        return input;
    }

    /**
     * 隐藏收款账户
     * @param list
     */
    public void maskAccount( List<WithdrawalsDetailListDTO> list){
        for (WithdrawalsDetailListDTO vo : list) {
            // 收款账户(****0123（xx银行）或者180****01（支付宝）)
            String receivingAccount = vo.getReceivingAccount();
            // 收款账户类型（1.银行卡（企业账户只有该选项）,2.支付宝）
            Integer receivingAccountType = vo.getReceivingAccountType();
            // 类型（1企业账号，2个人账号）
            Integer type = vo.getType();
            // 隐藏字段
            String maskedAccount;
            if (receivingAccountType == 1){
                // 若是银行卡提现，则为“*”“+银行卡号后4位”+“（收款银行）”，；
                maskedAccount = "****" + receivingAccount.substring(receivingAccount.length() - 4);
                // 获取开户行
                String bankName = vo.getBankName();
                // 提取银行名称
//                String eBankName = extractBankName(bankName);
                maskedAccount += "（"+bankName+"）";
            }else if(PhoneNumberUtil.checkPhone(receivingAccount)){
                // 支付宝账号为手机号，仅显示前3位和后2位，如“支付宝（137******40）
                maskedAccount = receivingAccount.substring(0, 3) + "******" + receivingAccount.substring(9)+"（支付宝）";
            }else{
                // 支付宝账号为邮箱账号，仅显示邮件名前两位，用户名其他内容加密处理，如15545522@qq.com--->“支付宝（15*******@qq.com）。
                String[] parts = receivingAccount.split("@");
                String emailName = parts[0];
                String domain = parts[1];
                String maskedEmailName = emailName.substring(0, 2) + emailName.substring(2).replaceAll(".", "*");
                maskedAccount = maskedEmailName + "@" + domain+"（支付宝）";
            }
            vo.setReceivingAccount(maskedAccount);
        }
    }

    /**
     * 将DTO列表转换成VO列表
     *
     * @param withdrawalsDetailListDTOList DTO实体列表
     * @return List
     */
    private List<WithdrawalsDetailListVO> convert2VOList(List<WithdrawalsDetailListDTO> withdrawalsDetailListDTOList, String currency) {
        if (CollUtil.isEmpty(withdrawalsDetailListDTOList)) {
            return Collections.emptyList();
        }
        // 隐藏收款账户
        maskAccount(withdrawalsDetailListDTOList);
        List<WithdrawalsDetailListVO> results = new ArrayList<>();
        int no = 1;
        // userId和拼接名称的map
        HashMap<Long, String> userId2NameMap  = new HashMap<>(1);
        for (WithdrawalsDetailListDTO dto : withdrawalsDetailListDTOList) {
            WithdrawalsDetailListVO vo = convert2VO(dto, currency);
            if (vo != null) {
                vo.setNo(no);
                results.add(vo);
                no++;
            }
            // 根据userId获取拼接名称
            if (vo != null && vo.getBisUserId() != null) {
                Long bisUserId = Long.parseLong(vo.getBisUserId());
                // 根据userId从map获取对应拼接名，如果没有则查询并放入map
                String spliceName = userId2NameMap.computeIfAbsent(bisUserId, key -> userService.getSpliceNameByUserId(key));
                userId2NameMap.put(bisUserId, spliceName);
                // 设置提现账户名
                vo.setWithdrawalsAccount(spliceName);
            }
        }
        return results;
    }

    /**
     * 将DTO转换成VO
     *
     * @param dto DTO实体
     * @return DTO
     */
    private WithdrawalsDetailListVO convert2VO(WithdrawalsDetailListDTO dto, String currency) {
        if (ObjectUtil.isEmpty(dto)) {
            return null;
        }
        WithdrawalsDetailListVO vo = BeanUtil.copyProperties(dto, WithdrawalsDetailListVO.class);
        // 时间格式转换
        vo.setApplyTime(DateUtil.formatDateTime(dto.getApplyTime()));
        // 提现、扣除金额、手续费添加金额符号
        vo.setWithdrawalsAmount(transferBigDecimal(dto.getWithdrawalsAmount(),currency,false));
        vo.setDeductionAmount(transferBigDecimal(dto.getDeductionAmount(),currency,false));
        vo.setServiceCharge(transferBigDecimal(dto.getServiceCharge(),currency,false));
        if (null == dto.getTaxDiff()){
            vo.setTaxDiff("-");
        }else {
            vo.setTaxDiff(transferBigDecimal(dto.getTaxDiff(), currency, false));
        }
        // 关联单号（云平台订单号）为0或者空则设置-
        if ("0".equals(dto.getWithdrawalsOrderId()) || CharSequenceUtil.isBlank(dto.getWithdrawalsOrderId())){
            vo.setWithdrawalsOrderId("-");
        }
        // 税率、费率增加百分号%
        if (null != dto.getTaxRate()){
            vo.setTaxRate(dto.getTaxRate().stripTrailingZeros() + "%");
        }else{
            vo.setTaxRate("-");
        }
        vo.setChargeRate(dto.getChargeRate().stripTrailingZeros() + "%");
        // 收款账户类型、状态、账户类型字符串
        vo.setReceivingAccountTypeStr(WithdrawalChannelTypeEnum.getDescByType(vo.getReceivingAccountType()));
        vo.setStatusStr(WithdrawalStatusEnum.getDescByStatus(vo.getStatus()));
        vo.setTypeStr(WithdrawalTypeEnum.getDescByType(vo.getType()));
        return vo;
    }

    /**
     * 将DTO转换成提现明细详情VO
     *
     * @param withdrawalsDetail DTO实体
     * @return DTO
     */
    private WithdrawalsDetailVO convert2DetailVO(WithdrawalsDetail withdrawalsDetail) {
        if (ObjectUtil.isEmpty(withdrawalsDetail)) {
            return null;
        }
        Long accountId = withdrawalsDetail.getAccountId();
        AccountInfo accountInfo = iAccountInfoService.getById(accountId);
        String currency = accountInfo.getCurrency();
        WithdrawalsDetailVO vo = BeanUtil.copyProperties(withdrawalsDetail, WithdrawalsDetailVO.class);
        //时间
        vo.setApplyTime(DateUtil.formatDateTime(withdrawalsDetail.getApplyTime()));
        vo.setWithdrawalsTime(DateUtil.formatDateTime(withdrawalsDetail.getWithdrawalsTime()));
        vo.setReturnRemittanceTime(DateUtil.formatDateTime(withdrawalsDetail.getReturnRemittanceTime()));
        // 金额添加金额符号
        vo.setWithdrawalsAmount(transferBigDecimal(withdrawalsDetail.getWithdrawalsAmount(),currency,false));
        vo.setReceivedAmount(transferBigDecimal(withdrawalsDetail.getReceivedAmount(),currency,false));
        vo.setDeductionAmount(transferBigDecimal(withdrawalsDetail.getDeductionAmount(),currency,false));
        vo.setServiceCharge(transferBigDecimal(withdrawalsDetail.getServiceCharge(),currency,false));
        // 补差额
        if (null != withdrawalsDetail.getTaxDiff()){
            vo.setTaxDiff(transferBigDecimal(withdrawalsDetail.getTaxDiff(),currency,false));
        }else {
            vo.setTaxDiff("-");
        }
        // 税率、费率增加百分号%
        if (null != withdrawalsDetail.getTaxRate()){
            vo.setTaxRate(withdrawalsDetail.getTaxRate().stripTrailingZeros() + "%");
        }else{
            vo.setTaxRate("-");
        }

        vo.setChargeRate(withdrawalsDetail.getChargeRate().stripTrailingZeros() + "%");
        // 关联单号（云平台订单号）为0或者空则设置-
        if ("0".equals(withdrawalsDetail.getWithdrawalsOrderId()) || CharSequenceUtil.isBlank(withdrawalsDetail.getWithdrawalsOrderId())){
            vo.setWithdrawalsOrderId("-");
        }
        // 收款账户类型、状态、账户类型字符串
        vo.setReceivingAccountTypeStr(WithdrawalChannelTypeEnum.getDescByType(vo.getReceivingAccountType()));
        vo.setStatusStr(WithdrawalStatusEnum.getDescByStatus(vo.getStatus()));
        vo.setTypeStr(WithdrawalTypeEnum.getDescByType(vo.getType()));
        HashMap<Long,String> userId2NameMap = new HashMap<>(1);
        // 根据userId获取拼接名称
        if (withdrawalsDetail.getBisUserId() != null) {
            Long bisUserId = withdrawalsDetail.getBisUserId();
            // 根据userId从map获取对应拼接名，如果没有则查询并放入map
            String spliceName = userId2NameMap.computeIfAbsent(bisUserId, key -> userService.getSpliceNameByUserId(key));
            userId2NameMap.put(bisUserId, spliceName);
            // 设置提现账户名
            vo.setWithdrawalsAccount(spliceName);
        }
        return vo;
    }

}
