package com.swd.ljdw.commons.constant;

/**
 * @author zcone
 */
public class TreeResponseCode {

    /**
     * 操作成功
     */
    public static int TREE_OK = 0;
    /**
     * id不存在
     */
    public static int TREE_INV_ID = 1;
    /**
     * 无权操作
     */
    public static int TREE_NOT_RIGHT = 2;
    /**
     * 持久化失败
     */
    public static int TREE_DB_FAIL = 3;
    /**
     * 存在子节点不允许删除
     */
    public static int TREE_EXIST_CHILD = 4;
    /**
     * 自己划拨到自己名下
     */
    public static int TREE_MOVE_SELF = 5;
    /**
     * 划拨到自己的子级
     */
    public static int TRR_MOVE_CHILD = 6;
    /**
     * 参数不合法
     */
    public static int TRR_PARAM_INV = 7;
    /**
     * 执行发生异常
     */
    public static int TRR_EXE_EXC = 8;

}
