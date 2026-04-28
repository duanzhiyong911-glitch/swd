package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.device.constant.UserMsgDigestKindConstant;
import com.swd.ljdw.device.entity.dto.mid.UserMsgDigestDto;
import com.swd.ljdw.device.entity.po.CarRemindMsg;
import com.swd.ljdw.device.mapper.core.CarRemindDao;
import com.swd.ljdw.device.mapper.core.CarRemindMsgDao;
import com.swd.ljdw.device.service.CarRemindMsgService;
import com.swd.ljdw.device.feign.UserMsgDigestService;
import com.swd.ljdw.device.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Service("carRemindMsgService")
public class CarRemindMsgServiceImpl implements CarRemindMsgService {
	@Autowired
	private CarRemindMsgDao carRemindMsgDao;
	@Autowired
	private CarRemindDao carRemindDao;
	@Autowired
	private UserMsgDigestService userMsgDigestService;

	@Override
	public Integer insert(CarRemindMsg carRemindMsg) {
		return carRemindMsgDao.insert(carRemindMsg);
	}

	@Override
	public Integer insertBatch(List<CarRemindMsg> carRemindMsgs) {
		return carRemindMsgDao.insertBatch(carRemindMsgs);
	}

	@Override
	public Integer getRemindMsgPageCount(Long fkId, Integer fkIdType, Boolean readFlag) {
		Map<String,Object> params = new HashMap<>();
		params.put("fkId", fkId);
		params.put("readFlag", readFlag);
		return carRemindMsgDao.getRemindMsgPageCount(params);
	}

	@Override
	public List<CarRemindMsg> getRemindMsgPage(Long fkId, Integer fkIdType, Integer rowCount, Integer pageNO, Boolean readFlag) {
		Map<String,Object> params = new HashMap<>(4);
		params.put("fkId", fkId);
		params.put("readFlag", readFlag);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		return carRemindMsgDao.getRemindMsgPage(params);
	}
	
	@SuppressWarnings("unused")
	private String getCarIdsByUserId(Long fkId) {
		List<Integer> carDBIds = carRemindDao.listCarIdsByUser(fkId);
		if(carDBIds==null||carDBIds.size()==0) {
			return "";
		}
		
		StringBuilder carIds = new StringBuilder();
		for(int i=0;i<carDBIds.size();i++) {
			if(i==(carDBIds.size()-1)) {
				carIds.append(carDBIds.get(i));
			}else {
				carIds.append(carDBIds.get(i)+",");
			}
		}
		return carIds.toString();
	}

	@Override
	public Integer updateReadByIdsBatch(List<String> ids, Long fkId, Integer fkIdType) {
		if(CollectionUtils.isEmpty(ids)) {
			return 0;
		}
		Map<String, Object> params = new HashMap<>();
		params.put("ids", ids);
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		return carRemindMsgDao.updateReadByIdsBatch(params);
	}

	@Override
	public Integer updateAllReadByUser(Long fkId, Integer fkIdType) {
		Map<String, Object> params = new HashMap<>();
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		return carRemindMsgDao.updateAllReadByUser(params);
	}

	@Override
	public Integer deleteByIdsBatch(String ids, Long fkId, Integer fkIdType) {
		if (StringUtil.isBlank(ids)) {
			return 0;
		}
		List<String> idList = Arrays.asList(ids.split(","));
		if(idList==null||idList.size()==0) {
			return 0;
		}

		Map<String, Object> params = new HashMap<>();
		params.put("ids", idList);
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		return carRemindMsgDao.deleteByIdsBatch(params);
	}

	@Override
	public Integer deleteAllByUser(Long fkId, Integer fkIdType, Boolean readFlag) {
		Map<String, Object> params = new HashMap<>();
		params.put("readFlag", readFlag);
		params.put("fkId", fkId);
		params.put("fkIdType", fkIdType);
		return carRemindMsgDao.deleteAllByUser(params);
	}

	@Override
	public void updateReadBatch(String ids, Long fkId, Integer fkIdType) {
		List<UserMsgDigestDto> msgDigestes = userMsgDigestService.listByDetailIds(ids, fkId, fkIdType);
		StringBuilder digestIds = new StringBuilder();
		for(int i=0;i<msgDigestes.size();i++) {
			if(i==msgDigestes.size()-1) {
				digestIds.append(msgDigestes.get(i).getDigestId());
				break;
			}
			digestIds.append(msgDigestes.get(i).getDigestId()+",");
		}
		Map<Integer,String> kindAndIds = new HashMap<>();
		kindAndIds.put(UserMsgDigestKindConstant.REMIND, ids);
		userMsgDigestService.updateReadBatch(digestIds.toString(), kindAndIds, fkId, fkIdType);
	}

	@Override
	public void updateReadAll(Long fkId, Integer fkIdType, Integer minorKind) {
		List<Integer> primaryKinds = new ArrayList<>();
		primaryKinds.add(UserMsgDigestKindConstant.REMIND);
		userMsgDigestService.updateReadAll(primaryKinds, fkId, fkIdType, minorKind);
	}

	@Override
	public void deleteBatch(String ids, Long fkId, Integer fkIdType) {
		List<UserMsgDigestDto> msgDigestes = userMsgDigestService.listByDetailIds(ids, fkId, fkIdType);
		StringBuilder digestIds = new StringBuilder();
		for(int i=0;i<msgDigestes.size();i++) {
			if(i==msgDigestes.size()-1) {
				digestIds.append(msgDigestes.get(i).getDigestId());
				break;
			}
			digestIds.append(msgDigestes.get(i).getDigestId()+",");
		}
		Map<Integer,String> kindAndIds = new HashMap<>();
		kindAndIds.put(UserMsgDigestKindConstant.REMIND, ids);
		userMsgDigestService.deleteBatch(digestIds.toString(), kindAndIds, fkId, fkIdType);
	}

	@Override
	public void deleteAll(Long fkId, Integer fkIdType, Boolean readFlag) {
		List<Integer> primaryKinds = new ArrayList<>();
		primaryKinds.add(UserMsgDigestKindConstant.REMIND);
		userMsgDigestService.deleteAll(primaryKinds, fkId, fkIdType, readFlag, null);
	}

	@Override
	public CarRemindMsg carRemindInfo(String detailId) {
		return carRemindMsgDao.selectCarRemindByMsg(detailId);
	}

}
