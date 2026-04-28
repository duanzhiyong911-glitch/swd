package com.swd.ljdw.protocol.common.event;

import com.swd.ljdw.protocol.pojo.Multimedia;
import com.swd.ljdw.protocol.pojo.VideoList;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author LJY
 * @since 2022/10/29
 */
@Data
@AllArgsConstructor
public class VideoListEvent {
    private VideoList videoList;
}
