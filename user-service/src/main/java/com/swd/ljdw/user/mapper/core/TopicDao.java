package com.swd.ljdw.user.mapper.core;


import com.swd.ljdw.user.entity.pojo.Topic;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 热点问题
 * @author: saiuna
 * @Date: 2020/12/14  13:37
 */
public interface TopicDao {

    void deleteById(@Param("topicId") Long topicId);

    void insert(Topic record);

    Topic selectById(@Param("topicId") Long topicId);

    void update(Topic record);

    /**
     * 获取所有 后续考虑是否分页
     * @author: saiuna
     * @Date: 2020/12/14  13:40
     */
    List<Topic> getList(Map<String, Object> params);

    List<Topic> getListByClick(@Param("lang") String lang);

    /**
     * 批量删除
     * @author: saiuna
     * @Date: 2020/12/14  14:00
     */
    void removeByIds(@Param("array") List<Long> array);

    /**
     * 有帮助 +1
     * @author: saiuna
     * @Date: 2020/12/16  15:02
     */
    void increaseUseFul(@Param("topicId") Long topicId);

    void increaseClickNum(@Param("topicId") Long topicId);

    /**
     * 无帮助 +1
     * @author: saiuna
     * @Date: 2020/12/16  15:02
     */
    void increaseUseless(@Param("topicId") Long topicId);

    Integer getListCount(Map<String, Object> params);
}