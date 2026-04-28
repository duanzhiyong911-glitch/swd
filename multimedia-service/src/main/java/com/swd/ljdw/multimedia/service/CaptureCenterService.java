package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.multimedia.entity.dto.CaptureCenterRespVo;
import com.swd.ljdw.multimedia.entity.dto.PageDto;
import com.swd.ljdw.multimedia.entity.dto.req.CaptureCenterReqVo;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author ljy
 */
@Service
public interface CaptureCenterService {

    /**
     * 获取抓拍列表
     *
     * @param pageDto
     * @param captureCenterReqVo
     * @return
     */
    List<CaptureCenterRespVo> getCaptureList(PageDto pageDto, CaptureCenterReqVo captureCenterReqVo);

    /**
     * 删除附件
     * @param attachmentId 附件Id
     * @return 执行成功数量
     */
    Integer deleteAttachment(List<String> attachmentId);
}
