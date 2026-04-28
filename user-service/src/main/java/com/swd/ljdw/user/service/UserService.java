package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserEnterpriseSimpleDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.dto.mid.UserCount;
import com.swd.ljdw.user.entity.dto.req.SudoReqDto;
import com.swd.ljdw.user.entity.po.SaasUser;
import com.swd.ljdw.user.entity.pojo.FKPlatformInfo;
import com.swd.ljdw.user.entity.pojo.PlatformInfo;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.pojo.business.CarUserBusiness;
import com.swd.ljdw.user.entity.pojo.query.GroupAuthVo;
import com.swd.ljdw.user.entity.pojo.query.UserListReq;
import org.springframework.data.util.Pair;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 账户service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface UserService {  
	/**
	 * 添加
	 * @param user
	 */
	void insert(User user);
	
	/**
	 * 根据用户姓名查找
	 * @param userName
	 * @return
	 */
	User getByName(String userName);
	
	/**
	 * 根据用户id查询
	 * @param userId
	 * @return
	 */
	User getByUserId(Long userId);

	/**
	 * 根据用户id查询
	 * @param userId
	 * @return
	 */
	User getByEntId(Long userId);


	/**
	 * 查询特定用户
	 * @return
	 */
	Integer getSpecificUser(Long userId,String specificUserId);
	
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
//	void update(User user);

	/**
	 *
	 * @author: saiuna
	 * @Date: 2020/9/16  17:20
	 */
	void updateSelective(User user);
	
	/**
	 * 删除
	 * @param userId
	 */
	void del(Long userId, Long parentId);
	
	/**
	 * 修改密码
	 * @param userId
	 * @param password
	 */
	void updatePsw(Long userId,String password);
	
	/**
	 * 批量关闭专业开关
	 * @param userIds
	 */
	void updateMajorBatch(List<Long> userIds);
	
	/**
	 * 登录
	 * @param name
	 * @param password
	 * @param userAgent
	 * @return
	 */
	User login(String name, String password, Integer timeZoneSecond, String lang, String ip, String userAgent, String clientType);

	/**
	 * 获取token
	 * @param userId 		 用户id
	 * @param timeZoneSecond 时间
	 * @param lang           语言
	 * @param ip             ip
	 * @param userAgent      用户代理
	 * @return
	 */
	User getToken(Long userId, Integer timeZoneSecond, String lang, String ip, String userAgent);
	
	
	/**
	 * 根据父id查询总数
	 * @param parentId
	 * @return
	 */
	Integer queryByParentIdPageCount(Long parentId);
	
	/**
	 * 根据父id分页查询
	 * @param parentId
	 * @param rowCount
	 * @param pageNO
	 * @return
	 */
	List<User> queryByParentIdPage(Long parentId,Integer rowCount,Integer pageNO);
	
	/**
	 * 获取网页平台信息
	 * @param userId
	 * @return
	 */
//	PlatformInfo getWebPlatfromInfo(Long userId);
	
	/**
	 * 获取网页风控平台信息
	 * @param userId
	 * @return
	 */
//	FKPlatformInfo getWebFKPlatfromInfo(Integer userType,Long userId);
	
	/**
	 * 根据用户id批量查询
	 * @param userIds
	 * @return
	 */
	List<User> getByUserIdBatch(List<Long> userIds);
	
	
	/**
	 * 根据用户名或者登录名查询
	 * 
	 * @param condition
	 * @return
	 */
	List<User> queryByUserNameOrName(String condition);
	
	List<User> queryByUserName(String userName);
	
	List<User> queryByName(String name);
	
	/**
	 * 获取所有子代理商ID，包括自己
	 * @param userId
	 * @return
	 */
	List<Long> getAllChildId(Long entId);
	
	/**
	 * 根据用户名查询第一条数据
	 * @param name
	 * @return
	 */
	User queryTop1ByName(Long userId,String name);
	
	/**
	 * 划拨用户
	 * @param currentId
	 * @param userId
	 * @param targetUserId
	 */
	void tranUser(Long currentId,Long userId,Long targetUserId);
	
	/**
	 * 更新父id
	 * @param userId
	 * @param newParentId
	 */
	void updateParentId(Long userId,Long newParentId);
	
	/**
	 * 更新用户状态
	 * @param userId
	 */
	void updateuser(Long userId,Boolean isAvailable);
	/**
	 * 获取用户状态
	 * @param userId
	 * @return
	 */
	Integer getUserStatus(Long userId);

	/**
	 * 查询用户的所有菜单ID
	 * @param userId   用户id
	 * @param userType 用户类型
	 * @return Long
	 */
	List<Long> queryAllMenuId(Long userId, Integer userType);

    void save(User user);

	void checkPassword(User user, String password);
	/**
	 * 查询所有用户的编号
	 * @author: saiuna
	 * @Date: 2020/12/4  10:18
	 */
	List<Long> getAllUserId();

	List<User>  getAllUserWithRelationPid();

	/**
	 * 更新基础数据， timeZone and lang
	 *
	 * @param isCheckNormal  是否需要检测是否为普通用户
	 * @author: saiuna
	 * @Date: 2021/1/14  11:40
	 */
	void updateBaseInfo(User user, boolean isCheckNormal);

	/**
	 * 维护用
	 * @author: saiuna
	 * @Date: 2021/1/14  17:17
	 */
	void updateBaseInfo(User user);

	Integer getAllSubCount(TokenUser user);

	Integer getDirectSubCount(User user);

	Integer increaseCountThisMonth(User user);

	/**
	 * 获取指定的用户类型
	 * @author: saiuna
	 * @Date: 2021/1/21  16:19
	 */
	List<User>  getBaseUserByUserType(Integer userType);

	@Deprecated
	List<Long> getChildIdsByUserType(Integer userType, Long userId);

    void updateBaseSelective(User user);


    /**
     * 不用数据库递归的方式 获取所有的用户包括子集
	 * @param sub 是否包含自身
	 * @return 单车用户返回自身
     * @author: saiuna
     * @Date: 2021/1/25  16:46
     */
	List<Long> getChildIdByUser(User user, boolean sub);

	User getCacheByUserId(Long targetUserId);

	/**
	 * 获取用户列表-可含下级
	 * @author saiuna
	 * @Date: 2021/3/10  17:28
     * @return
	 */
//    JsonResult getList(UserListReq req, User user);


//    Integer getListCount(UserListReq req);

	List<User> getAllList(UserListReq req);


    /**
     * 获取直属的经销商 和普通admin的编号
     * @author saiuna
     * @Date: 2021/3/12  14:09
     */
	List<Long> getBusinessIdsByparentId(Long userId);

	/**
	 * 获取直属下级的编号
	 * @author saiuna
	 * @Date: 2021/3/12  14:50
	 */
	List<Long> getUserIdsByParentId(Long userId);

	/***
	 * 获取用户名及编号
	 * @param userIds
	 * @return
	 */
	List<User> getNameAndUserId(Collection userIds);

	List<User> getExportList(UserListReq req, User user);

	/***
	 * 业务报表，获取账号下所有设备的基本信息
	 * @param userId
	 * @return
	 */
	List<CarUserBusiness> gettAllCarInfoByUser(Long userId);

	/**
	 * 只执行一次，讲所有的用户填充fullCode
	 * @author saiuna
	 * @Date: 2021/5/7  16:52
	 */
	JsonResult handleParentLink();

	/**
	 * 全量修改父级链路
	 * @author saiuna
	 * @Date: 2021/5/10  9:24
	 */
	void updateParentLinkByFull(User user);

	/**
	 * 修改新父级链路
	 * @param user
	 */
	void updateNewIndexParentLink(User user);

	List<User> getAll();

	List<User> getByParentLink(Long userId);

	List<User> getSubByParentLink(Long userId);

	/**
	 * 通过新父级链路查询
	 */
	List<User> getByIndexParentLink(Long userId);

	/**
	 * @deprecated 服务拆分后，用户和设备的表需单独调用
	 */
	@Deprecated
    User getParentByCarId(Long carId);

	/***
	 * 根据用户名、账号搜索
	 * @param userId
	 * @param condition
	 * @param size
	 * @return
	 */
    List<User> queryByUserNameOrNameType(Long userId, String condition, Integer size);

	Boolean groupAuthCheck(GroupAuthVo authVo, User user);

	/**
	 * 判断是否为轨迹回放定制用户
	 */
	Boolean customUserCheck(User userToken);

	/**
	 * 检查是不是体验用户
	 * @param user
	 */
	void demoCheck(User user);

	/**
	 * 检查是不是体验用户
	 * @param user
	 */
	void demoCheckV2(TokenUser user);

	boolean demoCheckUser(User user);

	/**
	 * @deprecated 实际使用com.swd.ljdw.device.feign.UserService#checkOpenPoilPermission(com.swd.ljdw.device.entity.pojo.vo.UserVo)，故这里的方法废弃
	 * 检查是否拥有断开油电的权限
	 * */
	@Deprecated
	boolean checkOpenPoilPermission(User user);

	String getIndexParentLinkStr(Long entId);

//	/**
//	 * C端用户获取设备服务商信息
//	 * @param userId C端用户id
//	 * @return ToClientServiceUserVo
//	 */
//	List<ToClientServiceUserVo> getCarServiceUsers(Long userId);

    void updateUserTypeToServiceProvider(Long userId);

	/**
	 * 根据用户id查询所有上级用户id
	 * eq：.1.1636.1534.1223.1252. -> [1,1636,1534,1223,1252]
	 * @param userId	用户id
	 * @return	所有上级用户id
	 */
    List<Long> getParentIds(Long userId);

	/**
	 * 根据用户id查询所有上级用户id（有序，包含自己）
	 * eq：.1.1636.1534.1223.1252. -> [1252,1223,1534,1636,1]
	 * @param userId	用户id
	 * @return	所有上级用户id
	 */
	LinkedList<Long> getLinkedParentIdsWithOwn(Long userId);

	/**
	 * 根据用户id查询所有上级用户id（有序，不包含自己）
	 * eq：.1.1636.1534.1223.1252. -> [1223,1534,1636,1]
	 * @param userId	用户id
	 * @return	所有上级用户id
	 */
    LinkedList<Long> getLinkedParentIdsWithoutOwn(Long userId);

//	List<Car> getByCarIds(List<Long> carIds);

	/**
	 * 获取服务器时间
	 * @param clientTime 请求时间
	 * @return Map
	 */
	Map<String, Object> getServerTime(Long clientTime);

	/**
	 * 根据userId获取拼接名称 name + (userName)
	 * @param userId
	 * @return
	 */
	String getSpliceNameByUserId(Long userId);

	/**
	 * 获取未激活车辆数量
	 * @param userId 用户id
	 * @return Integer
	 */
	Integer getNotActiveCount(Long userId);

	/**
	 * 根据用户id查询所有下级用户id
	 * @param userIdList	父级用户id
	 * @return 所有下级用户id（含当前父级）
	 */
	List<Long> findChildIdsByUserIds(List<Long> userIdList);

	/**
	 * 获取当前最大的用户id
	 * @return	用户id
	 */
	Long findMaxUserId();

	/**
	 * 根据用户id获取
	 * @param userId 用户id
	 * @return Boolean
	 */
	Boolean supportControlOil(Long userId);

	Integer updateSubAlarm(User user);

	/**
	 * 检查是不是体验用户
	 * @param user
	 */
	Boolean checkDemo(User user);

	/**
	 * 原maintain#getList
	 */
	List<RemoteUserResDto> getListPage(Integer pageIndex, Integer pageSize);

	List<Long> getAdminAndBizUserIds(Integer pageIndex, Integer pageSize);

	List<Long> getByUserIdEnd(String userIdEnd);

	Boolean isSuperAdmin(Long employeeId);

    Boolean isAdmin(Long employeeId);

	/**
	 * 用户活跃度 数量  （包含下级，排除车辆用户）
	 * @return List<UserCount>
	 */
	List<UserCount>  findLivelyUserCountAll();

	List<UserCount>  findUserCountAll();


    SaasUser sudo(TokenUser tokenUser, SudoReqDto reqDto);

	Pair<Integer, Long> getResourceFkId(TokenUser user);

	Pair<Integer, Long> getResourceFkId(Integer userType, Long userId, Long entId);

    boolean checkDeviceAuth(TokenUser tokenUser, Long carId);
    boolean checkDeviceAuth(Long entId, Long carId);

	String getFkName(Integer fkIdType, Long fkId);


	/**
	 * 获取数据权限范围
	 * @param tokenUser token
	 * @param subFlag true:全部下级 false:直属下级
	 * @return DataPermissions
	 */
	DataPermissions getDataPermissions(TokenUser tokenUser, Boolean subFlag);
	DataPermissions getDataPermissions(Long entId, Boolean subFlag);

	Pair<Integer, Long> getConfigFkId(TokenUser tokenUser);

	boolean checkEntAuth(TokenUser user, Long entId);
	boolean checkEntAuth(Long entId, Long targetEntId);
	boolean checkDeviceAuth(TokenUser user, List<Long> carIds);

	String uploadAvatar(TokenUser user, MultipartFile file);

	void updateSubAlarm(Boolean subAlarm, TokenUser user);

    List<Long> getFkIdList(TokenUser tokenUser);

    Map<Long, String> getFkNameMap(Integer fkIdType, List<Long> fkIdList);
	
	List<Long> filterUserAuth(TokenUser user, List<Long> carIds);
    
    Boolean checkDeviceAuth(RemoteEnterprise enterprise, Long belongEntId);

	List<RemoteUserEnterpriseSimpleDto> getUserByAccounts (List<String> accounts,Integer queryMaxLevel);

	JsonResult<List<User>> queryByUserNameOrNamePageAndCount(Long entId, String condition, Integer rowCount, Integer pageNO);

	List<RemoteUserEnterpriseSimpleDto> getOrdinaryUserByAccounts (List<String> accounts, Integer queryMinLevel);

}