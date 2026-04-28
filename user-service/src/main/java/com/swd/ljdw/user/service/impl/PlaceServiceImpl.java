package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.constant.EnterpriseEnum;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.ObjectTypeEnum;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.entity.pojo.Place;
import com.swd.ljdw.user.entity.pojo.PlaceDTO;
import com.swd.ljdw.user.entity.pojo.PlaceGroup;
import com.swd.ljdw.user.entity.pojo.Point;
import com.swd.ljdw.user.mapper.core.PlaceDao;
import com.swd.ljdw.user.service.CalibrateService;
import com.swd.ljdw.user.service.PlaceGroupService;
import com.swd.ljdw.user.service.PlaceService;
import com.swd.ljdw.user.util.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service("placeService")  
public class PlaceServiceImpl implements  PlaceService {  
	@Autowired 
    private PlaceDao placeDao;

	@Autowired
	private PlaceGroupService placeGroupService;

	@Autowired
	private CalibrateService calibrateService;

	/**
	 * 最大备注长度
	 */
	private static final int MAX_REMARK_LENGTH = 50;

	/**
	 * 最大分组名称长度
	 */
	private static final int MAX_GROUPNAME_LENGTH = 32;



	@Override
	public Integer insert(Place place, Integer mapType, TokenUser userToken) {
		if (StringUtil.isBlank(place.getName())) {
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		if (place.getName().length() > BatchLimitConstant.MAX_COUNT_100) {
			throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
		}
		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}
		if(StringUtils.isBlank(place.getRemark())){
			place.setRemark("");
		} else if (place.getRemark().length() > BatchLimitConstant.MAX_COUNT_200){
			throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
		}
		if(place.getIconType()==null){
			place.setIconType(0);
		}
		ObjectDto objectDto = UserUtils.getObjectDto(userToken);
		place.setObjectId(objectDto.getObjectId());
		place.setObjectType(objectDto.getObjectType());
		//校准经纬度
		Point point=new Point(place.getLon(),place.getLat());
		Point pointC=calibrateService.calibrate(point, mapType,MapConstant.MAP_ORI);
		place.setLon(pointC.getX());
		place.setLat(pointC.getY());
		if (place.getPlaceGroupId() != null && place.getPlaceGroupId() <= 0) {
			place.setPlaceGroupId(null);
		}
		return placeDao.insert(place);
	}

	@Override
	public List<Place> getByObject(Long objectId, Integer objectType) {
		return placeDao.getByObject(objectId, objectType);
	}

	@Override
	public void update(Place place, Integer mapType, TokenUser tokenUser) {
		if (mapType == null) {
			mapType = MapConstant.MAP_BAIDU;
		}
		if (Objects.isNull(place.getPlaceId())){
			throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
		}
		Place placeDB = this.getById(place.getPlaceId());
		if (Objects.isNull(placeDB)){
			throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
		}
		if(place.getName()!=null){
			if (place.getName().length() > BatchLimitConstant.MAX_COUNT_100) {
				throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
			}
			placeDB.setName(place.getName());
		}
		if(place.getPlaceGroupId() == null || place.getPlaceGroupId() == 0){
			placeDB.setPlaceGroupId(null);
		} else {
			placeDB.setPlaceGroupId(place.getPlaceGroupId());
		}
		if(place.getSequence()!=null){
			placeDB.setSequence(place.getSequence());
		}
		if(place.getLon()!=null&&place.getLat()!=null){
			//校准经纬度
			Point point=new Point(place.getLon(),place.getLat());
			Point pointC=calibrateService.calibrate(point, mapType,MapConstant.MAP_ORI);
			placeDB.setLon(pointC.getX());
			placeDB.setLat(pointC.getY());
		}
		if(place.getRemark()!=null){
			if (place.getRemark().length() > BatchLimitConstant.MAX_COUNT_200) {
				throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
			}
			placeDB.setRemark(place.getRemark());
		}
		if(place.getIconType()!=null){
			placeDB.setIconType(place.getIconType());
		}
		placeDao.update(placeDB);
	}

	@Override
	public void delete(Integer placeId) {
		placeDao.delete(placeId);
	}


	@Override
	public Place getById(Integer placeId) {
		return placeDao.getById(placeId);
	}

	@Override
	public List<Place> getByGroupIds(List<Integer> groupIds) {
		return placeDao.getByGroupId(groupIds);
	}

	@Override
	@Transactional(rollbackFor=Exception.class)
	public void addBatch(List<PlaceDTO> placeDTOS, TokenUser user) {
		if (CollUtil.isEmpty(placeDTOS)) {
			return;
		}
		Long targetObjectId;
		Integer objectType;
		if(UserUtils.isOrganization(user.getEntType())) {
			targetObjectId = user.getEntId();
			objectType = ObjectTypeEnum.ORGANIZATION.getType();
		} else{
			targetObjectId = user.getUserId();
			objectType = ObjectTypeEnum.PERSONAL.getType();
		}
		List<PlaceGroup> placeGroups = placeGroupService.getByObject(targetObjectId, objectType);
		//已存在数据库的分组
		Map<String, Long> existGroup = new HashMap<>();
		for (PlaceGroup dbGroup: placeGroups) {
			existGroup.put(dbGroup.getName(), dbGroup.getPlaceGroupId());
		}

		List<Place> placeList = new ArrayList<>(placeDTOS.size() + 1);
		//批量创建分组
		for (PlaceDTO placeDTO : placeDTOS) {
			Place place = new Place();
			/**校准经纬度 (批量导入时默认为百度)*/
			Point point = new Point(placeDTO.getLongitude(), placeDTO.getLatitude());
			Point pointC = calibrateService.calibrate(point, MapConstant.MAP_BAIDU, MapConstant.MAP_ORI);
			place.setLon(pointC.getX());
			place.setLat(pointC.getY());
			ObjectDto objectDto = UserUtils.getObjectDto(user);
			place.setObjectId(objectDto.getObjectId());
			place.setObjectType(objectDto.getObjectType());
			place.setIconType(placeDTO.getIconType());
			place.setName(placeDTO.getName());
			place.setSequence(1);
			if (StringUtil.isNotBlank(placeDTO.getRemark())) {
				//至多50个字符
				place.setRemark(placeDTO.getRemark().length() > MAX_REMARK_LENGTH ?
						placeDTO.getRemark().substring(0, MAX_REMARK_LENGTH) : placeDTO.getRemark());
			}
			//分组为空则为默认分组
			Long placeGroupId = null;
			String goupName = placeDTO.getGroupName().length() > MAX_GROUPNAME_LENGTH ?
					placeDTO.getGroupName().substring(0, MAX_GROUPNAME_LENGTH) : placeDTO.getGroupName();

			if (StringUtil.isNotBlank(goupName)) {
				if (existGroup.containsKey(goupName)){
					//存在则直接插入
					placeGroupId = existGroup.get(goupName);
				}else {
					PlaceGroup placeGroup = new PlaceGroup();
					placeGroup.setObjectId(objectDto.getObjectId());
					placeGroup.setObjectType(objectDto.getObjectType());
					placeGroup.setSequence(1);
					placeGroup.setName(goupName);
					placeGroupService.insert(placeGroup);
					placeGroupId = placeGroup.getPlaceGroupId();
					existGroup.put(goupName, placeGroupId);
				}
			}
			place.setPlaceGroupId(placeGroupId);
			placeList.add(place);
		}
		placeDao.addBatch(placeList);
	}

}  