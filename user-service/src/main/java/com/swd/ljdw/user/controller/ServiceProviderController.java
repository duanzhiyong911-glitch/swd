package com.swd.ljdw.user.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.api.feign.user.RemoteServiceProviderService;
import com.swd.ljdw.api.pojo.user.profit.*;
import com.swd.ljdw.api.pojo.user.serviceProvider.*;
import com.swd.ljdw.commons.constant.LangConstant;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.ProfitSharingSettingDTO;
import com.swd.ljdw.user.entity.pojo.ServiceProviderCarInfo;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.profit.*;
import com.swd.ljdw.user.enums.AccountTypeEnum;
import com.swd.ljdw.user.enums.CurrencyEnum;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * 服务商 接口
 *
 * @author : icxx
 * @version 1.0
 * @since 2023-01-26
 */
@Api(tags = "C端APP-服务商管理")
@RestController
@RequestMapping(RemoteServiceProviderService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class ServiceProviderController extends AbstractController implements RemoteServiceProviderService {

    @Autowired
    private IServiceProviderService serviceProviderService;

    @Autowired
    private IProfitSharingConfigService profitSharingConfigService;

    @Autowired
    private IAccountInfoService accountInfoService;

    @Autowired
    private IAccountInoutDetailService accountInoutDetailService;

    @Autowired
    private UserService userService;

    /**
     * 分页查询
     *
     * @param pageNo   页码
     * @param pageSize 行数
     * @return result 结果对象
     */
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "pageNo", value = "页码", dataType = "int", example = "1", required = true),
            @ApiImplicitParam(name = "pageSize", value = "行数", dataType = "int", example = "10", required = true),
            @ApiImplicitParam(name = "searchId", value = "下拉的服务商id", dataType = "Long"),
            @ApiImplicitParam(name = "currency", value = "币种，CNY为人民币(默认)，USD为美元", dataType = "String"),
            @ApiImplicitParam(name = "showSub", value = "是否显示下级", dataType = "boolean")
    })
    @ApiOperation("分页查询")
    @GetMapping("/selectPage")
    public JsonResult<PageVO<RemoteServiceProviderVO>> selectPage(@RequestParam int pageNo, @RequestParam int pageSize, String currency, Long searchId, Boolean showSub) {
        User user = getUser();
        String lang = user.getLang();
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
        if (serviceProviderDTO == null || serviceProviderDTO.getId() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (serviceProviderDTO.getStatus().equals(ProfitSharingConstant.SERVICE_PROVIDER_STATUS_STOP)) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        Integer level = serviceProviderDTO.getLevel();
        if (level >= ProfitSharingConstant.Tier_3_Service_Provider) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        if (CharSequenceUtil.isBlank(currency)) {
            currency = ProfitSharingConstant.CURRENCY_TYPE_CNY;
        }
        if (showSub == null) {
            showSub = false;
        }
        if (searchId == null) {
            searchId = serviceProviderDTO.getId();
        }
        PageVO<ServiceProviderVO> serviceProviderVOPageVO = serviceProviderService.selectPage(pageNo, pageSize, searchId, user.getUserId(), currency, showSub);
        PageVO<RemoteServiceProviderVO> pageVO = new PageVO<>();
        pageVO.setData(BeanUtil.copyToList(serviceProviderVOPageVO.getData(), RemoteServiceProviderVO.class));
        pageVO.setTotal(serviceProviderVOPageVO.getTotal());
        return JsonResponseUtil.succ(pageVO);
    }

    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "searchId", value = "下拉的服务商id", dataType = "Long"),
            @ApiImplicitParam(name = "currency", value = "币种，CNY为人民币(默认)，USD为美元", dataType = "String"),
            @ApiImplicitParam(name = "showSub", value = "是否显示下级", dataType = "boolean")
    })
    @ApiOperation("导出")
    @GetMapping("/export")
    public void export(HttpServletResponse response, String currency, Long searchId, Boolean showSub) {
        User user = getUser();
        String lang = user.getLang();
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
        if (serviceProviderDTO == null || serviceProviderDTO.getId() == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (serviceProviderDTO.getStatus().equals(ProfitSharingConstant.SERVICE_PROVIDER_STATUS_STOP)) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        Integer level = serviceProviderDTO.getLevel();
        if (level >= ProfitSharingConstant.Tier_3_Service_Provider) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        if (CharSequenceUtil.isBlank(currency)) {
            currency = ProfitSharingConstant.CURRENCY_TYPE_CNY;
        }
        if (showSub == null) {
            showSub = false;
        }
        if (searchId == null) {
            searchId = serviceProviderDTO.getId();
        }
        PageVO<ServiceProviderVO> serviceProviderVOPageVO = serviceProviderService.selectPage(0, 20, searchId, user.getUserId(), currency, showSub);
        List<ServiceProviderVO> serviceProviderVOS = new ArrayList<>();
        //展开列表
        List<ServiceProviderVO> data = serviceProviderVOPageVO.getData();
        expandList(data,serviceProviderVOS);
        /*导出标题,国际化*/
        List<String[]> result = new ArrayList<>();
        if (lang.contains(LangConstant.Chinese.toUpperCase())) {
            String[] titiles = {"客户名称", "服务商等级", "上级服务商", "设备服务类分账比例","软件服务类分账比例","设备激活类分账比例", "累计分账", "账户余额", "实名验证"};
            result.add(titiles);
        } else if (lang.contains(LangConstant.HongKong.toUpperCase()) || lang.contains("TW")) {
            String[] titiles = {"客戶名稱", "服務商等級", "上級服務商", "設備服務類分賬比例","軟件服務類分賬比例","設備啟動類分賬比例","累計分賬", "帳戶餘額", "實名驗證"};
            result.add(titiles);
        } else {
            String[] titiles = {"Customer name", "level", "Superior customer", "Equipment service category accounting ratio", "Software service category accounting ratio", "Equipment activation category accounting ratio",
                    "Cumulative ledger", "balance", "authentication"};
            result.add(titiles);
        }
        if (CollUtil.isNotEmpty(serviceProviderVOS)) {
            for (ServiceProviderVO vo : serviceProviderVOS) {
                String[] item = {String.valueOf(vo.getName()), vo.getLevelStr(), vo.getParentName(),
                        vo.getDeviceServiceProportionStr(),vo.getSoftwareServiceProportionStr(),vo.getDeviceActiveProportionStr(),
                        vo.getAccruingAmountStr(), vo.getBalanceStr(), vo.getRealNameCheckString()};
                result.add(item);
            }
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    private void expandList(List<ServiceProviderVO> data,List<ServiceProviderVO> output){
        if(CollUtil.isNotEmpty(data)){
            for (ServiceProviderVO datum : data) {
                output.add(datum);
                List<ServiceProviderVO> children = datum.getChildren();
                expandList(children,output);
            }
        }
    }
    @ApiOperation("查询服务商配置信息(含最大可分配比例)")
    @GetMapping("/queryServiceProviderConfig")
    @Deprecated
    public JsonResult<RemoteProfitSharingConfigDTO> queryServiceProviderConfig() {
        User user = getUser();
        String lang = user.getLang();
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
        if (serviceProviderDTO == null || serviceProviderDTO.getId() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (serviceProviderDTO.getStatus().equals(ProfitSharingConstant.SERVICE_PROVIDER_STATUS_STOP)) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        Integer level = serviceProviderDTO.getLevel();
        if (level >= ProfitSharingConstant.Tier_3_Service_Provider) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        ProfitSharingConfigDTO config = profitSharingConfigService.selectByServiceProviderId(serviceProviderDTO.getId());
        return JsonResponseUtil.succ(BeanUtil.copyProperties(config, RemoteProfitSharingConfigDTO.class));
    }


    @ApiOperation("新增服务商配置信息")
    @PostMapping("/add")
    public JsonResult<String> add(@ApiParam(name = "ServiceProviderAddVO", value = "编辑实体VO") @RequestBody List<RemoteServiceProviderAddVO> addVOS) {
        if (CollUtil.isEmpty(addVOS)) {
            return JsonResponseUtil.succ();
        }
        User user = getUser();
        String lang = user.getLang();
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
        if (serviceProviderDTO == null || serviceProviderDTO.getId() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        if (serviceProviderDTO.getStatus().equals(ProfitSharingConstant.SERVICE_PROVIDER_STATUS_STOP)) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        Integer level = serviceProviderDTO.getLevel();
        if (level >= ProfitSharingConstant.Tier_3_Service_Provider) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }

        List<String> errorMsgList = new ArrayList<>();
        serviceProviderService.add(user.getUserId(),BeanUtil.copyToList(addVOS, ServiceProviderAddVO.class), serviceProviderDTO, errorMsgList);
        if (CollUtil.isNotEmpty(errorMsgList)) {
            String join = ArrayUtil.join(errorMsgList.toArray(), "; ");
            String msg = "部分添加失败！信息如下：" + join;
            // todo translation
            return JsonResponseUtil.fail();
//            return JsonResponseUtil.fail("5005", msg, false);
        }
        return JsonResponseUtil.succ("");
    }


    @ApiOperation("更新服务商占比")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "id", value = "服务商id", dataType = "int", required = true),
            @ApiImplicitParam(name = "proportion", value = "占比", dataType = "String", required = true),
    })
    @PostMapping("/updateProportion")
    public JsonResult<String> updateProportion(@RequestBody RemoteServiceProviderEditVO editVO) {
        User user = getUser();
        List<String> strings = serviceProviderService.updateProportion(user.getUserId(), BeanUtil.copyProperties(editVO, ServiceProviderEditVO.class));
        if(CollUtil.isNotEmpty(strings)){
            // todo translation
            return JsonResponseUtil.fail();
//            return JsonResponseUtil.fail("10001",CollUtil.join(strings,","),false);
        }
        return JsonResponseUtil.succ();
    }


    @ApiOperation("查询账号总额、可用余额、冻结余额")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "currency", value = "币种，CNY为人民币(默认)，USD为美元", dataType = "String")
    })
    @GetMapping("/getAccountBalance")
    public JsonResult<RemoteAccountThreeBalanceVO> getAccountBalance(String currency) {
        User user = getUser();
        if (CharSequenceUtil.isBlank(currency)) {
            currency = ProfitSharingConstant.CURRENCY_TYPE_CNY;
        }
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
        if (serviceProviderDTO == null || serviceProviderDTO.getId() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long serviceProviderId = serviceProviderDTO.getId();
        // 可用余额
        BigDecimal availableBalance = BigDecimal.valueOf(0D);
        // 冻结余额
        BigDecimal freezeBalance = BigDecimal.valueOf(0D);
        // 总额
        BigDecimal balance = BigDecimal.valueOf(0D);
        List<AccountInfoDTO> list = accountInfoService.selectAccountByServiceProviderId(serviceProviderId, currency);
        if (CollUtil.isNotEmpty(list)) {
            for (AccountInfoDTO dto : list) {
                // 如果类型是可用账号，添加可用余额
                if (dto.getAccountType().equals(AccountTypeEnum.ACCOUNT_TYPE_AVAILABLE.getAccountType())) {
                    availableBalance = availableBalance.add(dto.getBalance());
                }
                // 类型是冻结账号，添加冻结余额
                if (dto.getAccountType().equals(AccountTypeEnum.ACCOUNT_TYPE_FREEZE.getAccountType())) {
                    freezeBalance = freezeBalance.add(dto.getBalance());
                }
            }
            balance = availableBalance.add(freezeBalance);
        }
        AccountThreeBalanceVO accountThreeBalanceVO = new AccountThreeBalanceVO(balance, availableBalance, freezeBalance);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(accountThreeBalanceVO, RemoteAccountThreeBalanceVO.class));
    }

    @ApiOperation("查询冻结余额组成")
    @GetMapping("/getFreezeAccountBalanceDetail")
    @ApiImplicitParam(name = "currency", value = "币种，CNY为人民币(默认)，USD为美元", dataType = "String")
    public JsonResult<RemoteFreezeAccountBalanceDetail> getFreezeAccountBalanceDetail(String currency) {
        if (CharSequenceUtil.isBlank(currency)) {
            currency = CurrencyEnum.CNY.getCurrency();
        }
        Long userId = getUserId();
        String lang = getUser().getLang();
        // 获取服务商id
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserIdEnable(userId);
        if (null == serviceProviderDTO) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Long serviceProviderId = serviceProviderDTO.getId();
        // 获取冻结资金账户id
        AccountInfoDTO freezeAccount = accountInfoService.getFreezeAccount(serviceProviderId, currency);
        if (null == freezeAccount) {
            return JsonResponseUtil.fail(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        Long freezeAccountId = freezeAccount.getId();
        // 查询收支表
        FreezeAccountBalanceDetail freezeAccountBalanceDetail =
                accountInoutDetailService.getFreezeAccountBalanceDetail(freezeAccountId);
        // 拼接金额符号
        String symbol = CurrencyEnum.getSymbolByCurrency(currency);
        freezeAccountBalanceDetail.setProfitFreezeBalanceStr(symbol + freezeAccountBalanceDetail.getProfitFreezeBalance());
        freezeAccountBalanceDetail.setWithdrawalsFreezeBalanceStr(symbol + freezeAccountBalanceDetail.getWithdrawalsFreezeBalance());
        return JsonResponseUtil.succ(BeanUtil.copyProperties(freezeAccountBalanceDetail, RemoteFreezeAccountBalanceDetail.class));
    }


//    @ApiOperation("获取服务商用户树结构")
//    @GetMapping("/getChildStructure")
//    @ApiImplicitParams(value = {
//            @ApiImplicitParam(name = "targetUserId", value = "展开用户id（默认当前用户）", dataType = "long", example = "1"),
//            @ApiImplicitParam(name = "targetServiceProviderId", value = "展开服务商id", dataType = "long", example = "1"),
//    })
//    public JsonResult<List<RemoteTreeServiceProvider>> getChildStructure(Long targetUserId, Long targetServiceProviderId) {
//        User user = getUser();
//        // 未传入服务商id，通过b端用户查询服务商用户树
//        if (Objects.isNull(targetServiceProviderId)) {
//            List<TreeServiceProvider> treeServiceProviders = serviceProviderService.selectChildStructureByBisUserId(targetUserId, user);
//            return JsonResponseUtil.succ(BeanUtil.copyToList(treeServiceProviders, RemoteTreeServiceProvider.class));
//        }
//        // 传入服务商id，通过服务商id查询下级服务商信息
//        List<TreeServiceProvider> treeServiceProviders = serviceProviderService.selectChildStructureById(targetServiceProviderId, user);
//        return JsonResponseUtil.succ(BeanUtil.copyToList(treeServiceProviders, RemoteTreeServiceProvider.class));
//    }

//    @ApiOperation("根据服务商名称模糊查询")
//    @GetMapping("/queryByName")
//    public JsonResult<List<RemoteServiceProviderDTO>> queryByName(String condition) {
//        User userToken = getUser();
//        /* 校验 */
//        Assert.hasLength(condition, DetailedErrorType.PARAM_IS_NULL);
//        condition = condition.trim();
//        List<ServiceProviderDTO> serviceProviderDTOList = serviceProviderService.fuzzyQueryByName(userToken, condition);
//
//        return JsonResponseUtil.succ(BeanUtil.copyToList(serviceProviderDTOList, RemoteServiceProviderDTO.class));
//    }

    @ApiOperation("根据用户id获取服务商信息")
    @GetMapping("/getByBisUserId")
    public JsonResult<RemoteServiceProviderDTO> getByBisUserId(@RequestParam Long userId) {
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(userId);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(serviceProviderDTO, RemoteServiceProviderDTO.class));
    }

    /**
     * 根据id列表更新录音显示状态
     *
     * @param id            id
     * @param voiceShowType 语音余量显示类型，0：M（默认），1：分钟，2：条数
     */
    @ApiOperation("根据id列表更新录音显示状态(1.3.2)")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "id", value = "服务商id", dataType = "long", example = "1"),
            @ApiImplicitParam(name = "voiceShowType", value = "语音余量显示类型，0：M（默认），1：分钟，2：条数", dataType = "int", example = "1"),
    })
    @PostMapping("/updateVoiceShowType")
    public JsonResult<String> updateVoiceShowType(@RequestParam Long id, @RequestParam Integer voiceShowType) {
        serviceProviderService.updateVoiceShowType(id, voiceShowType);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("根据服务商id获取账户变更记录")
    @ApiParam(name = "AccountChangeRecordsDTO", value = "账户变更记录DTO")
    @PostMapping("/getAccountChangeRecords")
    public JsonResult<PageVO<RemoteAccountChangeRecordsVO>> getAccountChangeRecords(@RequestBody RemoteAccountChangeRecordsDTO accountChangeRecordsDTO) {
        Assert.notNull(accountChangeRecordsDTO.getServiceProviderId(), DetailedErrorType.PARAM_IS_NULL);
        PageVO<AccountChangeRecordsVO> pageVO = serviceProviderService.getAccountChangeRecords(BeanUtil.copyProperties(accountChangeRecordsDTO, AccountChangeRecordsDTO.class));
        PageVO<RemoteAccountChangeRecordsVO> remoteVo = new PageVO<>();
        remoteVo.setData(BeanUtil.copyToList(pageVO.getData(), RemoteAccountChangeRecordsVO.class));
        remoteVo.setTotal(pageVO.getTotal());
        return JsonResponseUtil.succ(remoteVo);
    }

//    @ApiOperation("查询累计分账、余额总计（提现优化2023年9月13日）")
//    @ApiImplicitParam(name = "currency", value = "币种（默认CNY人民币）")
//    @GetMapping("/countAccruingAmountAndBalance")
//    public JsonResult<RemoteAccruingAmountAndBalanceVO> countAccruingAmountAndBalance(String currency) {
//        User userToken = getUser();
//        // 仅管理员可查看
//        if (ObjectUtil.notEqual(userToken.getUserType(), UserConstant.ACCOUNT_ADMIN)) {
//            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
//        }
//        if (CharSequenceUtil.isBlank(currency)) {
//            currency = CurrencyEnum.CNY.getCurrency();
//        }
//        // 获取累计分账
//        BigDecimal accruingAmount = accountInoutDetailService.countAccruingAmount(currency);
//        // 获取余额总计
//        BigDecimal totalBalance = accountInfoService.countTotalBalance(currency);
//        // 查不到数据默认0
//        if (ObjectUtil.isEmpty(accruingAmount) || ObjectUtil.isEmpty(totalBalance)) {
//            accruingAmount = new BigDecimal(0);
//            totalBalance = new BigDecimal(0);
//        }
//        // 封装前端对象
//        AccruingAmountAndBalanceVO accruingAmountAndBalanceVO = new AccruingAmountAndBalanceVO();
//        accruingAmountAndBalanceVO.setAccruingAmount(accruingAmount);
//        accruingAmountAndBalanceVO.setTotalBalance(totalBalance);
//        // 填充币种符号
//        String accruingAmountStr = transferBigDecimal(accruingAmount, currency);
//        String totalBalanceStr = transferBigDecimal(totalBalance, currency);
//        accruingAmountAndBalanceVO.setAccruingAmountStr(accruingAmountStr);
//        accruingAmountAndBalanceVO.setTotalBalanceStr(totalBalanceStr);
//        return JsonResponseUtil.succ(BeanUtil.copyProperties(accruingAmountAndBalanceVO, RemoteAccruingAmountAndBalanceVO.class));
//    }

    /**
     * 拼接金额符号
     *
     * @param bigDecimal
     * @param currency
     * @return
     */
    private String transferBigDecimal(BigDecimal bigDecimal, String currency) {
        String symbol = CurrencyEnum.getSymbolByCurrency(currency);
        if (CharSequenceUtil.isBlank(symbol)) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        return symbol + bigDecimal.setScale(2, RoundingMode.DOWN);
    }

//    @ApiOperation("根据编辑的用户id查询可设值的区间")
//    @ApiImplicitParam(name = "targetUserId", value = "编辑服务商对应的b端用户id")
//    @GetMapping("/settingRange")
//    public JsonResult<RemoteProfitSharingSettingDTO> settingRange(Long targetUserId) {
//        User user = getUser();
//        ProfitSharingSettingDTO settingRange = serviceProviderService.getSettingRange(user.getUserId(), targetUserId);
//        return JsonResponseUtil.succ(BeanUtil.copyProperties(settingRange, RemoteProfitSharingSettingDTO.class));
//    }

//    @ApiOperation("根据编辑的服务商id查询可设值的区间")
//    @ApiImplicitParam(name = "targetServiceProviderId", value = "编辑服务商的id")
//    @GetMapping("/settingRangeByServiceProviderId")
//    public JsonResult<RemoteProfitSharingSettingDTO> settingRangeByServiceProviderId(Long targetServiceProviderId) {
//        User user = getUser();
//        ProfitSharingSettingDTO settingRange = serviceProviderService.getSettingRangeByServiceProviderId(user.getUserId(), targetServiceProviderId);
//        return JsonResponseUtil.succ(BeanUtil.copyProperties(settingRange, RemoteProfitSharingSettingDTO.class));
//    }

    @ApiOperation("1.8.9 版本补充数据")
    @GetMapping("/v189/addData")
    public JsonResult<String> addData() {
        serviceProviderService.addData();
        return JsonResponseUtil.succ();
    }

    @Override
    public JsonResult<List<RemoteServiceProviderDTO>> getLinkById(@RequestParam Long id) {
        List<ServiceProviderDTO> list = new ArrayList<>();
        getLinkList(id, list,true);
        list.sort(Comparator.comparingInt(ServiceProviderDTO::getLevel));
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteServiceProviderDTO.class));
    }

    @Override
    public JsonResult<List<RemoteServiceProviderDTO>> getLinkByIdWithPlatform(@RequestParam Long id) {
        List<ServiceProviderDTO> list = new ArrayList<>();
        getLinkList(id, list,false);
        list.sort(Comparator.comparingInt(ServiceProviderDTO::getLevel));
        return JsonResponseUtil.succ(BeanUtil.copyToList(list, RemoteServiceProviderDTO.class));
    }

    private void getLinkList(Long id, List<ServiceProviderDTO> output,boolean skipPlatform) {
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectById(id);
        if(serviceProviderDTO == null){
            return;
        }

        if (skipPlatform && ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID.equals(serviceProviderDTO.getId())) {
            return;
        }
        output.add(serviceProviderDTO);
        getLinkList(serviceProviderDTO.getParentId(), output,skipPlatform);
    }

    @Override
    public JsonResult<RemoteServiceProviderDTO> selectByBisUserId(@RequestParam Long bisUserId) {
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(bisUserId);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(serviceProviderDTO, RemoteServiceProviderDTO.class));
    }

    @Override
    public JsonResult<List<Long>> getServiceProviderSubordinate(@RequestParam Long bisUserId){
        List<Long> serviceProviderSubordinate = serviceProviderService.getServiceProviderSubordinate(bisUserId);
        return JsonResponseUtil.succ(serviceProviderSubordinate);
    }

//    @Override
//    public JsonResult<List<RemoteTreeServiceProvider>> selectChildStructureById(@RequestParam Long targetServiceProviderId, @RequestParam Long userId ){
//        User byUserId = userService.getByUserId(userId);
//        List<TreeServiceProvider> treeServiceProviders = serviceProviderService.selectChildStructureById(targetServiceProviderId, byUserId);
//        return JsonResponseUtil.succ(BeanUtil.copyToList(treeServiceProviders, RemoteTreeServiceProvider.class));
//    }

    @Override
    public JsonResult<RemoteServiceProviderDTO> getByServiceProviderId(@RequestParam Long serviceProviderId){
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectById(serviceProviderId);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(serviceProviderDTO, RemoteServiceProviderDTO.class));
    }

    @Override
    public JsonResult<RemoteServiceProviderDTO> getServiceProviderByImei(@RequestParam String imei){
        ServiceProviderDTO serviceProviderByImei = serviceProviderService.getServiceProviderByImei(imei);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(serviceProviderByImei, RemoteServiceProviderDTO.class));
    }

    @Override
    public JsonResult<List<RemoteServiceProvider>> getServiceProviderInfoByCarIds(@RequestParam List<Long> carIds){
        List<ServiceProvider> serviceProviderInfoByCarIds = serviceProviderService.getServiceProviderInfoByCarIds(carIds);
        return JsonResponseUtil.succ(BeanUtil.copyToList(serviceProviderInfoByCarIds, RemoteServiceProvider.class));
    }

    @Override
    public JsonResult<RemoteServiceProvider> getServiceProviderInfoByCarId(Long carId) {
        ServiceProvider serviceProviderInfoByCarId = serviceProviderService.getServiceProviderInfoByCarId(carId);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(serviceProviderInfoByCarId, RemoteServiceProvider.class));
    }
    @Override
    public JsonResult<List<RemoteServiceProviderCarInfo>> getServiceProviderAndCarInfoByCarIds(@RequestParam List<Long> carIds){
        List<ServiceProviderCarInfo> serviceProviderAndCarInfoByCarIds = serviceProviderService.getServiceProviderAndCarInfoByCarIds(carIds);
        return JsonResponseUtil.succ(BeanUtil.copyToList(serviceProviderAndCarInfoByCarIds, RemoteServiceProviderCarInfo.class));
    }
}
