package com.swd.ljdw.multimedia.util;

import com.swd.ljdw.commons.constant.AttachmentConstant;
import com.swd.ljdw.multimedia.entity.dto.AttachmentBatchDto;
import org.apache.commons.lang.BooleanUtils;
import org.apache.commons.lang.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/3/24
 */
public class AttachmentUtils {

    private static final String ALI = "aliyuncs.com/";

    public static List<String> getAliPictureAndVideoPath(AttachmentBatchDto attachmentBatchDto) {
        if (Objects.isNull(attachmentBatchDto)) {
            return Collections.emptyList();
        }

        return attachmentBatchDto.getAttachmentList().stream()
                .filter(v -> StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPEG)
                        || StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_JPG)
                        || StringUtils.endsWithIgnoreCase(v.getPictureName(), AttachmentConstant.FORMAT_MP4))
                .map(v -> StringUtils.substring(v.getUrl(), StringUtils.indexOf(v.getUrl(), ALI) + ALI.length()))
                .filter(v -> BooleanUtils.isTrue(AliOSSUtil.isFileExist(v)))
                .collect(Collectors.toList());
    }

}
