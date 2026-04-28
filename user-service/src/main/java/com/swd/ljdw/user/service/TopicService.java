package com.swd.ljdw.user.service;


import com.swd.ljdw.user.entity.pojo.Topic;

import java.util.List;
import java.util.Map;

/**
 * 热点问题
 *
 * @author saiuna
 * @date 2020-12-14 09:00:10
 */
public interface TopicService {

    void deleteById(Long topicId);

    void insert(Topic record);

    Topic selectById(Long topicId);

    void update(Topic record);

    /**
     * 获取所有 后续考虑是否分页
     * @author: saiuna
     * @Date: 2020/12/14  13:40
     */
    List<Topic> getList(Map<String, Object> params);

    /**
     *首页热点问题罗列
     */
    List<Topic> getListByClick(String lang);

    /**
     * 批量删除
     * @author: saiuna
     * @Date: 2020/12/14  14:00
     */
    void removeByIds(List<Long> asList);

    /**
     * 有帮助 +1
     * @author: saiuna
     * @Date: 2020/12/16  15:02
     */
    void increaseUseFul(Long topicId);

    /**
     * 无帮助 +1
     * @author: saiuna
     * @Date: 2020/12/16  15:02
     */
    void increaseUseless(Long topicId);

    void increaseClickNum(Long topicId);

    Integer getListCount(Map<String, Object> params);

    String detailUrl(Long topicId, String acceptLanguage, String token);
}

