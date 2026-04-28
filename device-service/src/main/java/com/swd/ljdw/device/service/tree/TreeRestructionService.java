package com.swd.ljdw.device.service.tree;

import com.swd.ljdw.device.entity.dto.CarGroupStatDto;
import com.swd.ljdw.device.entity.pojo.CarGroupStat;
//import com.zzc.treecache.pojo.inner.Group;
//import com.zzc.treecache.pojo.inner.Node;
import com.zzc.treecache.pojo.inner.Group;
import com.zzc.treecache.pojo.inner.Node;
import com.zzc.treecache.pojo.inner.TreeResult;
//import com.zzc.treecache.pojo.inner.Group;
//import com.zzc.treecache.pojo.inner.Node;
import com.zzc.treecache.pojo.inner.Group;
import com.zzc.treecache.pojo.inner.Node;
import com.zzc.treecache.pojo.inner.TreeResult;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 树结构业务重构
 * @author Leon
 * 2017年9月7日 下午2:31:08
 */
@Deprecated
public interface TreeRestructionService {
	
	/**
	 * 添加组
	 * @param groupId 组id
	 * @param parentIds 父id列表
	 * @param cnt 添加节点个数
	 * @return Long
	 */
	Long addGroup(Long groupId, LinkedList<Long> parentIds, Integer cnt);
	
	/**
	 * 删除组
	 * @param groupId
	 */
	void delGroup(Long groupId, Long parentId);
	
	/**
	 * 划拨组
	 * @param groupId
	 * @param newGroupId
	 */
	void moveGroup(Long groupId, Long newGroupId, LinkedList<Long> oldParentIds, LinkedList<Long> newParentIds);

	/**
	 * 获取组的所有父节点
	 * @param groupId
	 * @return
	 */
	@Deprecated
	List<Long> getGroupParentList(Long groupId);
	
	/**
	 * 获取子分组
	 * @param groupId
	 * @return
	 */
	Group[] getChildGroup(Long groupId);
	
	/**
	 * 获取子节点
	 * @param groupId
	 * @return
	 */
	Node[] getChildNode(Long groupId);
	
	
	/**
	 * 获取组信息
	 * @param groupId
	 */
	Group getGroupInfo(Long groupId);
	
	/**
	 * 获取组属性
	 * @param groupId
	 * @return
	 */
	Integer getGroupAttr(Long groupId,int index,Boolean flag);
	
	/**
	 * 检查组是否有操作权限
	 * @param currentGroupId
	 * @param targetGroupId
	 */
	void groupAuthCheck(Long currentGroupId,Long targetGroupId);
	
	/**
	 * 检查组是否有操作权限
	 * @param currentGroupId
	 * @param targetGroupId
	 * @return
	 */
	Boolean GroupAuthCheck(Long currentGroupId,Long targetGroupId);
	
	/**
	 * 添加节点
	 * @param parentId
	 * @param nodeId
	 * @param cnt
	 * @return
	 */
	Long addNode(Long parentId, Long nodeId, Integer cnt);
	
	/**
	 * 删除节点
	 * @param nodeId
	 */
	void delNode(Long nodeId, Long groupId, Integer machineType);
	
	/**
	 * 划拨节点
	 * @param nodeId
	 * @param oldGroupId
	 * @param newGroupId
	 * @param machineType
	 */
	void moveNode(Long nodeId, Long oldGroupId, Long newGroupId, Integer machineType);

	/**
	 * 获取节点的父id列表
	 * @param nodeId
	 * @return
	 */
	@Deprecated
	List<Long> getNodeParentList(Long nodeId);
	
	/**
	 * 检查对节点是否有操作权限
	 * @param currentGroupId
	 * @param nodeId
	 */
	void nodeAuthCheck(Long currentGroupId,Long nodeId);
	
	/**
	 * 检查对节点是否有操作权限
	 * @param currentGroupId
	 * @param nodeId
	 * @return
	 */
	@Deprecated
	Boolean NodeAuthCheck(Long currentGroupId,Long nodeId);
	
	/**
	 * @deprecated 服务拆分后tNodeAttrs数据表废弃，该方法也废弃
	 * 设置车辆归属分组,取消分组设置成0
	 * @param carId
	 * @param carGroupId
	 */
	@Deprecated
	void setCarGroup(Long carId,Integer carGroupId);
	
	/**
	 * 统计分组信息
	 * @param groupId
	 * @return
	 */
	Map<Integer, CarGroupStatDto> statGroup(Long groupId);

	void setNodeAttr(Long nodeId, int mask, int value);

	/**
	 * 设置节点属性
	 * @param nodeId
	 * @param mask
	 * @param value
	 * @return
	 * @see TreeResult
	 */
	TreeResult putNodeAttr(Long nodeId, int mask, int value);
	
}
