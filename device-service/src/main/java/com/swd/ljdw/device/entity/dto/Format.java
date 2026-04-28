package com.swd.ljdw.device.entity.dto;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.SourceErrorType;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/11/13
 */
@Slf4j
@Data
public class Format {
    private String timeFormat;
    private ArrFormat arrFormat;
    private StrFormat strFormat;
    private Map<String, String> strMap;

    public static String format(String formatStr, Object obj) {
        if (Objects.isNull(obj)) {
            return null;
        }
        Format format = JSON.parseObject(formatStr, Format.class);
        if (obj instanceof JSONArray) {
            return formatArr(formatStr, (JSONArray) obj, format);
        } else if (obj instanceof List){
            JSONArray objArr = listToJsonArray((List<Object>) obj);
            return formatArr(formatStr, objArr, format);
        } else {
            return formatSingle(format, obj);
        }
    }

    public static JSONArray listToJsonArray(List<Object> list) {
        JSONArray jsonArray = new JSONArray();
        for (Object item : list) {
            jsonArray.add(item);
        }
        return jsonArray;
    }

    private static String formatArr(String formatStr, JSONArray jsonArray, Format format) {
        ArrFormat arrFormat = format.getArrFormat();
        if (Objects.isNull(arrFormat)) {
            log.error("参数转换错误, formatStr:{}, jsonArray:{}", formatStr, JSON.toJSONString(jsonArray));
            throw new BaseException(SourceErrorType.SERVICE);
        }
        String[] strArr = new String[jsonArray.size()];
        for (int index = 0; index < jsonArray.size(); index++) {
            strArr[index] = formatSingle(format, jsonArray.get(index));
        }
        String separator = StringUtils.isBlank(arrFormat.getSeparator()) ? "" : arrFormat.getSeparator();
        String open = StringUtils.isBlank(arrFormat.getOpen()) ? "" : arrFormat.getOpen();
        String close = StringUtils.isBlank(arrFormat.getClose()) ? "" : arrFormat.getClose();
        return open + org.springframework.util.StringUtils.arrayToDelimitedString(strArr, StringUtils.isBlank(separator) ? "" : separator) + close;
    }

    private static String formatSingle(Format format, Object obj) {
        String res;
        if (StringUtils.isNotBlank(format.getTimeFormat())) {
            if (!(obj instanceof String)) {
                log.error("参数转换错误, formatStr:{}, obj:{}", JSON.toJSONString(format), JSON.toJSONString(obj));
                throw new BaseException(SourceErrorType.SERVICE);
            }
            res = DateUtil.format(DateUtil.parse((String) obj, "HH:mm:ss", "HH:mm", "yyyy-MM-dd", "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"), format.getTimeFormat());
        } else {
            res = Objects.toString(obj);
        }

        StrFormat strFormat = format.getStrFormat();
        if (Objects.nonNull(strFormat)) {
            if (Objects.isNull(strFormat.getLen())
                    || (StringUtils.isBlank(strFormat.getPre()) && StringUtils.isBlank(strFormat.getPost()))) {
                log.error("参数转换错误, formatStr:{}, obj:{}", JSON.toJSONString(format), JSON.toJSONString(obj));
                throw new BaseException(SourceErrorType.SERVICE);
            }
            if (StringUtils.isNotBlank(strFormat.getPre())) {
                res = StrUtil.fillBefore(res, strFormat.getPre().charAt(0), strFormat.getLen());
            } else {
                res = StrUtil.fillAfter(res, strFormat.getPost().charAt(0), strFormat.getLen());
            }
        }

        if (!CollectionUtils.isEmpty(format.getStrMap())) {
            res = format.getStrMap().getOrDefault(res, res);
        }
        return res;
    }
}
