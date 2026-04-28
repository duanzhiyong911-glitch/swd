package com.swd.ljdw.commons.pojo.translate;

import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import lombok.Getter;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * @Description VideoUploadResultTranslation
 * @Author wangyi
 * @Date 2024-11-04
 */
@Getter
public enum VideoUploadResultTranslation {
    /** 视频格式转换失败 */
    VIDEO_FORMAT_CONVERSION_FAILED (370, "Video format conversion failed"),
    /**
     * 视频合并失败
     */
    VIDEO_MERGE_FAILED (371, "Video merge failed"),
    /** 用户手动删除*/
    USER_MANUALLY_DELETED (372, "User manually delete"),
    /**
     * 用户手动取消
     */
    USER_MANUALLY_CANCELED (373, "User manually cancel"),
    /**
     * 文件上传取消指令下发失败
     */
    FILE_UPLOAD_CANCEL_INSTRUCTION_DELIVERY_FAILED (374, "File upload cancel instruction delivery failed"),
    /**
     * 终端回复超时
     */
    TERMINAL_REPLY_TIMEOUT (375, "Terminal reply timeout"),
    /**
     * 用户未选择上传视频
     */
    USER_NOT_SELECT_UPLOAD_VIDEO (376, "Users did not choose to upload videos"),
    /**
     * 创建文件夹失败
     */
    CREATE_DIR_FAILED (377, "Create folder failed"),
    /**
     * 创建文件失败
     */
    TERMINAL_UPLOAD_FAILED (378, "Terminal upload failed"),
    /** 指令下发失败 */
    INSTRUCTION_DELIVERY_FAILURE(379, "Instruction delivery failure"),
    /** 终端不支持或回复失败 */
    TERMINAL_DOES_NOT_SUPPORT_OR_REPLY_FAILED(380, "Terminal does not support or reply failed")
    
    ;
    public static final List<Integer> TRANS_CODE_LIST;
    
    static {
        List<Integer> temp = new LinkedList<>();
        for (VideoUploadResultTranslation value : VideoUploadResultTranslation.values()) {
            temp.add(value.getTransCode());
        }
        TRANS_CODE_LIST = Collections.unmodifiableList(temp);
    }
    
    public static final TranslationTypeEnum TRANS_TYPE = TranslationTypeEnum.EXPORT;
    private final Integer transCode;
    
    private final String msg;
    
    VideoUploadResultTranslation(Integer transCode, String msg) {
        this.transCode = transCode;
        this.msg = msg;
    }
    
    public static Integer getTransCode(String msg) {
        for (VideoUploadResultTranslation value : VideoUploadResultTranslation.values()) {
            if (value.msg.equals(msg)) {
                return value.transCode;
            }
        }
        return null;
    }
}
