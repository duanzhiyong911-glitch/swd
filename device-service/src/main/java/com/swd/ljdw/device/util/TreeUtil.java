package com.swd.ljdw.device.util;

/**
 * 树空间工具
 *
 * @author Leon
 * 2017年10月20日 下午4:07:35
 */
public class TreeUtil {
    /**
     * index 表示第几位
     * flag为true表示只取为1的节点
     * 第0位表示过期状态：1表示过期
     * 第1位表示激活状态：1表示激活
     * 第24位表示在线状态：1表示在线
     *
     * @return
     */
    public static long getIndexMask(int index, boolean flag) {
        long l = 0L;
        index = Math.abs(index) % 32;
        l |= (1L << index);
        if (flag) {
            l = l << 32;
        }
        return l;
    }

    public static long getTransMask(Long num) {
        Long l = 0L;
        l = l >> 32;
        return l;
    }

	public static long getIndexMask(int index, boolean flag,  long l)
	{
		index = Math.abs(index) % 32;
		if (flag)
		{
			l |= (1L << (index + 32));
			l &= (~(1L << index));
		}
		else
		{
			l &= (~(1L << (index + 32)));
			l |= (1L << index);
		}
		return l;
	}

	public static boolean matchMask(long mask, int attr)
	{
		int trueMask = (int)(mask >> 32);
		int falseMask = (int)(mask & 0xffffffff);

		System.out.println(trueMask+"    "+falseMask);
		if ((attr & trueMask) == trueMask && (falseMask & (~attr)) == falseMask) {
			return true;
		}
		else {
			return false;
		}
	}




    public static void main(String[] args) {

		System.out.println(matchMask(72057594037927937L,16777218));
	   System.out.println("结果合并24 在线 true: " + getIndexMask(24, true,1));
//		System.out.println("结果合并24 在线 true: " + getIndexMask(24, true));
//////在线
//        System.out.println("结果合并24 在线 true: " + getIndexMask(24, true));
//		System.out.println("结果合并24 翻译 true: " + getTransMask( getIndexMask(24, true)));
//		System.out.println("..................................");
//		System.out.println("结果合并24 离线 false: " + getIndexMask(24, true));
//		System.out.println("结果合并24 离线 翻译 false: " + getTransMask(getIndexMask(24, false)));
////		System.out.println("结果合并24 离线 false: "+getIndexMask(24,false));
////
//		System.out.println("..................................");
//	    System.out.println("结果合并1 激活 true: "+getIndexMask(1,true));
//		System.out.println("结果合并1 激活 翻译 true: " + getTransMask(getIndexMask(1,true)));

//		System.out.println("..................................");
//	    System.out.println("结果合并1 翻译 false: "+getIndexMask(1,false));
//		System.out.println("结果合并1 激活 翻译 true: " + getTransMask(getIndexMask(1,true)));

    }

}
