package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

/**
 * @author LSY
 * @since 2022/11/10
 */
@Data
public class AttachDataMsg {
    private String fileName;
    private Long offset;
    private Long length;
    private byte[] data;
}
