/**
 *
 */
package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.Userperfence;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**用户偏好设置
 *  @author gsb
 *
 * @date 2020年4月8日  
 */
public interface UserPerfenceDao {
    
	/**
	 * 插入数据
	 * @param perfence
	 */
	void insert(Userperfence perfence);
	
	/**
	 * 更新数据
	 * @param perfence
	 */
	void update(Map<String, Object>map);
	
	/**
	 * 删除
	 * @param map
	 */
	void del(Map<String, Object> map);
	
	/**
	 * 查询
	 * @param map
	 * @return
	 */
	Userperfence queryByUserIdAndPerfenId(Map<String, Object>map);

	void replace(Userperfence userperfence);
    
    List<Userperfence> getByUserId(@Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType);
}
