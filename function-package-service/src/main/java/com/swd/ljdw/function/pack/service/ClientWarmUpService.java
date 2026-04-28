package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.function.pack.entity.pojo.activity.vo.GetActivityPopupVO;
import com.swd.ljdw.function.pack.entity.pojo.activity.vo.ListLabelVO;
import com.swd.ljdw.function.pack.entity.pojo.activity.vo.MenuButtonIconVO;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;

import java.util.List;

/**
 * @author yanzu
 * @description 活动预热
 * @create 2023-10-13 09:44
 **/
public interface ClientWarmUpService {
    /**
     * 开始活动
     * @param user
     */
    void startActivity(ToClientUser user);

    /**
     * 活动弹窗
     *
     * @return
     */
    GetActivityPopupVO getActivityPopup(ToClientUser user);

    /**
     * 用户不再弹窗
     * @param user
     * @param popupId
     */
    void noLongerPopup(ToClientUser user, Integer popupId);

    /**
     * 获取首页菜单图标
     * @param toClientUser
     * @return
     */
    List<MenuButtonIconVO> getMenuButtonIcon(ToClientUser toClientUser);

    /**
     * 获取列表标签
     * @param toClientUser
     * @return
     */
    List<ListLabelVO> getListLabel(ToClientUser toClientUser);

    /**
     * 活动到期时间
     * @return
     */
    Long countdown();
}
