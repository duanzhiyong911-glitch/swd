package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.dto.mid.UserCount;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.business.CarUserBusiness;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户dao
 * @author Leon
 * 2017年8月18日 上午10:18:25
 */
@Mapper
@Deprecated
public interface UserDao {
	/**
	 * 添加
	 * @param user
	 */
	void insert(User user);
	
	/**
	 * 根据用户姓名查找
	 * @param params
	 * @return
	 */
	User getByName(Map<String,Object> params);
	
	/**
	 * 根据用户id查询
	 * @param userId
	 * @return
	 */
	User getByUserId(Long userId);

	/**
	 * 查询特定用户
	 * @return
	 */
	Integer getSpecificUser(@Param("userId")Long userId,@Param("specificUserId")String specificUserId);
	
	/**
	 * 根据父id查询
	 * @param parentId
	 * @return
	 */
	List<User> getByParentId(Long parentId);
	
	/**
	 * 更新
	 * @param user
	 */
	void update(User user);

	/**
	 * 按需更新
	 * @param user
	 */
	void updateSelective(User user);

	/**
	 * 修改基本信息-不含禁用，userType等重要信息
	 * @author: saiuna
	 * @Date: 2021/1/22  10:21
	 */
	void updateBaseSelective(User user);

	Integer updateSubAlarm(User user);
	
	/**
	 * 删除
	 * @param userId
	 */
	void del(Long userId);
	
	/**
	 * 修改密码
	 * @param params
	 */
	void updatePsw(Map<String,Object> params);
	
	/**
	 * 批量关闭专业开关
	 * @param params
	 */
	void updateMajorBatch(Map<String,Object> params);
	
	/**
	 * 根据父id查询总数
	 * @param params
	 * @return
	 */
	Integer queryByParentIdPageCount(Map<String,Object> params);
	
	/**
	 * 根据父id分页查询
	 * @param params
	 * @return
	 */
	List<User> queryByParentIdPage(Map<String,Object> params);
	
	/**
	 * 根据用户id批量查询
	 * @param userIds userIds
	 * @return User
	 */
	List<User> getByUserIdBatch(@Param("userIds") List<Long> userIds);
	
	/**
	 * 根据用户名或者登录名查询
	 * @param params
	 * @return
	 */
	List<User> queryByUserNameOrName(Map<String,Object> params);

	/**
	 * 根据用户名或者登录名查询, 自定义大小
	 * @param params
	 * @return
	 */
	List<User> queryByUserNameOrNameWithSize(Map<String,Object> params);

	
	/**
	 * 根据用户名或者登录名查询，二选一
	 */
	List<User> queryByUserNameOrNameSeparate(Map<String,Object> params);
	
	/**
	 * 获取所有子代理商ID，包括自己
	 * @param parentLink
	 * @return
	 */
	List<Long> getAllChildId(@Param("parentLink") String parentLink);
	
	/**
	 * 根据用户名查询第一条数据
	 * @param params
	 * @return
	 */
	User queryTop1ByName(Map<String,Object> params);
	
	/**
	 * 更新父id
	 * @param params
	 */
	void updateParentId(Map<String,Object> params);
	
	/**
	 * 更新用户状态
	 * @param params
	 */
	void updateuser(Map<String, Object> params);
	/**
	 * 获取用户状态
	 * @param userId
	 * @return
	 */
	Boolean getUserStatus(Long userId);

	/**
	 * 获取用户的所有权限
	 * @return Map<String, Object>
	 */
    List<String> queryAllPerms(Map<String, Object> params);

	/**
	 * 查询用户的所有菜单ID
	 * @param userId   用户id
	 * @param userType 用户类型
	 * @return Long
	 */
	List<Long> queryAllMenuId(@Param("userId") Long userId, @Param("userType") Integer userType);


	/**
	 * 获取所有用户的编号
	 * @author: saiuna
	 * @Date: 2020/12/4  10:16
	 */
	List<Long> getAllUserId();

	List<User> getAllUserWithRelationPid();

	/**
	 * 更新基础信息
	 * @author: saiuna
	 * @Date: 2021/1/14  11:55
	 */
	void updateBaseInfo(User user);

    Integer getAllCount();

    Integer getAllCountInMonth(String firstDay);

    Integer getChildInMonth(@Param("parentLink") String parentLink, @Param("firstDay") String firstDay);

	Integer getAllChildCount(@Param("userId") Long userId);

	Integer getDirectSubCount(@Param("userId") Long userId);


	List<User> getBaseUserByUserType(@Param("userType") Integer userType);

	/**分页获取*/
    List<User> getList(Map<String, Object> map);

    /**获取所有 */
    List<User> getAllList(Map<String, Object> map);


    Integer getListCount(Map<String, Object> map);

    List<Long> getBusinessIdsByparentId(@Param("userId") Long userId);

	List<Long> getUserIdsByParentId(@Param("userId") Long userId);

	/***
	 * 获取用户名及编号
	 * @param map
	 * @return
	 */
	List<User> getNameAndUserId(Map<String, Object> map);

    List<User> getExportList(Map<String, Object> map);

    List<CarUserBusiness> gettAllCarInfoByUser(@Param("parentLink") String userId);
	/**
	 * 全量修改父级链路
	 *
	 * @author saiuna
	 * @Date: 2021/5/7  17:18
     * @param map
	 */
	void updateParentLinkByFull(User map);

	/**
	 * 修改新父级链路
	 * @param user
	 */
	void updateNewIndexParentLink(User user);

	/**
	 * 批量替换式更新： 子集更换上级-
	 * @author saiuna
	 * @Date: 2021/5/7  17:18
	 */
//	void updateParentLinkByReplace(Map<String, Object> map);

	List<User> getAll();

	List<User> getByParentLink(@Param("signUserId") String signUserId);

	List<User> getSubByParentLink(@Param("signUserId") String signUserId);

	/**
	 * 根据新父级链路查询
	 */
	List<User> getByIndexParentLink(@Param("signUserId") String signUserId);

    User getParentByCarId(@Param("carId") Long carId);

    User getByEmail(@Param("email") String email);

    String getIndexParentLinkStr(@Param("userId")Long userId);

//	/**
//	 * 获取C端用户绑定设备服务商信息
//	 * @param userId C端用户id
//	 * @return ToClientServiceUserVo
//	 */
//	List<ToClientServiceUserVo> getCarServiceUsers(@Param("userId") Long userId);

    void updateUserType(@Param("userId") Long userId,@Param("userType") int userType);

	/**
	 * 根据userId获取拼接名 name+(userName)
	 * @param userId
	 * @return
	 */
	String getSpliceNameByUserId(Long userId);

	/**
	 * 根据用户id查询所有下级用户id
	 * @param userIds	父级用户id
	 * @return	下级用户id（含当前的父级用户id）
	 */
	List<Long> queryChildIdsByUserIds(@Param("userIds") List<Long> userIds);

	/**
	 * 获取最大的用户id
	 * @return	用户id
	 */
	Long queryMaxUserId();

	List<Long> getAdminAndBizUserIds(Map<String, Object> map);

	List<Long> getByUserIdEnd(@Param("userIdEnd") String userIdEnd);

	/**
	 * 用户活跃度 数量  （包含下级，排除车辆用户）
	 * @param userIds
	 * @return
	 */
	List<UserCount>  findLivelyUserCountAll(@Param("userIds") List<Long> userIds);

	List<UserCount>  findUserCountAll();


	User getByEntId(Long userId);
}