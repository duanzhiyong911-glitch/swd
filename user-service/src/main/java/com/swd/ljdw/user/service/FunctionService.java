/**
 * 
 */
package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.Function;

import java.util.List;

/**
 *  @author gsb
 *
 * @date 2020年6月5日  
 */
public interface FunctionService {
	/**
	 * 批量插入
	 * @param functions
	 */
    void addBatch(List<Function> functions);
	/**
	 * 删除
	 * @param functionId
	 */
	void del(Integer functionId);
	/**
	 * 批量查询
	 * @param params
	 * @return
	 */
	 List<Function> queryByFunctionIds(List<Integer> functionIds);
	
	/**
	 * 根据父id查询
	 * @param parentId
	 * @return
	 */
    List<Integer> queryByParentId(Integer parentId);
    /**
          * 根据functinId查询接口名
     * @param functionId
     * @return
     */
    String queryByFunctionId(Integer functionId);
   

}
