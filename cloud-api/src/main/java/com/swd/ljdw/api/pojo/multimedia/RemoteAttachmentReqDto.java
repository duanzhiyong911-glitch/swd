package com.swd.ljdw.api.pojo.multimedia;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteAttachmentReqDto {

    private String attachmentBatchId;

    private List<String> attachmentBatchIds;

}


