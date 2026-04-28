package com.swd.ljdw.location.service.tree;

//import com.zzc.treecache.pojo.inner.Group;
//import com.zzc.treecache.pojo.inner.Node;
//import com.zzc.treecache.pojo.inner.TreeResult;

import java.util.LinkedList;
import java.util.List;

/**
 * 树结构业务重构
 * @author Leon
 * 2017年9月7日 下午2:31:08
 */
public interface TreeRestructionService {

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
	Boolean NodeAuthCheck(Long currentGroupId,Long nodeId);

}
