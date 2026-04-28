package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.dto.mid.UserDto;

import java.util.LinkedList;
import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/29 16:45
 */
public interface UserService {


    /**
     * 根据用户id查询
     * @param userId
     * @return
     */
    UserDto getByUserId(Long userId);

    /**
     * 根据用户id批量查询
     * @param userIds
     * @return
     */
    List<UserDto> getByUserIdBatch(List<Long> userIds);

    /**
     * 根据父id查询
     * @param parentId
     * @return
     */
    List<UserDto> getByParentId(Long parentId);

    /**
     * 获取所有子代理商ID，包括自己
     * @param userId
     * @return
     */
    List<Long> getAllChildId(Long userId);

    void checkPassword(UserDto user, String password);

    /**
     * 不用数据库递归的方式 获取所有的用户包括子集
     * @param sub 是否包含自身
     * @return 单车用户返回自身
     * @author: saiuna
     * @Date: 2021/1/25  16:46
     */
    List<Long> getChildIdByUser(UserDto user, boolean sub);

    /**
     * 获取直属下级的编号
     * @author saiuna
     * @Date: 2021/3/12  14:50
     */
    List<Long> getUserIdsByParentId(Long userId);

    List<UserDto> getByParentLink(Long userId);

    /**
     * 根据用户名或者登录名查询
     *
     * @param condition
     * @return
     */
    List<UserDto> queryByUserNameOrName(String condition);

    /***
     * 根据用户名、账号搜索
     * @param userId
     * @param condition
     * @param size
     * @return
     */
    List<UserDto> queryByUserNameOrNameType(Long userId, String condition, Integer size);

    /**
     * 检查是不是体验用户
     * @param user
     */
    void demoCheck(UserDto user);

    String getIndexParentLinkStr(Long userId);

    LinkedList<Long> getLinkedParentIdsWithOwn(Long userId);

    LinkedList<Long> getLinkedParentIdsWithoutOwn(Long userId);

    List<UserDto> getList(Integer pageIndex, Integer pageSize);

    List<Long> getAdminAndBizUserIds(Integer pageIndex, Integer pageSize);

    List<Long> getBusinessIdsByParentId(Long parentId);

    Boolean isAdmin(Long employeeId);

}
