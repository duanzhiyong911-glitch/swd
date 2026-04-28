package com.swd.ljdw.multimedia.mapper.core;

import com.swd.ljdw.multimedia.entity.dto.AttachmentBatch;
import com.swd.ljdw.multimedia.entity.dto.AttachmentBatchDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author admin
 */

@Mapper
@Component
public interface AttachmentBatchMapper{
    /**
     * 通过id查询
     *
     * @param id attachmentBatchId
     * @return 附件批次
     */
    AttachmentBatchDto selectById(String id);

    /**
     * 插入附件批次
     * @param AttachmentBatch
     */
    void insertAttachmentBatch(AttachmentBatch AttachmentBatch);

    /**
     * 插入
     * @param AttachmentBatch
     */
    void insert(AttachmentBatch AttachmentBatch);

    void updateExperienceAccountCaptureCreateTime(@Param("createTime") String createTime,
                                                  @Param("attachmentBatchIds") List<String> attachmentBatchIds);

}
