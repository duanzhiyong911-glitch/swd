package com.swd.ljdw.function.pack.controller.order;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.api.feign.function.pack.RemoteClientOrderService;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientOrderVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.dto.mid.GetOrderListDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.ClientOrder;
import com.swd.ljdw.function.pack.entity.pojo.pay.dto.GetOrderInfoListDTO;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.GetOrderInfoListVO;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.entity.vo.GetOrderAccount;
import com.swd.ljdw.function.pack.entity.vo.GetOrderListVo;
import com.swd.ljdw.function.pack.enums.CustomPackageTypeEnum;
import com.swd.ljdw.function.pack.service.ClientOrderService;
import com.swd.ljdw.function.pack.service.ClientPayService;
import com.swd.ljdw.function.pack.service.OrderManageService;
import com.swd.ljdw.function.pack.service.ServiceProviderService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName ToClientOrderController
 * @Author wuyz
 * @Date 2023/4/16 11:47
 **/
@Api(tags = "C端APP-订单")
@RestController
@RequestMapping(RemoteClientOrderService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class ToClientOrderController extends AbstractController implements RemoteClientOrderService {

    @Autowired
    private ClientPayService clientPayService;

    @Autowired
    private OrderManageService orderManageService;

    @Autowired
    private ServiceProviderService serviceProviderService;

    @Autowired
    private ClientOrderService clientOrderService;

    @ApiOperation("获取订单信息列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderStatus", value = "订单状态 0.全部 1.已完成 2.待支付 3.已取消", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "busTradeNo", value = "订单状态 0.订单号", dataType = "String", dataTypeClass = String.class)
    })
    @GetMapping(value = "/getOrderInfoList", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<GetOrderInfoListVO>> getOrderInfoList(GetOrderInfoListDTO getOrderInfoListDTO) {
        ToClientUser user = getToClientUser();
        List<GetOrderInfoListVO> list = clientPayService.getOrderInfoList(getOrderInfoListDTO,user);
        return JsonResponseUtil.succ(list);
    }

    @ApiOperation("获取订单信息")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderStatus", value = "订单状态 0.全部 1.已完成 2.待支付 3.已取消", dataType = "Integer", dataTypeClass = Integer.class),
            @ApiImplicitParam(name = "busTradeNo", value = "订单状态 0.订单号", dataType = "String", dataTypeClass = String.class, required = true)
    })
    @GetMapping(value = "/getOrderInfo", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<GetOrderInfoListVO> getOrderInfo(GetOrderInfoListDTO dto) {
        ToClientUser user = getToClientUser();
        GetOrderInfoListVO order = clientPayService.getOrderInfo(dto.getBusTradeNo(), user);
        return JsonResponseUtil.succ(order);
    }


    @Deprecated
    @ApiOperation("获取订单列表 - web")
    @GetMapping(value = "/getOrderList",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<GetOrderListVo>> getOrderList(GetOrderListDTO getOrderListDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(getOrderListDTO, DetailedErrorType.PARAM_IS_NULL);
        //获取在c端用户树的id
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
        //获取登录用户及他的下级id
        List<Long> loginUserIds = serviceProviderService.getServiceProviderSubordinate(serviceProviderDTO.getId());
        loginUserIds.add(serviceProviderDTO.getId());
        //不选设备服务商表示 当前登录账号及其下级账号
        if (getOrderListDTO.getEquipmentServer() == null) {
            if (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())){
                getOrderListDTO.setIncludeSon(Boolean.TRUE);
            }else {
                getOrderListDTO.setEquipmentServer(serviceProviderDTO.getId());
                getOrderListDTO.setIncludeSon(Boolean.TRUE);
            }
        }else {
            //判断是否越权
            if (CollectionUtil.isNotEmpty(loginUserIds) && ! loginUserIds.contains(getOrderListDTO.getEquipmentServer())){
                JsonResult result = JsonResponseUtil.succ(new ArrayList<>());
                result.setTotal(0);
                return result;
            }
            if (CollectionUtil.isEmpty(loginUserIds) && getOrderListDTO.getEquipmentServer().compareTo(serviceProviderDTO.getId()) != 0) {
                JsonResult result = JsonResponseUtil.succ(new ArrayList<>());
                result.setTotal(0);
                return result;
            }
            if (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId()) && getOrderListDTO.getEquipmentServer() == 1){
                getOrderListDTO.setEquipmentServer(null);
            }
        }
        if (getOrderListDTO.getIncludeSon() != null && getOrderListDTO.getIncludeSon().equals(Boolean.TRUE)){
            if (! RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())||
                    (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())&&
                            getOrderListDTO.getEquipmentServer() != null)) {
                //获取设备服务商下级id
                List<Long> userIds = serviceProviderService.getServiceProviderSubordinate(getOrderListDTO.getEquipmentServer());
                userIds.add(getOrderListDTO.getEquipmentServer());
                getOrderListDTO.setSubordinateList(userIds);
            }
        }
        List<GetOrderListVo> list = orderManageService.getOrderList(getOrderListDTO);
        Integer count = orderManageService.getOrderListCount(getOrderListDTO);
        JsonResult result = JsonResponseUtil.succ(list);
        result.setTotal(count);
        return result;
    }


    @ApiOperation("获取订单列表V2 - web")
    @PostMapping(value = "/getOrderListV2",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<GetOrderListVo>> getOrderListV2(@RequestBody GetOrderListDTO getOrderListDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(getOrderListDTO, DetailedErrorType.PARAM_IS_NULL);
        //获取在c端用户树的id
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
        //获取登录用户及他的下级id
        List<Long> loginUserIds = serviceProviderService.getServiceProviderSubordinate(serviceProviderDTO.getId());
        loginUserIds.add(serviceProviderDTO.getId());
        //不选设备服务商表示 当前登录账号及其下级账号
        if (getOrderListDTO.getEquipmentServer() == null) {
            if (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())){
                getOrderListDTO.setIncludeSon(Boolean.TRUE);
            }else {
                getOrderListDTO.setEquipmentServer(serviceProviderDTO.getId());
                getOrderListDTO.setIncludeSon(Boolean.TRUE);
            }
        }else {
            //判断是否越权
            if (CollectionUtil.isNotEmpty(loginUserIds) && ! loginUserIds.contains(getOrderListDTO.getEquipmentServer())){
                JsonResult result = JsonResponseUtil.succ(new ArrayList<>());
                result.setTotal(0);
                return result;
            }
            if (CollectionUtil.isEmpty(loginUserIds) && getOrderListDTO.getEquipmentServer().compareTo(serviceProviderDTO.getId()) != 0) {
                JsonResult result = JsonResponseUtil.succ(new ArrayList<>());
                result.setTotal(0);
                return result;
            }
            if (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId()) && getOrderListDTO.getEquipmentServer() == 1){
                getOrderListDTO.setEquipmentServer(null);
            }
        }
        if (getOrderListDTO.getIncludeSon() != null && getOrderListDTO.getIncludeSon().equals(Boolean.TRUE)){
            if (! RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())||
                    (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())&&
                            getOrderListDTO.getEquipmentServer() != null)) {
                //获取设备服务商下级id
                List<Long> userIds = serviceProviderService.getServiceProviderSubordinate(getOrderListDTO.getEquipmentServer());
                userIds.add(getOrderListDTO.getEquipmentServer());
                getOrderListDTO.setSubordinateList(userIds);
            }
        }
        List<GetOrderListVo> list = orderManageService.getOrderList(getOrderListDTO);
        Integer count = orderManageService.getOrderListCount(getOrderListDTO);
        JsonResult result = JsonResponseUtil.succ(list);
        result.setTotal(count);
        return result;
    }

    @ApiOperation("获取订单总额 - web")
    @GetMapping(value = "/calcOrderTotalAccount",produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<GetOrderAccount>  calcOrderTotalAccount(GetOrderListDTO getOrderListDTO) {
        TokenUser user = getTokenUser();
        Assert.notNull(getOrderListDTO, DetailedErrorType.PARAM_IS_NULL);
        //不选设备服务商表示 当前登录账号及其下级账号
        if (getOrderListDTO.getEquipmentServer() == null) {
            //获取在c端用户树的id
            ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
            if (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())){
                getOrderListDTO.setIncludeSon(Boolean.TRUE);
            }else {
                getOrderListDTO.setEquipmentServer(serviceProviderDTO.getId());
                getOrderListDTO.setIncludeSon(Boolean.TRUE);
            }
        }else {
            if (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId()) && getOrderListDTO.getEquipmentServer() == 1){
                getOrderListDTO.setEquipmentServer(null);
            }
        }
        if (getOrderListDTO.getIncludeSon() != null && getOrderListDTO.getIncludeSon().equals(Boolean.TRUE)){
            if (! RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())||
                    (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())&&
                            getOrderListDTO.getEquipmentServer() != null)) {
                //获取设备服务商下级id
                List<Long> userIds = serviceProviderService.getServiceProviderSubordinate(getOrderListDTO.getEquipmentServer());
                userIds.add(getOrderListDTO.getEquipmentServer());
                getOrderListDTO.setSubordinateList(userIds);
            }
        }
        BigDecimal amount = orderManageService.calcOrderTotalAccount(getOrderListDTO);
        GetOrderAccount getOrderAccount=new GetOrderAccount();
        getOrderAccount.setAmount(amount);
        return JsonResponseUtil.succ(getOrderAccount);
    }

    @ApiOperation("获取累计收入 - web")
    @GetMapping("/calcTotalIncome")
    public JsonResult<BigDecimal> calcTotalIncome(){
        ToClientUser userToken = getToClientUser();
        if (ObjectUtil.notEqual(userToken.getUserType(), UserConstant.ACCOUNT_ADMIN)){
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        BigDecimal bigDecimal = orderManageService.calcTotalIncome();
        return JsonResponseUtil.succ(bigDecimal);
    }


    @ApiOperation("订单列表导出 - web")
    @GetMapping(value = "/exportOrderList",produces = MediaType.APPLICATION_JSON_VALUE)
    public void  exportOrderList(GetOrderListDTO getOrderListDTO, HttpServletResponse response) {
        TokenUser user = getTokenUser();
        Assert.notNull(getOrderListDTO, DetailedErrorType.PARAM_IS_NULL);
        //todo 鉴权
        //获取在c端用户树的id
        ServiceProviderDTO serviceProviderDTO = serviceProviderService.selectByBisUserId(user.getUserId());
        //获取登录用户及他的下级id
        List<Long> loginUserIds = serviceProviderService.getServiceProviderSubordinate(serviceProviderDTO.getId());
        loginUserIds.add(serviceProviderDTO.getId());
        //不选设备服务商表示 当前登录账号及其下级账号
        if (getOrderListDTO.getEquipmentServer() == null) {
            if (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())){
                getOrderListDTO.setIncludeSon(Boolean.TRUE);
            }else {
                getOrderListDTO.setEquipmentServer(serviceProviderDTO.getId());
                getOrderListDTO.setIncludeSon(Boolean.TRUE);
            }
        }else {
            if (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId()) && getOrderListDTO.getEquipmentServer() == 1){
                getOrderListDTO.setEquipmentServer(null);
            }
        }
        if (getOrderListDTO.getIncludeSon() != null && getOrderListDTO.getIncludeSon() == Boolean.TRUE){
            if (! RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())||
                    (RoleConstant.ADMIN_ROLE_ID.equals(user.getRoleId())&&
                            getOrderListDTO.getEquipmentServer() != null)) {
                //获取设备服务商下级id
                List<Long> userIds = serviceProviderService.getServiceProviderSubordinate(getOrderListDTO.getEquipmentServer());
                userIds.add(getOrderListDTO.getEquipmentServer());
                getOrderListDTO.setSubordinateList(userIds);
            }
        }
        List<GetOrderListVo> list = new ArrayList<>();
        Integer count=orderManageService.getOrderListCount(getOrderListDTO);
        if(count>0){
            getOrderListDTO.setPageSize(count);
            list = orderManageService.getOrderList(getOrderListDTO);
        }
        /*导出标题,国际化*/
        List<String[]> result = new ArrayList<String[]>();
        String lang = user.getLang().toUpperCase();
        if (lang.contains("CN")) {
            String[] titiles = {"订单号", "订单创建时间", "充值者", "设备号", "设备服务商", "套餐类型", "套餐名称", "金额","支付方式", "付款时间", "订单状态", "支付单号"};
            result.add(titiles);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            String[] titiles = {"訂單號", "訂單創建時間", "充值者", "設備號", "設備服務商", "套餐類型", "套餐名稱", "金額","支付方式", "付款時間", "訂單狀態", "支付單號"};
            result.add(titiles);
        } else {
            String[] titiles = {"Order number", "Order creation time", "Top up person",
                    "Device number", "Equipment service provider", "Type of Package", "Package Name",
                    "The amount of","Method of payment", "Time of payment", "Order status", "Payment order number"};
            result.add(titiles);
        }

        for (GetOrderListVo vo : list) {
            //UTC 转客户本地时间
            String orderCreateTime = DateTimeUtil.convertUtc0ToLocalTime(vo.getOrderCreateTime(), user.getTimeZone());
            String payTime="";
            if(vo.getPayTime()!=null){
                payTime = DateTimeUtil.convertUtc0ToLocalTime(vo.getPayTime(), user.getTimeZone());
            }
            vo.setOrderCreateTime(orderCreateTime);
            vo.setPayTime(payTime);

            String[] paramArray = {
                    vo.getOutTradeNo(),
                    vo.getOrderCreateTime(),
                    vo.getPayUser(),
                    vo.getEquipmentNumber(),
                    vo.getEquipmentServer(),
                    CustomPackageTypeEnum.map.get(vo.getPackageType()),
                    vo.getPackageName(),
                    vo.getAmount().toString(),
                    vo.getPayType()!=null?vo.getPayType()==1?"微信":vo.getPayType()==2?"支付宝":"stripe国际支付":"",
                    vo.getPayTime(),
                    vo.getOrderStatus()==1?"已完成":vo.getOrderStatus()==2?"待支付":"已取消",
                    vo.getTradeNo()
            };
            result.add(paramArray);
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    @Override
    @GetMapping("/getTryOutOrder")
    public JsonResult<RemoteClientOrderVo> getTryOutOrder(@RequestParam("carId") Long carId) {
        ClientOrder clientOrder = clientOrderService.getTryOutOrder(carId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientOrder, RemoteClientOrderVo.class));
    }


}
