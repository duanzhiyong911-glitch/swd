package com.swd.ljdw.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserEnterpriseSimpleDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.JwtUtil;
import com.swd.ljdw.user.config.SnowFlakeComponent;
import com.swd.ljdw.user.constant.EntAuthConfigItemConstant;
import com.swd.ljdw.user.constant.EntStatus;
import com.swd.ljdw.user.constant.EnterpriseConstant;
import com.swd.ljdw.user.constant.StatisticalAccountConstants;
import com.swd.ljdw.user.convertor.UserConvertor;
import com.swd.ljdw.user.entity.dto.mid.*;
import com.swd.ljdw.user.entity.dto.req.SudoReqDto;
import com.swd.ljdw.user.entity.dto.res.EntAuthConfigResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.user.entity.po.Department;
import com.swd.ljdw.user.entity.po.Employee;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.po.SaasUser;
import com.swd.ljdw.user.entity.pojo.*;
import com.swd.ljdw.user.entity.pojo.business.CarUserBusiness;
import com.swd.ljdw.user.entity.pojo.business.UserTree;
import com.swd.ljdw.user.entity.pojo.cocr.CustomizeUserCarBoundVO;
import com.swd.ljdw.user.entity.pojo.query.GroupAuthVo;
import com.swd.ljdw.user.entity.pojo.query.UserListReq;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.mapper.core.DepartmentEmployeeDao;
import com.swd.ljdw.user.mapper.core.EmployeeDao;
import com.swd.ljdw.user.mapper.core.LoginLogDao;
import com.swd.ljdw.user.mapper.core.UserDao;
import com.swd.ljdw.user.oss.AliOSSUtil;
import com.swd.ljdw.user.service.*;
import com.swd.ljdw.user.service.cocr.CustomizeUserCarBoundService;
import com.swd.ljdw.user.service.mq.MQProducer;
import com.swd.ljdw.user.service.tree.TreeRestructionService;
import com.swd.ljdw.user.util.*;
import com.swd.ljdw.user.util.validator.ValidatorUtils;
//import com.zzc.treecache.pojo.inner.Group;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service("userService")
@RefreshScope
public class UserServiceImpl implements UserService {
    @Autowired
    private UserDao userDao;
    @Autowired
    private TokenService tokenService;
    @Autowired
    @Lazy
    private CarService carService;
    @Autowired
    private TreeRestructionService treeService;
    @Autowired
    private CarAlarmService carAlarmService;
    @Autowired
    private UserImageService userImageService;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private UserMsgPushRuleService userMsgPushRuleService;
    @Autowired
    private GeoKeyUserService geoKeyUserService;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private EntAuthConfigService entAuthConfigService;

    @Autowired
    private RedissonUtils redissonUtils;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private UserRoleService userRoleService;
    @Autowired
    private EmployeeDao employeeDao;
    @Autowired
    private CustomizeUserCarBoundService customizeUserCarBoundService;

    @Value("${export.queryHistory.ids:#{null}}")
    private String queryHistoryIds;
    @Value("${export.queryHistory.parentIds:#{null}}")
    private String queryHistoryParentIds;
    @Value("${demo.userId:1425}")
    private Long demoUserId;

    @Value("${open.poil.userId:#{null}}")
    private String poilUserId;

    @Value("${open.poil.hasChilds:false}")
    private boolean hasPoilChilds;
    @Autowired
    private ToClientUserService toClientUserService;

    @Autowired
    private LoginLogDao loginLogDao;
    @Autowired
    DepartmentEmployeeDao departmentEmployeeDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(User user) {
        Long parentId = user.getParentId();
        User parent = this.getByUserId(parentId);
        if (parent == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        //普通用户下不能创建汽车金融用户和经销商
        if (UserConstant.ACCOUNT_USER.equals(parent.getUserType()) &&
                (UserConstant.ACCOUNT_AGENT.equals(user.getUserType()) || UserConstant.ACCOUNT_CAR_FINANCE.equals(user.getUserType()))) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        // 汽车金融用户不能创建普通用户和经销商
        if (UserConstant.ACCOUNT_CAR_FINANCE.equals(parent.getUserType()) &&
                (UserConstant.ACCOUNT_USER.equals(user.getUserType()) || UserConstant.ACCOUNT_AGENT.equals(user.getUserType()))) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }

        if (StringUtil.isNotBlank(user.getEmail())) {
            if (!ValidatorUtils.isEmail(user.getEmail().trim())) {
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
            //是否已经存在
            User emailUser = userDao.getByEmail(user.getEmail().trim());
            if (emailUser != null) {
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            }
        }

        //上次不能做转移操作
        lockUser(RedisConstant.REDIS_USER_LOCK + parentId, "addUser", 5);
//		Boolean lock = redisService.setIfAbsent(RedisConstant.REDIS_USER_LOCK + user.getParentId(), "addUser", 5, TimeUnit.SECONDS);
//		if (!lock) {
//			throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
//		}


        // 服务拆分后userId替换成雪花id
        Long userId = IdUtil.getSnowflakeNextId();

        user.setUserId(userId);
        //拼接链路 此时父节点应该上锁(概率低到可无视)
        user.setParentLink("." + userId + parent.getParentLink());
        // 新父级链路
        user.setIndexParentLink(parent.getIndexParentLink() + userId + ".");

        // 添加用户分布式锁
        String addUserLock = RedisConstant.USER_LOCK_ADD + userId;
        Boolean lockFlag = redissonUtils.tryLockWithDog(addUserLock);
        if (!lockFlag) {
            return;
        }
        try {
            user.setUserName(user.getUserName().trim());
            user.setName(user.getName().trim());
            String nowTime = DateTimeUtil.getNowTime();
            user.setJoinTime(nowTime);
            user.setUpdateTime(nowTime);
            userDao.insert(user);

            // 添加新增用户缓存
            LinkedList<Long> parentIds = getLinkedParentIdsWithOwn(parentId);
            treeService.addGroup(userId, parentIds, 1);

            //新增过期用户树
            TreeExpireUser treeExpireUser = new TreeExpireUser();
            treeExpireUser.setUserId(user.getUserId());
            treeExpireUser.setParentId(user.getParentId());
            treeExpireUser.setUserType(user.getUserType());
            treeExpireUser.setHasChild(false);
            treeExpireUser.setName(user.getName());
            redisService.set(RedisConstant.REDIS_PAST_DUE, user.getUserId().toString(), JSON.toJSONString(treeExpireUser));

            //汽车金融用户默认设置用户消息推送开关
            if (UserConstant.ACCOUNT_CAR_FINANCE.equals(user.getUserType())) {
                this.defaultAlarmSwitch(user);
            }
        } catch (Exception e) {
            /**回滚*/
            treeService.delGroup(userId, parentId);

            log.warn("添加用户userId=" + userId + ",失败，回滚");
            log.warn(e.getMessage());
        } finally {
            redisService.del(RedisConstant.REDIS_USER_LOCK + user.getParentId());
            redissonUtils.unlock(addUserLock);
        }

    }

    @Override
    public User getByName(String userName) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userName", userName);

        return userDao.getByName(params);
    }

//	@Override
//	public void update(User user) {
//		userDao.update(user);
//	}

    @Override
    public void updateSelective(User user) {
        user.setUpdateTime(DateTimeUtil.getNowTime());

        if (StringUtil.isNotBlank(user.getEmail())) {
            //是否已经存在
            User emailUser = userDao.getByEmail(user.getEmail().trim());
            if (emailUser != null && !emailUser.getUserId().equals(user.getUserId())) {
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            } else if (!ValidatorUtils.isEmail(user.getEmail().trim())) {
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
        }

        if (StringUtil.isNotEmpty(user.getName())) {
            user.setName(user.getName().trim());
        }
        userDao.updateSelective(user);
    }

    @Override
    @Transactional
    public void del(Long userId, Long parentId) {
        userDao.del(userId);
        tokenService.clearTokenV1(RedisConstant.REDIS_TOKEN_USER, userId);
        /**删除树组id*/
        treeService.delGroup(userId, parentId);

        /**发送消息通知网关更新*/
        JSONObject jsonobject = new JSONObject();
        jsonobject.put("id", userId);
        sendMsgToGateway(MqMsgIdConstant.MQ_MSG_ID_USER_DEL, jsonobject);

    }

    @Override
    public User getByUserId(Long userId) {
        Employee employee = employeeDao.getByUserId(userId);
        if (employee != null) {
            User user = BeanUtil.copyToEntity(employee, User.class);
            user.setUserId(employee.getEmployeeId());
            user.setUserType(UserConstant.USER_TYPE_SAAS);
            return user;
        }
        return null;
    }

    @Override
    public User getByEntId(Long userId) {
        return userDao.getByEntId(userId);
    }

    @Override
    public Integer getSpecificUser(Long userId, String specificUserId) {
        if (StringUtil.isBlank(specificUserId)) {
            return null;
        }
        return userDao.getSpecificUser(userId, specificUserId);
    }

    @Override
    public void updatePsw(Long userId, String password) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userId", userId);
        params.put("password", MD5PasswordUtil.MD5(password));
        params.put("updateTime", DateTimeUtil.getNowTime());

        userDao.updatePsw(params);
    }

    @Override
    public User login(String name, String password, Integer timeZoneSecond, String lang, String ip, String userAgent, String clientType) {
        User user = null;

        /**判断是用户还是单车*/
        Boolean isImei = ImeiUtil.isImei(name);
        if (isImei) {
            CarDto carDto = carService.getByImei(name);
            if (carDto == null || !MD5PasswordUtil.MD5(password).equalsIgnoreCase(carDto.getPassword())) {
                throw new BaseException(DetailedErrorType.LOGIN_ERROR);
            }
            if (carDto.getImeiLoginFlag() != null && !carDto.getImeiLoginFlag()) {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }

            user = new User();
            user.setUserType(UserConstant.ACCOUNT_CAR);
            user.setUserId(carDto.getCarId());
            user.setParentId(carDto.getUserId());
            user.setUserName(carDto.getImei());
            user.setName(carDto.getMachineName());
            user.setPassword(carDto.getPassword());
        } else {
            /**普通账号*/
            user = getByName(name);

            /**如果不是普通账号判断是否是虚拟账号*/
            if (user == null) {
//                UserFic userFic = userFicService.getByName(name);
//                if (userFic != null) {
//                    if (userFic.getAvailable() != null && !userFic.getAvailable()) {
//                        throw new BaseException(DetailedErrorType.USER_DISABLE);
//                    }
//                    user = getByUserId(userFic.getUserId());
//                    if (user != null) {
//                        user.setUserFic(userFic);
//                        user.setPassword(userFic.getPassword());
//                    }
//                }
            } else {
                //update lang and timeZone
                user.setTimeZoneSecond(timeZoneSecond);
                user.setLang(lang);
                updateBaseInfo(user, false);
            }

            if (user == null) {
                throw new BaseException(DetailedErrorType.LOGIN_ERROR);
            }

            if (!MD5PasswordUtil.MD5(password).equalsIgnoreCase(user.getPassword())) {
                throw new BaseException(DetailedErrorType.LOGIN_ERROR);
            }

            //增加用户是否停用判断
            if (user.getAvailable() != null && !user.getAvailable()) {
                throw new BaseException(DetailedErrorType.USER_DISABLE);
            }
        }

        log.info("[" + name + "]登陆成功");

        /*设置时区毫秒数*/
        user.setTimeZoneSecond(timeZoneSecond);

        /*设置客户端语言*/
        user.setLang(lang);

        user.setClientType(clientType);
        /*生成token*/
//        String token = StringUtil.getUUID();
        // todo user-perms
        user.setPerms("/device-service/car/getCarGroupAndStatus");
        String jwtToken = JwtUtil.createJWT(JacksonUtils.getBeanToJson(user));
        user.setToken(jwtToken);
//        User userRedis = new User();
//        BeanUtils.copyProperties(user, userRedis);
//        /*放到内存中*/
//        tokenService.setUser(token, userRedis);

        return user;
    }

    @Override
    public User getToken(Long userId, Integer timeZoneSecond, String lang, String ip, String userAgent) {
        User user = this.getByUserId(userId);

        if (user == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        //增加用户是否停用判断
        if (user.getAvailable() != null && !user.getAvailable()) {
            throw new BaseException(DetailedErrorType.USER_DISABLE);
        }

        //设置时区毫秒数
        user.setTimeZoneSecond(timeZoneSecond);
        //设置客户端语言
        user.setLang(lang);
        //更新时区和语言
        updateBaseInfo(user, false);

        //生成token
        String token = StringUtil.getUUID();
        user.setToken(token);
        User userRedis = new User();
        BeanUtils.copyProperties(user, userRedis);
        //放到内存中
        tokenService.setUser(token, userRedis);

        return user;
    }


    @Override
    public List<User> getByParentId(Long parentId) {
        return userDao.getByParentId(parentId);
    }

    @Override
    public Integer queryByParentIdPageCount(Long parentId) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("parentId", parentId);

        return userDao.queryByParentIdPageCount(params);
    }

    @Override
    public List<User> queryByParentIdPage(Long parentId, Integer rowCount, Integer pageNO) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("parentId", parentId);
        params.put("rowCount", rowCount);
        params.put("rowIndex", rowCount * (pageNO - 1));

        return userDao.queryByParentIdPage(params);
    }

//    @Override
//    public PlatformInfo getWebPlatfromInfo(Long userId) {
//        PlatformInfo platformInfo = new PlatformInfo();
//
//        /**获取当前用户信息*/
//        User user = getByUserId(userId);
//        if (user == null) {
//            return platformInfo;
//        }
//
//        /**查询用户头像信息*/
//        UserImage userImage = userImageService.getByTypeAndId(user.getUserType(), user.getUserId());
//        if (userImage != null) {
//            user.setImageURL(userImage.getImageId());
//        }
//        platformInfo.setUser(user);
//
//        /**获取父代理商信息*/
//        if (!UserConstant.ACCOUNT_ADMIN.equals(user.getUserType())) {
//            User parentUser = getByUserId(user.getParentId());
//            if (parentUser != null) {
//                /**查询用户头像信息*/
//                UserImage pUserImage = userImageService.getByTypeAndId(parentUser.getUserType(), parentUser.getUserId());
//                if (pUserImage != null) {
//                    parentUser.setImageURL(pUserImage.getImageId());
//                }
//                platformInfo.setParentUser(parentUser);
//            }
//        }
//
//        /**获取总数和库存数量*/
//        Group group = treeService.getGroupInfo(userId);
//        platformInfo.setAllCount(group.totalNode);
//
//        platformInfo.setUnderCount(group.nodes.length);
//
//        /**获取过期数量*/
//        Integer expireCount = treeService.getGroupAttr(userId, 0, true);
//        platformInfo.setExpireCount(expireCount);
//
//        /**获取在线数量*/
//        platformInfo.setOnlineCount(treeService.getGroupAttr(userId, 24, true));
//
//        /**获取用户卡券信息*/
//        // UserPoint userPoint = userPointService.getByUserId(userId);
//        // if (userPoint != null) {
//        //     platformInfo.setLifeImportCount(userPoint.getLifeImportCount());
//        //     platformInfo.setCommonImportCount(userPoint.getCommonImportCount());
//        //     platformInfo.setYearCardCount(userPoint.getYearCardCount());
//        //     platformInfo.setLifeCardCount(userPoint.getLifeCardCount());
//        // } else {
//        //     platformInfo.setLifeImportCount(0);
//        //     platformInfo.setCommonImportCount(0);
//        //     platformInfo.setYearCardCount(0);
//        //     platformInfo.setLifeCardCount(0);
//        // }
//
//        Integer allSubuser = queryByParentIdPageCount(userId);
//        allSubuser = allSubuser == null ? 0 : allSubuser;
//        platformInfo.setAllSubuser(allSubuser);
//
//        return platformInfo;
//    }

//    @Override
//    public FKPlatformInfo getWebFKPlatfromInfo(Integer userType, Long userId) {
//        FKPlatformInfo fKPlatformInfo = new FKPlatformInfo();
//        fKPlatformInfo.setUserId(userId);
//
//        /**获取总数*/
//        Group group = treeService.getGroupInfo(userId);
//        Integer allCount = group.totalNode;
//        Integer onlineCount = treeService.getGroupAttr(userId, 24, true);
//        Integer offlineCount = allCount - onlineCount;
//        fKPlatformInfo.setOfflineCount(offlineCount);
//
//        /**告警分组统计数据*/
//        List<AlarmCountDto> alarmCounts = carAlarmService.staByAlarmType(userType, userId);
//        fKPlatformInfo.setAlarmCounts(alarmCounts);
//
//        return fKPlatformInfo;
//    }

    @Override
    public List<User> getByUserIdBatch(List<Long> userIds) {
        if(CollUtil.isEmpty(userIds)){
            return Collections.emptyList();
        }
        return userDao.getByUserIdBatch(userIds);
    }

    @Override
    public List<User> queryByUserNameOrName(String condition) {
        Map<String, Object> params = new HashMap<>();
        params.put("condition", condition);
        return userDao.queryByUserNameOrName(params);
    }

    @Override
    public List<User> queryByUserName(String userName) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userName", userName);
        return userDao.queryByUserNameOrNameSeparate(params);
    }

    @Override
    public List<User> queryByName(String name) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("name", name);
        return userDao.queryByUserNameOrNameSeparate(params);
    }

    @Override
    public List<Long> getAllChildId(Long entId) {
        return enterpriseService.getAllChildId(entId);
    }

    @Override
    public User queryTop1ByName(Long userId, String name) {
        List<Long> userIds = new ArrayList<Long>();
        userIds.addAll(getAllChildId(userId));

        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("name", name);

        return userDao.queryTop1ByName(params);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void tranUser(Long currentId, Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            return;
        }
        /**权限判断*/
        treeService.groupAuthCheck(currentId, userId);
        treeService.groupAuthCheck(currentId, targetUserId);

        User user = getByUserId(userId);
        if (user == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        User newParent = getByUserId(targetUserId);
        if (newParent == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        /**产品说普经销商可以将普通用户转移给普通用户，故注释了*/
//		if (newParent.getUserType().equals(UserConstant.ACCOUNT_USER)) {
//			throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
//		}
        /**C端服务商不能被转移*/
        if (Objects.equals(user.getUserType(), UserConstant.ACCOUNT_CLIENT)) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }

        /**无法将经销商用户转移给普通用户或汽车金融用户*/
        if (user.getUserType().equals(UserConstant.ACCOUNT_AGENT) &&
                (newParent.getUserType().equals(UserConstant.ACCOUNT_USER) || newParent.getUserType().equals(UserConstant.ACCOUNT_CAR_FINANCE))) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        /**普通用户不能转移给汽车金融用户*/
        if (user.getUserType().equals(UserConstant.ACCOUNT_USER) && newParent.getUserType().equals(UserConstant.ACCOUNT_CAR_FINANCE)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        /**汽车金融用户不能转移给普通用户*/
        if (user.getUserType().equals(UserConstant.ACCOUNT_CAR_FINANCE) && newParent.getUserType().equals(UserConstant.ACCOUNT_USER)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        //上级不能转移给下级
        String parentLink = "." + userId + ".";
        if (newParent.getParentLink().contains(parentLink)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }

        //分布式锁
        String leftKey = RedisConstant.REDIS_USER_LOCK + userId;
        String rightKey = RedisConstant.REDIS_USER_LOCK + targetUserId;

        if (userId > targetUserId) {
            leftKey = rightKey;
            rightKey = RedisConstant.REDIS_USER_LOCK + userId;
        }

        boolean leftLock = redisService.setAndLockIfAbsent(leftKey, "tranUser", 8, TimeUnit.SECONDS);
        if (!leftLock) {
            log.info("转移用户为获取到锁---{}", leftLock);
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
        boolean rightLock = redisService.setAndLockIfAbsent(rightKey, "tranUser", 6, TimeUnit.SECONDS);
        //需要同时获取到锁
        if (!rightLock) {
            //需要释放第一个锁
            redisService.del(leftKey);
            log.info("转移用户为获取到锁---{}", rightKey);
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
        try {
            // 树组件新旧父id列表
            LinkedList<Long> oldParentIds = getLinkedParentIdsWithoutOwn(userId);
            LinkedList<Long> newParentIds = getLinkedParentIdsWithoutOwn(newParent.getUserId());

            /**更新数据库记录*/
            updateParentId(userId, newParent.getUserId());

            user.setParentLink("." + user.getUserId() + newParent.getParentLink());
            this.updateParentLinkByFull(user);
            updateSubUserOfParentLink(userId, newParent.getParentLink());

            /**新父级链路*/
            updateSubUserNewIndexParentLink(userId, newParent.getIndexParentLink());
            user.setIndexParentLink(newParent.getIndexParentLink() + user.getUserId() + ".");
            updateNewIndexParentLink(user);

            /**更新树服务器数据*/
            treeService.moveGroup(userId, targetUserId, oldParentIds, newParentIds);
            /**发送消息通知网关更新*/
            JSONObject jsonobject = new JSONObject();
            jsonobject.put("id", currentId);
            jsonobject.put("oldPid", user.getParentId());
            jsonobject.put("newPid", targetUserId);
            sendMsgToGateway(MqMsgIdConstant.MQ_MSG_ID_USER_TRAN, jsonobject);
        } catch (Exception e) {
            log.error("用户转移异常", e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        } finally {
            if (leftLock) {
                redisService.del(leftKey);
            }
            if (rightLock) {
                redisService.del(rightKey);
            }
        }
    }

    private void lockUser(String key, String value, int seconds) {
        boolean leftLock = redisService.setAndLockIfAbsent(key, value, seconds, TimeUnit.SECONDS);
        if (!leftLock) {
            throw new BaseException(DetailedErrorType.FREQUENT_OPERATIONS);
        }
    }

    private void updateSubUserOfParentLink(Long userId, String newParentLink) {
        //TODO 更新用户所有下级的父级链路
        List<User> users = this.getByParentLink(userId);
        if (CollUtil.isEmpty(users) || (users.size() == 1 && users.get(0).getUserId().equals(userId))) {
            return;
        }
        if (newParentLink.startsWith(".")) {
            newParentLink = newParentLink.replaceFirst(".", "");
        }

        //2. 找出用户的所有上级，组合成parentLink后更新字段
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                continue;
            }
            String parentLink = getParentLink(user, users) + newParentLink;
            user.setParentLink(parentLink);
            this.updateParentLinkByFull(user);
        }
    }

    /**
     * 更新所有下级用户新的父级链路
     */
    private void updateSubUserNewIndexParentLink(Long userId, String indexParentLink) {
        List<User> users = getByIndexParentLink(userId);
        if (CollUtil.isEmpty(users) || (users.size() == 1 && users.get(0).getUserId().equals(userId))) {
            return;
        }
        for (User user : users) {
            if (user.getUserId().equals(userId)) {
                continue;
            }
            String parentLink = indexParentLink + getIndexParentLink(user, users);
            user.setIndexParentLink(parentLink);
            updateNewIndexParentLink(user);
        }
    }

    private String getIndexParentLink(User user, List<User> users) {
        Stack<String> userIdsStack = new Stack<>();
        userIdsStack.push(user.getUserId().toString());
//		userIdsStack.push(user.getParentId().toString());

        //查找上级
        findIndexParent(user.getParentId(), users, userIdsStack);

        StringBuilder indexParentLink = new StringBuilder();
        int size = userIdsStack.size();
        for (int i = 0; i < size; i++) {
            String pop = userIdsStack.pop();
            indexParentLink.append(pop).append(".");
        }
        return indexParentLink.toString();
    }

    private void findIndexParent(Long parentId, List<User> users, Stack<String> userIdsStack) {
        for (User node : users) {
            if (node.getUserId().equals(parentId)) {
                userIdsStack.push(node.getUserId().toString());
                //递归调用
                findIndexParent(node.getParentId(), users, userIdsStack);
                break;
            }
        }
    }

    @Override
    public void updateParentId(Long userId, Long newParentId) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userId", userId);
        params.put("parentId", newParentId);
        params.put("updateTime", DateTimeUtil.getNowTime());

        userDao.updateParentId(params);
    }

    /**
     * 发送通知消息给网关
     *
     * @param msgId
     * @param params
     */
    private void sendMsgToGateway(int msgId, JSONObject params) {
        MqMsg mqMsg = new MqMsg(msgId, "", "", "", params);

        /**发送消息到队列*/
        mQProducer.sendDataToQueue(RocketMQConstant.TOPIC_CAR_CHANGE, JSONObject.toJSONString(mqMsg));
    }

    @Override
    public void updateMajorBatch(List<Long> userIds) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userIds", StringUtil.getLongListString(userIds));
        params.put("updateTime", DateTimeUtil.getNowTime());

        userDao.updateMajorBatch(params);
    }

    @Override
    public void updateuser(Long userId, Boolean isAvailable) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("userId", userId);
        params.put("isAvailable", isAvailable);
        userDao.updateuser(params);
        String userString = redisService.get(RedisConstant.REDIS_TOKEN_USER + userId + "");
        User user = JSON.parseObject(userString, User.class);
        user.setAvailable(isAvailable);
        redisService.add(RedisConstant.REDIS_TOKEN_USER + userId + "", JSON.toJSONString(user));

    }

    @Override
    public Integer getUserStatus(Long userId) {
        Boolean status = userDao.getUserStatus(userId);//redis该值有可能为空
        if (status == null) {
            return 0;
        } else if (status) {
            return 1;
        } else {
            return -1;
        }
    }

    @Override
    public List<Long> queryAllMenuId(Long userId, Integer userType) {
        return userDao.queryAllMenuId(userId, userType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(User user) {
        User parent = this.getByUserId(user.getParentId());
        if (parent == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        //普通用户下不能创建汽车金融用户和经销商
        if (UserConstant.ACCOUNT_USER.equals(parent.getUserType()) &&
                (UserConstant.ACCOUNT_CAR_FINANCE.equals(user.getUserType()) || UserConstant.ACCOUNT_AGENT.equals(user.getUserType()))) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        // 汽车金融用户不能创建普通用户和经销商
        if (UserConstant.ACCOUNT_CAR_FINANCE.equals(parent.getUserType()) &&
                (UserConstant.ACCOUNT_USER.equals(user.getUserType()) || UserConstant.ACCOUNT_AGENT.equals(user.getUserType()))) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        boolean valid = ValidatorUtils.checkPassword(user.getPassword());
        if (!valid) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }

        if (StringUtil.isNotBlank(user.getEmail())) {
            if (!ValidatorUtils.isEmail(user.getEmail().trim())) {
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
            //是否已经存在
            User emailUser = userDao.getByEmail(user.getEmail().trim());
            if (emailUser != null) {
                throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
            }
        }

        lockUser(RedisConstant.REDIS_USER_LOCK + user.getParentId(), "addUser", 5);

        // 服务拆分后userId替换成雪花id
        Long userId = IdUtil.getSnowflakeNextId();
        user.setUserId(userId);

        user.setPassword(MD5PasswordUtil.MD5(user.getPassword()));
        //拼接链路 此时父节点应该上锁(概率低到可无视)
        user.setParentLink("." + userId + parent.getParentLink());
        //新父级链路
        user.setIndexParentLink(parent.getIndexParentLink() + userId + ".");
//      重构二期开放
//		if (CollectionUtils.isNotEmpty(user.getRoleIds())) {
//			Long roleId = user.getRoleIds().get(0);
//			if (roleId.equals(2)) {
//				throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION, null, "Non administrator");
//			}
//			SysRole role = sysRoleService.getById(roleId);
//			if (role == null) {
//				throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS, null, "role");
//			}
//			if (role.getPerm().equals(RoleConstant.ADMIN)) {
//				throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION, null, "Non administrator");
//			}
//			//保存用户与角色关系
//			sysUserRoleService.saveOrUpdateUserRole(user);
//		}
        // 添加用户分布式锁
        String addUserLock = RedisConstant.USER_LOCK_ADD + userId;
        Boolean lockFlag = redissonUtils.tryLockWithDog(addUserLock);
        if (!lockFlag) {
            return;
        }
        try {
            String nowTime = DateTimeUtil.getNowTime();
            user.setJoinTime(nowTime);
            user.setUpdateTime(nowTime);
            userDao.insert(user);

            // 添加新增用户缓存
            LinkedList<Long> parentIds = getLinkedParentIdsWithOwn(user.getParentId());
            treeService.addGroup(userId, parentIds, 1);

            //检查角色是否越权
//			checkRole(user);
//			//保存用户与角色关系
//			sysUserRoleService.saveOrUpdateUserRole(user);
            //新增过期用户树
            TreeExpireUser treeExpireUser = new TreeExpireUser();
            treeExpireUser.setUserId(user.getUserId());
            treeExpireUser.setParentId(user.getParentId());
            treeExpireUser.setUserType(user.getUserType());
            treeExpireUser.setHasChild(false);
            treeExpireUser.setName(user.getName());
            redisService.set(RedisConstant.REDIS_PAST_DUE, user.getUserId().toString(), JSON.toJSONString(treeExpireUser));

            //汽车金融用户默认设置用户消息推送开关
            if (UserConstant.ACCOUNT_CAR_FINANCE.equals(user.getUserType())) {
                this.defaultAlarmSwitch(user);
            }
        } catch (Exception e) {
            /**回滚*/
            treeService.delGroup(userId, user.getParentId());
            log.warn("添加用户userId={},失败，回滚", userId);
            log.warn(e.getMessage());
        } finally {
            redisService.del(RedisConstant.REDIS_USER_LOCK + user.getParentId());
            redissonUtils.unlock(addUserLock);
        }
    }

    /**
     * 校验用户密码
     *
     * @author: saiuna
     * @Date: 2020/11/6  15:30
     */
    @Override
    public void checkPassword(User user, String password) {
        String userName = user.getUserName();
        String pwd = null;
        Boolean isImei = ImeiUtil.isImei(userName);
        if (isImei) {
            CarDto carDto = carService.getByImei(userName);
            pwd = carDto.getPassword();
        } else {
            /**普通账号*/
            Employee employee = employeeDao.getByUserName(userName);

            if (employee == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            pwd = employee.getPassword();
        }

        if (!MD5PasswordUtil.MD5(password).equalsIgnoreCase(pwd)) {
            throw new BaseException(DetailedErrorType.LOGIN_ERROR);
        }
    }

    @Override
    public List<Long> getAllUserId() {
        return userDao.getAllUserId();
    }

    @Override
    public List<User> getAllUserWithRelationPid() {
        return userDao.getAllUserWithRelationPid();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateBaseInfo(User user, boolean isCheckNormal) {
        if (user == null || user.getUserId() == null) {
            return;
        }

        if (isCheckNormal) {
            Boolean isImei = ImeiUtil.isImei(user.getUserName());
            if (isImei) {
                return;
            }
            if (user.getUserFic() != null) {
                return;
            }
        }

        //app 时区有问题,暂时屏蔽掉
        boolean pc = HttpClientUtil.isPC(null);
        if (!pc) {
            return;
        }

        if (StringUtil.isNotBlank(user.getLang())) {
            user.setLang(LangConstant.getLanCode(user.getLang()));
        }
        userDao.updateBaseInfo(user);
    }

    @Override
    public void updateBaseInfo(User user) {
        userDao.updateBaseInfo(user);
    }

    @Override
    public Integer getAllSubCount(TokenUser user) {
        Integer userType = user.getUserType();
        if (Objects.equals(userType, UserConstant.USER_TYPE_CAR)
            || Objects.equals(userType, UserConstant.USER_TYPE_CLIENT)) {
            return 0;
        }
        return enterpriseService.countChildren(user.getEntId(), true, false);
    }

    @Override
    public Integer getDirectSubCount(User user) {
        Long directSubCount = redisService.scard(TreeCacheConstant.SUB + user.getUserId());
        return directSubCount.intValue();
    }

    @Override
    public Integer increaseCountThisMonth(User user) {
        String firstDay = DateTimeUtil.getNowMonthFD();
        Integer userType = user.getUserType();
        if (userType.equals(UserConstant.ACCOUNT_CAR)) {
            return 0;
        }
        if (user.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
            return userDao.getAllCountInMonth(firstDay);
        }
//		String parentLink=StringUtil.getParentLink(user.getUserId());
        //获取父级的层级索引字段
        String parentLink = userDao.getIndexParentLinkStr(user.getUserId());
        return userDao.getChildInMonth(parentLink, firstDay);
    }


    @Override
    public List<User> getBaseUserByUserType(Integer userType) {
        return userDao.getBaseUserByUserType(userType);
    }

    @Override
    public List<Long> getChildIdsByUserType(Integer userType, Long userId) {
        List<User> userList = getBaseUserByUserType(userType);
        List<Long> userIds = new ArrayList<>();

        UserTree root = new UserTree(userId);
        Set<Long> userIdsSet = new HashSet<>();
        findChildren(root, userList, userIdsSet);
//		userIds.add(userId);
        for (Long s : userIdsSet) {
            userIds.add(s);
        }
        return userIds;
    }

    @Override
    public void updateBaseSelective(User user) {
        user.setUserType(null);
        user.setAvailable(null);
        this.updateSelective(user);
    }

    @Override
    public List<Long> getChildIdByUser(User user, boolean sub) {
        List<Long> userIds = new ArrayList<>();
        if (user == null || user.getUserId() == null) {
            return userIds;
        }

        if (user.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
            userIds.add(user.getUserId());
            return userIds;
        }

        if (user.getParentId() != null && UserConstant.ADMIN_PARENT_ID.equals(user.getParentId())) {
            return this.getAllUserId();
        }

        Long userId = user.getUserId();
        Set<String> members = redisService.members(TreeCacheConstant.ALL_SUB + userId);
        for (String member : members) {
            userIds.add(Long.valueOf(member));
        }
        if (sub) {
            userIds.add(userId);
        } else {
            userIds.remove(userId);
        }
        return userIds;
    }

    @Override
    public User getCacheByUserId(Long targetUserId) {
        if (targetUserId == null) {
            return null;
        }
        String userStr = redisService.get(RedisConstant.REDIS_TOKEN_USER + targetUserId);
        if (StringUtil.isBlank(userStr)) {
            return this.getByUserId(targetUserId);
        }
        return JSON.parseObject(userStr, User.class);
    }

//    @Override
//    public JsonResult getList(UserListReq req, User user) {
//        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
//        Boolean isSub = req.getSubFlag() == null ? Boolean.FALSE : req.getSubFlag();
//        if (req.getTargetUserId() != null && !req.getTargetUserId().equals(req.getUserId())) {
//            user = getByUserId(req.getTargetUserId());
//            if (user == null) {
//                return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
//            }
//        }
//
//        if (isSub) {
//            if (user.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
//                map.put("admin", Boolean.TRUE);
//            } else {
//                //获取父级的层级索引字段
//                String indexParentLinkStr = this.getIndexParentLinkStr(user.getUserId());
//                map.put(QueryConstant.PARENT_LINK, indexParentLinkStr);
//            }
//            //不包含自己
//            map.put(QueryConstant.USER_ID, user.getUserId());
//        } else {
//            map.put("parentId", user.getUserId());
//        }
//
//        Integer count = userDao.getListCount(map);
//        if (count == 0) {
//            return JsonResponseUtil.succ(Collections.emptyList(), count, req);
//        }
//        List<User> users = userDao.getList(map);
//        if (CollUtil.isEmpty(users)) {
//            return JsonResponseUtil.succ(users);
//        }
//        // 设置设备总数 和 库存总数
//        for (User u : users) {
//            Group group = treeService.getGroupInfo(u.getUserId());
//            if (group == null) {
//                continue;
//            }
//            u.setAllCount(group.totalNode);
//            u.setUnderCount(group.nodes.length);
//        }
//
//        return JsonResponseUtil.succ(users, count, req);
//    }

//	@Override
//	public Integer getListCount(UserListReq req) {
//		Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
//		if (req.getSubFlag() == null || !req.getSubFlag()) {
//			map.put("parentId", req.getUserId());
//		}else if (CollectionUtils.isNotEmpty(req.getUserIds())) {
//			map.put("userIds", StringUtil.getListStringLong(req.getUserIds()));
//		}
//		return userDao.getListCount(map);
//	}

    @Override
    public List<User> getAllList(UserListReq req) {
        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        if (req.getSubFlag() == null || !req.getSubFlag()) {
            map.put("parentId", req.getUserId());
        } else if (CollUtil.isNotEmpty(req.getUserIds())) {
            map.put("userIds", StringUtil.getListStringLong(req.getUserIds()));
        }
        return userDao.getAllList(map);
    }

    @Override
    public List<Long> getBusinessIdsByparentId(Long userId) {
        return userDao.getBusinessIdsByparentId(userId);
    }

    @Override
    public List<Long> getUserIdsByParentId(Long userId) {
        return userDao.getUserIdsByParentId(userId);
    }

    @Override
    public List<User> getNameAndUserId(Collection userIds) {
        Map<String, Object> map = new HMapUtils().put("userIds", StringUtil.getCollectToString(userIds));
        return userDao.getNameAndUserId(map);
    }

    @Override
    public List<User> getExportList(UserListReq req, User user) {
        Map<String, Object> map = JSONObject.parseObject(JSONObject.toJSONString(req), HashMap.class);
        Boolean isSub = req.getSubFlag() == null ? Boolean.FALSE : req.getSubFlag();
        if (req.getTargetUserId() != null && !req.getTargetUserId().equals(req.getUserId())) {
            user = getByUserId(req.getTargetUserId());
            if (user == null) {
//				ResponseUtil.print(response, JSONObject.toJSONString(JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS)));
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
        }

        if (isSub) {
            if (user.getParentId().equals(UserConstant.ADMIN_PARENT_ID)) {
                map.put("admin", Boolean.TRUE);
            } else {
                //获取父级的层级索引字段
                String indexParentLinkStr = this.getIndexParentLinkStr(user.getUserId());
                map.put(QueryConstant.PARENT_LINK, indexParentLinkStr);
            }
            //不包含自己
            map.put(QueryConstant.USER_ID, user.getUserId());
        } else {
            map.put("parentId", user.getUserId());
        }

        return userDao.getExportList(map);
    }

    @Override
    public List<CarUserBusiness> gettAllCarInfoByUser(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        //获取父级的层级索引字段
        String parentLink = this.getIndexParentLinkStr(userId);
        return userDao.gettAllCarInfoByUser(parentLink);
    }

    @Deprecated
    private UserTree findChildren(UserTree root, List<User> list, Set<Long> userIdsSet) {
        List<UserTree> children = new ArrayList<>();
        for (User node : list) {
            if (node.getParentId().equals(root.getUserId())) {
                //递归调用
                children.add(findChildren(new UserTree(node.getUserId()), list, userIdsSet));
                userIdsSet.add(node.getUserId());
            }
        }
        root.setChildren(children);
        return root;
    }

    /**
     * 检查角色是否越权
     */
    private void checkRole(User user) {
        if (user.getRoleIds() == null || user.getRoleIds().size() == 0) {
            return;
        }
        //如果不是超级管理员，则需要判断用户的角色是否自己创建
        // 父级id为 -1 的为super admin
        // todo shiro
//        User isAdmin = (User) SecurityUtils.getSubject().getPrincipal();
//        if (UserConstant.ADMIN_PARENT_ID.equals(isAdmin.getParentId())) {
//            return;
//        }

        //TODO 有待验证
//        List<SysRoleResDto> list = sysRoleService.getDefaultRole();
//        List<Long> roleIdList = new ArrayList<>(list.size() + 1);
//        for (SysRoleResDto role : list) {
//            roleIdList.add(role.getRoleId());
//        }
//        //判断是否越权
//        if (!roleIdList.containsAll(user.getRoleIds())) {
//            throw new BaseException(UserErrorType.NOT_DEFAULT_ROLE);
//        }
    }

    @Override
    public JsonResult handleParentLink() {
        //格式，前后必须带.
        //1.捞出所有用户于内存中 userId, parentId, userType
        log.info("开始执行父节点链路-----------{}", DateTimeUtil.getNowTime());

        long startTime = System.currentTimeMillis();
        List<User> users = userDao.getAll();
        if (users.size() == 0) {
            return JsonResponseUtil.succ();
        }

        //2. 找出用户的所有上级，组合成fullCode后更新字段
        for (User user : users) {
            String parentLink = getParentLink(user, users);
            user.setParentLink(parentLink);
            this.updateParentLinkByFull(user);
        }
        long usetime = System.currentTimeMillis() - startTime;
        log.info("开始执行父节点链路--------完成---{} ms", usetime);
        return JsonResponseUtil.succ("已完成所有链路-----------耗时--------" + usetime);
    }

    @Override
    public void updateParentLinkByFull(User user) {
        userDao.updateParentLinkByFull(user);
    }

    @Override
    public void updateNewIndexParentLink(User user) {
        userDao.updateNewIndexParentLink(user);
    }

    @Override
    public List<User> getAll() {
        return userDao.getAll();
    }

    @Override
    public List<User> getByParentLink(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        //获取父级的层级索引字段
        String indexParentLinkStr = this.getIndexParentLinkStr(userId);
        return userDao.getByParentLink(indexParentLinkStr);
    }

    @Override
    public List<User> getSubByParentLink(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        //获取父级的层级索引字段
        String indexParentLinkStr = this.getIndexParentLinkStr(userId);
        return userDao.getSubByParentLink(indexParentLinkStr);
    }

    @Override
    public List<User> getByIndexParentLink(Long userId) {
        if (Objects.isNull(userId)) {
            return Collections.emptyList();
        }
        //获取父级的层级索引字段
        String indexParentLinkStr = this.getIndexParentLinkStr(userId);
        return userDao.getByIndexParentLink(indexParentLinkStr);
    }

    @Override
    public User getParentByCarId(Long carId) {
        return userDao.getParentByCarId(carId);
    }

    @Override
    public List<User> queryByUserNameOrNameType(Long userId, String condition, Integer size) {
        if (size == null || size > 100 || size < 0) {
            size = 20;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("condition", condition);
        map.put("size", size);
        return userDao.queryByUserNameOrNameWithSize(map);
    }

    @Override
    public Boolean groupAuthCheck(GroupAuthVo authVo, User user) {
        String lang = user.getLang();
        if (authVo.getParentIds() == null || authVo.getParentIds().size() == 0) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Long subId = authVo.getSubId();
        if (subId == null) {
            subId = user.getEntId();
        } else {
            //登录用户是否有权限控制subId
            // treeService.groupAuthCheck(user.getEntId(), subId);
            Enterprise resDto = enterpriseService.getEnterpriseByEntId(subId);
            if (resDto == null || !resDto.getParentLink().contains(user.getEntId().toString())) {
                return false;
            }
        }
        List<Long> parentIds = authVo.getParentIds();
        //自身为上级
        for (Long id : parentIds) {
            if (subId.equals(id)) {
                return true;
            }
        }
        Boolean result = false;
        for (Long pId : parentIds) {
            User userDB = getByUserId(pId);
            if (userDB == null) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            Enterprise enterprise = enterpriseService.getEnterpriseByEntId(user.getEntId());
            if (enterprise.getParentLink() != null && enterprise.getParentLink().contains("." + pId + ".")) {
                result = true;
                //检查是否共享key
                List<GeoKeyUser> keyUsers = geoKeyUserService.queryByUserId(pId);
                // modify by zzc 2022-03-01
                // 用户没有绑定key直接返回
                if (keyUsers == null || keyUsers.size() == 0) {
                    break;
                }
                //有一个不共享就全部不共享 (上级绑定多个Key时，如果上级存在共享的key的话 ，后续可优化成取共享的key给下级)
                for (GeoKeyUser key : keyUsers) {
                    if (!key.getSubordinate()) {
                        result = false;
                        break;
                    }
                }
                break;
            }
        }
        return result;
    }

    @Override
    public Boolean customUserCheck(User userToken) {
        //验证是否为定制用户（不包括子级）
        if (StringUtil.isNotBlank(queryHistoryIds)) {
            List<Long> customUserIdList = Arrays.stream(queryHistoryIds.split(",")).map(i -> Long.parseLong(i)).collect(Collectors.toList());
            if (customUserIdList.contains(userToken.getEntId())) {
                return Boolean.TRUE;
            }
        }
        //验证是否为定制用户（包括子级）
        if (StringUtil.isNotBlank(queryHistoryParentIds)) {
            GroupAuthVo authVo = new GroupAuthVo();
            List<Long> parentIds = Arrays.stream(queryHistoryParentIds.split(",")).map(i -> Long.parseLong(i)).collect(Collectors.toList());
            authVo.setParentIds(parentIds);
            return groupAuthCheck(authVo, userToken);
        }
        return Boolean.FALSE;
    }

    @Override
    public void demoCheck(User user) {
        if (user.getUserId().equals(demoUserId)) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
    }

    @Override
    public void demoCheckV2(TokenUser user) {
        if (user.getUserId().equals(demoUserId)) {
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
    }

    @Override
    public boolean demoCheckUser(User user) {
        return user.getUserId().equals(demoUserId);
    }

    @Override
    public boolean checkOpenPoilPermission(User user) {
        if (StringUtil.isBlank(poilUserId)) {
            return false;
        }

        List<String> userIds = Arrays.asList(poilUserId.split(","));
        if (!hasPoilChilds) {
            return userIds.contains(user.getUserId().toString());
        }

        for (String userId : userIds) {
            List<Long> allChildId = getAllChildId(Long.parseLong(userId));
            if (allChildId.contains(user.getUserId())) {
                return true;
            }
        }
        return false;
    }

    /***
     * 获取 所有上级编号组合
     * @param user
     * @param users
     * @return
     */
    private String getParentLink(User user, List<User> users) {
        StringJoiner sj = new StringJoiner(".");
        sj.add(user.getUserId().toString());
        sj.add(user.getParentId().toString());

        //查找上级
        Set<Long> userIdsSet = new HashSet<>();
        findParent(user.getParentId(), users, userIdsSet);
        userIdsSet.remove(user.getParentId());
        for (Long parentId : userIdsSet) {
            sj.add(parentId.toString());
        }
        return "." + sj.toString() + ".";
    }

    private void findParent(Long parentId, List<User> list, Set<Long> userIdsSet) {
        for (User node : list) {
            if (node.getUserId().equals(parentId)) {
                userIdsSet.add(node.getUserId());
                //递归调用
                findParent(node.getParentId(), list, userIdsSet);
                break;
            }
        }
    }

    /**
     * 汽车金融-默认设置用户推送设备告警类型开关
     * alarmType：28.入围栏报警,29.出围栏报警,31.ACC开启报警,32.ACC关闭报警
     */
    private void defaultAlarmSwitch(User user) {
        User subAlarmUser = new User();
        BeanUtil.copyPropertiesIgnoreNull(user, subAlarmUser);
        // 默认不接收下级报警
        subAlarmUser.setSubAlarm(Boolean.FALSE);

        UserMsgPushRuleDto pushRuleView = new UserMsgPushRuleDto();
        pushRuleView.setUserId(user.getUserId());
        pushRuleView.setMobileNumber(user.getLinkPhone());
        pushRuleView.setEmailAddress(user.getEmail());
        pushRuleView.setGeneratePush(Boolean.TRUE);
        pushRuleView.setPushUTCTimePeriod("16,23|0,15");
        pushRuleView.setLang(user.getLang());
        pushRuleView.setClientPushFlag(Boolean.TRUE);

        List<UserCarAlarmSwitchDto> pushSwitches = this.carFinanceUserDefaultUserCarAlarmSwitch(user.getUserType(), user.getUserId(), "28,29,31,32", "入电子围栏告警,出电子围栏告警,ACC开启报警,ACC关闭报警");

        userMsgPushRuleService.editMsgPush(subAlarmUser, pushRuleView, pushSwitches);
    }

    /**
     * 告警类型开关
     */
    private List<UserCarAlarmSwitchDto> carFinanceUserDefaultUserCarAlarmSwitch(Integer userType, Long userId, String alarmTypes, String names) {
        List<Integer> alarmTypeList = StringUtil.getList(alarmTypes, SeparatorConstant.COMMA, Integer.class);
        List<String> nameList = StringUtil.getList(names, SeparatorConstant.COMMA, String.class);
        List<UserCarAlarmSwitchDto> pushSwitches = new ArrayList<>();
        for (int i = 0; i < alarmTypeList.size(); i++) {
            UserCarAlarmSwitchDto pushSwitch = new UserCarAlarmSwitchDto(userType, userId, alarmTypeList.get(i), Boolean.FALSE, Boolean.FALSE, Boolean.TRUE, nameList.get(i));
            pushSwitches.add(pushSwitch);
        }
        return pushSwitches;
    }

    @Override
    public String getIndexParentLinkStr(Long entId) {
        return enterpriseService.getIndexParentLinkStr(entId);
    }

//    @Override
//    public List<ToClientServiceUserVo> getCarServiceUsers(Long userId) {
//        return userDao.getCarServiceUsers(userId);
//    }

    @Override
    public void updateUserTypeToServiceProvider(Long userId) {
        userDao.updateUserType(userId, UserConstant.ACCOUNT_CLIENT);
    }

    @Override
    public List<Long> getParentIds(Long userId) {
        //获取到上级的连接
        String indexParentLinkStr = getIndexParentLinkStr(userId);
        //分割字段得出所有用户id
        String[] split = indexParentLinkStr.split("\\.");
        List<Long> list = new ArrayList<>();
        for (String s : split) {
            if (CharSequenceUtil.isNotBlank(s)) {
                list.add(Long.parseLong(s));
            }
        }
        return list;
    }

    @Override
    public LinkedList<Long> getLinkedParentIdsWithOwn(Long entId) {
        //获取到上级的连接
        String indexParentLinkStr = getIndexParentLinkStr(entId);
        //分割字段得出所有用户id
        String[] reverseSplit = listReverse(indexParentLinkStr.split("\\."));
        LinkedList<Long> list = new LinkedList<>();
        for (String s : reverseSplit) {
            if (CharSequenceUtil.isNotBlank(s)) {
                list.add(Long.parseLong(s));
            }
        }
        return list;
    }

    @Override
    public LinkedList<Long> getLinkedParentIdsWithoutOwn(Long userId) {
        LinkedList<Long> list = getLinkedParentIdsWithOwn(userId);
        //如果仅有自己，则不用剔除
        if (list.size() > 1) {
            list.remove(0);
        }
        return list;
    }

    private String[] listReverse(String[] strings) {
        for (int start = 0, end = strings.length - 1; start < end; start++, end--) {
            String temp = strings[end];
            strings[end] = strings[start];
            strings[start] = temp;
        }
        return strings;
    }

//    @Override
//    public List<Car> getByCarIds(List<Long> carIds) {
//        return carService.getByCarIds(carIds);
//    }

    @Override
    public Map<String, Object> getServerTime(Long clientTime) {
        Map<String, Object> params = new HashMap<>();
        params.put("t1", clientTime);
        String nowTime = DateTimeUtil.getNowTime();
        long time = DateTimeUtil.stringToDateTime(nowTime).getTime();
        params.put("t2", time);
        params.put("t3", System.currentTimeMillis());
        return params;
    }

    @Override
    public String getSpliceNameByUserId(Long userId) {
        return userDao.getSpliceNameByUserId(userId);
    }

    @Override
    public Integer getNotActiveCount(Long userId) {
        return Optional.ofNullable(treeService.getGroupAttr(userId, 1, false))
                .orElse(0);
    }

    @Override
    public List<Long> findChildIdsByUserIds(List<Long> userIdList) {
        if (CollectionUtils.isEmpty(userIdList)) {
            return Collections.emptyList();
        }
        List<Long> childUserIds = new ArrayList<>();
        List<List<Long>> partitionList = ListUtil.partition(userIdList, 100);
        for (List<Long> partition : partitionList) {
            List<Long> subChildUserIds = userDao.queryChildIdsByUserIds(partition);
            childUserIds.addAll(subChildUserIds);
        }
        return childUserIds;
    }

    @Override
    public Long findMaxUserId() {
        return userDao.queryMaxUserId();
    }

    @Override
    public Boolean supportControlOil(Long userId) {
        EntAuthConfigResDto entAuthConfigResDto = entAuthConfigService.getByEntId(userId);
        if (Objects.isNull(entAuthConfigResDto) || !entAuthConfigResDto.getConfigItem().contains(EntAuthConfigItemConstant.CUT_OFF_OIL_AND_ELECTRICITY_EXIT_THE_FENCE)) {
            return Boolean.FALSE;
        }else {
            return Boolean.TRUE;
        }
    }

    @Override
    public Integer updateSubAlarm(User user) {
        return userDao.updateSubAlarm(user);
    }

    @Override
    public Boolean checkDemo(User user) {
        if (user.getUserId().equals(demoUserId)) {
            return Boolean.FALSE;
        }else {
            return Boolean.TRUE;
        }
    }

    @Override
    public List<RemoteUserResDto> getListPage(Integer pageIndex, Integer pageSize) {
        Map<String, Object> map = new HashMap<>();
        map.put("offset", pageSize * (pageIndex - 1));
        map.put("pageSize", pageSize);
        List<User> userList = userDao.getList(map);
        return UserConvertor.INSTANCE.userToRemoteUser(userList);
    }

    @Override
    public List<Long> getAdminAndBizUserIds(Integer pageIndex, Integer pageSize) {
        Map<String, Object> map = new HashMap<>();
        if (Objects.nonNull(pageIndex) && Objects.nonNull(pageSize)) {
            map.put("offset", pageSize * (pageIndex - 1));
            map.put("pageSize", pageSize);
        }
        return userDao.getAdminAndBizUserIds(map);
    }

    @Override
    public List<Long> getByUserIdEnd(String userIdEnd) {
        return userDao.getByUserIdEnd(userIdEnd);
    }

    @Override
    public Boolean isSuperAdmin(Long employeeId) {
        Long roleId = roleService.getRoleId(employeeId);
        return RoleConstant.ROLE_TYPE_SUPER_ADMIN.contains(roleId);
    }

    @Override
    public Boolean isAdmin(Long employeeId) {
        Long roleId = roleService.getRoleId(employeeId);
        return RoleConstant.ROLE_TYPE_SUPER_ADMIN.contains(roleId)
                || RoleConstant.ROLE_TYPE_ADMIN.contains(roleId);
    }

    @Override
    public List<UserCount> findLivelyUserCountAll() {
        List<UserCount> result = new ArrayList<>();
        List<Long> livelyUserIds = loginLogDao.findLivelyUserIds(DateTimeUtil.initDateByMonth());
        if(CollUtil.isEmpty(livelyUserIds)){
            return result;
        }
        List<Long> queryUserIds = new ArrayList<>();
        for(Long id : livelyUserIds){
            queryUserIds.add(id);
            //一次查1000条
            if(queryUserIds.size()>1000){
                List<UserCount> livelyUserCountAll = userDao.findLivelyUserCountAll(queryUserIds);
                if(CollUtil.isNotEmpty(livelyUserCountAll)){
                    result.addAll(livelyUserCountAll);
                }
                queryUserIds.clear();
            }

        }
        if(CollUtil.isNotEmpty(queryUserIds)){
            List<UserCount> livelyUserCountAll = userDao.findLivelyUserCountAll(queryUserIds);
            if(CollUtil.isNotEmpty(livelyUserCountAll)){
                result.addAll(livelyUserCountAll);
            }
        }
        return result;
    }

    @Override
    public List<UserCount> findUserCountAll() {
        return userDao.findUserCountAll();
    }

    /**
     * @param tokenUser
     * @param reqDto
     * @return 登录用户信息
     *
     */
    @Override
    public SaasUser sudo(TokenUser tokenUser, SudoReqDto reqDto) {
        if (Objects.isNull(reqDto.getEntId()) && Objects.isNull(reqDto.getEmployeeId())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Integer timeZoneSecond = reqDto.getTimeZoneSecond();
        String lang = reqDto.getLang();
        if (timeZoneSecond == null) {
            timeZoneSecond = tokenUser.getTimeZone();
        }
        if (lang == null) {
            lang = tokenUser.getLang();
        }

        Employee employee = Objects.isNull(reqDto.getEmployeeId()) ? employeeService.getSupperAdminOfEnt(reqDto.getEntId()) : employeeService.get(reqDto.getEmployeeId());
        if (Objects.isNull(employee)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<Enterprise> enterpriseListByUser = enterpriseService.getEnterpriseListByUser(tokenUser.getEntId(), tokenUser, true);
        boolean auth = enterpriseListByUser.stream()
                .map(Enterprise::getEntId)
                .anyMatch(entId -> Objects.equals(employee.getEntId(), entId));
        if (!auth) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        Enterprise enterprise = enterpriseService.getEnterpriseByEntId(employee.getEntId());
        if (Objects.equals(enterprise.getStatus(), EntStatus.UNABLE.getCode())) {
            throw new BaseException(DetailedErrorType.USER_DISABLE);
        }

        //update lang and timeZone
        employeeService.updateZoneAndLang(employee.getEmployeeId(),timeZoneSecond, lang);
        TokenUser user = BeanUtil.copyToEntity(employee, TokenUser.class);
        user.setUserType(UserConstant.USER_TYPE_SAAS);
        user.setUserId(employee.getEmployeeId());
        user.setEntType(enterprise.getEntType());
        Long deptId = departmentEmployeeDao.getDeptIdByUserId(user.getUserId());
        user.setDeptId(deptId);
        Long roleId = userRoleService.getRoleId(user.getUserId());
        user.setRoleId(roleId);
        user.setBuzType(Objects.equals(enterprise.getEntType(), EnterpriseEnum.SERVICE_PROVIDER.getEntType()) ? UserConstant.USER_BUZ_TOC : UserConstant.USER_BUZ_TOB);
        user.setRootEntEmployee(Objects.equals(enterprise.getParentId(), EnterpriseConstant.ROOT_PARENT_ID));

        log.info("{}[{}]快速登陆{}[{}]成功", tokenUser.getUserName(), tokenUser.getUserId(),
                employee.getUserName(), employee.getEmployeeId());

        user.setPassword(null);
        /*设置时区毫秒数*/
        user.setTimeZone(timeZoneSecond);
        user.setClientType(tokenUser.getClientType());
        /*设置客户端语言*/
        user.setLang(lang);
        String jwtToken = JwtUtil.createJWT(JacksonUtils.getBeanToJson(user));
        SaasUser saasUser = BeanUtil.copyToEntity(user, SaasUser.class);
        saasUser.setToken(jwtToken);
        return saasUser;
    }

    @Override
    public Pair<Integer, Long> getResourceFkId(TokenUser user) {
        return getResourceFkId(user.getUserType(), user.getUserId(), user.getEntId());
    }

    @Override
    public Pair<Integer, Long> getResourceFkId(Integer userType, Long userId, Long entId) {
        int fkIdType;
        Long fkId;
        if (Objects.equals(userType, UserConstant.USER_TYPE_SAAS)) {
            ResDto resDto = enterpriseService.get(entId);
            if (EntType.DISTRIBUTOR.getValue().equals(resDto.getEntType())
                    || EntType.SERVICE_PROVIDER.getValue().equals(resDto.getEntType())
                    || EntType.COMMON_USER.getValue().equals(resDto.getEntType())) {
                fkIdType = FkIdType.ENT;
                fkId = entId;
            } else if (EntType.GOVERNMENT_ENTERPRISE.getValue().equals(resDto.getEntType())) {
                fkIdType = FkIdType.ENT;
                fkId = entId;
            } else {
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
            }
        } else if (Objects.equals(userType, UserConstant.USER_TYPE_CAR)) {
            fkIdType = FkIdType.DEVICE;
            fkId = userId;
        } else if (Objects.equals(userType, UserConstant.USER_TYPE_CLIENT)) {
            fkIdType = FkIdType.CLIENT_USER;
            fkId = userId;
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return Pair.of(fkIdType, fkId);
    }

    @Override
    public boolean checkDeviceAuth(TokenUser tokenUser, Long carId) {
        switch (tokenUser.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return checkDeviceAuthForSaas(tokenUser, carId);
            case UserConstant.USER_TYPE_CAR:
                return checkDeviceAuthForImei(tokenUser, carId);
            case UserConstant.USER_TYPE_CLIENT:
                return checkDeviceAuthForClient(tokenUser, carId);
            case UserConstant.USER_TYPE_EMAIL:
                return checkDeviceAuthForEmail(tokenUser, carId);
            default:
                return false;
        }
    }

    @Override
    public boolean checkDeviceAuth(Long entId, Long carId) {
        return checkDeviceAuthForSaas(entId, carId);
    }

    private boolean checkDeviceAuthForEmail(TokenUser tokenUser, Long carId) {
        CustomizeUserCarBoundVO carBoundVO = customizeUserCarBoundService.selectByUserIdAndCarId(tokenUser.getUserId(), carId);
        return !Objects.isNull(carBoundVO);
    }

    private boolean checkDeviceAuthForClient(TokenUser tokenUser, Long carId) {
        return Objects.nonNull(carService.existsBound(tokenUser.getUserId(), carId));
    }

    private boolean checkDeviceAuthForImei(TokenUser tokenUser, Long carId) {
        return Objects.equals(tokenUser.getUserId(), carId);
    }

    private boolean checkDeviceAuthForSaas(TokenUser tokenUser, Long carId) {
        CarDto car = carService.getCarDtoByCarId(carId);
        if (Objects.isNull(car)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 监管员没有设备树关系，直接校验通过
        if (Objects.equals(RoleConstant.Role.TOB_SUPERVISOR.getRoleId(), tokenUser.getRoleId())) {
            return true;
        }
        DataPermissions dataPermissions = getDataPermissions(tokenUser, true);
        if (!CollectionUtils.isEmpty(dataPermissions.getEntIds()) && dataPermissions.getEntIds().contains(car.getEntId())) {
            return true;
        }
        if (!CollectionUtils.isEmpty(dataPermissions.getDeptIds()) && dataPermissions.getDeptIds().contains(car.getDeptId())) {
            return true;
        }
        return false;
    }

    private boolean checkDeviceAuthForSaas(Long entId, Long carId) {
        CarDto car = carService.getCarDtoByCarId(carId);
        if (Objects.isNull(car)){
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        DataPermissions dataPermissions = getDataPermissions(entId, true);
        if (!CollectionUtils.isEmpty(dataPermissions.getEntIds()) && dataPermissions.getEntIds().contains(car.getEntId())) {
            return true;
        }
        if (!CollectionUtils.isEmpty(dataPermissions.getDeptIds()) && dataPermissions.getDeptIds().contains(car.getDeptId())) {
            return true;
        }
        return false;
    }

    @Override
    public String getFkName(Integer fkIdType, Long fkId) {
        Map<Long, String> fkNameMap = getFkNameMap(fkIdType, Collections.singletonList(fkId));
        String fkName = fkNameMap.get(fkId);
        if (Objects.isNull(fkName)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        return fkName;
    }

    @Override
    public DataPermissions getDataPermissions(TokenUser tokenUser, Boolean subFlag){
        try {
            Long roleId = tokenUser.getRoleId();
            DataPermissions result = new DataPermissions();
            
            // 2024-11-26 所有角色都能看组织，取消部门概念
            /*if(RoleConstant.ROLE_TYPE_SUPER_ADMIN.contains(roleId)){
                //超级管理员
                getSuperAdminDataPermissions(tokenUser, subFlag, result);
            } else if(RoleConstant.ROLE_TYPE_ADMIN.contains(roleId)){
                //管理员
                getAdminDataPermissions(tokenUser, subFlag, result);
            } else if(RoleConstant.ROLE_TYPE_MEMBER.contains(roleId)){
                //成员
                getMemberDataPermissions(tokenUser, subFlag, result);
            } else if (RoleConstant.ROLE_TYPE_SALESMAN.contains(roleId)){
                //业务员
                getSalesmanDataPermissions(tokenUser, subFlag, result);
            } else {
                //未定义角色
                log.warn("未定义角色， token={}", tokenUser);
            }*/
            getAdminDataPermissions(tokenUser.getEntId(), subFlag, result);
            return result;
        } catch (Exception e) {
            log.error("获取数据权限异常:", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public DataPermissions getDataPermissions(Long entId, Boolean subFlag){
        try {
            DataPermissions result = new DataPermissions();

            // 2024-11-26 所有角色都能看组织，取消部门概念
            /*if(RoleConstant.ROLE_TYPE_SUPER_ADMIN.contains(roleId)){
                //超级管理员
                getSuperAdminDataPermissions(tokenUser, subFlag, result);
            } else if(RoleConstant.ROLE_TYPE_ADMIN.contains(roleId)){
                //管理员
                getAdminDataPermissions(tokenUser, subFlag, result);
            } else if(RoleConstant.ROLE_TYPE_MEMBER.contains(roleId)){
                //成员
                getMemberDataPermissions(tokenUser, subFlag, result);
            } else if (RoleConstant.ROLE_TYPE_SALESMAN.contains(roleId)){
                //业务员
                getSalesmanDataPermissions(tokenUser, subFlag, result);
            } else {
                //未定义角色
                log.warn("未定义角色， token={}", tokenUser);
            }*/
            getAdminDataPermissions(entId, subFlag, result);
            return result;
        } catch (Exception e) {
            log.error("获取数据权限异常:", e);
            throw new RuntimeException(e);
        }
    }


    @Override
    public Pair<Integer, Long> getConfigFkId(TokenUser tokenUser) {
        switch (tokenUser.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return getConfigFkIdForSaas(tokenUser);
            case UserConstant.USER_TYPE_CAR:
                return getConfigFkIdForCar(tokenUser);
            case UserConstant.USER_TYPE_CLIENT:
                return getConfigFkIdForClient(tokenUser);
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    @Override
    public boolean checkEntAuth(TokenUser user, Long entId) {
        switch (user.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return checkEntAuthForSaas(user, entId);
            case UserConstant.USER_TYPE_EMAIL:
                return true;
            case UserConstant.USER_TYPE_CAR:
            case UserConstant.USER_TYPE_CLIENT:
            default:
                return false;
        }
    }

    @Override
    public boolean checkEntAuth(Long entId, Long targetEntId) {
        return checkEntAuthForSaas(entId, targetEntId);
    }

    @Override
    public boolean checkDeviceAuth(TokenUser user, List<Long> carIds) {
        switch (user.getUserType()) {
            case UserConstant.USER_TYPE_SAAS:
                return checkDeviceAuthForSaas(user, carIds);
            case UserConstant.USER_TYPE_CAR:
            case UserConstant.USER_TYPE_CLIENT:
            default:
                return false;
        }
    }
    
    private boolean checkDeviceAuthForSaas(TokenUser user, List<Long> carIds) {
        DataPermissions dataPermissions = getDataPermissions(user, true);
        if (CollectionUtils.isEmpty(dataPermissions.getEntIds())) {
            return false;
        }
        List<CarDto> car = carService.getBaseByCarIds(carIds);
        if (CollectionUtils.isEmpty(car)) {
            return false;
        }
        HashSet<Long> entIds = new HashSet<>(dataPermissions.getEntIds());
        for (CarDto carDto : car) {
            if (!entIds.contains(carDto.getEntId())) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public List<Long> filterUserAuth(TokenUser user, List<Long> carIds) {
        if (user.getUserType().equals(UserConstant.USER_TYPE_CAR)) {
            return carIds.stream().filter(carId -> carId.equals(user.getUserId())).collect(Collectors.toList());
        }
        
        DataPermissions dataPermissions = getDataPermissions(user, true);
        if (CollectionUtils.isEmpty(dataPermissions.getEntIds())) {
            return Collections.emptyList();
        }
        List<CarDto> cars = carService.getBaseByCarIds(carIds);
        if (CollectionUtils.isEmpty(cars)) {
            return Collections.emptyList();
        }
        HashSet<Long> entIds = new HashSet<>(dataPermissions.getEntIds());
        List<Long> validCarIds = new ArrayList<>();
        cars.forEach(car -> {
            if (entIds.contains(car.getEntId())) {
                validCarIds.add(car.getCarId());
            }
        });
        return validCarIds;
    }
    
    @Override
    public Boolean checkDeviceAuth(RemoteEnterprise enterprise, Long belongEntId) {
        Assert.notNull(enterprise, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(belongEntId, DetailedErrorType.PARAM_IS_NULL);
        List<Long> allChildId = enterpriseService.getAllChildId(enterprise.getEntId());
        if (CollectionUtils.isEmpty(allChildId)) {
            return false;
        }
        return allChildId.contains(belongEntId);
    }
    
    @Override
    public String uploadAvatar(TokenUser user, MultipartFile file) {
        String objectName = "images/" + DateUtil.format(new Date(), DatePattern.SIMPLE_MONTH_PATTERN) + "/" + SnowFlakeComponent.getInstance().nextId() + "-" +file.getOriginalFilename();
        String url = AliOSSUtil.upload(file, objectName);
        Integer userType = user.getUserType();
        if (Objects.equals(userType, UserConstant.USER_TYPE_SAAS)) {
            uploadAvatarForSaas(user, url);
        } else if (Objects.equals(userType, UserConstant.USER_TYPE_CAR)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        } else if (Objects.equals(userType, UserConstant.USER_TYPE_CLIENT)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return url;
    }

    @Override
    public void updateSubAlarm(Boolean subAlarm, TokenUser user) {
        Integer userType = user.getUserType();
        if (Objects.equals(userType, UserConstant.USER_TYPE_SAAS)) {
            updateSubAlarmForSaas(user, subAlarm);
        } else if (Objects.equals(userType, UserConstant.USER_TYPE_CAR)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        } else if (Objects.equals(userType, UserConstant.USER_TYPE_CLIENT)) {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private void updateSubAlarmForSaas(TokenUser user, Boolean subAlarm) {
        employeeService.updateSubAlarm(user.getUserId(), subAlarm);
    }

    private void uploadAvatarForSaas(TokenUser user, String url) {
        if (Objects.isNull(enterpriseService.get(user.getEntId()))) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        enterpriseService.updateImageUrl(user.getEntId(), url);
    }

    private boolean checkEntAuthForSaas(TokenUser user, Long entId) {
        if (!Objects.equals(user.getEntId(), entId)) {
            DataPermissions dataPermissions = getDataPermissions(user, true);
            List<Long> entIds = dataPermissions.getEntIds();
            return Objects.nonNull(entIds) && entIds.contains(entId);
        }
        return true;
    }

    private boolean checkEntAuthForSaas(Long entId, Long targetEntId) {
        if (!Objects.equals(entId, targetEntId)) {
            DataPermissions dataPermissions = getDataPermissions(entId, true);
            List<Long> entIds = dataPermissions.getEntIds();
            return Objects.nonNull(entIds) && entIds.contains(entId);
        }
        return true;
    }

    private Pair<Integer, Long> getConfigFkIdForClient(TokenUser tokenUser) {
        return Pair.of(FkIdType.CLIENT_USER, tokenUser.getUserId());
    }

    private Pair<Integer, Long> getConfigFkIdForCar(TokenUser tokenUser) {
        return Pair.of(FkIdType.DEVICE, tokenUser.getUserId());
    }

    private Pair<Integer, Long> getConfigFkIdForSaas(TokenUser tokenUser) {
        Long roleId = tokenUser.getRoleId();
        if (RoleConstant.ROLE_TYPE_SUPER_ADMIN.contains(roleId)
                || RoleConstant.ROLE_TYPE_ADMIN.contains(roleId)
                || RoleConstant.ROLE_TYPE_SALESMAN.contains(roleId)) {
            Department virtualDept = departmentService.getVirtualDept(tokenUser.getEntId());
            if (Objects.isNull(virtualDept)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            return Pair.of(FkIdType.DEPT, virtualDept.getDeptId());
        } else if (RoleConstant.ROLE_TYPE_MEMBER.contains(roleId)) {
            Long deptId = departmentService.getDeptIdByEmployeeId(tokenUser.getUserId());
            if (Objects.isNull(deptId)) {
                throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
            }
            return Pair.of(FkIdType.DEPT, deptId);
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    /**
     * 超级管理员数据权限：1.所属组织的全部部门 2.下级所有组织
     * @param tokenUser token
     * @param subFlag true:全部下级 false:直属下级
     * @param result 结果
     */
    private void getSuperAdminDataPermissions(TokenUser tokenUser, Boolean subFlag, DataPermissions result) {
        List<Long> entIdList = enterpriseService.queryChildrenIdList(tokenUser.getEntId(), subFlag, false);
        List<Long> deptIdList = departmentService.queryChildrenIdList(tokenUser.getDeptId(), subFlag, true);
        result.setEntIds(entIdList);
        result.setDeptIds(deptIdList);
    }

    /**
     * 管理员数据权限：1.所属组织的全部部门 2.下级所有组织
     * @param entId 企业id
     * @param subFlag true:全部下级 false:直属下级
     * @param result 结果
     */
    private void getAdminDataPermissions(Long entId, Boolean subFlag, DataPermissions result) {
        List<Long> entIdList = enterpriseService.queryChildrenIdList(entId, subFlag, true);
        //查询所属组织下的虚拟部门id
        Department department  = departmentService.getVirtualDept(entId);
        List<Long> deptIdList = new ArrayList<>();
        if (department != null) {
           deptIdList = departmentService.queryChildrenIdList(department.getDeptId(), subFlag, true);
        }
        result.setDeptIds(deptIdList);
        result.setEntIds(entIdList);
    }

    /**
     * 成员数据权限：所属部门及其下级所有部门
     * @param tokenUser token
     * @param subFlag true:全部下级 false:直属下级
     * @param result 结果
     */
    private void getMemberDataPermissions(TokenUser tokenUser, Boolean subFlag, DataPermissions result) {
        List<Long> deptIdList = departmentService.queryChildrenIdList(tokenUser.getDeptId(), subFlag, true);
        result.setEntIds(Collections.emptyList());
        result.setDeptIds(deptIdList);
    }
    /**
     * 业务员数据权限：1.所属组织的所有部门 2.发展的全部组织
     * @param tokenUser token
     * @param subFlag true:全部下级 false:直属下级
     * @param result 结果
     */
    private void getSalesmanDataPermissions(TokenUser tokenUser, Boolean subFlag, DataPermissions result) {
        //查询所属组织下的虚拟部门id
        Department department  = departmentService.getVirtualDept(tokenUser.getEntId());
        List<Long> deptIdList = departmentService.queryChildrenIdList(department.getDeptId(), subFlag, true);
        //发展的组织
        List<Long> entIdList = enterpriseService.getByAccountManagerId(tokenUser.getUserId());
        result.setEntIds(entIdList);
        result.setDeptIds(deptIdList);
    }

    @Override
    public List<Long> getFkIdList(TokenUser tokenUser) {
        Integer userType = tokenUser.getUserType();
        List<Long> fkIdList;
        switch (userType) {
            case UserConstant.USER_TYPE_SAAS:
                fkIdList = getFkIdListForSaas(tokenUser);
                break;
            case UserConstant.USER_TYPE_CAR:
                fkIdList = getFkIdListForCar(tokenUser);
                break;
            case UserConstant.USER_TYPE_CLIENT:
                fkIdList = getFkIdListForClient(tokenUser);
                break;
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return fkIdList;
    }

    @Override
    public Map<Long, String> getFkNameMap(Integer fkIdType, List<Long> fkIdList) {
        switch (fkIdType) {
            case FkIdType.ENT:
                List<Enterprise> enterpriseList = enterpriseService.getEnterpriseList(fkIdList);
                return enterpriseList.stream()
                        .collect(Collectors.toMap(Enterprise::getEntId, Enterprise::getEntName, (v1, v2) -> v1));
            case FkIdType.DEPT:
                List<Department> departmentByDeptIdList = departmentService.getDepartmentByDeptIdList(fkIdList);
                return departmentByDeptIdList.stream()
                        .collect(Collectors.toMap(Department::getDeptId, Department::getDeptName, (v1, v2) -> v1));
            case FkIdType.EMPLOYEE:
                List<Employee> employeeList = employeeService.getByIds(fkIdList);
                return employeeList.stream()
                        .collect(Collectors.toMap(Employee::getEmployeeId, Employee::getUserName, (v1, v2) -> v1));
            case FkIdType.DEVICE:
                List<CarDto> carList = carService.getBaseByCarIds(fkIdList);
                return carList.stream()
                        .collect(Collectors.toMap(CarDto::getCarId, CarDto::getMachineName, (v1, v2) -> v1));
            case FkIdType.CLIENT_USER:
                List<ToClientUser> clientUserList = toClientUserService.selectByUserIds(fkIdList);
                return clientUserList.stream()
                        .collect(Collectors.toMap(ToClientUser::getUserId, ToClientUser::getUserName, (v1, v2) -> v1));
            default:
                throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
    }

    private List<Long> getFkIdListForClient(TokenUser tokenUser) {
        return Collections.singletonList(tokenUser.getUserId());
    }

    private List<Long> getFkIdListForCar(TokenUser tokenUser) {
        return Collections.singletonList(tokenUser.getUserId());
    }

    private List<Long> getFkIdListForSaas(TokenUser tokenUser) {
        DataPermissions dataPermissions = getDataPermissions(tokenUser, true);
        Integer type = tokenUser.getEntType();
        List<Long> fkIdList;
        if (EntType.DISTRIBUTOR.isMatch(type) || EntType.SERVICE_PROVIDER.isMatch(type) || EntType.COMMON_USER.isMatch(type)) {
            fkIdList = new ArrayList<>();
            if (org.apache.commons.collections.CollectionUtils.isNotEmpty(dataPermissions.getEntIds())) {
                fkIdList.addAll(dataPermissions.getEntIds());
            }
            fkIdList.add(tokenUser.getEntId());
        } else if (EntType.GOVERNMENT_ENTERPRISE.isMatch(type)) {
            fkIdList = new ArrayList<>();
            if (org.apache.commons.collections.CollectionUtils.isNotEmpty(dataPermissions.getDeptIds())) {
                fkIdList.addAll(dataPermissions.getDeptIds());
            }
        } else {
            throw new BaseException(DetailedErrorType.NOT_SUPPORT_OPERATING);
        }
        return fkIdList;
    }


    public static final List<Integer> entTypes = Arrays.asList(EnterpriseConstant.EntTypeBit.DISTRIBUTOR.getBit(), EnterpriseConstant.EntTypeBit.GOVERNMENT_ENTERPRISE.getBit(), 3);
    @Override
    @Deprecated
    public List<RemoteUserEnterpriseSimpleDto> getUserByAccounts (List<String> entIds,Integer queryMaxLevel) {

        if (CollectionUtils.isEmpty(entIds)) {
            return Collections.emptyList();
        }
        //查询配置账号信息
        List<RemoteUserEnterpriseSimpleDto> userEnterpriseSimpleList = employeeDao.getUserEnterpriseByEntIds(entIds, entTypes);
        List<RemoteUserEnterpriseSimpleDto> userTrees = buildMultiTrees(userEnterpriseSimpleList);
        List<RemoteUserEnterpriseSimpleDto> totalList = new ArrayList<>();

        // 从根节点开始递归查询
        userTrees.forEach(parent -> recursiveQuery(parent, totalList, 1, queryMaxLevel));

        //去重
        return totalList
                .stream()
                .collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(RemoteUserEnterpriseSimpleDto::getUserId))), ArrayList::new));

    }


    @Override
    @Deprecated
    public List<RemoteUserEnterpriseSimpleDto> getOrdinaryUserByAccounts (List<String> entIds, Integer queryMinLevel) {
        //查询配置账号信息
        List<RemoteUserEnterpriseSimpleDto> userEnterpriseSimpleList = employeeDao.getUserEnterpriseByEntIds(entIds, entTypes);
        List<RemoteUserEnterpriseSimpleDto> userTrees = buildMultiTrees(userEnterpriseSimpleList);
        List<RemoteUserEnterpriseSimpleDto> totalList = new ArrayList<>();

        // 从根节点开始递归查询
        userTrees.forEach(parent -> recursiveQueryOrdinary(parent, totalList, queryMinLevel));

        //去重
        return totalList
                .stream()
                .collect(Collectors.collectingAndThen(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(RemoteUserEnterpriseSimpleDto::getUserId))), ArrayList::new));
    }

    private void recursiveQueryOrdinary (RemoteUserEnterpriseSimpleDto node, List<RemoteUserEnterpriseSimpleDto> totalList, Integer queryMinLevel) {

        StatisticalAccountConstants account = StatisticalAccountConstants.getAccount(node.getUserId());

        if (CollectionUtils.isEmpty(node.getChildren())) {
            // 叶子节点：查找三级经销商用户
            List<RemoteUserEnterpriseSimpleDto> users = searchOrdinaryUser(node.getParentLink(), queryMinLevel);
            users.forEach(u -> Optional.ofNullable(account).ifPresent(a -> {
                u.setSalesPerson(a.getSalesperson());
                u.setSalesPersonAccount(a.getAccount());
            }));

            totalList.addAll(users);
        } else {

            // 非叶子节点：继续递归处理子节点
            node.getChildren().forEach(child -> recursiveQueryOrdinary(child, totalList,  queryMinLevel));

            //处理当前节点
            List<RemoteUserEnterpriseSimpleDto> users = searchOrdinaryUser(node.getParentLink(), queryMinLevel);
            List<Long> userIds = totalList.stream().map(RemoteUserEnterpriseSimpleDto::getUserId).collect(Collectors.toList());
            // 过滤掉子节点的用户
            users.removeIf(u -> userIds.contains(u.getUserId()));

            users.forEach(u -> Optional.ofNullable(account).ifPresent(a -> {
                u.setSalesPerson(a.getSalesperson());
                u.setSalesPersonAccount(a.getAccount());
            }));

            totalList.addAll(users);
        }

    }

    private List<RemoteUserEnterpriseSimpleDto> searchOrdinaryUser (String parentLink, Integer queryMinLevel) {

        return employeeDao.getUserEnterpriseByParentLink(parentLink, entTypes)
                          .stream()
                          .filter(f -> filterMinLinkLength(f, parentLink, queryMinLevel))
                          .collect(Collectors.toList());
    }

    /**
     * 过滤符合条件的普通用户（基于层级深度和用户类型）
     *
     * @param child 待过滤的子用户节点
     * @param parentLink 父节点的层级索引链接（用于计算层级深度）
     * @param queryMinLevel 最小层级差要求（子节点需至少比父节点深该层级数）
     * @return true：子用户满足层级深度要求且属于普通用户类型；false：不满足
     */
    private boolean filterMinLinkLength (RemoteUserEnterpriseSimpleDto child, String parentLink, Integer queryMinLevel) {
        // 计算父节点的层级深度（通过统计分隔符"."数量确定）
        int minLinkNode = StringUtils.countMatches(parentLink, ".");
        // 计算子节点需满足的最小层级深度（父节点深度 + 最小层级差）
        int maxLinkNode = minLinkNode + queryMinLevel;

        // 计算子节点的实际层级深度（统计其索引链接中的分隔符"."数量）
        int indexParentLinkSeparatorCount = StringUtils.countMatches(child.getParentLink(), ".");

        // 过滤条件：
        // 1. 子节点层级深度 >= 最小要求层级深度（maxLinkNode）
        return indexParentLinkSeparatorCount >= maxLinkNode;
    }


    /**
     * 递归查询
     * @param node 当前节点
     * @param totalList 总列表
     */
    private void recursiveQuery (RemoteUserEnterpriseSimpleDto node, List<RemoteUserEnterpriseSimpleDto> totalList,Integer currentLevel,Integer maxLevel) {

        if (currentLevel > maxLevel) {
            return;
        }

        StatisticalAccountConstants account = StatisticalAccountConstants.getAccount(node.getUserId());

        if (CollectionUtils.isEmpty(node.getChildren())) {
            // 叶子节点：查找三级经销商用户
            List<RemoteUserEnterpriseSimpleDto> users = searchUser(node.getParentLink(), maxLevel);
            users.forEach(u -> Optional.ofNullable(account).ifPresent(a -> {
                u.setSalesPerson(a.getSalesperson());
                u.setSalesPersonAccount(a.getAccount());
            }));

            totalList.addAll(users);
        } else {

            // 非叶子节点：继续递归处理子节点
            node.getChildren().forEach(child -> recursiveQuery(child, totalList, currentLevel + 1, maxLevel));

            //处理当前节点
            List<RemoteUserEnterpriseSimpleDto> users = searchUser(node.getParentLink(), maxLevel);
            List<Long> userIds = totalList.stream().map(RemoteUserEnterpriseSimpleDto::getUserId).collect(Collectors.toList());
            // 过滤掉子节点的用户
            users.removeIf(u -> userIds.contains(u.getUserId()));

            users.forEach(u -> Optional.ofNullable(account).ifPresent(a -> {
                u.setSalesPerson(a.getSalesperson());
                u.setSalesPersonAccount(a.getAccount());
            }));

            totalList.addAll(users);
        }
    }

    /**
     * 往下查找三级
     * @param parentLink 当前节点父链
     * @param level 往下查询几级
     * @return 下级经销商用户
     */
    private List<RemoteUserEnterpriseSimpleDto> searchUser (String parentLink, Integer level) {
        return employeeDao.getUserEnterpriseByParentLink(parentLink, entTypes)
                .stream()
                .filter(f -> filterLinkLength(f.getParentLink(), parentLink, level))
                .collect(Collectors.toList());
    }

    /**
     * 筛选出符合条件的链接用户
     */
    private boolean filterLinkLength (String indexParentLink, String parentLink, Integer level) {
        //父节点分隔符
        int minLinkNode = StringUtils.countMatches(parentLink, ".");
        int maxLinkNode = minLinkNode + level;

        int indexParentLinkSeparatorCount = StringUtils.countMatches(indexParentLink, ".");
        return indexParentLinkSeparatorCount >= minLinkNode && indexParentLinkSeparatorCount <= maxLinkNode;
    }
    /**
     * 将扁平列表转换为多个父子关系的树形结构
     */
    public static List<RemoteUserEnterpriseSimpleDto> buildMultiTrees(List<RemoteUserEnterpriseSimpleDto> nodeList) {
        // 用于快速查找节点的哈希表
        Map<Long, RemoteUserEnterpriseSimpleDto> nodeMap = new HashMap<>();
        // 根节点列表（父节点ID为null或0的节点）
        List<RemoteUserEnterpriseSimpleDto> rootNodes = new ArrayList<>();

        // 第一步：将所有节点放入哈希表
        for (RemoteUserEnterpriseSimpleDto node : nodeList) {
            nodeMap.put(node.getUserId(), node);
        }

        // 第二步：构建树结构
        for (RemoteUserEnterpriseSimpleDto node : nodeList) {
            Long parentId = node.getParentId();
            // 如果父节点ID为null或0，表示该节点是根节点
            if (parentId == null || parentId == 0) {
                rootNodes.add(node);
            } else {
                // 从哈希表中查找父节点
                RemoteUserEnterpriseSimpleDto parentNode = nodeMap.get(parentId);
                if (parentNode != null) {
                    parentNode.addChild(node);
                } else {
                    // 父节点不存在，处理方式根据需求决定
                    log.info("父节点不存在，ID: " + parentId + "，子节点: " + node.getUserId());
                    rootNodes.add(node); // 作为根节点处理
                }
            }
        }
        return rootNodes;
    }

    public JsonResult<List<User>> queryByUserNameOrNamePageAndCount(Long entId, String condition, Integer rowCount, Integer pageNO){
        List<User> result=new ArrayList<User>();
        List<User> users = this.queryByUserNameOrName(condition);
        int startIndex = rowCount * (pageNO - 1);
        int endIndex = startIndex + rowCount -1;
        int count = -1;
        if(!CollectionUtils.isEmpty(users)){
            for(User user:users){
                /**鉴权*/
//                Boolean auth=treeService.GroupAuthCheck(userId, user.getUserId());
                boolean auth = this.checkEntAuth(entId, user.getUserId());
                if(auth){
                    count++;
                    if(count>=startIndex&&count<=endIndex) {
                        result.add(user);
                    }
                }
            }
        }
        if (!CollectionUtils.isEmpty(result)){
            result.sort(Comparator.comparingInt(o -> StringUtils.isBlank(o.getName())?0:o.getName().length()));
        }
        return JsonResponseUtil.succ(result, count+1);
    }

}
