package com.swd.ljdw.protocol.protoJT808OBD2.pojo;

import com.swd.ljdw.protocol.pojo.VideoResourceList;
import lombok.Data;

import java.util.List;

@Data
public class JTVideoListInfo {


    /**
     * 流水号（对应查询音视频资源列表指令的流水号）
     */
    private int SerialNumber = 0;
    /**
     * 音视频资源总数（无符合条件的音视频资源，置为0）
     */
    private int FileCount = 0;
    /**
     * 音视频资源列表（见表23）
     */
    private List<VideoResourceList> FileList ;

}
