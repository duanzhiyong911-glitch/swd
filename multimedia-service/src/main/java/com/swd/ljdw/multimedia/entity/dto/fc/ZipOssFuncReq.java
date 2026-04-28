package com.swd.ljdw.multimedia.entity.dto.fc;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/6/29
 */
@Data
public class ZipOssFuncReq {
    /** 源目录 */
    private String sourceDir;
    /**
     * 源文件列表
     * 有指定源文件列表时，源目录会被忽略
     */
    private List<String> sourceFiles;
    /** 目标文件 */
    private String destFile;
    /** 操作的对象桶 */
    private String bucket;
}
