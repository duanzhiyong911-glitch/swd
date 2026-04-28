package com.swd.ljdw.multimedia.service;


import com.swd.ljdw.multimedia.entity.dto.MergeVoiceAddConfigDTO;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceAddConfigVo;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceDelDTO;
import com.swd.ljdw.multimedia.entity.dto.Voice;

import javax.servlet.http.HttpServletResponse;

public interface MergeVoiceService {
    void insert(Voice voice);

    /**
     * 网关保存录音方法
     * @param voice
     */
    void gatewayVoiceInsert(Voice voice);

    /**
     * 合并录音事件
     * @param mergeVoiceEvent
     */
    void mergeVoiceFileEventHandle(Voice mergeVoiceEvent);

    void addSubVoiceConfig(MergeVoiceAddConfigDTO mergeVoiceConfig);

    MergeVoiceAddConfigVo getSubVoiceConfig(Long carId);

    void delMergeVoice(MergeVoiceDelDTO mergeVoiceDelDTO);

    void downloadBatch(MergeVoiceDelDTO mergeVoiceDelDTO, HttpServletResponse response);
}
