package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

/**
 * @author LSY
 * @since 2022/11/30
 */
@Data
public class AttachFileChunkMsg {
    private String fileName;
    private Integer chunk;

}
