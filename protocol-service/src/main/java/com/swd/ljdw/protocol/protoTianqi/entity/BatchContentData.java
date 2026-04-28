package com.swd.ljdw.protocol.protoTianqi.entity;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Builder
@Accessors(chain = true)
public class BatchContentData {
    /**
     * 卫星模组id
     */
    private String satelliteId;

    /**
     * 分段的 ContentData 列表（每段 20 字节）
     */
    private List<ContentData> contentData;
}


