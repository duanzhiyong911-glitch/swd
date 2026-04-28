package com.swd.ljdw.alarm.constant;

import java.util.Objects;

/**
 * @Description 终端控制指令
 * @Author ZCone
 * @Since 2023/2/18 10:11
 */
public class TerControlCmd {

	public enum OilCmd {
		/** 油电指令 */
		S06(3, "RELAY,0#", "RELAY,1#"),
		SW06(4, "POWER,ON#", "POWER,OFF#"),
		GT06(8, "RELAY,0#", "RELAY,1#"),
		S08V(9, "RELAY,0#", "RELAY,1#"),
		S01T(11, "RELAY,0#", "RELAY,1#"),
		S116(12, "HFYD,000000#", "DYD,000000#"),
		S119(13, "RELAY,0#", "RELAY,1#"),
		TR06(14, "RELAY,0#", "RELAY,1#"),
		GT06N(15, "RELAY,0#", "RELAY,1#"),
		S06U(18, "RELAY,0#", "RELAY,1#"),
		S112U(19, "HFYD,000000#", "DYD,000000#"),
		S112B(20, "RELAY,0#", "RELAY,1#"),
		S208(23, "HFYL", "GBYL"),
		S102T1(28, "RELAY,0#", "RELAY,1#"),
		S288(29, "HFYL", "GBYL"),
		S06E(33, "RELAY,0#", "RELAY,1#"),
		S20(34, "RELAY,0#", "RELAY,1#"),
		S100(35, "CONTROL,KY", "CONTROL,DY"),
		S003T(37, "RELAY,0#", "RELAY,1#"),
		S06L(42, "RELAY,0#", "RELAY,1#"),
		GT800(44, "RELAY,0#", "RELAY,1#"),
		S116M(45, "HFYD,000000#", "DYD,000000#"),
		S288G(46, "HFYL", "GBYL"),
		S06A(48, "RELAY,0#", "RELAY,1#"),
		GS03A(51, "RELAY,0#", "RELAY,1#"),
		GS05A(53, "RELAY,0#", "RELAY,1#"),
		S005T(55, "RELAY,0#", "RELAY,1#"),
		S5E(59, "RELAY,0#", "RELAY,1#"),
		S5L(60, "RELAY,0#", "RELAY,1#"),
		S102L(61, "supplyoil", "stopoil"),
		TK103(62, "110", "109"),
		TK303(63, "110", "109"),
		S102A(65, "RELAY,0#", "RELAY,1#"),
		S116L(74, "HFYD,000000#", "DYD,000000#"),
		S102T(76, "RELAY,0#", "RELAY,1#"),
		S718(77, "supplyoil", "stopoil"),
		S101A(79, "RELAY,0#", "RELAY,1#"),
		S5LC(81, "RELAY,0#", "RELAY,1#"),
		S710(82, "HFYD,000000#", "DYD,000000#"),
		C26(84, "RELAY,0#", "RELAY,1#"),
		S105L(85, "RELAY,0#", "RELAY,1#"),
		S102M(87, "RELAY,0#", "RELAY,1#"),
		S116B(89, "HFYD,000000#", "DYD,000000#"),
		X3(90, "RELAY,0#", "RELAY,1#"),
		S102AD(91, "RELAY,0#", "RELAY,1#"),
		LK720(92, "RELAY,0#", "RELAY,1#"),
		R11(100, "RELAY,0#", "RELAY,1#"),
		R12L(101, "RELAY,0#", "RELAY,1#"),
		R12LS(105, "RELAY,0#", "RELAY,1#"),
		R11S(106, "RELAY,0#", "RELAY,1#"),
		NT20(108, "HFYD,000000#", "DYD,000000#"),
		GT02(110, "S20,1,0", "S20,1,1"),
		R31(116, "RELAY,0#", "RELAY,1#"),
		S106(117, "RELAY,0#", "RELAY,1#"),
		R12LE(118, "RELAY,0#", "RELAY,1#"),
		ST310U(122, "Disable1", "Enable1"),
		G18(128, "RELAY,0#", "RELAY,1#"),
		V8S(129, "KY", "DY"),
		R31L(132, "RELAY,0#", "RELAY,1#"),
		R16L(133, "RELAY,0#", "RELAY,1#"),
		S108L(136, "RELAY,0#", "RELAY,1#"),
		S710L(149, "RELAY,0#", "RELAY,1#"),
		WE31(151, "RELAY,0#", "RELAY,1#"),
		S109L(178, "RELAY,0#", "RELAY,1#"),
		R12LC(181, "RELAY,0#", "RELAY,1#"),
		R12LFB(199, "RELAY,0#", "RELAY,1#"),
		D10(217, "RELAY,0#", "RELAY,1#"),
		D11L(218, "RELAY,0#", "RELAY,1#"),
		R12LF(225, "RELAY,0#", "RELAY,1#"),
		D11(228, "RELAY,0#", "RELAY,1#"),
		D21L(229, "RELAY,0#", "RELAY,1#"),
		D20(230, "RELAY,0#", "RELAY,1#"),
		G10L(232, "RELAY,0#", "RELAY,1#"),
		G11L(242, "RELAY,0#", "RELAY,1#"),
		D13L(244, "RELAY,0#", "RELAY,1#"),
		G30L(248, "RELAY,0#", "RELAY,1#"),
		G20L(250, "RELAY,0#", "RELAY,1#"),
		R31L6X(283, "RELAY,0#", "RELAY,1#"),
		G11LSE(376, "RELAY,0#", "RELAY,1#"),
		;

		/** 型号ID */
		private Integer machineType;
		/** 恢复油电指令 */
		private String supplyOilCmd;
		/** 断油电指令 */
		private String stopOilCmd;

		OilCmd(Integer machineType, String supplyOilCmd, String stopOilCmd) {
			this.machineType = machineType;
			this.supplyOilCmd = supplyOilCmd;
			this.stopOilCmd = stopOilCmd;
		}

		public Integer getMachineType() {
			return machineType;
		}

		public void setMachineType(Integer machineType) {
			this.machineType = machineType;
		}

		public String getSupplyOilCmd() {
			return supplyOilCmd;
		}

		public void setSupplyOilCmd(String supplyOilCmd) {
			this.supplyOilCmd = supplyOilCmd;
		}

		public String getStopOilCmd() {
			return stopOilCmd;
		}

		public void setStopOilCmd(String stopOilCmd) {
			this.stopOilCmd = stopOilCmd;
		}
	}

	/**
	 * 获取断油电指令
	 * @param machineType 设备型号
	 * @return stopOilOrder
	 */
	public static String getStopOilOrder(Integer machineType) {
		String voiceClose = null;
		for (OilCmd oilCmd : OilCmd.values()) {
			if (Objects.equals(machineType, oilCmd.getMachineType())) {
				voiceClose = oilCmd.getStopOilCmd();
			}
		}
		return voiceClose;
	}

}
