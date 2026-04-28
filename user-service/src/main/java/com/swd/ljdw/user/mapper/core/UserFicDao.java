package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.UserFic;

import java.util.List;
import java.util.Map;

/**
 * 虚拟账号dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
public interface UserFicDao {
	/**
	 * 添加
	 * @param userFic
	 */
	void insert(UserFic userFic);
	
	/**
	 * 更新
	 * @param userFic
	 */
	void update(UserFic userFic);
	
	/**
	 * 删除
	 * @param userFicId
	 */
	void del(Integer userFicId);
	
	/**
	 * 根据名称查询
	 * @param name
	 * @return
	 */
	UserFic getByName(String name);
	
	/**
	 * 根据虚拟账户id查询
	 * @param userFicId
	 * @return
	 */
	UserFic getByUserFicId(Integer userFicId);
	
	/**
	 * 查询总数
	 * @param params
	 * @return
	 */
	Integer queryPageCount(Map<String,Object> params);
	
	/**
	 * 查询分页数据
	 * @param params
	 * @return
	 */
	List<UserFic> queryPage(Map<String,Object> params);

    Integer getListCount(Map<String, Object> map);

	List<UserFic> getList(Map<String, Object> map);

	/**
	 * 按需更新
	 * @param userFic
	 */
    void updateSelective(UserFic userFic);
}