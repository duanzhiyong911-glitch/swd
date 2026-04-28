package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.entity.pojo.Topic;
import com.swd.ljdw.user.mapper.core.TopicDao;
import com.swd.ljdw.user.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * 热点问题
 * @author: saiuna
 * @Date: 2020/12/14  13:52
 */
@Service("topicService")
@RefreshScope
public class TopicServiceImpl  implements TopicService {

    @Autowired
    private TopicDao topicDao;
    @Value("${web.url.topicDetail}")
    private String topicDetailUrlTemplate;


    @Override
    public void deleteById(Long topicId) {
        topicDao.deleteById(topicId);
    }

    @Override
    public void insert(Topic record) {
        topicDao.insert(record);
    }

    @Override
    public Topic selectById(Long topicId) {
        return topicDao.selectById(topicId);
    }

    @Override
    public void update(Topic record) {
        topicDao.update(record);
    }

    @Override
    public List<Topic> getList(Map<String, Object> params) {
        return topicDao.getList(params);
    }

    @Override
    public List<Topic> getListByClick(String lang) {
        return topicDao.getListByClick(lang);
    }

    @Override
    public void removeByIds(List<Long> arrary) {
        topicDao.removeByIds(arrary);
    }

    @Override
    public void increaseUseFul(Long topicId) {
        topicDao.increaseUseFul(topicId);
    }

    @Override
    public void increaseUseless(Long topicId) {
        topicDao.increaseUseless(topicId);
    }

    @Override
    public void increaseClickNum(Long topicId) {
        topicDao.increaseClickNum(topicId);
    }

    @Override
    public Integer getListCount(Map<String, Object> params) {
        return topicDao.getListCount(params);
    }

    @Override
    public String detailUrl(Long topicId, String acceptLanguage, String token) {
        return String.format(topicDetailUrlTemplate, topicId, acceptLanguage, token);
    }

}