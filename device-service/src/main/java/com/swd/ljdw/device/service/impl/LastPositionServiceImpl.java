package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.pojo.device.RemoteLastPosReqDto;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.device.entity.po.LastPos;
import com.swd.ljdw.device.entity.pojo.LatLng;
import com.swd.ljdw.device.mapper.core.LastPositionDao;
import com.swd.ljdw.device.service.LastPositionService;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service("lastPositionService")  
public class LastPositionServiceImpl implements LastPositionService {
	@Autowired 
    private LastPositionDao lastPositionDao;

	@Autowired
	private ThreadPoolTaskExecutor insertLastPosBatchThreadPool;


	@Override
	public Integer getByImeisAndTimePageCount(List<String> imeis, String startTime, String endTime) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("imeis", StringUtil.getArrayListString(imeis));
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		
		return lastPositionDao.getByImeisAndTimePageCount(params);
	}
	@Override
	public List<LastPos> getByImeisAndTimePage(List<String> imeis, String startTime, String endTime, Integer rowCount, Integer pageNO) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("imeis", StringUtil.getArrayListString(imeis));
		params.put("startTime", startTime);
		params.put("endTime", endTime);
		params.put("rowCount", rowCount);
		params.put("rowIndex", rowCount*(pageNO-1));
		
		return lastPositionDao.getByImeisAndTimePage(params);
	}
	@Override
	public List<LastPos> getByImeis(List<String> imeis) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("imeis", StringUtil.getArrayListString(imeis));
		return lastPositionDao.getByImeis(params);
	}
	@Override
	public LastPos getByImei(String imei){
		return lastPositionDao.getByImei(imei);
	}
	@Override
	public void deleteByImei(String imei) {
		lastPositionDao.deleteByImei(imei);
	}

	@Override
	public void offlineUpdate(String imei, String dataDt) {
		Map<String,Object> params=new HashMap<String,Object>();
		params.put("imei", imei);
		params.put("dataDt", dataDt);
		lastPositionDao.offlineUpdate(params);
	}

	@Override
	public void modify(LastPos lastPos) {
		Integer updateCount = lastPositionDao.onlineUpdate(lastPos);
		if(updateCount==0) {
			lastPositionDao.insert(lastPos);
		}
	}

	@Override
	public void insertBatch(HashMap<String, PositionDto> positionHashMap) {
		if (positionHashMap == null || positionHashMap.isEmpty()) {
			return;
		}

		// Step 0: 数据分片
		List<PositionDto> positions = new ArrayList<>(positionHashMap.values());
		int batchSize = 500; // 批次大小
		List<List<PositionDto>> partitionedPositions = partition(positions, batchSize);

		// Step 1: 并发处理每个分片（异步执行）
		for (List<PositionDto> partition : partitionedPositions) {
			insertLastPosBatchThreadPool.submit(() -> processPartition(partition));
		}
	}

	private void processPartition(List<PositionDto> partition) {
		// Step 1: 获取所有 imei 列表
		List<String> imeis = partition.stream()
				.map(PositionDto::getImei)
				.distinct()
				.collect(Collectors.toList());

		// Step 2: 批量查询已有记录
		List<LastPos> existingList = lastPositionDao.listByImeis(imeis);

		Map<String, LastPos> existingMap = existingList.stream()
				.collect(Collectors.toMap(LastPos::getImei, v -> v));

		List<LastPos> toInsert = new ArrayList<>();
		List<LastPos> toUpdate = new ArrayList<>();

		for (PositionDto dto : partition) {
			LastPos entity = cn.hutool.core.bean.BeanUtil.copyProperties(dto, LastPos.class);
			LastPos existing = existingMap.get(dto.getImei());

			if (existing == null) {
				toInsert.add(entity);
			} else {
				toUpdate.add(entity);
			}
		}

		// Step 3: 批量插入与更新
		if (!toInsert.isEmpty()) {
			lastPositionDao.batchInsertLastPos(toInsert);
		}
		if (!toUpdate.isEmpty()) {
			lastPositionDao.batchUpdateLastPos(toUpdate);
		}
	}

	private List<List<PositionDto>> partition(List<PositionDto> positions, int batchSize) {
		List<List<PositionDto>> partitions = new ArrayList<>();
		for (int i = 0; i < positions.size(); i += batchSize) {
			int end = Math.min(i + batchSize, positions.size());
			partitions.add(positions.subList(i, end));
		}
		return partitions;
	}

		@Override
	public List<LatLng> getLasPosByUser(Long objectId, Integer objectType) {
		return lastPositionDao.getLasPosByUser(objectId, objectType);
	}

	@Override
	public List<String> getOnlinePage() {
		return lastPositionDao.getOnlinePage();
	}

	@Override
	public void updateStopDt(RemoteLastPosReqDto reqDto) {
		lastPositionDao.updateStopDt(BeanUtil.copyToEntity(reqDto, LastPos.class));
	}

    @Override
    public void delByImeiList(List<String> imeiList) {
        lastPositionDao.delByImeiList(imeiList);
    }
	
	@Override
	@Transactional
	public void onlineUpdate(Set<Map.Entry<String, String>> entries) {
		lastPositionDao.clearTempTable();
		
		// 1. 创建临时表
		lastPositionDao.createTempTable();
		
		// 2. 插入数据到临时表
		this.insertTempTableBatch(entries);
		
		// 3. 使用临时表批量更新目标表
		lastPositionDao.updateFromTempTable();
	}

	@Override
	public void delByImeiStr(String imeiStr) {
		lastPositionDao.delByImeiStr(imeiStr);
	}

	@Override
	public int countDeviceByRange (String start, String end) {

		return lastPositionDao.countDeviceByRange(start, end);
	}

	@Override
	public List<String> queryImeiListByTimePage (String start, String end, int offset, int size) {

		return lastPositionDao.queryImeiListByTimePage(start, end, offset, size);
	}

	@Override
	public List<String> getHasLastPositionImeiList(List<String> imeiList, String startTime, String endTime) {
		if (imeiList == null || imeiList.isEmpty()) {
			return Collections.emptyList();
		}
		return lastPositionDao.getHasPositionImeiList(imeiList, startTime, endTime);
	}


	private void insertTempTableBatch(Set<Map.Entry<String, String>> entries) {
		// 分批插入数据
		int batchSize = 5000;
		List<LastPos> lastPosList = entries.stream().map(entry -> {
			LastPos lastPos = new LastPos();
			lastPos.setImei(entry.getKey().replaceAll("ter.", ""));
			lastPos.setOnline(Integer.parseInt(entry.getValue()));
			return lastPos;
		}).collect(Collectors.toList());
		for (int i = 0; i < entries.size(); i += batchSize) {
			int end = Math.min(i + batchSize, entries.size());
			List<LastPos> batch = lastPosList.subList(i, end);
			lastPositionDao.insertTempData(batch);
		}
	}
}  