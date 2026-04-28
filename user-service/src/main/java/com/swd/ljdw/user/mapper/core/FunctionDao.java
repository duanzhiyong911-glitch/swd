/**
 * 
 */
package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.Function;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**权限表
 *  @author gsb
 *
 * @date 2020年6月5日  
 */
public interface FunctionDao {

	
	void addBatch(@Param("list") List<Function> functions);
	
	void del(Integer functionId);
	
	List<Function> queryByFunctionIds(Map<String, Object>params); 
	
	List<Integer> queryByParentId(Map<String, Object>params);
	
	String queryByFunctionId(Integer functionId);
}
