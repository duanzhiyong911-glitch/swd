package com.swd.ljdw.user.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.api.feign.user.RemoteAccountInoutDetailService;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoneyTwo;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.profit.AccountInfoDTO;
import com.swd.ljdw.user.entity.pojo.profit.AccountInoutDetailDTO;
import com.swd.ljdw.user.entity.pojo.profit.AccountInoutDetailVO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.IAccountInfoService;
import com.swd.ljdw.user.service.IAccountInoutDetailService;
import com.swd.ljdw.user.service.IServiceProviderService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 收支明细接口
 *
 * @author : hugc
 * @version 1.0
 * @since 2023-01-26
 */
@Slf4j
@Api(tags = "C端APP-账户收支明细")
@RestController
@RequestMapping(RemoteAccountInoutDetailService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class AccountInoutDetailController extends AbstractController implements RemoteAccountInoutDetailService {

    @Autowired
    private IAccountInoutDetailService accountInoutDetailService;
    @Autowired
    private IAccountInfoService accountInfoService;
    @Autowired
    IServiceProviderService serviceProviderService;

    /**
     * 将DTO转换成PO
     *
     * @param accountInoutDetailDTO DTO实体
     * @return DTO
     */
    private AccountInoutDetailVO convert2VO(AccountInoutDetailDTO accountInoutDetailDTO) {
        if (ObjectUtil.isEmpty(accountInoutDetailDTO)) {
            return null;
        }
        AccountInoutDetailVO vo = new AccountInoutDetailVO();
        BigDecimal amount = accountInoutDetailDTO.getAmount();

        //金额显示
        if (amount.compareTo(BigDecimal.valueOf(0)) >= 0) {
            vo.setAmount("+ " + amount.setScale(2, BigDecimal.ROUND_DOWN));
        } else {
            vo.setAmount("- " + amount.setScale(2, BigDecimal.ROUND_DOWN));
        }
        //类型显示,todo 差翻译
        Integer inOutType = accountInoutDetailDTO.getInOutType();
        if (ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN == inOutType) {
            vo.setInOutTypeStr("收入");
        }
        if (ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT == inOutType) {
            vo.setInOutTypeStr("支出");
        }
        //余额显示
        String currency = accountInoutDetailDTO.getCurrency();
        BigDecimal balance = accountInoutDetailDTO.getBalance();
        vo.setBalance(transferBigDecimal(balance,currency,false));
        //单号
        vo.setBusTradeNo(accountInoutDetailDTO.getBusTradeNo());
        //时间
        vo.setCreateTime(DateUtil.formatDateTime(accountInoutDetailDTO.getCreateTime()));
        return vo;
    }

    private List<Long> getAccountIdByUser(long entId, String currency) {
//        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(userId);
//        if (serviceProviderDTO == null) {
//            return Collections.emptyList();
//        }
//        Long serviceProviderId = serviceProviderDTO.getId();
        List<AccountInfoDTO> accountInfoDTO = accountInfoService.selectAccountByServiceProviderId(entId, currency);
        List<Long> accountList = new ArrayList<>();
        if (accountInfoDTO == null) {
            return accountList;
        } else {
            for (AccountInfoDTO dto : accountInfoDTO) {
                accountList.add(dto.getId());
            }
        }

        return accountList;
    }

    /**
     * 分页查询
     *
     * @param pageNo   页码
     * @param pageSize 行数
     * @return result 结果对象
     */
    @ApiImplicitParams(value = {@ApiImplicitParam(name = "pageNo", value = "页码", dataType = "int", example = "1", required = true),
            @ApiImplicitParam(name = "pageSize", value = "行数", dataType = "int", example = "10"),
            @ApiImplicitParam(name = "searchId", value = "单号", dataType = "String"),
            @ApiImplicitParam(name = "beginTime", value = "开始时间", dataType = "Date"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Date"),
            @ApiImplicitParam(name = "currency", value = "币种，CNY为人民币(默认)，USD为美元", dataType = "String"),
            @ApiImplicitParam(name = "inOutType", value = "收入类型，0：收入，1：支出", dataType = "int"),
            @ApiImplicitParam(name = "tradeType", value = "交易类型：可用账户：0 收入-分账；1 支出-提现；2 线下分账；" +
                    "3 线下提现；4 支出-提现手续费；5 收入-退汇；6 收入-手续费；7 支出-线下分账；8 收入-提现到账；" +
                    "9 收入-套餐赠送；20 支出-套餐赠送", dataType = "int"),
            @ApiImplicitParam(name = "bisUserId", value = "账户id", dataType = "String")
    })
    @ApiOperation("分页查询")
    @GetMapping("selectPage")
    public JsonResult<PageVO<AccountInoutDetailVO>> selectPage(@RequestParam int pageNo, @RequestParam int pageSize,
                                                               @RequestParam(required = false) String searchId,
                                                               @RequestParam(required = false) Date beginTime,
                                                               @RequestParam(required = false) Date endTime,
                                                               @RequestParam(required = false) String currency,
                                                               @RequestParam(required = false) Integer inOutType,
                                                               @RequestParam(required = false) Integer tradeType,
                                                               @RequestParam(required = false) String bisUserId) {
        TokenUser user = getTokenUser();
        PageVO<AccountInoutDetailVO> pageVO = new PageVO<>();
        // 币种为空默认设置人民币
        if (CharSequenceUtil.isBlank(currency)) {
            currency = ProfitSharingConstant.CURRENCY_TYPE_CNY;
        }
        // 根据当前登录用户id和币种查询资金账户id列表 client_account_info
        List<Long> accountIds = null;
        if (StringUtil.isNotEmpty(bisUserId)){
            // 判断当前用户是否是管理员
            if (!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())) {
                throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
            }
            accountIds = getAccountIdByUser(user.getEntId(), currency);
        }else {
            // 根据当前登录用户id和币种查询资金账户id列表 client_account_info
            accountIds = getAccountIdByUser(user.getUserId(), currency);
        }
        if (CollUtil.isEmpty(accountIds)) {
            return JsonResponseUtil.succ(pageVO);
        }
//        Long lPayId = null;
        // 校验单号是否为空，是否是数字
        if(CharSequenceUtil.isNotBlank(searchId)){
            return JsonResponseUtil.succ(pageVO);
        }
//        else if(CharSequenceUtil.isNotBlank(searchId) && NumberUtil.isNumber(searchId)){
//            lPayId=Long.parseLong(searchId);
//        }
        // 查询收支明细表 client_account_inout_detail
        PageVO<AccountInoutDetailDTO> page = accountInoutDetailService.selectPage(pageNo, pageSize, accountIds, searchId,
                beginTime, endTime, inOutType, tradeType);
        pageVO.setTotal(page.getTotal());
        List<AccountInoutDetailDTO> data = page.getData();
        pageVO.setData(convert2VOList(data));
        return JsonResponseUtil.succ(pageVO);
    }

    /**
     * 将DTO列表转换成VO列表
     *
     * @param accountInoutDetailDTOList DTO实体列表
     * @return List
     */
    private List<AccountInoutDetailVO> convert2VOList(List<AccountInoutDetailDTO> accountInoutDetailDTOList) {
        if (CollUtil.isEmpty(accountInoutDetailDTOList)) {
            return Collections.emptyList();
        }
        List<AccountInoutDetailVO> results = new ArrayList<>();
        int no = 1;
        for (AccountInoutDetailDTO dto : accountInoutDetailDTOList) {
            AccountInoutDetailVO vo = convert2VO(dto);
            if (vo != null) {
                vo.setNo(no);
                results.add(vo);
                no++;
            }
        }
        return results;
    }

    @ApiOperation("导出")
    @GetMapping("explore")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "searchId", value = "单号", dataType = "String"),
            @ApiImplicitParam(name = "beginTime", value = "开始时间", dataType = "Date"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Date"),
            @ApiImplicitParam(name = "currency", value = "币种，CNY为人民币(默认)，USD为美元", dataType = "String"),
            @ApiImplicitParam(name = "inOutType", value = "收入类型，0：收入，1：支出", dataType = "int"),
            @ApiImplicitParam(name = "tradeType", value = "交易类型：可用账户：0 收入-分账；1 支出-提现；2 线下分账；" +
                    "3 线下提现；4 支出-提现手续费；5 收入-退汇；6 收入-手续费；7 支出-线下分账；8 收入-提现到账；" +
                    "9 收入-套餐赠送；20 支出-套餐赠送", dataType = "int"),
            @ApiImplicitParam(name = "bisUserId", value = "账户id", dataType = "String"),
            @ApiImplicitParam(name = "serviceProviderId", value = "服务商id", dataType = "String")

    })
    public void explore(HttpServletResponse response, @RequestParam(required = false) String searchId,
                        @RequestParam(required = false) Date beginTime,
                        @RequestParam(required = false) Date endTime,
                        @RequestParam(required = false) String currency,
                        @RequestParam(required = false) Integer inOutType,
                        @RequestParam(required = false) Integer tradeType,
                        @RequestParam(required = false) String bisUserId) {
        TokenUser user = getTokenUser();
        if (CharSequenceUtil.isBlank(currency)) {
            currency = ProfitSharingConstant.CURRENCY_TYPE_CNY;
        }
        List<Long> accountIds = null;
        // b端用户id不为null，说明是管理员在服务商管理页面查看他人收支明细
        if (StringUtil.isNotEmpty(bisUserId)){
            // 判断当前用户是否是管理员
            if (!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())) {
                throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
            }
            accountIds = getAccountIdByUser(user.getEntId(), currency);
        }else {
            // 根据当前登录用户id和币种查询资金账户id列表 client_account_info
            accountIds = getAccountIdByUser(user.getUserId(), currency);
        }
        /*导出标题,国际化*/
        List<String[]> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        if (lang.contains("CN")) {
            String[] titiles = {"序号", "收支金额", "类型", "余额", "单号", "时间"};
            result.add(titiles);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            String[] titiles = {"序號", "收支金額", "類型", "餘額", "單號", "時間"};
            result.add(titiles);
        } else {
            String[] titiles = {"NO", "income or expenditure", "type", "balance", "odd number", "time"};
            result.add(titiles);
        }
//        Long lPayId = null;
        if(CharSequenceUtil.isNotBlank(searchId)){
            ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
            return;
        }
//        else if(CharSequenceUtil.isNotBlank(searchId) && NumberUtil.isNumber(searchId)){
//            lPayId=Long.parseLong(searchId);
//        }
        if (CollUtil.isNotEmpty(accountIds)) {
            List<AccountInoutDetailDTO> list = accountInoutDetailService.selectList(accountIds, searchId, beginTime, endTime, inOutType, tradeType);
            if (list != null && !list.isEmpty()) {
                List<AccountInoutDetailVO> voList = convert2VOList(list);
                for (AccountInoutDetailVO vo : voList) {
                    // 数据库utc时间转本地时间
                    String utcTime = vo.getCreateTime();
                    String createTime = DateTimeUtil.converUtC0ToLoaclTime(utcTime, user.getTimeZone());
                    // 添加到表
                    String[] item = {String.valueOf(vo.getNo()), vo.getAmount(), vo.getTradeTypeStr(), vo.getBalance(), vo.getBusTradeNo(), createTime};
                    result.add(item);
                }
            }
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @ApiOperation("收支金额")
    @GetMapping("getBalance")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "searchId", value = "单号", dataType = "String"),
            @ApiImplicitParam(name = "beginTime", value = "开始时间", dataType = "Date"),
            @ApiImplicitParam(name = "endTime", value = "结束时间", dataType = "Date"),
            @ApiImplicitParam(name = "currency", value = "币种，CNY为人民币(默认)，USD为美元", dataType = "String"),
            @ApiImplicitParam(name = "inOutType", value = "收入类型，0：收入，1：支出", dataType = "int"),
            @ApiImplicitParam(name = "tradeType", value = "交易类型：可用账户：0 收入-分账；1 支出-提现；2 线下分账；" +
                    "3 线下提现；4 支出-提现手续费；5 收入-退汇；6 收入-手续费；7 支出-线下分账；8 收入-提现到账；" +
                    "9 收入-套餐赠送；20 支出-套餐赠送", dataType = "int"),
            @ApiImplicitParam(name = "bisUserId", value = "账户id", dataType = "String")
    })
    public JsonResult<String> getBalance(@RequestParam(required = false) String searchId,
                                         @RequestParam(required = false) Date beginTime,
                                         @RequestParam(required = false) Date endTime,
                                         @RequestParam(required = false) String currency,
                                         @RequestParam(required = false) Integer inOutType,
                                         @RequestParam(required = false) Integer tradeType,
                                         @RequestParam(required = false) String bisUserId) {
        User user = getUser();
        if (CharSequenceUtil.isBlank(currency)) {
            currency = ProfitSharingConstant.CURRENCY_TYPE_CNY;
        }
        BigDecimal bigDecimal = BigDecimal.valueOf(0);
//        Long lPayId = null;
        String show = "";
        if(CharSequenceUtil.isNotBlank(searchId)){
            show = transferBigDecimal(bigDecimal, currency,true);
            return JsonResponseUtil.succ(show);
        }
//        else if(CharSequenceUtil.isNotBlank(searchId) && NumberUtil.isNumber(searchId)){
//            lPayId=Long.parseLong(searchId);
//        }
        List<Long> accountIds = null;
        if (StringUtil.isNotEmpty(bisUserId)){
            accountIds = getAccountIdByUser(Long.valueOf(bisUserId), currency);
        }else {
            // 根据当前登录用户id和币种查询资金账户id列表 client_account_info
            accountIds = getAccountIdByUser(user.getUserId(), currency);
        }
        if (CollUtil.isEmpty(accountIds)) {
            show = transferBigDecimal(bigDecimal, currency,true);
            return JsonResponseUtil.succ(show);
        }
        List<AccountInoutDetailDTO> list = accountInoutDetailService.selectList(accountIds, searchId, beginTime, endTime, inOutType, tradeType);
        if (CollUtil.isEmpty(list)) {
            show = transferBigDecimal(bigDecimal, currency,true);
            return JsonResponseUtil.succ(show);
        }
        for (AccountInoutDetailDTO dto : list) {
            if (ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN == dto.getInOutType()) {
                bigDecimal = bigDecimal.add(dto.getAmount());
            }
            if (ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT == dto.getInOutType()) {
                bigDecimal = bigDecimal.subtract(dto.getAmount());
            }
        }
        show = transferBigDecimal(bigDecimal, currency,true);
        return JsonResponseUtil.succ(show);
    }

    private String transferBigDecimal(BigDecimal bigDecimal, String currency,boolean showSign) {
        String sign = "";
        if (showSign && bigDecimal.compareTo(BigDecimal.valueOf(0)) < 0 ) {
            sign = "-";
        } else if(showSign && bigDecimal.compareTo(BigDecimal.valueOf(0)) >= 0) {
            sign = "+";
        }
        if (ProfitSharingConstant.CURRENCY_TYPE_CNY.equals(currency)) {
            return sign + "￥" + bigDecimal.setScale(2, BigDecimal.ROUND_DOWN);
        } else {
            return sign + "$" + bigDecimal.setScale(2, BigDecimal.ROUND_DOWN);
        }
    }

    private String transferBigDecimalByInOutType(BigDecimal bigDecimal, String currency, int inOutType) {
        String sign = "";
        if (ProfitSharingConstant.ACCOUNT_INOUT_TYPE_IN == inOutType) {
            sign = "+";
        }
        if (ProfitSharingConstant.ACCOUNT_INOUT_TYPE_OUT == inOutType) {
            sign = "-";
        }
        if (ProfitSharingConstant.CURRENCY_TYPE_CNY.equals(currency)) {
            return sign + "￥" + bigDecimal.setScale(2, BigDecimal.ROUND_DOWN);
        } else {
            return sign + "$" + bigDecimal.setScale(2, BigDecimal.ROUND_DOWN);
        }
    }

    @Override
    @PostMapping("/generateIncomeDetailsAndMoneyOpt")
    @Transactional(rollbackFor = Exception.class)
    public JsonResult<Integer> generateIncomeDetailsAndMoneyOpt(@RequestBody RemoteAccountInoutDetailAndMoney detailsAndMoneyOpt) {
        int i = accountInoutDetailService.generateIncomeDetailsAndMoneyOpt(detailsAndMoneyOpt);
        return JsonResponseUtil.succ(i);
    }

    @Override
    @PostMapping("/generateIncomeDetailsAndMoneyOptTwo")
    @Transactional(rollbackFor = Exception.class)
    public JsonResult<Integer> generateIncomeDetailsAndMoneyOptTwo(@RequestBody RemoteAccountInoutDetailAndMoneyTwo inoutDetailAndMoneyOpt) {
        RemoteAccountInoutDetailAndMoney platformInoutDetailAndMoney = inoutDetailAndMoneyOpt.getPlatformInoutDetailAndMoney();
        RemoteAccountInoutDetailAndMoney serviceProviderInoutDetailAndMoney = inoutDetailAndMoneyOpt.getServiceProviderInoutDetailAndMoney();
        int platformRes = accountInoutDetailService.generateIncomeDetailsAndMoneyOpt(platformInoutDetailAndMoney);
        int serviceProviderRes = accountInoutDetailService.generateIncomeDetailsAndMoneyOpt(serviceProviderInoutDetailAndMoney);
        if (platformRes > 0 && serviceProviderRes > 0) {
            return JsonResponseUtil.succ(1);
        }
        log.error("账户金额操作失败或收支明细生成失败");
        throw new BaseException(SourceErrorType.SERVICE);
    }

}
