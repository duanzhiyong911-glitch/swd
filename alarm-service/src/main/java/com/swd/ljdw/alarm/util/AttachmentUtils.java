package com.swd.ljdw.alarm.util;

import com.swd.ljdw.api.pojo.multimedia.RemoteAttachmentDto;
import com.swd.ljdw.commons.constant.AttachmentConstant;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/3/24
 */
public class AttachmentUtils {

    private static final String COM = ".com/";

    private static final String NET = ".net/";

    private static final String ALI = "aliyuncs.com/";

    public static List<String> getAliPictureAndVideoPath(List<RemoteAttachmentDto> attachmentBatchDtos) {
        if (CollectionUtils.isEmpty(attachmentBatchDtos)) {
            return Collections.emptyList();
        }

        return attachmentBatchDtos.stream()
                .filter(v -> StringUtils.contains(v.getUrl(), ALI))
                .filter(v -> StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPEG)
                        || StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPG)
                        || StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_MP4))
                .map(v -> StringUtils.substring(v.getUrl(), StringUtils.indexOf(v.getUrl(), ALI) + ALI.length()))
                .filter(v -> BooleanUtils.isTrue(AliOSSUtil.isFileExist(v)))
                .collect(Collectors.toList());
    }

    public static List<String> getMinioPictureAndVideoPath(List<RemoteAttachmentDto> attachmentBatchDtos) {
        if (CollectionUtils.isEmpty(attachmentBatchDtos)) {
            return Collections.emptyList();
        }

        // 不包含 aliyuncs.com 则视为 minio
        return attachmentBatchDtos.stream()
                .filter(v -> !StringUtils.contains(v.getUrl(), ALI))
                .filter(v -> StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPEG)
                        || StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPG)
                        || StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_MP4))
                .map(v -> {
                    String searchStr = StringUtils.contains(v.getUrl(), NET) ? NET : COM;
                    return StringUtils.substring(v.getUrl(), StringUtils.indexOf(v.getUrl(), searchStr) + searchStr.length());
                })
                .collect(Collectors.toList());
    }
}
