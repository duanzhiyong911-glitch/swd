package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.pojo.device.RemoteUserVo;
import com.swd.ljdw.api.pojo.user.api.User;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.userdto.*;
import com.swd.ljdw.base.core.config.FeignConfig;
import com.swd.ljdw.commons.pojo.DataPermissions;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 11:30
 */
@FeignClient(name = "user-service", path = RemoteUserService.PATH,configuration = FeignConfig.class)
public interface RemoteUserService {

    String PATH = "/user";

    /**
     * 根据用户id查询用户信息
     * @param userId 用户id
     * @return RemoteUserResDto
     */
    @GetMapping("/getByUserId")
    JsonResult<RemoteUserResDto> getByUserId(@RequestParam("userId") Long userId);

    /* 修改密码 */
    @PostMapping("/updatePsw")
    JsonResult<Void> updatePsw(@RequestParam("oldPassword") String oldPassword, @RequestParam("newPassword") String newPassword);

    /**
     * 获取所有下级用户id（含自己）
     * @param userId 用户id
     * @return RemoteChildIdResDto
     */
    @GetMapping("/getAllChildId")
    JsonResult<RemoteChildIdResDto> getAllChildId(@RequestParam("entId") Long entId);


    /**
     * 根据用户id获取用户父级链路
     * @param userId
     * @return String
     */
    @GetMapping("/getIndexParentLinkStr")
    JsonResult<String> getIndexParentLinkStr(@RequestParam("entId") Long entId);

    /**
     * 根据用户id查询用户信息
     * @param userId
     * @return
     */
    @GetMapping("/getByParentLink")
    JsonResult<List<RemoteUserResDto>> getByParentLink(@RequestParam("userId") Long userId);

    /**
     * 查询下级所有用户Id
     * @param userResDto
     * @param sub
     * @return
     */
    @GetMapping("/getChildIdByUser")
    JsonResult<List<Long>> getChildIdByUser(@SpringQueryMap RemoteUserResDto userResDto,@RequestParam("sub") Boolean sub);


    /**
     * 根据用户id列表查询用户列表
     * @param userIds
     * @return
     */
    @GetMapping("/getNameAndUserId")
    JsonResult<List<RemoteUserResDto>> getNameAndUserId(@RequestParam("userIds") Collection<Long> userIds);


    /**
     * 获取最大用户id
     * @param dto
     * @return
     */
    @GetMapping("/customUserCheck")
    JsonResult<Boolean> customUserCheck(@SpringQueryMap RemoteUserResDto dto);

    /**
     * 根据用户id列表查询所有子用户id列表（含当前父级用户id）
     * @param userIds
     * @return
     */
    @GetMapping("/getChildIdsByParentIds")
    JsonResult<List<Long>> getChildIdsByParentIds(@RequestParam("userIds") List<Long> userIds);

    /**
     * 根据用户id列表查询用户列表
     * @param userIds
     * @return
     */
    @GetMapping("/getByUserIdBatch")
    JsonResult<List<RemoteUserResDto>> getByUserIdBatch(@RequestParam("userIds") List<Long> userIds);

    /**
     * 根据用户id列表查询用户列表
     * @return
     */
    @GetMapping("/findMaxUserId")
    JsonResult<Long> findMaxUserId();

    /**
     * 校验用户创建围栏出围栏断油电权限
     * @param userId
     * @return
     */
    @GetMapping("/supportControlOil")
    JsonResult<Boolean> supportControlOil(@RequestParam("userId") Long userId);

    /**
     * 校验体验用户
     * @param dto
     * @return
     */
    @GetMapping("/demoCheck")
    JsonResult<Boolean> demoCheck(@SpringQueryMap RemoteUserResDto dto);

    /**
     * 根据用户id更新接收下级告警标识
     * @param dto
     * @return
     */
    @PostMapping("/updateSubAlarm")
    JsonResult<Integer> updateSubAlarm(@RequestBody RemoteUserResDto dto);

    /**
     * 根据name获取用户信息
     * @param dto
     * @return
     */
    @GetMapping("/getByName")
    JsonResult<RemoteUserResDto> getByName(@RequestParam("name") String name);

    /**
     * 根据父级id查询用户信息
     * @param parentId
     * @return
     */
    @GetMapping("/getByParentId")
    JsonResult<List<RemoteUserResDto>> getByParentId(@RequestParam("parentId") Long parentId);

    /**
     * 根据父级id查询用户id列表
     * @param parentId
     * @return
     */
    @GetMapping("/getUserIdsByParentId")
    JsonResult<List<Long>> getUserIdsByParentId(@RequestParam("parentId") Long parentId);

    /**
     * 根据用户登录名/昵称查询用户信息
     * @param condition
     * @return
     */
    @GetMapping("/queryByUserNameOrName")
    JsonResult<List<RemoteUserResDto>> queryByUserNameOrName(@RequestParam("condition") String condition);

    /**
     * 根据组织名称模糊查询（带limit）
     * @param condition 组织名称
     * @param size 返回条目
     * @param entId 所属组织id
     * @return
     */
    @GetMapping("/queryByEntName")
    JsonResult<List<RemoteUserResDto>> queryByEntName(@RequestParam("condition") String condition,
                                                      @RequestParam("size") Integer size,
                                                      @RequestParam("entId") Long entId);

    @GetMapping("/checkPassword")
    JsonResult checkPassword(@SpringQueryMap RemoteUserResDto dto,@RequestParam("password") String password);

    @GetMapping("/getLinkedParentIdsWithOwn")
    JsonResult<LinkedList<Long>> getLinkedParentIdsWithOwn(@RequestParam("userId") Long userId);

    @GetMapping("/getLinkedParentIdsWithoutOwn")
    JsonResult<LinkedList<Long>> getLinkedParentIdsWithoutOwn(@RequestParam("userId") Long userId);

    @PostMapping("/getList")
    JsonResult<List<RemoteUserResDto>> getList(@RequestParam(value = "pageIndex", defaultValue = "1") Integer pageIndex,
                                               @RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize);

    @GetMapping("/getAdminAndBizUserIds")
    JsonResult<List<Long>> getAdminAndBizUserIds(@RequestParam("pageIndex") Integer pageIndex, @RequestParam("pageSize") Integer pageSize);

    @GetMapping("/getBusinessIdsByParentId")
    JsonResult<List<Long>> getBusinessIdsByParentId(@RequestParam("parentId") Long parentId);

    @GetMapping("/isAdmin")
    JsonResult<Boolean> isAdmin(@RequestParam("employeeId") Long employeeId);

    /**
     * 根据对象类型获取对象列表
     * @param type 对象类型（1.组织 2.部门）
     * @return JsonResult<List<Long>>
     */
    @GetMapping("getAllObjectId")
    JsonResult<List<Long>> getAllObjectId(@RequestParam("type") Integer type);

    /**
     * 根据对象类型获取对象列表
     * @param type 对象类型（1.组织 2.部门）
     * @return JsonResult<List<Long>>
     */
    @GetMapping("getAllObjectDto")
    JsonResult<List<RemoteObjectDto>> getAllObjectDto(@RequestParam("type") Integer type);

    /**
     * 用户活跃度 数量  （包含下级，排除车辆用户）
     * @return List<RemoteUserCount>
     */
    @GetMapping("findLivelyUserCountAll")
    JsonResult<List<RemoteUserCount>> findLivelyUserCountAll();
    @GetMapping("findUserCountAll")
    JsonResult<List<RemoteUserCount>> findUserCountAll();

    @PostMapping("/getResourceFkId")
    JsonResult<RemoteFkIdResDto> getResourceFkId(@RequestBody RemoteGetResourceFkIdDto remoteGetResourceFkIdDto);
    /**
     * 获取数据权限范围
     * @param tokenUser tokenUser
     * @param subFlag true:全部下级 false:直属下级
     * @return DataPermissions
     */
    @PostMapping("/getDataPermissions")
    JsonResult<DataPermissions> getDataPermissions(@RequestBody TokenUser tokenUser, @RequestParam("subFlag") Boolean subFlag);

    /**
     * 获取配置关联实体
     *  saas用户返回对应部门
     *  单设备用户返回对应设备
     *  C端用户返回对应用户
     * @param tokenUser
     * @return
     */
    @PostMapping("/getConfigFkId")
    JsonResult<RemoteFkIdResDto> getConfigFkId(@RequestBody TokenUser tokenUser);

    @PostMapping("/checkDeviceAuth")
    JsonResult<Boolean> checkDeviceAuth(@RequestBody TokenUser user, @RequestParam("carId") Long carId);

    @PostMapping("/checkDeviceAuthByEntId")
    JsonResult<Boolean> checkDeviceAuthByEntId(@RequestParam("entId") Long entId, @RequestParam("carId") Long carId);

    @PostMapping("/checkEntDeviceAuth")
    JsonResult<Boolean> checkDeviceAuth(@RequestBody RemoteEnterprise enterprise, @RequestParam("belongEntId") Long belongEntId);

    @PostMapping("/updateSubAlarmFeign")
    void updateSubAlarmFeign(@RequestParam("subAlarm") Boolean subAlarm, @RequestBody TokenUser user);

    @PostMapping("/checkEntAuth")
    JsonResult<Boolean> checkEntAuth(@RequestBody TokenUser user, @RequestParam("entId") Long entId);

    @GetMapping("/checkEntAuthByEntId")
    JsonResult<Boolean> checkEntAuthByEntId(@RequestParam("entId") Long entId, @RequestParam("targetEntId") Long targetEntId);
    
    @PostMapping("/checkDeviceAuthBatch")
    JsonResult<Boolean> checkDeviceAuthBatch(@RequestBody TokenUser tokenUser, @RequestParam("carIds") List<Long> carIds);
    
    @PostMapping("/filterUserAuth")
    JsonResult<List<Long>> filterUserAuth(@RequestBody TokenUser user, @RequestParam("carIds") List<Long> carIds);

    @GetMapping("/loginApi")
    JsonResult<User> loginApi(@RequestParam("name") String name, @RequestParam("password") String password, @RequestParam("timeZoneSecond") Integer timeZoneSecond, @RequestParam("lang") String lang, @RequestParam("ip") String ip, @RequestParam("userAgent") String userAgent, @RequestParam("clientType") String clientType);

    @PostMapping("/getByUserIdApi")
    JsonResult<RemoteUserVo> getByUserIdApi(@RequestBody TokenUser tokenUser, @RequestParam(value = "userId", required = false) Long userId);

    @GetMapping("/getUserByAccounts")
    JsonResult<List<RemoteUserEnterpriseSimpleDto>> getUserByAccounts (@RequestParam ("accounts") List<String> accounts, @RequestParam ("queryMaxLevel") Integer queryMaxLevel);

    @GetMapping("/getOrdinaryUserByAccounts")
    JsonResult<List<RemoteUserEnterpriseSimpleDto>> getOrdinaryUserByAccounts (@RequestParam ("accounts") List<String> accounts, @RequestParam ("queryMinLevel") Integer queryMinLevel);
}
