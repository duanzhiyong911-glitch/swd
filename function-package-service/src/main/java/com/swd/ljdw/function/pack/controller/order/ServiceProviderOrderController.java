package com.swd.ljdw.function.pack.controller.order;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.constant.translate.OrderTableHeaderTranslate;
import com.swd.ljdw.function.pack.controller.AbstractController;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientServiceProviderOrder;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.*;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.ServiceProviderOrderListVO;
import com.swd.ljdw.function.pack.entity.pojo.car.MachineDetail;
import com.swd.ljdw.function.pack.entity.pojo.pay.vo.GiftInfoVO;
import com.swd.ljdw.function.pack.enums.CurrencyEnum;
import com.swd.ljdw.function.pack.enums.CustomPackageTypeEnum;
import com.swd.ljdw.function.pack.enums.OrderStatusEnum;
import com.swd.ljdw.function.pack.enums.PayTypeEnum;
import com.swd.ljdw.function.pack.service.IClientServiceProviderOrderService;
import com.swd.ljdw.function.pack.service.LanguageTransService;
import com.swd.ljdw.function.pack.service.RedisService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 *
 * ServiceProviderOrderController 控制层
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Api(tags = "web端-服务商订单管理")
@RestController
@RequestMapping("/serviceProviderOrder")
@RequiredArgsConstructor
public class ServiceProviderOrderController extends AbstractController {

	private final IClientServiceProviderOrderService serviceProviderOrderService;

	private final LanguageTransService languageTransService;

//	@Autowired
//	private RemoteUserService remoteUserService;

//	@Autowired
//	private ToClientUserService toClientUserService;

	@Autowired
	private RedisService redisService;

	@Value("${client.specialUserId}")
	private Long specialUserId;


	/**
	 * 分页查询
	 *
	 * @param
	 * @return result 结果对象
	 */
	@ApiImplicitParam(name = "ServiceProviderOrderQueryDTO", value = "服务商订单列表查询DTO", dataType = "ServiceProviderOrderQueryDTO", dataTypeClass = ServiceProviderOrderQueryDTO.class)
	@ApiOperation("服务商订单分页查询")
	@GetMapping("/selectPage")
	public JsonResult<List<ServiceProviderOrderListDTO>> selectPage(ServiceProviderOrderQueryDTO queryDTO) {
		TokenUser userToken = getTokenUser();
		Integer userType = userToken.getUserType();
		Long userId = userToken.getUserId();
		// 财务、管理员角色可查看所有订单信息；服务商仅能看自己的订单信息（不包含下级）
		if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
				&& ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		// 如果是特殊用户或者服务商
		if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.USER_TYPE_SAAS, userType)) {
			if (CharSequenceUtil.isBlank(queryDTO.getPayer())
					|| CharSequenceUtil.contains(userToken.getUserName(), queryDTO.getPayer())){
				// 设置账户为自己
				queryDTO.setPayer(userToken.getUserName());
			}else {
				return JsonResponseUtil.succ(new ArrayList<>(0));
			}
		}
		//自行填充查询条件
		if (CharSequenceUtil.isNotBlank(queryDTO.getImei())){
			String deviceId = redisService.get(RedisConstant.getTerHashId(queryDTO.getImei()), RedisConstant.REDIS_TER_ID);
			queryDTO.setDeviceId(deviceId);
		}
		List<ServiceProviderOrderListDTO> list = serviceProviderOrderService.listOrderPage(queryDTO);
		Integer total = serviceProviderOrderService.countOrder(queryDTO);
		JsonResult<List<ServiceProviderOrderListDTO>> result = JsonResponseUtil.succ(list);
		result.setTotal(total);
		return result;
	}

	@ApiImplicitParam(name = "ServiceProviderOrderQueryDTO", value = "服务商订单列表查询DTO", dataType = "ServiceProviderOrderQueryDTO", dataTypeClass = ServiceProviderOrderQueryDTO.class)
	@ApiOperation("服务商订单合计金额")
	@GetMapping("/calcOrderTotalAccount")
	public JsonResult<BigDecimal> calcOrderTotalAccount(ServiceProviderOrderQueryDTO queryDTO) {
		TokenUser userToken = getTokenUser();
		Integer userType = userToken.getUserType();
		Long userId = userToken.getUserId();
		// 财务、管理员角色可查看所有订单信息；服务商仅能看自己的订单信息（不包含下级）
		if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
				&& ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		// 如果是特殊用户或者服务商
		if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.USER_TYPE_SAAS, userType)) {
			if (CharSequenceUtil.isBlank(queryDTO.getPayer())
					|| CharSequenceUtil.contains(userToken.getUserName(), queryDTO.getPayer())){
				// 设置账户为自己
				queryDTO.setPayer(userToken.getUserName());
			}else {
				return JsonResponseUtil.succ(new BigDecimal(0));
			}
		}
		//自行填充查询条件
		if (CharSequenceUtil.isNotBlank(queryDTO.getImei())){
			String deviceId = redisService.get(RedisConstant.getTerHashId(queryDTO.getImei()), RedisConstant.REDIS_TER_ID);
			queryDTO.setDeviceId(deviceId);
		}
		BigDecimal bigDecimal = serviceProviderOrderService.calcOrderTotalAccount(queryDTO);
		return JsonResponseUtil.succ(bigDecimal);
	}

	/**
	 * 根据服务商订单id获取详情
	 * @return
	 */
	@ApiImplicitParam(name = "id", value = "服务商订单id", dataType = "String", dataTypeClass = String.class)
	@ApiOperation("根据服务商订单id获取详情")
	@GetMapping("/getDetailById")
	public JsonResult<ServiceProviderOrderDetailDTO> getDetailById(String id){
		TokenUser userToken = getTokenUser();
		Integer userType = userToken.getUserType();
		Long userId = userToken.getUserId();
		if (CharSequenceUtil.isBlank(id)){
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
		}
		// 财务、管理员角色可查看所有订单信息；服务商仅能看自己的订单信息（不包含下级）
		if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
				&& ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		ServiceProviderOrderDetailDTO detail = serviceProviderOrderService.getDetailById(id);
		return JsonResponseUtil.succ(detail);
	}

	@ApiOperation("服务商订单号主键id查询设备详情")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "id", value = "服务商订单号主键id", dataType = "String", dataTypeClass = String.class, required = true),
			@ApiImplicitParam(name = "imei", value = "imei", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "machineType", value = "设备类型", dataType = "String", dataTypeClass = String.class),
			@ApiImplicitParam(name = "machineName", value = "设备名称", dataType = "String", dataTypeClass = String.class)
	})
	@GetMapping(value = "/getMachineDetail", produces = MediaType.APPLICATION_JSON_VALUE)
	public JsonResult<List<MachineDetail>> getMachineDetail(ServiceProviderOrderMachineDetailReq req){
		TokenUser userToken = getTokenUser();
		Integer userType = userToken.getUserType();
		Long userId = userToken.getUserId();
		// 关联订单号不能为空
		String id = req.getId();
		if (CharSequenceUtil.isBlank(id)){
			return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
		}
		// 管理员、财务角色可查看所有数据，服务商仅能查看操作账号为自己的数据
		if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
				&& ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
//		// 如果是特殊用户或者服务商
//		if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.ACCOUNT_CLIENT, userType)) {
//			// 设置操作账户为自己
//			req.setUserId(userId);
//		}
		List<MachineDetail> machineDetails = serviceProviderOrderService.getMachineDetail(req);
		Integer total = serviceProviderOrderService.countMachineDetail(req);
		JsonResult<List<MachineDetail>> result = JsonResponseUtil.succ(machineDetails);
		result.setTotal(total);
		return result;
	}

	@ApiOperation("导出服务商订单列表")
	@GetMapping(value = "/exportList")
	public void exportList(ServiceProviderOrderQueryDTO queryDTO, HttpServletResponse response) {
		TokenUser userToken = getTokenUser();
		Integer userType = userToken.getUserType();
		Long userId = userToken.getUserId();
		// 管理员、财务角色可查看所有数据，服务商仅能查看自己的数据
		if (!RoleConstant.ADMIN_ROLE_ID.equals(userToken.getRoleId()) && !specialUserId.equals(userId)
				&& ObjectUtil.notEqual(UserConstant.USER_TYPE_SAAS, userType)) {
			throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
		}
		/*导出标题*/
		List<String[]> result=new ArrayList<>();
		String lang=userToken.getLang().toUpperCase();
		String[] titles = getExportTitles(lang);
		result.add(titles);
		// 如果是特殊用户或者服务商
		if (specialUserId.equals(userId) || ObjectUtil.equals(UserConstant.USER_TYPE_SAAS, userType)) {
			if (CharSequenceUtil.isBlank(queryDTO.getPayer())
					|| CharSequenceUtil.contains(userToken.getUserName(), queryDTO.getPayer())){
				// 设置账户为自己
				queryDTO.setPayer(userToken.getUserName());
			}else {
				ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
				return;
			}
		}
		// 查询 client_package_transfer_record和 client_package_transfer_detail的数据
		if (CharSequenceUtil.isNotBlank(queryDTO.getImei())){
			String deviceId = redisService.get(RedisConstant.getTerHashId(queryDTO.getImei()), RedisConstant.REDIS_TER_ID);
			queryDTO.setDeviceId(deviceId);
		}
		List<ServiceProviderOrderListDTO> list = serviceProviderOrderService.listOrder(queryDTO);
		Integer timeZoneSecond = userToken.getTimeZone();
		// 获取币种，默认人民币
		String currency = queryDTO.getCurrency();
		currency = CharSequenceUtil.isBlank(currency) ? CurrencyEnum.CNY.getCurrency() : currency;
		// DTO转VO列表
		List<ServiceProviderOrderListVO> voList = convert2VOList(list, currency);
		if (ArrayUtil.isNotEmpty(voList)) {
			for (ServiceProviderOrderListVO vo : voList) {
				// Excel列表数据
				String[] item = mapVOToExportItem(vo, timeZoneSecond);
				result.add(item);
			}
		}
		ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);
	}

	private String[] getExportTitles(String lang) {
		Map<Integer, String> translateMap = languageTransService.translate(OrderTableHeaderTranslate.TRANS_TYPE.getType(),
				OrderTableHeaderTranslate.TRANS_CODE_LIST,
				lang);
		String[] titles = new String[]{
				translateMap.get(OrderTableHeaderTranslate.SERIAL_NUMBER.getTransCode()),
				translateMap.get(OrderTableHeaderTranslate.RECHARGE_NUMBER.getTransCode()),
				translateMap.get(OrderTableHeaderTranslate.RECHARGER.getTransCode()),
				translateMap.get(OrderTableHeaderTranslate.PACKAGE_TYPE.getTransCode()),
				translateMap.get(OrderTableHeaderTranslate.PACKAGE_NAME.getTransCode()),
				translateMap.get(OrderTableHeaderTranslate.ORDER_AMOUNT.getTransCode()),
				translateMap.get(OrderTableHeaderTranslate.PAYMENT_METHODS.getTransCode()),
				translateMap.get(OrderTableHeaderTranslate.PAYMENT_TIME.getTransCode()),
				translateMap.get(OrderTableHeaderTranslate.ORDER_STATUS.getTransCode()),
				translateMap.get(OrderTableHeaderTranslate.ORDER_CREATION_TIME.getTransCode()),
		};




//		if (lang.contains(LangConstant.Chinese.toUpperCase())) {
//			titles = new String[]{"序号", "充值单号", "充值者", "套餐类型", "套餐名称", "订单金额", "付款方式", "付款时间", "订单状态", "订单创建时间"};
//		} else if (lang.contains(LangConstant.HongKong.toUpperCase()) || lang.contains("TW")) {
//			titles = new String[]{"序號", "充值單號", "充值者", "套餐類型", "套餐名稱", "訂單金額", "付款方式", "付款時間", "訂單狀態", "訂單創建時間"};
//		} else {
//			titles = new String[]{"No", "Recharge Order Number", "Recharge User", "Package Type", "Package Name", "Order Amount", "Payment Method", "Payment Time", "Order Status", "Order Creation Time"};
//		}
		return titles;
	}

	private String[] mapVOToExportItem(ServiceProviderOrderListVO vo, Integer timeZoneSecond) {
		// UTC时间转换客户本地时间
		String payTime = "";
		String createTime = "";
		if (ObjectUtil.isNotEmpty(vo.getPayTime())) {
			payTime = DateTimeUtil.convertUtc0ToLocalTime(DateUtil.formatDateTime(vo.getPayTime()), timeZoneSecond);
		}
		if (ObjectUtil.isNotEmpty(vo.getCreateTime())) {
			createTime = DateTimeUtil.convertUtc0ToLocalTime(DateUtil.formatDateTime(vo.getCreateTime()), timeZoneSecond);
		}
		return new String[]{
				vo.getNo().toString(),
				vo.getBusTradeNo(),
				vo.getPayer(),
				vo.getPackType(),
				vo.getPackName(),
				vo.getAmount(),
				vo.getType(),
				payTime,
				vo.getStatus(),
				createTime
		};
	}

	/**
	 * 将DTO转换成PO
	 *
	 * @param serviceProviderOrderDTO DTO实体
	 * @return DTO
	 */
	private ClientServiceProviderOrder convert2Po(ServiceProviderOrderDTO serviceProviderOrderDTO){
		if(ObjectUtil.isEmpty(serviceProviderOrderDTO)){
			return null;
		}
		//拷贝属性
		ClientServiceProviderOrder po = BeanUtil.copyProperties(serviceProviderOrderDTO, ClientServiceProviderOrder.class);
		//todo 展示字段需要自行转换
		return po;
	}

	/**
	 * 将DTO列表转换成PO列表
	 *
	 * @param serviceProviderOrderDTOList DTO实体列表
	 * @return List
	 */
	private List<ClientServiceProviderOrder> convert2PoList(List<ServiceProviderOrderDTO> serviceProviderOrderDTOList){
		if(CollUtil.isEmpty(serviceProviderOrderDTOList)){
			return Collections.emptyList();
		}
		List<ClientServiceProviderOrder> results = new ArrayList<>();
		serviceProviderOrderDTOList.forEach(e-> {
			ClientServiceProviderOrder po = convert2Po(e);
			if(ObjectUtil.isNotNull(po)){
				results.add(po);
			}
		});

		return results;
	}

	/**
	 * 将PO转换成DTO
	 *
	 * @param clientServiceProviderOrder DTO实体
	 * @return DTO
	 */
	private ServiceProviderOrderDTO convert2DTO(ClientServiceProviderOrder clientServiceProviderOrder){
		if(ObjectUtil.isEmpty(clientServiceProviderOrder)){
			return null;
		}
		//拷贝属性
		ServiceProviderOrderDTO dto = BeanUtil.copyProperties(clientServiceProviderOrder,ServiceProviderOrderDTO.class);
		//todo 展示字段需要自行转换
		return dto;
	}

	/**
	 * 将PO列表转换成DTO列表
	 *
	 * @param clientServiceProviderOrderList DTO实体列表
	 * @return List
	 */
	private List<ServiceProviderOrderDTO> convert2DTOList(List<ClientServiceProviderOrder> clientServiceProviderOrderList){
		if(CollUtil.isEmpty(clientServiceProviderOrderList)){
			return Collections.emptyList();
		}
		List<ServiceProviderOrderDTO> results = new ArrayList<>();
		clientServiceProviderOrderList.forEach(e-> {
			ServiceProviderOrderDTO dto = convert2DTO(e);
			if(ObjectUtil.isNotNull(dto)){
				results.add(dto);
			}
		});

		return results;
	}

	/**
	 * dto转vo列表
	 * @param list
	 * @return
	 */
	private List<ServiceProviderOrderListVO> convert2VOList(List<ServiceProviderOrderListDTO> list, String currency){
		if (ArrayUtil.isEmpty(list)){
			return Collections.emptyList();
		}
		ArrayList<ServiceProviderOrderListVO> voList = new ArrayList<>(list.size());
		int no = 1;
		for (ServiceProviderOrderListDTO dto : list) {
			ServiceProviderOrderListVO vo = convert2VO(dto, currency);
			vo.setNo(no++);
			voList.add(vo);
		}
		return voList;
	}

	private ServiceProviderOrderListVO convert2VO(ServiceProviderOrderListDTO dto, String currency){
		ServiceProviderOrderListVO vo = BeanUtil.copyProperties(dto, ServiceProviderOrderListVO.class);
		// 拼接充值者（用户名(账号)）
		vo.setPayer(dto.getPayer());
		// 设置套餐类型
		vo.setPackType(CustomPackageTypeEnum.map.get(dto.getPackType()));
		// 获取币种符号
		String symbol = CurrencyEnum.getSymbolByCurrency(currency);
		// 设置币种金额
		vo.setAmount(symbol+dto.getAmount());
		// 设置支付方式
		String descriptionByType = PayTypeEnum.getDescriptionByType(dto.getType());
		if (null == descriptionByType){
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		vo.setType(descriptionByType);
		// 设置订单状态
		String descriptionByCode = OrderStatusEnum.getDescriptionByCode(dto.getStatus());
		if (null == descriptionByCode){
			throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
		}
		vo.setStatus(descriptionByCode);
		return vo;
	}

	@ApiOperation("查询本月赠送、剩余额度")
	@GetMapping(value = "/getGiftInfo")
	public JsonResult<GiftInfoVO> getGiftInfo(@RequestParam Long serviceProviderId) {
		GiftInfoVO giftInfoVO = serviceProviderOrderService.getGiftInfo(serviceProviderId);
		return JsonResponseUtil.succ(giftInfoVO);
	}

}
