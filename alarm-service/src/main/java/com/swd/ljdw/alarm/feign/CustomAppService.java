package com.swd.ljdw.alarm.feign;

public interface CustomAppService {

    /**
     * 根据企业id查找域名
     *
     * @param entId 企业 id
     * @return
     */
    String getAppDomainName(Long entId);

}