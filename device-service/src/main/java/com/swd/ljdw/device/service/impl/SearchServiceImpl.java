package com.swd.ljdw.device.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.RoleUtils;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.sync.enterprise.service.EnterpriseJoinService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.device.config.SearchConfig;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.dto.EmployeeEnterpriseDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import com.swd.ljdw.device.entity.dto.req.SearchForAllocationByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForRefillByImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.SearchForUpgradeByImeiReqDto;
import com.swd.ljdw.device.entity.dto.res.*;
import com.swd.ljdw.device.entity.po.MachineType;
import com.swd.ljdw.device.entity.pojo.CarStatusGroup;
import com.swd.ljdw.device.entity.pojo.query.CarSearchReq;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import com.swd.ljdw.device.entity.pojo.tree.TreeCarGroup;
import com.swd.ljdw.device.entity.pojo.vo.MixInfoVo;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.tree.TreeRestructionService;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service("searchService")  
public class SearchServiceImpl implements SearchService {
	@Autowired 
    private CarService carService;
	@Autowired
	private UserService userService;
	@Autowired 
	private CarGroupService carGroupService;
	@Autowired 
	private TreeRestructionService treeService;
	@Autowired 
	private MachineTypeService machineTypeService;
	@Autowired 
	private CarStatusService carStatusService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private EnterpriseService enterpriseService;
	@Autowired
	private EnterpriseJoinService enterpriseJoinService;
	@Autowired
	private RemoteEnterpriseService remoteEnterpriseService;
	@Autowired
	private SearchConfig searchConfig;
	@Autowired
	private AuthService authService;
	@Autowired
	private ThreadPoolTaskExecutor monitorThreadPool;

	@Override
	public TreeCarGroup searchByNameOrCarNOOrImei(Long userId, Long targetUserId, Boolean recursion,String name) {
		TreeCarGroup treeCarGroup=new TreeCarGroup();
		treeCarGroup.setCars(new ArrayList<>());
		treeCarGroup.setGroups(new ArrayList<>());
		/**是否递归*/
		if(recursion){
			/**查询符合的设备*/
			List<Long> userIds = userService.getAllChildId(targetUserId);
			List<TreeCar> treeCars=carService.queryByNameInUserIds(userIds, name);
			treeCarGroup.getCars().addAll(treeCars);
		}else{
			List<TreeCar> treeCars=carService.queryByName(targetUserId, name);
			treeCarGroup.getCars().addAll(treeCars);
		}
		/**查询分组信息*/
		if(treeCarGroup.getCars().size()>0){
			Map<Long,Long> carGroupIdMap=new HashMap();
			for(TreeCar car:treeCarGroup.getCars()){
				if(car.getCarGroupId()!=null){
					carGroupIdMap.put(car.getCarGroupId(), car.getCarGroupId());
				}
			}
			if(carGroupIdMap.size()>0){
				List<Long> carGroupIds=new ArrayList();
				for(Long carGroupId:carGroupIdMap.keySet()){
					carGroupIds.add(carGroupId);
				}
				/**查询分组信息*/
				treeCarGroup.getGroups().addAll(carGroupService.getByCarGroupIdBatch(carGroupIds));
			}
		}
		return treeCarGroup;
	}
	
	@Override
	public List<TreeCar> searchCars(TokenUser user, Boolean recursion, String name, Integer mapType, Long entId) {
		List<TreeCar> treeCars= new ArrayList<>();
		/**是否递归*/
		/**查询符合的设备*/
		List<TreeCar> treeCarsDB=carService.queryByNameInUserTypeAndEntId(user, recursion, name, entId);
		if (CollectionUtils.isEmpty(treeCarsDB)){
			return Collections.emptyList();
		}
		treeCars.addAll(treeCarsDB);
		List<Long> carIds = treeCars.stream().map(TreeCar::getCarId).collect(Collectors.toList());
		/**解析是否是无线*/
		List<MachineType> machineTypes=machineTypeService.getAllByUserBuzType();
		Map<Integer, MachineType> machineTypeMap = machineTypes.stream().collect(Collectors.toMap(
						MachineType::getMachineTypeId,
						machineType -> machineType,
						(existing, replacement) -> existing // 如果key冲突，这里选择保留已存在的元素
				));
		/**查询车辆最后状态*/
		List<CarStatusDto> carStatuses=carStatusService.getStatusByCarIds(carIds, mapType);
		Map<Long, CarStatusDto> carStatusMap = carStatuses.stream().collect(Collectors.toMap(
						CarStatusDto::getCarId,
						cs -> cs,
						(existing, replacement) -> existing // 如果key冲突，这里选择保留已存在的元素
				));
		for(TreeCar tc:treeCars){
			if (MachineTypeConstant.PET_TYPES.contains(tc.getMachineType())) {
				tc.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_PET);
			} else {
				tc.setMachineTypeAscription(MachineTypeConstant.CAR_TYPE_CAR);
			}
			MachineType m=machineTypeMap.get(tc.getMachineType());
			if(m!=null){
				tc.setWireless(m.getWireless());
			}
			CarStatusDto cs=carStatusMap.get(tc.getCarId());
			if(cs!=null){
				tc.setCarStatus(cs);
			}
			tc.setCarGroupId(tc.getCarGroupId() == null?0L:tc.getCarGroupId());
		}
		/**排序*/
		Collections.sort(treeCars);
		/**逆序*/
		Collections.reverse(treeCars);
		return treeCars;
	}

	@Override
	public List<TreeCar> searchByNameOrImei(TokenUser user, String name) {
		ObjectDto objectDto = UserUtils.getObjectDto(user);
		Integer objectType = objectDto.getObjectType();
//		List<Long> objectIds = Lists.newArrayList();
//		if (UserUtils.singleDevice(user)){
//			objectIds.add(user.getUserId());
//		} else {
//			DataPermissions dataPermissions = userService.getDataPermissions(user, true);
//			objectIds.addAll(dataPermissions.getEntIds());
//		}
		String parentLink = null;
		if (!UserUtils.singleDevice(user)) {
			EnterpriseDto enterprise = enterpriseService.getBaseEntById(user.getEntId());
			Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
			parentLink = enterprise.getParentLink();
		}
		return carService.queryByNameAndImei(name, objectType ,UserUtils.singleDevice(user)?user.getUserId():user.getEntId(), 1, parentLink);
	}

	@Override
	public List<String> getCarParentId(TokenUser user, Long carId) {
		LinkedList<Long> parentIds = new LinkedList<>();
		/**判断是否有权限*/
		authService.checkDeviceAuth(user, carId);
		CarDto carDto = carService.getByCarId(carId);
		String indexParentLinkStr = userService.getIndexParentLinkStr(carDto.getEntId());
		//分割字段得出所有用户id
		String[] reverseSplit = listReverse(indexParentLinkStr.split("\\."));
		for (String s : reverseSplit) {
			long parentId = Long.parseLong(s);
			if (CharSequenceUtil.isNotBlank(s)) {
				parentIds.add(parentId);
			}
			/**返回当前用户为最高一级的结构*/
			if (user.getEntId().equals(parentId)) {
				break;
			}
		}
		return parentIds.stream().map(String::valueOf).collect(Collectors.toList());
	}

	private String[] listReverse(String[] strings) {
		for (int start = 0, end = strings.length - 1; start < end; start++, end--) {
			String temp = strings[end];
			strings[end] = strings[start];
			strings[start] = temp;
		}
		return strings;
	}

	@Override
	public List<Long> getEntParentId(Long entId, Long targetEntId) {
		LinkedList<Long> parentIds = new LinkedList<>();
		if (entId != null && targetEntId != null){
			//兼容国内线，如果查询的是最高级用户1，则返回空数组
			if (entId.equals(targetEntId)){
				return parentIds;
			}
		}
		RemoteEnterprise targetEnterprise = remoteEnterpriseService.getEnterpriseByEntId(targetEntId).getData();
		Assert.notNull(targetEnterprise, DetailedErrorType.DATA_NOT_EXISTS);
		String indexParentLinkStr = targetEnterprise.getParentLink();
		//分割字段得出所有用户id
		String[] reverseSplit = listReverse(indexParentLinkStr.split("\\."));
		/* 判断是否有权限 */
		List<String> parentIdList = Arrays.asList(reverseSplit);
		if (entId == null || !parentIdList.contains(entId.toString())) {
			throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
		}
		for (String s : parentIdList) {
			long parentId = Long.parseLong(s);
			if (CharSequenceUtil.isNotBlank(s)) {
				parentIds.add(parentId);
			}
			/*返回当前用户为最高一级的结构*/
			if (entId.equals(parentId)) {
				break;
			}
		}
		return parentIds;
	}

	@Override
	public List<CarDto> queryByMachineNameOrImei(Long entId, String condition, Long parentId) {
		List<CarDto> result= new ArrayList<>();
		List<CarDto> cars=carService.queryByMachineNameOrImei(condition);
		if(CollectionUtils.isNotEmpty(cars)){
			boolean isAdmin = parentId.equals(UserConstant.ADMIN_PARENT_ID);
			for(CarDto car:cars){
				/*鉴权*/
				if (!isAdmin) {
//					Boolean auth=treeService.NodeAuthCheck(userId, car.getCarId());
					Boolean auth = authService.checkDeviceAuth(entId, car.getCarId());
					if (!auth) {
						continue;
					}
				}
				result.add(car);
				if(result.size()>15){
					break;
				}
			}
		}
		if(!result.isEmpty()){
			/*解析是否是无线*/
			List<MachineType> machineTypes=machineTypeService.getAllByUserBuzType();
			Map<Integer,MachineType> machineTypeMap = new HashMap<>();
			for(MachineType m:machineTypes){
				machineTypeMap.put(m.getMachineTypeId(), m);
			}
			for(CarDto car:result){
				MachineType m=machineTypeMap.get(car.getMachineType());
				if(m!=null){
					car.setWireless(m.getWireless());
				}
			}
		}
		return result;
	}
	
	
	@Override
	public List<MixInfoVo> queryByMachineNameOrImeiType(boolean isAdmin, TokenUser user, String condition) {
		List<MixInfoVo> result = new ArrayList<>();
		List<CarDto> carDtoListByName = carService.queryByMachineName(condition, isAdmin, user.getEntId(), searchConfig.isSupportFuzzySearch(user));
		List<CarDto> carDtoListByImei = carService.queryByImei(condition, isAdmin, user.getEntId());

		for(CarDto machineNameCar:carDtoListByName) {
			//设备名
			MixInfoVo mixInfoVo = new MixInfoVo();
			mixInfoVo.setType(MixInfoVo.typeEnm.MACHINE.getTypeId());
			mixInfoVo.setName(machineNameCar.getMachineName());
			mixInfoVo.setId(machineNameCar.getCarId());
			mixInfoVo.setImei(machineNameCar.getImei());
			result.add(mixInfoVo);
		}
		for(CarDto imeiCar:carDtoListByImei) {
			//IMEI
			MixInfoVo mixInfoVo = new MixInfoVo();
			mixInfoVo.setType(MixInfoVo.typeEnm.MACHINE.getTypeId());
			mixInfoVo.setName(imeiCar.getImei());
			mixInfoVo.setId(imeiCar.getCarId());
			mixInfoVo.setImei(imeiCar.getImei());
			result.add(mixInfoVo);
			//最多返回10条数据
			if(result.size()>=10) {
				break;
			}
		}
		return result;
	}

	private List<CarDto> carAuthFilter(List<CarDto> cars, Long userId, Integer totalCount){
		List<CarDto> result=new ArrayList<>();
		if(cars!=null&&cars.size()>0){
			for(CarDto car:cars){
				/**鉴权*/
				Boolean auth=treeService.NodeAuthCheck(userId, car.getCarId());
				if(auth){
					result.add(car);
				}
				if(result.size()>=totalCount){
					break;
				}
			}
		}
		return result;
	}

	@Override
	public JsonResult<List<CarDto>> queryByMachineNameOrImeiPageAndCount(TokenUser user, String condition, Integer pageSize, Integer pageIndex) {
		List<CarDto> result= new ArrayList<>();
		List<CarDto> cars = Lists.newArrayList();
		if (RoleUtils.isSwdSuperAdmin(user.getRoleId())){
			cars = carService.queryByMachineNameOrImei(condition);
		} else if (UserUtils.singleDevice(user)){
			cars = carService.getByCarIds(Lists.newArrayList(user.getUserId()));
		} else {

//			ObjectDto objectDto = UserUtils.getObjectDto(user);
//			List<Long> entIds = enterpriseService.queryChildrenByEntId(user.getEntId(), true).stream().map(EnterpriseDto::getEntId).collect(Collectors.toList());
			String parentLink = enterpriseJoinService.getParentLinkByEntId(user.getEntId());
			Assert.notNull(parentLink, DetailedErrorType.DATA_NOT_EXISTS);
			cars = carService.queryBySubFlagAndMachineNameOrImei(condition, user.getEntId(), 1, parentLink);
		}
		int startIndex = pageSize * (pageIndex - 1);
		int endIndex = startIndex + pageSize -1;
		int count = -1;
		if(CollectionUtils.isNotEmpty(cars)){
			for(CarDto car:cars){
				count++;
				if(count>=startIndex && count<=endIndex) {
					result.add(car);
				}
			}
		}
		if(CollectionUtils.isNotEmpty(result)){
			/**解析是否是无线*/
			Map<Integer,MachineType> machineTypeMap=machineTypeService.getAllMap();
			for(CarDto car:result){
				MachineType m=machineTypeMap.get(car.getMachineType());
				if(m!=null){
					car.setWireless(m.getWireless());
				}
				String onLine = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_ONLINE);
				CarStatusDto carStatus = new CarStatusDto();
				carStatus.setOnline(StringUtil.isNotBlank(onLine) ? Integer.parseInt(onLine) : 0);
				car.setCarStatus(carStatus);
			}
		}
		return JsonResponseUtil.succ(result, count+1);
	}
	
	@Override
	public Map<String, Object> queryByMNameOrImeiOrSimOrCarNOPageAndCount(Long userId, String condition,
			Integer rowCount, Integer pageNO) {
		Map<String, Object> resultMap = new HashMap<>();
		List<CarDto> result = new ArrayList<>();
		
		List<CarDto> cars = carService.queryByMNameOrImeiOrSimOrCarNO(condition);
		int startIndex = rowCount * (pageNO -1);
		int endIndex = startIndex + rowCount -1;
		int count = -1;
		if (cars.size()>0) {
			for(CarDto car:cars) {
				/**鉴权*/
				Boolean auth = treeService.NodeAuthCheck(userId, car.getCarId());
				if (auth) {
					count++;
					if (count >=startIndex&&count<=endIndex) {
						result.add(car);
					}
				}
			}
		}
		if (result.size()>0) {
			/**解析是否是无线*/
			List<MachineType> machineTypes= machineTypeService.getAllByUserBuzType();
			Map<Integer, MachineType> machineTypeMap =  new HashMap<Integer, MachineType>();
			for(MachineType m:machineTypes) {
				machineTypeMap.put(m.getMachineTypeId(), m);
			}
			for(CarDto car:result) {
				MachineType m = machineTypeMap.get(car.getMachineType());
				if (m!=null) {
					car.setWireless(m.getWireless());
				}
			}
		}
		resultMap.put("data", result);
		resultMap.put("totalCount", count+1);
		return resultMap;
	}
	

	@Override
	public List<UserDto> queryByUserNameOrName(Long entId, String condition) {
		List<UserDto> result=new ArrayList<>();
		List<UserDto> users=userService.queryByUserNameOrName(condition);
		if(CollectionUtils.isNotEmpty(users)){
			for(UserDto user:users){
				/**鉴权*/
//				Boolean auth=treeService.GroupAuthCheck(entId, user.getUserId()/**这个userId其实是组织ID，在mapper层做了转换**/);
				/*这个userId其实是组织ID，在mapper层做了转换*/
				Boolean auth = authService.checkEntAuth(entId, user.getUserId());
				if(auth){
					result.add(user);
					if(result.size()>30){
						break;
					}
				}
			}
		}
		if (CollectionUtils.isNotEmpty(result)){
			result.sort(Comparator.comparingInt(o -> StringUtil.isBlank(o.getName())?0:o.getName().length()));
			if (result.size() > BatchLimitConstant.MAX_COUNT_30) {
				return result.subList(0, BatchLimitConstant.MAX_COUNT_30);
			}
		}
		return result;
	}
	
	@Override
	public List<MixInfoVo> queryByEntName(Boolean isAdmin, TokenUser user, String condition, Integer size) {
		if(
				EnterpriseEnum.GOVERNMENT_OR_ENTERPRISE.getEntType().equals(user.getEntType())
				|| EnterpriseEnum.COMMON_USER.getEntType().equals(user.getEntType())
		){
			//政企用户和普通用户不查组织
			return Collections.emptyList();
		}
		List<MixInfoVo> result = new ArrayList<>();
		if (size == null || size > 100 || size < 0) {
			size = 20;
		}
		List<EnterpriseDto> enterpriseDtoList = userService.queryByEntName(user.getEntId(), condition, size);
		for (EnterpriseDto enterpriseDto : enterpriseDtoList) {
			if(Boolean.TRUE.equals(isAdmin)){
				result.add(buildMixInfoVo(enterpriseDto));
			} else if(Boolean.FALSE.equals(isAdmin) && user.getUserId().equals(enterpriseDto.getAccountManagerId())){
				//仅返回关联的企业
				result.add(buildMixInfoVo(enterpriseDto));
			} else {
				continue;
			}
		}
		return result;
	}

	public MixInfoVo queryByEntName(Boolean isAdmin, TokenUser user, String condition) {
		if(EnterpriseEnum.GOVERNMENT_OR_ENTERPRISE.getEntType().equals(user.getEntType())){
			//政企用户不查组织
			return null;
		}
		EnterpriseDto enterpriseDto = userService.queryByEntName(user.getEntId(), condition);
		MixInfoVo mixInfoVo = new MixInfoVo();
		mixInfoVo.setType(MixInfoVo.typeEnm.ENTERPRISE.getTypeId());
		mixInfoVo.setName(enterpriseDto.getEntName());
		mixInfoVo.setId(enterpriseDto.getEntId());
		mixInfoVo.setImei(null);
		return mixInfoVo;
	}

	private MixInfoVo buildMixInfoVo(EnterpriseDto enterpriseDto) {
		MixInfoVo mixInfoVo = new MixInfoVo();
		mixInfoVo.setType(MixInfoVo.typeEnm.ENTERPRISE.getTypeId());
		mixInfoVo.setName(enterpriseDto.getEntName());
		mixInfoVo.setId(enterpriseDto.getEntId());
		mixInfoVo.setImei(null);
		return mixInfoVo;
	}

	private List<User> userAuthFilter(List<User> users, Long userId, Integer totalCount){
		List<User> result = new ArrayList<>();
		if(users!=null&&users.size()>0){
			for(User user:users){
				/**鉴权*/
				Boolean auth = authService.checkEntAuth(userId, user.getUserId());
				if(auth){
					result.add(user);
				}
				if(result.size()>=totalCount){
					break;
				}
			}
		}
		return result;
	}
	
	@Override
	public Map<String,Object> queryByEntNameOrNamePageAndCount(TokenUser user, String condition, Integer pageSize, Integer pageIndex) {
		Map<String,Object> resultMap = new HashMap<>();
		List<EntResDto> result = new ArrayList<>();
		Long total = enterpriseService.countQueryChildrenByCondition(user.getEntId(), condition);
		if (total > 0){
			List<EmployeeEnterpriseDto> enterpriseDtos = enterpriseService.queryChildrenByCondition(user.getEntId(), condition, pageIndex, pageSize);
			result = BeanUtil.copyToList(enterpriseDtos, EntResDto.class);
		}
		// 所有下属组织
//		List<EnterpriseDto> enterpriseDtos = enterpriseService.queryChildrenByEntId(user.getEntId(), true);
//		int startIndex = pageSize * (pageIndex - 1);
//		int endIndex = startIndex + pageSize -1;
//		int count = -1;
//		if(CollectionUtils.isNotEmpty(enterpriseDtos)){
//			for(EnterpriseDto entResDto:enterpriseDtos){
//				if (entResDto.getEntName().contains(condition)){
//					count++;
//					if(count >= startIndex && count <= endIndex) {
//						result.add(BeanUtil.copyProperties(entResDto, EntResDto.class));
//					}
//				}
//			}
//		}
		Collections.sort(result, Comparator.comparingInt(o -> o.getEntName().length()));

		resultMap.put("data", result);
		resultMap.put("totalCount", total.intValue());
		return resultMap;
	}

    @Override
    public List<CarDto> queryCarWithPage(CarSearchReq req) {
		if (req.getUserId() == null) {
			return Collections.emptyList();
		}
		Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);

		User user = new User();
		user.setUserId(req.getUserId());
		user.setParentId(req.getParentId());
		user.setUserType(req.getUserType());
		if (StringUtil.isNotBlank(req.getSearch())) {
			List<CarDto> result= new ArrayList<>();

			List<CarDto> cars=carService.queryByMachineNameOrImei(req.getSearch());
			int startIndex = req.getPageSize() * (req.getPageIndex() - 1);
			int endIndex = startIndex + req.getPageSize() -1;
			int count = -1;
			if(cars.size()>0){
				for(CarDto car:cars){
					/**鉴权*/
					Boolean auth=treeService.NodeAuthCheck(user.getUserId(), car.getCarId());
					if(auth){
						count++;
						if(count>=startIndex&&count<=endIndex) {
							result.add(car);
						}
					}
				}
				return result;
			}


//			//搜索时不做分页
//			map.put("offset", 0);
//			map.put("pageSize", 30);
//			List <Long> userIds = userService.getChildIdByUser(user, true);
//			if (userIds.size() > 1950) {
//				List<List<Long>> subList = ListUtils.subList(userIds, 1950);
//				for (List<Long> sub : subList) {
//					map.put("userIds", sub);
//					List<Car> cars = carService.queryCarWithPage(map);
//					if (cars.size() > 0) {
//						return cars;
//					}
//				}
//			} else {
//				return carService.queryCarWithPage(map);
//			}
		}

		return carService.queryCarWithPage(map);
    }

	@Override
	public MixInfoVo getMixInfo(String condition, Integer type, TokenUser userToken) {
		MixInfoVo mixInfoVo = new MixInfoVo();
		boolean isAdmin = RoleUtils.isAdmin(userToken.getRoleId());
		if(type == 1){
			//查找设备 todo 权限控制
			CarDto carDto = carService.getByConditionByEntId(condition, isAdmin?null:userToken.getEntId());
			if (Objects.isNull(carDto)){
				return null;
			}
			mixInfoVo.setId(carDto.getCarId());
			mixInfoVo.setImei(carDto.getImei());
			mixInfoVo.setName(carDto.getMachineName());
			mixInfoVo.setType(MixInfoVo.typeEnm.MACHINE.getTypeId());
		} else {
			//查找用户
			EnterpriseDto enterpriseDto = userService.queryByEntName(userToken.getEntId(), condition);
			if (Objects.isNull(enterpriseDto)){
				return null;
			}
			mixInfoVo.setId(enterpriseDto.getEntId());
			mixInfoVo.setName(enterpriseDto.getEntName());
			mixInfoVo.setType(MixInfoVo.typeEnm.ENTERPRISE.getTypeId());
		}
		return mixInfoVo;
	}

    @Override
    public CarStatusGroup queryCarStatusGroup(CarSearchReq req,TokenUser userToken) {
		//扩展参数
		Map<String, Object> extMap = new HashMap<>();
		if (req.getSub() != null && req.getSub()) {
			EnterpriseDto enterprise = enterpriseService.getBaseEntById(userToken.getEntId());
			Assert.notNull(enterprise, DetailedErrorType.DATA_NOT_EXISTS);
			String parentLink = enterprise.getParentLink();
			extMap.put("subFlag", req.getSub());
			extMap.put("parentLink", parentLink);
		}else {
			extMap.put("subFlag", req.getSub());
		}

		CompletableFuture<Integer> onlineCountFuture = CompletableFuture.supplyAsync(
				() -> carService.queryOnlineCarCount(userToken, req.getUserId(), req.getSearch(), extMap), monitorThreadPool);
		CompletableFuture<Integer> offlineCountFuture = CompletableFuture.supplyAsync(
				() -> carService.queryOfflineCarCount(userToken, req.getUserId(), req.getSearch(), extMap), monitorThreadPool);
		CompletableFuture<Integer> unActiveCountFuture = CompletableFuture.supplyAsync(
				() -> carService.queryUnActiveCarCount(userToken, req.getUserId(), req.getSearch(), extMap), monitorThreadPool);

		CompletableFuture<List<CarDto>> carPageFuture = CompletableFuture.supplyAsync(
				() -> searchCarPageByOnline(userToken, req.getOnline(), req.getUserId(), req.getSearch(), req.getPageSize(), req.getPageIndex(), extMap), monitorThreadPool);

		CompletableFuture<Void> allSteps = CompletableFuture.allOf(onlineCountFuture, offlineCountFuture, unActiveCountFuture, carPageFuture);

		try {
			allSteps.get(5, TimeUnit.SECONDS);
		} catch (Exception e) {
			log.warn("queryCarStatusGroup CompletableFuture 执行超时或出错", e);
		}
		// 获取每个Future的结果
		Integer onlineCount = onlineCountFuture.exceptionally(ex -> 0).join();
		Integer offlineCount = offlineCountFuture.exceptionally(ex -> 0).join();
		Integer unActiveCount = unActiveCountFuture.exceptionally(ex -> 0).join();
		List<CarDto> cars = carPageFuture.exceptionally(ex -> Collections.emptyList()).join();

		CarStatusGroup carStatusGroup = new CarStatusGroup();
		carStatusGroup.setOnlineCount(onlineCount);
		carStatusGroup.setOfflineCount(offlineCount);
		carStatusGroup.setUnActiveCount(unActiveCount);
		// 计算总数量
		carStatusGroup.setAllCount(onlineCount + offlineCount + unActiveCount);
		carStatusGroup.setCars(cars);
		return carStatusGroup;
	}

	private List<CarDto> searchCarPageByOnline(TokenUser userToken, Integer online, Long userId, String search, Integer pageSize, Integer pageIndex, Map<String, Object> extMap) {
		List<CarDto> cars = new ArrayList<>();
		if(online == null) {
			cars = carService.queryByUserIdAndNameAndImei(userToken, userId, search, pageSize, pageIndex, extMap);
		} else if (1 == online){
			cars = carService.queryOnlineCarPage(userToken, userId, search, pageSize, pageIndex, extMap);
		}else if (2 == online){
			cars = carService.queryOfflineCarPage(userToken, userId, search, pageSize, pageIndex, extMap);
		}else if (3 == online){
			cars = carService.queryUnActiveCarPage(userToken, userId, search, pageSize, pageIndex, extMap);
		}
		return cars;
	}

	@Override
	public SearchForChangeByImeiResDto searchForChangeByImei(TokenUser tokenUser, Set<String> imeiList) {
		return carService.searchForChangeByImei(tokenUser, imeiList);
	}

	@Override
	@Deprecated
	public SearchForAllocationByImeiResDto searchForAllocationByImei(TokenUser tokenUser, SearchForAllocationByImeiReqDto searchByImeiReqDto) {
		return carService.searchForAllocationByImei(tokenUser, searchByImeiReqDto.getImeiList());
	}

    @Override
    public SearchForRefillByImeiResDto searchForRefillByImei(TokenUser tokenUser, SearchForRefillByImeiReqDto reqDto) {
        return carService.searchForRefillByImei(tokenUser, reqDto);
    }

	@Override
	public SearchForUpgradeByImeiResDto searchForUpgradeByImei(TokenUser tokenUser, SearchForUpgradeByImeiReqDto reqDto) {
		return carService.searchForUpgradeByImei(tokenUser, reqDto);
	}

    @Override
	public List<CarBriefInfoResDto> getDeviceByNameOrImei(TokenUser tokenUser, String queryStr, Integer pageSize, Integer pageIndex, Boolean onlyVideo) {
		List<CarBriefInfoResDto> carBriefInfoResDtos = carService.getDeviceByNameOrImei(tokenUser, queryStr, pageSize, pageIndex, onlyVideo);
		// 填充所属客户
		fillUserName(carBriefInfoResDtos);
		return carBriefInfoResDtos;
    }

	private void fillUserName(List<CarBriefInfoResDto> carBriefInfoResDtos) {
		if (CollectionUtils.isEmpty(carBriefInfoResDtos)) {
			return;
		}
		List<Long> entIds = carBriefInfoResDtos.stream().map(CarBriefInfoResDto::getEntId).collect(Collectors.toList());
		List<RemoteEnterpriseDto> enterpriseDtos = enterpriseService.getEnterpriseByEntIdList(entIds);
		Map<Long, String> entId2EntName = enterpriseDtos.stream()
				.collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (a, b) -> a));
		carBriefInfoResDtos.forEach(v -> v.setUserName(entId2EntName.get(v.getEntId())));
	}

    @Override
    public List<CarBriefInfoResDto> getDeviceByOwner(TokenUser tokenUser, Long id) {
		Integer entType = tokenUser.getEntType();
		if (UserUtils.isOrganization(entType)) {
			return carService.getDeviceByEnt(id);
		} else {
			throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
		}
    }

	/**
	 *
	 * @see SearchServiceImpl#searchCars(TokenUser, Boolean, String, Integer, Long)
	 * @param user
	 * @param recursion
	 * @param name
	 * @param mapType
	 * @param deptId
	 * @return
	 */
	@Override
	public List<TreeCar> searchCarsForFleet(TokenUser user, Boolean recursion, String name, Integer mapType, Long entId) {
		List<TreeCar> treeCars= new ArrayList<>();
		/**是否递归*/
		/**查询符合的设备*/
		List<TreeCar> treeCarsDB=carService.queryByNameInUserTypeAndEntId(user, recursion, name, entId);
		if (CollectionUtils.isEmpty(treeCarsDB)){
			return Collections.emptyList();
		}
		treeCars.addAll(treeCarsDB);
		List<Long> carIds = treeCars.stream().map(TreeCar::getCarId).collect(Collectors.toList());
		/**解析是否是无线*/
		List<MachineType> machineTypes=machineTypeService.getAllByUserBuzType();
		Map<Integer, MachineType> machineTypeMap = machineTypes.stream().collect(Collectors.toMap(
				MachineType::getMachineTypeId,
				machineType -> machineType,
				(existing, replacement) -> existing // 如果key冲突，这里选择保留已存在的元素
		));
		/**查询车辆最后状态*/
		List<CarStatusDto> carStatuses=carStatusService.getStatusByCarIds(carIds, mapType);
		Map<Long, CarStatusDto> carStatusMap = carStatuses.stream().collect(Collectors.toMap(
				CarStatusDto::getCarId,
				cs -> cs,
				(existing, replacement) -> existing // 如果key冲突，这里选择保留已存在的元素
		));
		for(TreeCar tc:treeCars){
			MachineType m=machineTypeMap.get(tc.getMachineType());
			if(m!=null){
				tc.setWireless(m.getWireless());
			}
			CarStatusDto cs=carStatusMap.get(tc.getCarId());
			if(cs!=null){
				tc.setCarStatus(cs);
			}
			tc.setCarGroupId(tc.getCarGroupId() == null?0L:tc.getCarGroupId());
		}
		/**排序*/
		Collections.sort(treeCars);
		/**逆序*/
		Collections.reverse(treeCars);
		return treeCars;
	}

}  