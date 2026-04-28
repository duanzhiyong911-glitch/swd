package com.swd.ljdw.general.entity.pojo.ocr;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.general.util.Base64Util;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Objects;

/**
 * @author ch
 * @since 2023年7月21日
 * 身份证识别DTO
 */
@Data
public class BaiduIdCardDTO {
    @ApiModelProperty(value = "图片文件")
    private MultipartFile file;

    @ApiModelProperty(value = "图片数据", hidden = true)
    private String image;

    @ApiModelProperty(value = "图片地址")
    private String url;
    /**
     * -front：身份证含照片的一面
     * -back：身份证带国徽的一面
     */
    @ApiModelProperty(value = "身份证正反面（正:front/反:back）", required = true)
    private String idCardSide;


    public String getImage() {
        try {
            if (StrUtil.isEmpty(image) && Objects.nonNull(file)) {
                byte[] imgData = file.getBytes();
                String imgStr = Base64Util.encode(imgData);
                String imageRes = URLEncoder.encode(imgStr, "UTF-8");
                this.image = imageRes;
            }
            return image;
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
