package com.swd.ljdw.multimedia.service.tree.Impl;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.TreeResponseCode;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.tree.TreeRestructionService;
//import com.zzc.treecache.pojo.inner.TreeResult;
//import com.zzc.treecache.server.ITreeForRedisServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service("TreeRestructionService")
public class TreeRestructionServiceImpl implements TreeRestructionService {

//	@Autowired(required = false)
//	private ITreeForRedisServer zzTreeServer;

	@Autowired
	private CarService carService;



	@Override
	public void groupAuthCheck(Long currentGroupId, Long targetGroupId) {

//		TreeResult treeResult = zzTreeServer.groupHitTest(currentGroupId, targetGroupId);
//
//		if(treeResult.code!=TreeResponseCode.TREE_OK){
//			if(treeResult.code==TreeResponseCode.TREE_NOT_RIGHT){
//				throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//			}else{
//				log.error("组操作权限判断,错误代码="+treeResult.code+",currentGroupId="+currentGroupId+",targetGroupId="+targetGroupId);
//				throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//			}
//		}

	}


	@Override
	public void nodeAuthCheck(Long currentGroupId, Long nodeId) {

//		CarDto car = carService.getCarDtoByCarId(nodeId);
//		Long userId = car.getUserId();
//
//		TreeResult treeResult = zzTreeServer.groupHitTest(currentGroupId, userId);
//
//		if(treeResult.code!=TreeResponseCode.TREE_OK){
//			if(treeResult.code==TreeResponseCode.TREE_NOT_RIGHT){
//				throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//			}else{
//				log.error("节点操作权限判断,错误代码="+treeResult.code+",currentGroupId="+currentGroupId+",nodeId="+nodeId);
//				throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//			}
//		}
	}


}
