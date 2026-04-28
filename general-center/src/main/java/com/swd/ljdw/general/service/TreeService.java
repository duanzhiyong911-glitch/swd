package com.swd.ljdw.general.service;

/**
 * 树结构业务重构
 * @author Leon
 * 2017年9月7日 下午2:31:08
 */
public interface TreeService {
	//
	// /**
	//  * 添加组
	//  * @param parentId
	//  * @param cnt
	//  * @return
	//  */
	// Long addGroup(Long parentId,Integer cnt);
	//
	// /**
	//  * 删除组
	//  * @param groupId
	//  */
	// void delGroup(Long groupId);
	//
	// /**
	//  * 划拨组
	//  * @param groupId
	//  * @param newGroupId
	//  */
	// void moveGroup(Long groupId, Long newGroupId);
	//
	// /**
	//  * 获取组的所有父节点
	//  * @param groupId
	//  * @return
	//  */
	// List<Long> getGroupParentList(Long groupId);
	//
	// /**
	//  * 获取子分组
	//  * @param groupId
	//  * @return
	//  */
	// Group[] getChildGroup(Long groupId);
	//
	// /**
	//  * 获取子节点
	//  * @param groupId
	//  * @return
	//  */
	// Node[] getChildNode(Long groupId);
	//
	//
	// /**
	//  * 获取组信息
	//  * @param groupId
	//  */
	// Group getGroupInfo(Long groupId);
	//
	// /**
	//  * 获取组属性
	//  * @param groupId
	//  * @return
	//  */
	// Integer getGroupAttr(Long groupId,int index,Boolean flag);
	
	/**
	 * 检查组是否有操作权限
	 * @param currentGroupId
	 * @param targetGroupId
	 */
	void groupAuthCheck(Long currentGroupId,Long targetGroupId);
	//
	// /**
	//  * 检查组是否有操作权限
	//  * @param currentGroupId
	//  * @param targetGroupId
	//  * @return
	//  */
	// Boolean GroupAuthCheck(Long currentGroupId,Long targetGroupId);
	//
	// /**
	//  * 添加节点
	//  * @param parentId
	//  * @param cnt
	//  * @return
	//  */
	// Long addNode(Long parentId,Integer cnt);
	//
	// /**
	//  * 删除节点
	//  * @param nodeId
	//  */
	// void delNode(Long nodeId);
	//
	// /**
	//  * 划拨节点
	//  * @param nodeId
	//  * @param newGroupId
	//  */
	// void moveNode(Long nodeId, Long newGroupId);
	//
	// /**
	//  * 获取节点的父id列表
	//  * @param nodeId
	//  * @return
	//  */
	// List<Long> getNodeParentList(Long nodeId);
	
	/**
	 * 检查对节点是否有操作权限
	 * @param currentGroupId
	 * @param nodeId
	 */
	void nodeAuthCheck(Long currentGroupId,Long nodeId);
	//
	// /**
	//  * 检查对节点是否有操作权限
	//  * @param currentGroupId
	//  * @param nodeId
	//  * @return
	//  */
	// Boolean NodeAuthCheck(Long currentGroupId,Long nodeId);
	//
	// /**
	//  * 设置车辆归属分组,取消分组设置成0
	//  * @param carId
	//  * @param carGroupId
	//  */
	// void setCarGroup(Long carId,Integer carGroupId);
	//
	// /**
	//  * 统计分组信息
	//  * @param groupId
	//  * @return
	//  */
	// Map<Integer,CarGroupStat> statGroup(Long groupId);
	//
	// void setNodeAttr(Long nodeId, int mask, int value);
	
}
