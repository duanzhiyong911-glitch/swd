package com.swd.ljdw.function.pack.controller.pack;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.*;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.*;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProvider;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.service.ClientPackageAgentConfigService;
import com.swd.ljdw.function.pack.service.ClientPackageService;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.function.pack.service.ServiceProviderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * C端-自定义套餐表 前端控制器
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Api(tags = "C端APP-套餐列表")
@RestController
@RequestMapping("/packageList")
public class PackageListController extends AbstractController {

    @Autowired
    private ClientPackageService clientPackageServiceImpl;
    @Autowired
    private ClientPackageAgentConfigService clientPackageAgentConfigServiceImpl;
    @Autowired
    private RedisService redisService;
    @Autowired
    private ServiceProviderService serviceProviderService;


    @ApiOperation("套餐查询")
    @PostMapping(value = "/select", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ClientCustomPackageListVO>> select(@RequestBody PackageListConditionDTO packageListConditionDTO) {
        JsonResult<List<ClientCustomPackageListVO>> result = clientPackageServiceImpl.select(packageListConditionDTO);
        return result;
    }

    @ApiOperation("套餐编辑")
    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult update(@RequestBody ClientCustomPackageListUpdateDTO clientAgentConfigUpdateDTO) {
        TokenUser userToken = getTokenUser();
        ClientPackageAgentConfig clientPackageAgentConfig = new ClientPackageAgentConfig();
        BeanUtils.copyProperties(clientAgentConfigUpdateDTO, clientPackageAgentConfig);
        clientPackageAgentConfig.setAgentConfigId(clientAgentConfigUpdateDTO.getAgentConfigId());
        // 折扣
        BigDecimal discount = BigDecimal.valueOf(clientAgentConfigUpdateDTO.getDiscount()).divide(BigDecimal.valueOf(100));
        // 折扣价
        BigDecimal discountPrice = clientAgentConfigUpdateDTO.getSalePrice().multiply(discount);
        // 获取套餐指导价
        ClientPackageAgentConfig agentConfig = clientPackageAgentConfigServiceImpl.getById(clientAgentConfigUpdateDTO.getAgentConfigId());
        ClientPackage customClientPackage = clientPackageServiceImpl.getById(agentConfig.getPackId());
        // 指导价
        BigDecimal lowGuideDiscount = BigDecimal.valueOf(70).divide(BigDecimal.valueOf(100));
        BigDecimal lowGuidePrice = customClientPackage.getGuidingPrice().multiply(lowGuideDiscount);
        // 校验规则：套餐销售价 X 销售折扣 >= 指导价 X 70%
        if (discountPrice.compareTo(lowGuidePrice) < 0) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 下架状态可以修改其他值
        if (clientAgentConfigUpdateDTO.getOnSale().equals(0)){
            clientPackageAgentConfig.setOnSale(null);
            return JsonResponseUtil.succ(clientPackageAgentConfigServiceImpl.updateById(clientPackageAgentConfig));
        }
        Date nowDate = DateTimeUtil.getUTCDate();
        // 判断套餐是否在有效期内
        if (customClientPackage.getStartTime().compareTo(nowDate) <= 0
                && customClientPackage.getEndTime().compareTo(nowDate) >= 0
                && clientAgentConfigUpdateDTO.getOnSale().equals(1)) {
            return JsonResponseUtil.succ(clientPackageAgentConfigServiceImpl.updateById(clientPackageAgentConfig));
        } else {
            return JsonResponseUtil.fail(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }

    }

    @ApiOperation("套餐状态变更")
    @PostMapping(value = "/updateStatus", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult updateStatus(@RequestBody ClientCustomPackageUpdateStatusDTO updateStatusDTO) {
        TokenUser userToken = getTokenUser();
        ClientPackageAgentConfig agentConfig = clientPackageAgentConfigServiceImpl.getOne(Wrappers.<ClientPackageAgentConfig>lambdaQuery().eq(ClientPackageAgentConfig::getAgentConfigId, updateStatusDTO.getAgentConfigId()));
        ClientPackage customClientPackage = clientPackageServiceImpl.getById(agentConfig.getPackId());
        // 判断是否是标配套餐
        if (customClientPackage.getStandard().equals(1) && updateStatusDTO.getOnSale().equals(0)) {
            return JsonResponseUtil.fail(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        Date nowDate = DateTimeUtil.getUTCDate();
        // 判断套餐是否在有效期内
        if (customClientPackage.getStartTime().compareTo(nowDate) <= 0 && customClientPackage.getEndTime().compareTo(nowDate) >= 0) {
            return JsonResponseUtil.succ(clientPackageServiceImpl.updateStatus(updateStatusDTO.getAgentConfigId(), updateStatusDTO.getOnSale()));
        } else {
            return JsonResponseUtil.fail(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
    }

    @ApiOperation("套餐导出")
    @PostMapping(value = "/export", produces = MediaType.APPLICATION_JSON_VALUE)
    public void export(@RequestBody PackageListConditionDTO packageListConditionDTO, HttpServletResponse response) {
        clientPackageServiceImpl.exportPackageList(packageListConditionDTO, response);
    }

    @ApiOperation("app端-套餐查询")
    @PostMapping(value = "/getPackageList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ClientPackageListVo>> getPackageList(@RequestBody ClientPackageListDto clientPackageListDto) {
        ToClientUser toClientUser = getToClientUser();
        if (Objects.equals(UserConstant.USER_TYPE_CAR, toClientUser.getUserType()) && clientPackageListDto.getServiceProviderId() == null) {
            //车辆用户查询时补充服务商id
            ServiceProvider serviceProviderInfoByCarId = serviceProviderService.getServiceProviderInfoByCarId(clientPackageListDto.getCarId());
            clientPackageListDto.setServiceProviderId(serviceProviderInfoByCarId.getId());
        }
        return JsonResponseUtil.succ(clientPackageServiceImpl.getPackageList(toClientUser, clientPackageListDto, toClientUser));
    }

    @ApiOperation("app端-国际版-套餐查询")
    @PostMapping(value = "/abroad/getPackageList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ClientPackageListVo>> getAbroadPackageList(@RequestBody ClientPackageListDto clientPackageListDto) {
        ToClientUser toClientUser = getToClientUser();
        if (Objects.equals(UserConstant.USER_TYPE_CAR, toClientUser.getUserType()) && clientPackageListDto.getServiceProviderId() == null) {
            //车辆用户查询时补充服务商id
            ServiceProvider serviceProviderInfoByCarId = serviceProviderService.getServiceProviderInfoByCarId(clientPackageListDto.getCarId());
            clientPackageListDto.setServiceProviderId(serviceProviderInfoByCarId.getId());
        }
        return JsonResponseUtil.succ(clientPackageServiceImpl.getAbroadPackageList(toClientUser, clientPackageListDto));
    }

    @ApiOperation("app端-国际版-获取设备已购买的套餐列表信息")
    @GetMapping(value = "/abroad/getPurchasedInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ClientPurchasedVo> getPurchasedInfo(Long carId) {
        ClientPurchasedVo purchasedInfo = clientPackageServiceImpl.getPurchasedInfo(carId);
        return JsonResponseUtil.succ(purchasedInfo);
    }

    @ApiOperation("app端-国际版-获取套餐支付详情信息")
    @GetMapping(value = "/abroad/getPackagePaymentDetail", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ClientPackagePaymentDetailVo> getPackagePaymentDetail(ClientPackagePaymentDetailDTO clientPackagePaymentDetailDTO) {
        ClientPackagePaymentDetailVo purchasedInfo = clientPackageServiceImpl.getPackagePaymentDetail(clientPackagePaymentDetailDTO);
        return JsonResponseUtil.succ(purchasedInfo);
    }

    @ApiOperation("app端-购买用户的头像和数量（1.4.0）")
    @PostMapping(value = "/getPurchasedUserIconAndCount", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<PackageUserIconAndCount> getPurchasedIconAndCount() {
        //todo 以500人为虚拟数据基础，每小时增加3个人。实际消费人数另算。头像每小时轮换一批。
        Map<String, String> all = redisService.getAll(RedisConstant.PURCHASED_USER_ICON_AND_COUNT);
        //虚拟用户数量
        String countVirtual = all.get(RedisConstant.USER_COUNT);
        //用户头像
        String iconListStr = all.get(RedisConstant.ICON_LIST);
        //实际用户数量
        String countReal = all.get(RedisConstant.USER_COUNT_REAL);
        String[] split = iconListStr.split(";");
        long count = Long.parseLong(countReal) + Long.parseLong(countVirtual);
        List<String> iconList = Arrays.asList(split);
        PackageUserIconAndCount packageUserIconAndCount = new PackageUserIconAndCount(iconList, count);
        return JsonResponseUtil.succ(packageUserIconAndCount);
    }

    @ApiOperation("app端-国际版-获取计算手续费后的实付金额")
    @PostMapping(value = "/abroad/calculateFees", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<ClientPackageChargeVo> calculateFees(@RequestBody ClientPackageChargeDTO clientPackageChargeDTO) {
        ClientPackageChargeVo clientPackageChargeVo = clientPackageServiceImpl.calculateFees(clientPackageChargeDTO);
        return JsonResponseUtil.succ(clientPackageChargeVo);
    }

    @ApiOperation("是否订阅套餐")
    @GetMapping(value = "/abroad/validPackage", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<VaildPackageVo> validPackage(String imei){
        VaildPackageVo vaildPackageVo = clientPackageServiceImpl.validPackage(imei);
        return JsonResponseUtil.succ(vaildPackageVo);
    }


}
