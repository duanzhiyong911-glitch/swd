package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.TreeResponseCode;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.service.DeviceService;
import com.swd.ljdw.general.service.TreeService;
//import com.zzc.treecache.pojo.inner.TreeResult;
//import com.zzc.treecache.server.ITreeForRedisServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service("TreeRestructionService")
public class TreeServiceImpl implements TreeService {

//	@Autowired(required = false)
//	private ITreeForRedisServer zzTreeServer;
	@Autowired
	private DeviceService deviceService;

	//
	// @Override
	// public Long addGroup(Long parentId, Integer cnt) {
	//
	//
	// 	TreeResult treeResult = zzTreeServer.createGroup(parentId, cnt);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("添加组,错误代码="+treeResult.code+",parentId="+parentId+",cnt="+cnt);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// 	return treeResult.groupIds[0];
	// }
	//
	// @Override
	// public void delGroup(Long groupId) {
	//
	// 	TreeResult treeResult = zzTreeServer.deleteGroup(groupId);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("删除组,错误代码="+treeResult.code+",groupId="+groupId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// }
	//
	// @Override
	// public void moveGroup(Long groupId, Long newGroupId) {
	//
	//
	// 	TreeResult treeResult = zzTreeServer.moveGroup(groupId, newGroupId);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("划拨组,错误代码="+treeResult.code+",groupId="+groupId+",newGroupId="+newGroupId);
	// 		if (treeResult.code == TreeResponseCode.TRR_MOVE_CHILD) {
	// 			throw new BaseException(EErrorType.SUP_TRANS_SUB_ERROR);
	// 		}
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// }
	//
	// @Override
	// public List<Long> getGroupParentList(Long groupId) {
	//
	// 	TreeResult treeResult = zzTreeServer.getGroupParentList(groupId);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("获取组父节点id,错误代码="+treeResult.code+",groupId="+groupId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// 	//获取组id，将组id的父节点id加入到新的列表中
	// 	List<Long> groupIds=new ArrayList<Long>();
	// 	long[] parentIds=treeResult.groupIds;
	// 	if(parentIds.length>0){
	// 		for(long parentId:parentIds){
	// 			groupIds.add(parentId);
	// 		}
	// 	}
	//
	// 	return groupIds;
	// }
	//
	// @Override
	// public Group getGroupInfo(Long groupId) {
	//
    //     TreeResult treeResult = zzTreeServer.getGroupInfo(groupId);
	// 	Group groupp = treeResult.groupp;
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("获取组信息,错误代码="+treeResult.code+",groupId="+groupId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	// 	return groupp;
	// }
	//
	// @Override
	// public Group[] getChildGroup(Long groupId) {
	//
	// 	TreeResult treeResult = zzTreeServer.getGroupInfoEx(groupId, null);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("获取组下级信息,错误代码="+treeResult.code+",groupId="+groupId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// 	return treeResult.groups;
	// }

	@Override
	public void groupAuthCheck(Long currentGroupId, Long targetGroupId) {

//		TreeResult treeResult = zzTreeServer.groupHitTest(currentGroupId, targetGroupId);
//
//		if(treeResult.code!= TreeResponseCode.TREE_OK){
//			if(treeResult.code==TreeResponseCode.TREE_NOT_RIGHT){
//				throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//			}else{
//				log.error("组操作权限判断,错误代码="+treeResult.code+",currentGroupId="+currentGroupId+",targetGroupId="+targetGroupId);
//				throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
//			}
//		}

	}
	//
	// @Override
	// public Long addNode(Long parentId, Integer cnt) {
	//
	// 	TreeResult treeResult = zzTreeServer.createNode(parentId, cnt);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("添加节点,错误代码="+treeResult.code+",parentId="+parentId+",cnt="+cnt);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// 	return treeResult.nodeIds[0];
	// }
	//
	// @Override
	// public void delNode(Long nodeId) {
	//
	// 	TreeResult treeResult = zzTreeServer.deleteNode(nodeId);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("删除节点,错误代码="+treeResult.code+",nodeId="+nodeId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// }
	//
	// @Override
	// public void moveNode(Long nodeId, Long newGroupId) {
	//
	// 	TreeResult treeResult = zzTreeServer.moveNode(nodeId, newGroupId);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("划拨节点,错误代码="+treeResult.code+",nodeId="+nodeId+",newGroupId="+newGroupId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// }
	//
	// @Override
	// public List<Long> getNodeParentList(Long nodeId) {
	//
	//
	// 	TreeResult treeResult = zzTreeServer.getNodeParentList(nodeId);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("获取节点父节点id,错误代码="+treeResult.code+",nodeId="+nodeId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	// 	List<Long> groupIds=new ArrayList<Long>();
	// 	long[] parentIds=treeResult.groupIds;
	// 	if(parentIds.length>0){
	// 		for(long parentId:parentIds){
	// 			groupIds.add(parentId);
	// 		}
	// 	}
	//
	// 	return groupIds;
	// }

	@Override
	public void nodeAuthCheck(Long currentGroupId, Long nodeId) {

//		CarDto carDto = deviceService.getByCarId(nodeId);
//		Long userId = carDto.getUserId();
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
	//
	// @Override
	// public Boolean NodeAuthCheck(Long currentGroupId, Long nodeId) {
	//
	// 	TreeResult treeResult = zzTreeServer.nodeHitTest(currentGroupId, nodeId);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		if(treeResult.code==TreeResponseCode.TREE_NOT_RIGHT){
	// 			return Boolean.FALSE;
	// 		}else{
	// 			log.error("节点操作权限判断,错误代码="+treeResult.code+",currentGroupId="+currentGroupId+",nodeId="+nodeId);
	// 			return Boolean.FALSE;
	// 		}
	// 	}
	//
	// 	return Boolean.TRUE;
	// }
	//
	// @Override
	// public Node[] getChildNode(Long groupId) {
	//
	//
	// 	TreeResult treeResult = zzTreeServer.getGroupInfo(groupId);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("获取组信息,错误代码="+treeResult.code+",groupId="+groupId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// 	return treeResult.groupp.nodes;
	// }
	//
	// @Override
	// public Boolean GroupAuthCheck(Long currentGroupId, Long targetGroupId) {
	// 	Boolean succ=Boolean.TRUE;
	//
	// 	TreeResult treeResult = zzTreeServer.groupHitTest(currentGroupId, targetGroupId);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		if(treeResult.code==TreeResponseCode.TREE_NOT_RIGHT){
	// 			succ=Boolean.FALSE;
	// 		}else if (treeResult.code == TreeResponseCode.TRR_PARAM_INV) {
	// 			succ = Boolean.FALSE;
	// 		}
	// 	}
	//
	// 	return succ;
	// }
	//
	// @Override
	// public Integer getGroupAttr(Long groupId,int index,Boolean flag) {
	// 	long mask = TreeUtil.getIndexMask(index, flag);
	//
	//
	// 	TreeResult treeResult = zzTreeServer.getGroupInfoEx(groupId, new long[]{mask});
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("获取组扩展属性,错误代码="+treeResult.code+",groupId="+groupId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// 	return treeResult.groupp.totalNode;
	// }
	//
	// @Override
	// public void setCarGroup(Long carId, Integer carGroupId) {
	//
	// 	//设置默认值，汽车分组信息为0
	// 	if(carGroupId==null){
	// 		carGroupId=0;
	// 	}
	//
	// 	AttrMap attr=new AttrMap();
	// 	attr.put(0, carGroupId);
	//
	// 	TreeResult treeResult = zzTreeServer.setNodeAttrs(carId, attr);
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("设置车辆分组,错误代码="+treeResult.code+",carId="+carId+",carGroupId="+carGroupId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	// }
	//
	// @Override
	// public Map<Integer,CarGroupStat> statGroup(Long groupId) {
	// 	Map<Integer,CarGroupStat> carGroupStatMap=new HashMap<Integer,CarGroupStat>();
	//
	// 	long online = TreeUtil.getIndexMask(24, true);//在线
	// 	long offline = TreeUtil.getIndexMask(24, false);//离线
	// 	long active = TreeUtil.getIndexMask(1, true);//激活
	// 	long unactive = TreeUtil.getIndexMask(1, false);//未激活
	//
	// 	long[] onlineFilter = new long[]{active | online};
	// 	long[] offlineFilter = new long[]{active | offline};
	// 	long[] unactiveFilter = new long[]{unactive};
	//
	//
	// 	TreeResult treeResult = zzTreeServer.statGroup(groupId, new long[][]{onlineFilter, offlineFilter, unactiveFilter});
	//
	// 	if(treeResult.code!=TreeResponseCode.TREE_OK){
	// 		log.error("统计分组信息,错误代码="+treeResult.code+",groupId="+groupId);
	// 		throw new BaseException(EErrorType.SYSTEM_ERROR);
	// 	}
	//
	// 	Map<Integer,Integer>[] dataList=treeResult.maplist;
	//
	// 	/**在线数*/
	// 	Map<Integer,Integer> onLineMap=dataList[0];
	// 	for(Integer key:onLineMap.keySet()){
	// 		CarGroupStat carGroupStat=carGroupStatMap.get(key);
	// 		if(carGroupStat==null){
	// 			carGroupStat=new CarGroupStat();
	// 			carGroupStat.setCarGroupId(key);
	// 			carGroupStatMap.put(key, carGroupStat);
	// 		}
	// 		if(onLineMap.get(key)!=null){
	// 			carGroupStat.setOnlineCount(onLineMap.get(key));
	// 		}
	// 	}
	// 	/**离线数*/
	// 	Map<Integer,Integer> offLineMap=dataList[1];
	// 	for(Integer key:offLineMap.keySet()){
	// 		CarGroupStat carGroupStat=carGroupStatMap.get(key);
	// 		if(carGroupStat==null){
	// 			carGroupStat=new CarGroupStat();
	// 			carGroupStat.setCarGroupId(key);
	// 			carGroupStatMap.put(key, carGroupStat);
	// 		}
	// 		if(offLineMap.get(key)!=null){
	// 			carGroupStat.setOfflineCount(offLineMap.get(key));
	// 		}
	// 	}
	//
	// 	/**未激活数量*/
	// 	Map<Integer,Integer> notActiveMap=dataList[2];
	// 	for(Integer key:notActiveMap.keySet()){
	// 		CarGroupStat carGroupStat=carGroupStatMap.get(key);
	// 		if(carGroupStat==null){
	// 			carGroupStat=new CarGroupStat();
	// 			carGroupStat.setCarGroupId(key);
	// 			carGroupStatMap.put(key, carGroupStat);
	// 		}
	//
	// 		if(notActiveMap.get(key)!=null){
	// 			carGroupStat.setNotActiveCount(notActiveMap.get(key));
	// 		}
	// 	}
	//
	// 	/**统计总数*/
	// 	for(Integer key:carGroupStatMap.keySet()){
	// 		CarGroupStat carGroupStat=carGroupStatMap.get(key);
	// 		carGroupStat.setAllCount(carGroupStat.getOnlineCount()+carGroupStat.getOfflineCount()+carGroupStat.getNotActiveCount());
	// 	}
	//
	// 	return carGroupStatMap;
	// }
	//
	//
	//
	// @Override
	// public void setNodeAttr(Long nodeId, int mask, int value) {
	// 	zzTreeServer.setNodeAttr(nodeId,mask,value);
	//
	// }

}
