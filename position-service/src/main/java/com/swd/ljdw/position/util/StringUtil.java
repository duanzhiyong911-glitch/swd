package com.swd.ljdw.position.util;

import cn.hutool.core.util.StrUtil;

import java.lang.reflect.Constructor;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 字符串实体类
 *
 * @author Leon
 * 2014-4-11 上午11:42:24
 */
public class StringUtil {

    /**
     * 字符串转List，使用separator分隔
     */
    public static <T> List<T> getList(String params, String separator, Class<T> clazz) {
        List<T> result = new LinkedList<>();
        if (params != null && params.trim().length() > 0) {
            String[] arr = params.split(separator);
            for (String s : arr) {
                if (StrUtil.isBlank(s)) {
                    continue;
                }
                try {
                    Constructor<T> constructor = clazz.getConstructor(String.class);
                    T t = constructor.newInstance(s);
                    result.add(t);
                } catch (Exception e) {
                    throw new RuntimeException("不支持转换的类型：" + clazz.getName());
                }
            }
        }
        return result;
    }

    /**
     * 分解字符串(整形)
     */
    public static List<Integer> getIntegerList(String param) {
        if (StringUtil.isBlank(param)) {
            return new ArrayList<>();
        }

        String[] params = param.trim().split(",");
        List<Integer> resultList = new ArrayList<>();
        for (String par : params) {
            resultList.add(Integer.parseInt(par));
        }

        return resultList;
    }

    /**
     * 分解字符串(Long)
     */
    public static List<Long> getLongListByPoint(String param) {
        if (StringUtil.isBlank(param)) {
            return new ArrayList<>();
        }
        String[] params = param.trim().split("\\.");
        List<Long> resultList = new ArrayList<>();
        for (String parm : params) {
            if (StringUtil.isEmpty(parm)) {
                continue;
            }
            resultList.add(Long.parseLong(parm));
        }

        return resultList;
    }

    /**
     * 分解字符串(Long)
     */
    public static List<Long> getLongList(String param) {
        if (StringUtil.isBlank(param)) {
            return new ArrayList<>();
        }

        String[] params = param.trim().split(",");
        List<Long> resultList = new ArrayList<>();
        for (String parm : params) {
            resultList.add(Long.parseLong(parm));
        }

        return resultList;
    }

    /**
     * 构造字符串
     */
    public static String getListString(List<Integer> ids) {
        if (ids == null) {
            return null;
        }

        StringBuffer result = new StringBuffer();

        for (int i = 0, length = ids.size(); i < length; i++) {
            result.append(ids.get(i));

            if (i != (length - 1)) {
                result.append(",");
            }
        }

        return result.toString();
    }

    /**
     * 构造字符串
     */
    public static String getLongListString(List<Long> ids) {
        StringBuffer result = new StringBuffer();

        for (int i = 0, length = ids.size(); i < length; i++) {
            result.append(ids.get(i));

            if (i != (length - 1) && length > 1) {
                result.append(",");
            }
        }

        return result.toString();
    }

    /**
     * 通用集合构造字符串-- 仅限基础类型(字符串需要额外补充 单引号， 改用其他)
     *
     * @author saiuna
     * @Date: 2021/3/24  15:17
     */
    public static String getCollectToString(Collection collect) {
        StringJoiner result = new StringJoiner(",");
        collect.forEach(e -> result.add(e.toString()));
        return result.toString();
    }

    /**
     * 通用集合构造字符串-- 带单引号
     *
     * @author saiuna
     * @Date: 2021/3/24  15:17
     */
    public static String getCollecToStringWithApostrophe(Collection collect) {
        StringJoiner result = new StringJoiner(",");
        collect.forEach(e -> result.add("'" + e + "'"));
        return result.toString();
    }

    /**
     * 构造字符串
     */
    public static String getListStringLong(List<Long> ids) {
        StringBuffer result = new StringBuffer();

        for (int i = 0, length = ids.size(); i < length; i++) {
            result.append(ids.get(i));

            if (i != (length - 1)) {
                result.append(",");
            }
        }

        return result.toString();
    }

    /**
     * 构造字符串
     */
    public static String getArrayListString(List<String> paramList) {
        StringBuffer result = new StringBuffer();

        for (int i = 0, length = paramList.size(); i < length; i++) {
            result.append("'" + paramList.get(i) + "'");

            if (i != (length - 1)) {
                result.append(",");
            }
        }

        return result.toString();
    }

    /**
     * 构造字符串
     */
    public static String getArrayList(List<String> paramList) {
        StringBuffer result = new StringBuffer();

        for (int i = 0, length = paramList.size(); i < length; i++) {
            result.append(paramList.get(i));
            if (i != (length - 1)) {
                result.append(",");
            }
        }

        return result.toString();
    }


    /**
     * 构造HTTP字符串
     */
    public static String getArrayListStringHttp(List<String> paramList) {
        StringBuffer result = new StringBuffer();

        for (int i = 0, length = paramList.size(); i < length; i++) {
            result.append(paramList.get(i));

            if (i != (length - 1)) {
                result.append(",");
            }
        }

        return result.toString();
    }

    /**
     * 分解字符串（double）
     */
    public static List<Double> getDoubleList(String param) {
        String[] params = param.split(",");
        List<Double> resultList = new ArrayList<Double>();
        for (String par : params) {
            resultList.add(Double.parseDouble(par));
        }

        return resultList;
    }

    /**
     * 获取六位随机数
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public static String getAuthCode() {
        String str = "0123456789";
        Random random = new Random();
        StringBuffer sb = new StringBuffer();
        @SuppressWarnings("rawtypes")
        List list = new ArrayList();
        while (sb.length() < 6) {
            int number = random.nextInt(10);
            if (sb.length() > 0 && !"0".equals(sb.substring(0, 1))) {
                int n = 0;
                for (int i = 0; i < list.size(); i++) {
                    if (!((Object) number).equals(list.get(i))) {
                        n++;
                    }
                }
                if (n == sb.length()) {
                    sb.append(str.charAt(number));
                    list.add(number);
                }
            } else {
                if (!"0".equals(String.valueOf(str.charAt(number)))
                        && sb.length() == 0) {
                    sb.append(str.charAt(number));
                    list.add(number);
                }
            }
        }

        return sb.toString();
    }

    /**
     * 判断字符串是否为数字
     *
     * @param str
     * @return
     */
    public static boolean isNumeric(String str) {
        Pattern pattern = Pattern.compile("[0-9]*");
        return pattern.matcher(str).matches();
    }

    /**
     * 判断是不是手机号码
     *
     * @param mobiles
     * @return
     */
    public static boolean isMobileNO(String mobiles) {
        Pattern p = Pattern.compile("^((13[0-9])|(15[^4,\\D])|(18[0-9]))\\d{8}$");
        Matcher m = p.matcher(mobiles);
        return m.matches();
    }

    /**
     * 获取uuid
     */
    public static String getUUID() {
        return UUID.randomUUID().toString();
    }

    public static String getSimpleUUID() {
        return UUID.randomUUID().toString().replace("-", "").toUpperCase();
    }

    public static boolean isBlank(String str) {
        int strLen;
        if (str == null || (strLen = str.length()) == 0) {
            return true;
        }
        for (int i = 0; i < strLen; i++) {
            if ((Character.isWhitespace(str.charAt(i)) == false)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 检查字符串是否为空
     *
     * @param str
     * @return
     */
    public static boolean isBlank(String... str) {
        boolean flag = false;
        for (String s : str) {
            flag = isBlank(s);
        }
        return flag;
    }

    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }

    public static boolean isEmpty(String str) {
        return str == null || str.length() == 0;
    }

    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }

}
