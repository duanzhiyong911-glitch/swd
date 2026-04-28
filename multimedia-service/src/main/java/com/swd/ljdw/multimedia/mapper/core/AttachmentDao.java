package com.swd.ljdw.multimedia.mapper.core;

import com.swd.ljdw.multimedia.entity.dto.Attachment;
import com.swd.ljdw.multimedia.entity.po.AttachmentPo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
/**
 * @author admin
 */
@Mapper
public interface AttachmentDao {
	/**
	 * 插入
	 * @param attachment
	 */
	void insert(Attachment attachment);

	void insertBatch(List<Attachment> list);

	void update(Attachment attachment);

	/**
	 * 通过附件批次id查询
	 *
	 * @param attachmentBatchId 附件批次id
	 * @return 附件列表
	 */
	List<Attachment> selectByAttachmentBatchId(@Param("attachmentBatchId") String attachmentBatchId);

	/**
	 * 通过附件批次id查询附件
	 * @param attachmentBatchId
	 * @return
	 */
	List<AttachmentPo> getByAttachBatchId(String attachmentBatchId);

	/**
	 * 通过附件批次id查询附件
	 * @param attachmentBatchIds
	 * @return
	 */
	List<AttachmentPo> listByAttachBatchIds(@Param("attachmentBatchIds")List<String> attachmentBatchIds);
}