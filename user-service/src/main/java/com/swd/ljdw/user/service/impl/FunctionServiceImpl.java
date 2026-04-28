/**
 * 
 */
package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.mapper.core.FunctionDao;
import com.swd.ljdw.user.entity.pojo.Function;
import com.swd.ljdw.user.service.FunctionService;
import com.swd.ljdw.user.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *  @author gsb
 *
 * @date 2020年6月5日  
 */
@Service("functionService")
public class FunctionServiceImpl implements FunctionService {
	
	@Autowired
	private FunctionDao functionDao;

	@Override
	public void addBatch(List<Function> functions) {
		
		 functionDao.addBatch(functions);
		
	}

	@Override
	public void del(Integer functionId) {
		
		functionDao.del(functionId);
	}

	@Override
	public List<Function> queryByFunctionIds(List<Integer> functionIds) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("functionIds", StringUtil.getListString(functionIds));
		
		return functionDao.queryByFunctionIds(params);
	}

	@Override
	public List<Integer> queryByParentId(Integer parentId) {
		
		Map<String, Object> params = new HashMap<String, Object>();
		params.put("parentId", parentId);
		return functionDao.queryByParentId(params);
	}

	@Override
	public String queryByFunctionId(Integer functionId) {
		
		return functionDao.queryByFunctionId(functionId);
	}

}
