package com.swd.ljdw.device.service;

import com.swd.ljdw.api.pojo.function.pack.RemoteRenewalCountForSaleArchive;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasVersionVo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author LSY
 * @since 2024/4/7
 */
public interface FunctionPackageService {
    /**
     * 查询续费的设备id列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 设备id列表
     */
    List<String> getRenewalImeiList(String startTime, String endTime);

    boolean hasOrder(Long batchId, List<Integer> operateTypeList);

    Map<Long, RemoteSaasVersionVo> getVersionMap(Set<Long> versionIds);

    RemoteSaasVersionVo getVersion(Long versionId);

    boolean checkSaasVersionAgentConfigExists(Long entId, Long versionId);

    List<RemoteSaasVersionVo> getVersionList(Set<Long> versionIds);

    List<RemoteRenewalCountForSaleArchive> getRenewalSaleArchiveList(String beginOfMonth, String endOfDate);
}
