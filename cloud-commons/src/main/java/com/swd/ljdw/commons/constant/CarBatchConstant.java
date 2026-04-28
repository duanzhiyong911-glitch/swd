package com.swd.ljdw.commons.constant;

public class CarBatchConstant {

    /**
     * imei为空
     */
    public static final String IMEI_NULL = "关联失败，IMEI号为空";


    /**
     * 关联失败，系统未查询到此IMEI号
     */
    public static final String IMEI_WEB_NULL = "关联失败，系统未查询到此IMEI号";

    /**
     * 关联失败，ICCID号为空
     */
    public static final String ICCID_NULL = "关联失败，ICCID号为空";

    /**
     * 关联失败，该IMEI已关联ICCID
     */
    public static final String IMEI_ICCID_EXIST = "关联失败，该IMEI已关联ICCID";

    /**
     * 关联成功
     */
    public static final String SUCCESS = "关联成功";

    public static final String UPLOAD_FAIL = "上传失败";

    public static final String UPLOAD_FAIL_MAX = "文件不能超过500个IMEI和ICCID关联";

    public static final String UPLOAD_FAIL_NULL = "文件数据不能为空";


    public static final String UPLOAD_FAIL_HEADER = "表格格式错误，请参考“模板表格”重新上传";


}




