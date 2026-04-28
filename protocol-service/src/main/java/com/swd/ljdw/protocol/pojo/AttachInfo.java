package com.swd.ljdw.protocol.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author LSY
 * @since 2022/9/14
 */
@Data
@AllArgsConstructor
public class AttachInfo {
    private int infoId;
    private int infoLen;
    private byte[] infoData;
}
