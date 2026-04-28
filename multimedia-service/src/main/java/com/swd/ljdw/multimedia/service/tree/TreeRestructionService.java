package com.swd.ljdw.multimedia.service.tree;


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
	 * 检查对节点是否有操作权限
	 * @param currentGroupId
	 * @param nodeId
	 */
	void nodeAuthCheck(Long currentGroupId,Long nodeId);
}
