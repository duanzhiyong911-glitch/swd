package com.swd.ljdw.device.util;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LikeQueryUtil {

    private static final String IMEI = "imei";
    private static final String MACHINE_NAME = "machineName";
    private static final String CAR_NO = "carNO";
    private static final String SIM_NO = "simNO";

    static Pattern chinesePattern = Pattern.compile("[\u4e00-\u9fa5]");
    static Pattern numPattern = Pattern.compile("^[0-9]*$");

    public static String createOptimizeQuerySQL(boolean supportFuzzySearch, String queryName, String alias, String... columnNames) {
        if (StringUtil.isBlank(queryName) || columnNames == null || columnNames.length == 0) {
            return null;
        }
        /** 防止SQL注入 */
        queryName = queryName.replaceAll("'","");
        if(StringUtil.isBlank(queryName)){
            return null;
        }
        QueryInner queryInner = createOptimizeQuerySQL(queryName);
        JSONObject jsonObject = (JSONObject) JSONObject.toJSON(queryInner);
        StringBuilder stringBuilder = new StringBuilder();

        String likeSQL;
        for (String columnName : columnNames) {
            likeSQL = likeSQL(supportFuzzySearch, alias, columnName, jsonObject.getString(columnName));
            stringBuilder.append(likeSQL);
        }
        if (stringBuilder.length() != 0) {
            stringBuilder.replace(0, 4, "");
            stringBuilder.insert(0, " and (");
            stringBuilder.append(")");
        }
        return stringBuilder.toString();
    }

    /**
     * 构建模糊搜索的查询条件
     * @param queryName 搜索的字符串
     * @param alias 数据库别名
     * @param columnNames 模糊查询的列名
     * */
    public static String createOptimizeQuerySQL(String queryName, String alias, String... columnNames) {
        return createOptimizeQuerySQL(true, queryName, alias, columnNames);
    }

    /**
     * 优化查询
     */
    private static QueryInner createOptimizeQuerySQL(String queryName) {
        QueryInner queryInner = new QueryInner();
        // 1.包含中文，查询 MACHINE_NAME、CAR_NO
        if (isContainChinese(queryName)) {
            queryInner.machineName = queryName;
            queryInner.carNO = queryName;
            return queryInner;
        }
        // 2.不是纯数字，只查询CAR_NO、MACHINE_NAME
        if (!isNum(queryName)) {
            queryInner.machineName = queryName;
            queryInner.carNO = queryName;
            return queryInner;
        } else if (queryName.length() > 5) {
            // 3.是纯数字，但长度超过5位，只查询 IMEI、SIM_NO
            queryInner.machineName = queryName;
            queryInner.imei = queryName;
            queryInner.simNO = queryName;
            return queryInner;
        }

        //最终全部查询
        queryInner.machineName = queryName;
        queryInner.carNO = queryName;
        queryInner.imei = queryName;
        queryInner.simNO = queryName;
        return queryInner;
    }

    private static boolean isContainChinese(String str) {
        Matcher m = chinesePattern.matcher(str);
        if (m.find()) {
            return true;
        }
        return false;
    }

    private static boolean isNum(String str) {
        Matcher m = numPattern.matcher(str);
        if (m.find()) {
            return true;
        }
        return false;
    }

    private static String likeSQL(boolean supportFuzzySearch, String alias, String columnName, String value){
        if(StringUtil.isEmpty(value)){
            return "";
        }
        alias = StringUtil.isBlank(alias) ? "" : alias + ".";
        if(!supportFuzzySearch || IMEI.equals(columnName) || SIM_NO.equals(columnName)){
            return String.format(" or %s%s like '%s%%' or %s%sReverse like CONCAT(REVERSE('%s') , '%%')", alias, columnName, value, alias, columnName, value);
        }else {
            return String.format(" or %s%s like '%%%s%%'", alias, columnName, value);
        }
    }

    @Data
    static class QueryInner {
        private String imei;
        private String machineName;
        private String carNO;
        private String simNO;
    }
}
