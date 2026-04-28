package com.swd.ljdw.base.core.util;

import com.google.common.collect.Range;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

@Slf4j
public class VersionUtil {
    final static String NEGATIVE_INFINITY = "-∞";
    final static String POSITIVE_INFINITY = "+∞";
    final static String ROUND_START_BRACKET = "(";
    final static String ROUND_END_BRACKET = ")";
    final static String SQUARE_START_BRACKET = "[";
    final static String SQUARE_END_BRACKET = "]";
    final static String MULTI_RANGE_DELIMITER = "\\|\\|";

    // TODO app需要给saas的版本
    public static String SAAS_IOS_VERSION = "[%s,+∞)";
    public static String SAAS_ANDROID_VERSION = "[%s,+∞)";

    public static boolean match(String versionConfig, String version) {
        try {
            if (StringUtils.isBlank(versionConfig)) {
                return true;
            }
            if (StringUtils.isBlank(version)) {
                return false;
            }

            if (versionConfig.startsWith(ROUND_START_BRACKET) || versionConfig.startsWith(SQUARE_START_BRACKET)) {
                return multiRangeMatch(versionConfig, version);
            } else {
                return Arrays.asList(versionConfig.split(",")).contains(version);
            }
        } catch (Exception e) {
            log.error("version match error, versionConfig:{},version:{}",versionConfig,version,e);
            return false;
        }
    }

    private static boolean multiRangeMatch(String versionConfig, String version) {
        for (String s : versionConfig.split(MULTI_RANGE_DELIMITER)) {
            if(rangeMatch(s, version)) {
                return true;
            }
        }
        return false;
    }

    private static boolean rangeMatch(String versionConfig, String version) {
        VersionComparator reqVersion = new VersionComparator(version);
        String[] range = StringUtils.split(versionConfig.substring(1, versionConfig.length() - 1), ",");

        if (NEGATIVE_INFINITY.equals(range[0]) && POSITIVE_INFINITY.equals(range[1])) {
            return true;
        }

        VersionComparator v1;
        VersionComparator v2;
        if (versionConfig.startsWith(ROUND_START_BRACKET)) {
            if (NEGATIVE_INFINITY.equals(range[0])) {
                v1 = new VersionComparator(range[1]);
                if (versionConfig.endsWith(SQUARE_END_BRACKET)) {
                    return Range.atMost(v1).contains(reqVersion);
                }

                return Range.lessThan(v1).contains(reqVersion);
            }

            v1 = new VersionComparator(range[0]);
            v2 = new VersionComparator(range[1]);
            if (versionConfig.endsWith(SQUARE_END_BRACKET)) {
                if (POSITIVE_INFINITY.equals(range[1])) {
                    return false;
                }

                return Range.openClosed(v1, v2).contains(reqVersion);
            }

            if (POSITIVE_INFINITY.equals(range[1])) {
                return Range.greaterThan(v1).contains(reqVersion);
            }

            return Range.open(v1, v2).contains(reqVersion);
        }

        if (NEGATIVE_INFINITY.equals(range[0])) {
            return false;
        }

        v1 = new VersionComparator(range[0]);
        v2 = new VersionComparator(range[1]);
        if (versionConfig.endsWith(ROUND_END_BRACKET)) {
            if (POSITIVE_INFINITY.equals(range[1])) {
                return Range.atLeast(v1).contains(reqVersion);
            }

            return Range.closedOpen(v1, v2).contains(reqVersion);
        }

        if (POSITIVE_INFINITY.equals(range[1])) {
            return false;
        }

        return Range.closed(v1, v2).contains(reqVersion);
    }

}
