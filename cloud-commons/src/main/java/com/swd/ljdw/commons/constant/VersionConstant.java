package com.swd.ljdw.commons.constant;

/**
 * @author zcone
 */
public class VersionConstant {

    /**
     * 1860929710008070146 视频版
     * 1860929660452372481 标准版
     * 1860929618597408770 专业版
     * 1860929554646859778 基础版
     *
     * 基础版ID
     */
    public static final Long BASE_VERSION_ID = 1860929554646859778L;

    /**
     * 专业版ID
     */
    public static final Long PROFESSION_VERSION_ID = 1860929618597408770L;

    /**
     * 标准版ID
     */
    public static final Long STANDAR_VERSION_ID = 1860929660452372481L;
    /**
     * 视频Pro版ID
     */
    public static final Long VIDEO_VERSION_ID = 1860929710008070146L;

    /**
     * 基础版终生版周期ID
     */
    public static final Long BASE_PERIOD_LIFETIME_ID = 1850743859122831362L;

    /**
     * 标准版
     */
    public static final Integer STANDAR_VERSION = 1;
    /**
     * 基础版
     */
    public static final Integer BASE_VERSION = 2;
    /**
     * 专业版
     */
    public static final Integer PROFESSION_VERSION = 3;
    /**
     * 视频版
     */
    public static final Integer VIDEO_VERSION = 4;

    public static class VersionType {
        /** 免费使用 */
        public static final Integer FREE = 1;
        /** 付费购买 */
        public static final Integer CHARGE = 2;
    }

    public static class VersionStatus {
        /** 1.未启用 */
        public static final Integer NO_ENABLE = 1;
        /** 2.启用中 */
        public static final Integer ENABLE = 2;
        /**
         * 3.已到期
         */
        public static final Integer EXPIRED = 3;
    }

    public static class VersionDel {
        /** 1.删除 */
        public static final Integer DELETE = 1;
        /** 2.未删除 */
        public static final Integer NOT_DELETE = 0;
    }

    public static Integer getPackVersion(Long versionId) {
        if (versionId.equals(STANDAR_VERSION_ID)) {
            return STANDAR_VERSION;
        } else if (versionId.equals(BASE_VERSION_ID)) {
            return BASE_VERSION;
        } else if (versionId.equals(PROFESSION_VERSION_ID)) {
            return PROFESSION_VERSION;
        } else if (versionId.equals(VIDEO_VERSION_ID)) {
            return VIDEO_VERSION;
        }
        return BASE_VERSION;
    }

    public static Long getVersionId(Integer packVersion) {
        if (packVersion.equals(STANDAR_VERSION)) {
            return STANDAR_VERSION_ID;
        } else if (packVersion.equals(BASE_VERSION)) {
            return BASE_VERSION_ID;
        } else if (packVersion.equals(PROFESSION_VERSION)) {
            return PROFESSION_VERSION_ID;
        } else if (packVersion.equals(VIDEO_VERSION)) {
            return VIDEO_VERSION_ID;
        }
        return BASE_VERSION_ID;
    }

}
