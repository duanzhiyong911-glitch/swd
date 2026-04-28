package com.swd.ljdw.user.service.impl;
  
import com.google.common.collect.Lists;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.ParameterTranslate;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.user.entity.pojo.Place;
import com.swd.ljdw.user.entity.pojo.Point;
import com.swd.ljdw.user.entity.pojo.Position;
import com.swd.ljdw.user.mapper.core.PlaceGroupDao;
import com.swd.ljdw.user.entity.pojo.PlaceGroup;
import com.swd.ljdw.user.service.CalibrateService;
import com.swd.ljdw.user.service.LanguageTransService;
import com.swd.ljdw.user.service.PlaceGroupService;
import com.swd.ljdw.user.service.PlaceService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service("placeGroupService")  
public class PlaceGroupServiceImpl implements  PlaceGroupService {  
	@Autowired 
    private PlaceGroupDao placeGroupDao;
	@Autowired
	private LanguageTransService languageTransService;
	@Autowired
	private CalibrateService calibrateService;
	@Autowired
	private PlaceService placeService;

	@Override
	public Long insert(PlaceGroup placeGroup) {
		placeGroupDao.insert(placeGroup);
		return placeGroup.getPlaceGroupId();
	}

	@Override
	public List<PlaceGroup> getByObject(Long targetObjectId, Integer objectType) {
		return placeGroupDao.getByObject(targetObjectId, objectType);
	}

	@Override
	public List<PlaceGroup> getByObjectTypeAndName(Integer objectType, Long objectId, String groupName) {
		Map<String,Object> params=new HashMap<>();
		params.put("objectType", objectType);
		params.put("objectId", objectId);
		params.put("name", groupName);
		return  placeGroupDao.getByUserAndName(params);
	}

	@Override
	public void update(PlaceGroup placeGroup) {
		placeGroupDao.update(placeGroup);
	}

	@Override
	public void delete(Integer placeGroupId) {
		placeGroupDao.delete(placeGroupId);
	}

	@Override
	public PlaceGroup getById(Long placeGroupId) {
		return placeGroupDao.getById(placeGroupId);
	}


	@Override
	public List<PlaceGroup> getPalceAndGroupByObjectType(TokenUser userToken, Integer mapType, Long targetObjectId, Integer objectType) {
		List<PlaceGroup> placeGroups = Lists.newArrayList();
		//添加默认分组
		PlaceGroup placeGroupDefault = new PlaceGroup();
		placeGroupDefault.setPlaceGroupId(0L);
		placeGroupDefault.setSequence(100000000);
		if(targetObjectId != null && objectType != null){
			placeGroupDefault.setObjectId(targetObjectId);
			placeGroupDefault.setObjectType(objectType);
		} else {
			ObjectDto objectDto = UserUtils.getObjectDto(userToken);
			placeGroupDefault.setObjectType(objectDto.getObjectType());
			placeGroupDefault.setObjectId(objectDto.getObjectId());
		}
		String translate = languageTransService.translate(ParameterTranslate.TRANS_TYPE, ParameterTranslate.DEFAULT_GROUP.getTransCode(), userToken.getLang());
		placeGroupDefault.setName(translate);
		placeGroupDefault.setRemark("");
		placeGroups.add(placeGroupDefault);
		List<PlaceGroup> placeGroupList = this.getByObject(placeGroupDefault.getObjectId(), placeGroupDefault.getObjectType());
		if (CollectionUtils.isNotEmpty(placeGroupList)){
			placeGroups.addAll(placeGroupList);
		}
		//查询用户下面地点
		List<Place> places = placeService.getByObject(placeGroupDefault.getObjectId(), placeGroupDefault.getObjectType());
		Map<Long, PlaceGroup> placeGroupMap = new HashMap<>(placeGroups.size());
		for (PlaceGroup placeGroup : placeGroups) {
			placeGroupMap.put(placeGroup.getPlaceGroupId(), placeGroup);
		}
		if (CollectionUtils.isEmpty(places)) {
			return placeGroups;
		}
		for (Place place : places) {
			//进行坐标转换
			if (mapType != null) {
				Position position = new Position();
				position.setLon(place.getLon());
				position.setLat(place.getLat());
				calibrateService.calPosition(position, mapType);
				place.setLat(position.getLatc());
				place.setLon(position.getLonc());
			}
			if (place.getPlaceGroupId() == null) {
				placeGroupMap.get(0L).getPlaces().add(place);
			} else {
				PlaceGroup placeGroup = placeGroupMap.get(place.getPlaceGroupId());
				if (placeGroup == null) {
					continue;
				}
				List<Place> placeList = placeGroup.getPlaces();
				if (placeList != null) {
					placeList.add(place);
				}
			}
		}
		return placeGroups;
	}

	@Override
	public List<PlaceGroup> query(String name, Integer mapType, Long targetObjectId, Integer objectType, TokenUser userToken) {
		String lang = userToken.getLang();
		List<PlaceGroup> placeGroups = new ArrayList<>();
		//添加默认分组
		PlaceGroup placeGroupDefault = new PlaceGroup();
		placeGroupDefault.setPlaceGroupId(0L);
		placeGroupDefault.setSequence(100000000);
		if (targetObjectId != null && objectType != null) {
			placeGroupDefault.setObjectId(targetObjectId);
			placeGroupDefault.setObjectType(objectType);
		} else {
			ObjectDto objectDto = UserUtils.getObjectDto(userToken);
			placeGroupDefault.setObjectType(objectDto.getObjectType());
			placeGroupDefault.setObjectId(objectDto.getObjectId());
		}
		String translate = languageTransService.translateWithDefaultValue(ParameterTranslate.TRANS_TYPE,ParameterTranslate.DEFAULT_GROUP.getTransCode(),lang,"默认分组");
		placeGroupDefault.setName(translate);
		placeGroupDefault.setRemark("");
		placeGroups.add(placeGroupDefault);
		List<PlaceGroup> placeGroupList = this.getByObject(placeGroupDefault.getObjectId(), placeGroupDefault.getObjectType());
		if (CollectionUtils.isNotEmpty(placeGroupList)){
			placeGroups.addAll(placeGroupList);
		}
		List<Place> places = Lists.newArrayList();
		//查询用户下面地点
		List<Place> placesByObjectType = placeService.getByObject(placeGroupDefault.getObjectId(), placeGroupDefault.getObjectType());
		if (CollectionUtils.isNotEmpty(placesByObjectType)){
			places.addAll(placesByObjectType);
		}
		Map<Long, PlaceGroup> placeGroupMap = new HashMap<>();
		for (PlaceGroup placeGroup : placeGroups) {
			placeGroupMap.put(placeGroup.getPlaceGroupId(), placeGroup);
		}
		if (places.isEmpty()) {
			return placeGroups;
		}
		for (Place place : places) {
			if (StringUtils.isNotBlank(name) && !place.getName().contains(name)) {
				continue;
			}
			Point point = new Point(place.getLon(), place.getLat());
			Point pointC = calibrateService.calibrate(point, mapType, MapConstant.MAP_ORI);
			place.setLon(pointC.getX());
			place.setLat(pointC.getY());
			if (place.getPlaceGroupId() == null) {
				placeGroupMap.get(0L).getPlaces().add(place);
			} else {
				if (Objects.isNull(placeGroupMap.get(place.getPlaceGroupId()))){
					continue;
				}
				placeGroupMap.get(place.getPlaceGroupId()).getPlaces().add(place);
			}
		}
		return placeGroups;
	}

}  