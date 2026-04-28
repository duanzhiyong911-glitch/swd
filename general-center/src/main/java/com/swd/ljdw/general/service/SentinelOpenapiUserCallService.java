package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.po.SentinelOpenapiUserCall;

import java.util.List;

/**
 * @author zcone
 */
public interface SentinelOpenapiUserCallService {

    /**
     * 根据id查询url
     * @param imageId 图片id
     * @return url
     */
    int insertBatch(List<SentinelOpenapiUserCall> sentinelOpenapiUserCalls);

    void userCallNumToDB();

}
