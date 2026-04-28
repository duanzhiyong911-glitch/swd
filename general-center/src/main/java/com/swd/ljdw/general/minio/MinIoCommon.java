package com.swd.ljdw.general.minio;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.util.StringUtil;
import org.springframework.web.multipart.MultipartFile;

import java.util.StringJoiner;

/**
 * 通用工具类
 *
 * @author: saiuna
 * @Date: 2020/12/11  9:13
 */
public class MinIoCommon {

    /**分隔符*/
    private static final String SPLIT_SYMBOL = "_";

    /**日期模式*/
    private static final String TIME_PATTERN ="yyyyMMddHHmmss";


    /***
     * 获取格式化的文件名称
     * @param key
     * @param suffix 文件后缀名称  >> 示例 png,无需带符号"."
     * @return yyyyMMddHHmmss_key.suffix  >> 示例 20201211100135_key.png
     * @author: saiuna
     * @Date: 2020/12/11  9:13
     */
    public static String getFileName(String key, String suffix) {
        key = StringUtil.isBlank(key) ? "ljdw" : key;
        if (!suffix.contains(".")) {
            suffix = "." + suffix;
        }

        String stringRandom = getStringRandom(16);
        return new StringJoiner("")
                .add(DateTimeUtil.getFormatTime(TIME_PATTERN))
                .add(SPLIT_SYMBOL)
                .add(key)
                .add(SPLIT_SYMBOL)
                .add(stringRandom)
                .add(suffix).toString();
    }

    /**
     * 生成指定大小有大小写字母及数组组成的随机字符串
     * @param len 指定大小，必须大于0，  默认16位
     * @author: saiuna
     * @Date: 2020/12/11  10:36
     */
    public static String getStringRandom(int len) {
        len = len > 0 ? len : 16;
        int f =0;
        char[] pwd = new char[len];
        for(int i = 0 ; i<len;i++){
            //随机生成0，1，2三个数中的一个f，作为判断条件
            f = (int)(Math.random()*3);
            //System.out.println(f);
            if(f==0){
                //生成0-9之间的随机数字
                pwd[i] = (char)('0'+Math.random()*10);
                continue;
            }
            if(f==1){
                //随机生成一个小写字母
                pwd[i] = (char)('a'+ Math.random()*26);
                continue;
            }
            //随机生成一个大写字母
            pwd[i] =(char)('A'+Math.random()*26);
        }
        return new String(pwd);
    }

    /**
     * 检测图像文件是否合法
     * @param maxSize 最大长度
     * @param unit 单位， 默认"M"
     * @author: saiuna
     * @Date: 2020/12/29  14:54
     */
    public static void checkImageFileIllage(MultipartFile multipartFile, int maxSize, String unit,String lang) {
        unit = StringUtil.isBlank(unit) ? "M" : unit;
        if (multipartFile == null) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        String tempFileName = multipartFile.getOriginalFilename();
        if (ValidatorUtils.validImage(tempFileName)) {
            throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
        }

        if (!ValidatorUtils.checkFileSize(multipartFile.getSize(), maxSize, unit)) {
            throw new BaseException(DetailedErrorType.FILE_SIZE_ERROR);
        }
    }


}
