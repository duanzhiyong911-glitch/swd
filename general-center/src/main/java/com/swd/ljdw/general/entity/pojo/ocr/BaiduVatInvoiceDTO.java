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
 * 增值发票识别DTO
 */
@Data
public class BaiduVatInvoiceDTO {
    @ApiModelProperty(value = "图片文件", hidden = true)
    private MultipartFile file;

    @ApiModelProperty(value = "图片数据", hidden = true)
    private String image;

    @ApiModelProperty(value = "图片地址")
    private String url;

    @ApiModelProperty(value = "PDF文件")
    private MultipartFile pdfFile;

    @ApiModelProperty(value = "PDF数据", hidden = true)
    private String pdfFileData;

    @ApiModelProperty(value = "OFD文件", hidden = true)
    private MultipartFile ofdFile;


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

    public String getPdfFileData() {
        try {
            if (StrUtil.isEmpty(pdfFileData) && Objects.nonNull(pdfFile)) {
                byte[] imgData = pdfFile.getBytes();
                String imgStr = Base64Util.encode(imgData);
                String imageRes = URLEncoder.encode(imgStr, "UTF-8");
                this.pdfFileData = imageRes;
            }
            return pdfFileData;
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
