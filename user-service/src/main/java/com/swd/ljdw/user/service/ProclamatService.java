package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.Proclamat;
import com.swd.ljdw.user.entity.pojo.query.ProclamatReq;
import com.swd.ljdw.user.entity.vo.EnterpriseVo;

import java.util.List;
import java.util.Map;

/**
 * 公告
 *
 * @author saiuna
 * @date 2020-12-18 15:19:19
 */
public interface ProclamatService  {

    /**
     * 获取列表
     * @author saiuna
     * @date 2020-12-18 15:19:19
     */
    List<Proclamat> getList(Map<String, Object> params);

    void update(Proclamat proclamat);

    Proclamat selectById(Long proclamatId);

    void insert(Proclamat proclamat);


    Integer getListCount(Map<String, Object> params);

    void removeByIds(Long[] asList);

    Integer getByUserListCount(Map<String, Object> map);

    List<Proclamat> getByUserList(Map<String, Object> map);

    /**
     * 获取未读公告数量
     * @author: saiuna
     * @Date: 2020/12/24  16:15
     */
    Integer getUnReadCount(Map<String, Object> map);

    /**
     * 获取总数
     */
    Integer getTotal();

    /**
     * 获取已读数量
     */
    Integer getReadCount(Map<String, Object> map);

    Proclamat popUp(ProclamatReq req, TokenUser user);

    void publish(Long proclamatId);

    void deleteByIds(Long[] proclamatIds);

    /**
     * 获取已读未删除数量
     */
    Integer getReadUnDelCount(Map<String, Object> map);

    List<EnterpriseVo> getRecipient(List<String> entIdList);

    String getRecipientInfoExcelUrl(TokenUser tokenUser);
}

