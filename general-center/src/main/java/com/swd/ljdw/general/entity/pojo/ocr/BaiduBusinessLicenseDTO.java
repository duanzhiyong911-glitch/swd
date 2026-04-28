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
 * 营业执照识别dto
 */
@Data
public class BaiduBusinessLicenseDTO {

    @ApiModelProperty(value = "图片文件")
    private MultipartFile file;

    /**
     * 图像数据，base64编码后进行urlencode，要求base64编码和urlencode后大小不超过4M，最短边至少15px，最长边最大4096px,
     * 支持jpg/jpeg/png/bmp格式
     */
    @ApiModelProperty(value = "图片数据", hidden = true)
    private String image;

    /**
     * 图片完整URL，URL长度不超过1024字节，URL对应的图片base64编码后大小不超过4M，最短边至少15px，最长边最大4096px,
     * 支持jpg/jpeg/png/bmp格式，当image字段存在时url字段失效
     */
    @ApiModelProperty(value = "图片地址")
    private String url;

    /**
     * 是否开启风险类型功能，默认不开启，即：false。
     * - false：不开启
     * - true：开启
     */
    @ApiModelProperty(value = "是否开启风险类型功能",hidden = true)
    private String riskWarn;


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
