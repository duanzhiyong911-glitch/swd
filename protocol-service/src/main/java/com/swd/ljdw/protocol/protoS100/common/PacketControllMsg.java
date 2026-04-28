/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.common;

import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoS100.entity.request.ControllParam;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.StringUtil;

/**根据指令代号获取指令内容
 *  @author gsb
 *
 * @date 2020年5月15日  
 */
public class PacketControllMsg {
	
	public static ControllParam getControllParam (TerControl terControl) {
		ControllParam param = new ControllParam();
		if (StringUtil.isBlank(terControl.getControlName())) {
			return null;
		}
		
		byte[] data = new byte[0];
		int cmd = 0;
		String order = terControl.getControlName().toUpperCase();
		
		if (order.startsWith(PackageConstant.SZ_ORDER_HEAD)) {
			cmd = 4;
			String kvStr = order.substring(PackageConstant.SZ_ORDER_HEAD.length());
			byte[] kvBs = kvStr.getBytes();
			param.setCmd(cmd);
			param.setData(kvBs);
		}else if (order.startsWith(PackageConstant.CX_ORDER_HEAD)) {
			cmd = 3;
			String kvStr = order.substring(PackageConstant.CX_ORDER_HEAD.length());
			byte[] kvBs = kvStr.getBytes();
			param.setCmd(cmd);
			param.setData(kvBs);
		}else if (order.startsWith(PackageConstant.CONTROL_ORDER_HEAD)) {
			if (PackageConstant.CONTROL_KY.equals(order)) {
				cmd = 0x09;
				data = BitOperator.integerTo1Bytes(4);
			}else if (PackageConstant.CONTROL_DY.equals(order)) {
				cmd = 0x09;
				data = BitOperator.integerTo1Bytes(3);
			}else if (PackageConstant.CONTROL_SF.equals(order)) {
				cmd = 0x09;
				data = BitOperator.integerTo1Bytes(1);
			}else if (PackageConstant.CONTROL_CF.equals(order)) {
				cmd = 0x09;
				data = BitOperator.integerTo1Bytes(2);
			}
			param.setCmd(cmd);
			param.setData(data);
		}
		return param;
	}


}
