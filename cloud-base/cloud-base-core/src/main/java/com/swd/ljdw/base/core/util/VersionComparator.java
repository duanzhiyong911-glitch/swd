package com.swd.ljdw.base.core.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

/**
 * 版本号比较器
 */
public class VersionComparator implements Comparable<VersionComparator>{
    private String version;

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public VersionComparator(String version) {
        this.version = version;
    }

    @Override
    public int compareTo(VersionComparator o) {
        String version1 = this.version;
        String version2 = StringUtils.trimToEmpty(o.getVersion());

        if(StringUtils.isBlank(version1) && StringUtils.isBlank(version2)){
            return 0;
        }
        if(StringUtils.isBlank(version1)){
            return -1;
        }
        if(StringUtils.isBlank(version2)){
            return 1;
        }
        String[] vs1 = StringUtils.split(version1,"\\.");
        String[] vs2 = StringUtils.split(version2,"\\.");
        int len = Math.max(vs1.length, vs2.length);

        for (int i = 0; i < len; i++) {
            String v1 = parseValue(vs1, i);
            String v2 = parseValue(vs2, i);
            if (!StringUtils.equals(v1, v2)) {
                return NumberUtils.toInt(v1, 0) - NumberUtils.toInt(v2, 0);
            }
        }
        return 0;
    }

    @Override
    public String toString(){
        return version;
    }

    private static String parseValue(String[] s, int i) {
        String verStr = i >= s.length ? "0" : s[i];
        int index = verStr.indexOf('-');
        if (index != -1) {
            return verStr.substring(0,index);
        }
        return verStr;
    }

}
