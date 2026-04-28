package com.swd.ljdw.multimedia.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceLogDto;
import com.swd.ljdw.multimedia.entity.po.VoiceMergeLog;

import java.util.List;


/**
 * <p>
 * 服务类
 * </p>
 *
 * @author ch
 * @since 2024-10-12
 */
public interface VoiceMergeLogService extends IService<VoiceMergeLog> {

    List<VoiceMergeLog> list(MergeVoiceLogDto params);

}
