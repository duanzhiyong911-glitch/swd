/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.common;


import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoS288.entity.request.ControlDownLoadParam;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.AscllUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.CalculateUtli;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**根据指令名称匹配指令内容，id
 *  @author gsb
 *
 * @date 2020年4月20日  
 */
public class PacketControlType {
	private static final byte[] DEFAULT_BODY = new byte[0];
	private static final Pattern PATTERN = Pattern.compile("^[-\\+]?[\\d]*$");

	public static ControlDownLoadParam getControlDownLoadParam(ChannelHandlerContext ctx, TerControl control, String serNo, RedisService redisService, Integer machineTypeId) {
		boolean isS288L = MachineTypeEnum.S288L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S208L.equalByMachineId(machineTypeId);
		String order = control.getControlName();
    	if (Objects.isNull(order)) {
			return null;
		}
    	ControlDownLoadParam param = new ControlDownLoadParam();
    	if (order.equals(ControlConstant.DM)) {
			param.setCmd(0x30);
			param.setRevSubCmd(0x81);
			param.setData(DEFAULT_BODY);
		} else if (order.equals(ControlConstant.CANCEL_PHOTO)) {
			param.setCmd(ControlConstant.getCmd(ControlConstant.CANCEL_PHOTO));
			param.setData(DEFAULT_BODY);
		} else if (order.equals(ControlConstant.RFCODE)) {
			param.setCmd(ControlConstant.getCmd(ControlConstant.RFCODE));
			param.setData(order.getBytes(PacketShare.STRING_UTF8));
		} else if (order.equals(ControlConstant.RFCLR) && !isS288L) {
			param.setCmd(ControlConstant.getCmd(ControlConstant.RFCLR));
			param.setData(order.getBytes(PacketShare.STRING_UTF8));
		} else if (order.equals(ControlConstant.FUN)) {
			param.setCmd(0x3d);
			param.setRevMainCmd(0x86);
			param.setData(DEFAULT_BODY);
		}else if (order.equals(ControlConstant.CXSMSCONFIG)) {
			param.setCmd(0x7A);
			param.setRevSubCmd(0x01);
			param.setRevMainCmd(0x7B);
			byte[] data = {2};
			param.setData(data);
		}else if (order.equals(ControlConstant.CXPHONE)) {
			param.setCmd(0x68);
			param.setRevSubCmd(0x01);
			param.setRevMainCmd(0x91);
			byte[] data = {2};
			param.setData(data);
		} else if (order.equals(ControlConstant.QXBJ)) {
			param.setCmd(0x37);
			param.setRevMainCmd(0x37);
			param.setData(DEFAULT_BODY);
		} else if (order.equals(ControlConstant.HFYL)) {
			param.setCmd(0x38);
			param.setRevMainCmd(0x38);
			param.setRevSubCmd(0x46);
			param.setData(DEFAULT_BODY);
		} else if (order.equals(ControlConstant.GBYL)) {
			param.setCmd(0x39);
			param.setRevMainCmd(0x39);
			param.setRevSubCmd(0x46);
			param.setData(DEFAULT_BODY);
		} else if (order.startsWith(ControlConstant.SZSMSCONFIG)) {
			/*a：SOS报警  b：断电报警  c：油量变化报警  d：ACC检测*/
			int[] iArr = parseParam(order);
			if (iArr.length>= 4) {
				param.setCmd(0x7A);
				param.setRevSubCmd(0x01);
				param.setRevMainCmd(0x7B);
				byte[] data = new byte[3];
				int i = 0;
				data[i++] = 1;
				int b2 = 0;
				int sindex = 0;
				if (iArr[sindex++]!= 0) {
					b2 |= (1<<1);
				}
				if (iArr[sindex++]!=0) {
					b2 |= (1 <<0);
				}
				if (iArr[sindex++]!=0) {
					b2 |= (1<<5);
				}
				if (iArr[sindex++]!=0) {
					b2 |= (1 << 7);
				}
				data[i++] = (byte)b2;
				data[i++] = 0;
				param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.DSJG)) {
			String[] array = order.split(",");
			int p1 = Integer.parseInt(array[1]);
			int p2 = Integer.parseInt(array[2]);
			if (array.length >=3 && isInteger(array[1])&& isInteger(array[2])) {
				param.setCmd(0x34);
				param.setRevMainCmd(0x34);
				byte[] data = BitOperator.concatAll(BitOperator.integerTo2Bytes(p1), BitOperator.integerTo2Bytes(p2), new byte[]{0});
				param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.YLSZ)) {
			String[] array =  order.split(",");
			int p1 = Integer.parseInt(array[1]);
			int p2 = Integer.parseInt(array[2]);
			if (array.length >=3 && isInteger(array[1])&& isInteger(array[2])) {
				param.setCmd(0x64);
				param.setRevMainCmd(param.getCmd());
				int i =0 ;
				byte[] data = new byte[3];
				data[i++] = (byte)(p1 >> 0);
				data[i++] = (byte)(p2 >> 0);
				param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.CONFIGFUN)) {
			 /*a：SOS报警b：欠压报警c：过压报警d：油量变化报警 e：ACC检测f：正反转检测  各个设置1为开，0为关*/
			int[] iArr = parseParam(order);
			if (iArr.length >= 6) {
				int sindex = 0;
				param.setCmd(0x6A);
				param.setRevMainCmd(0x6A);
				int i =0;
				byte[] data = new byte[3];
				data[i++] = (byte)(iArr[sindex++] == 0 ? 0 :1);
				int b2 =0;
				int sum = 0;
				 if (iArr[sindex++] != 0)
                 {
                     b2 |= (1 << 3);
                     sum++;
                 }
                 if (iArr[sindex++] != 0)
                 {
                     b2 |= (1 << 4);
                     sum++;
                 }
                 if (iArr[sindex++] != 0)
                 {
                     b2 |= (1 << 6);
                     sum++;
                 }
                 if (iArr[sindex++] != 0)
                 {
                     b2 |= (1 << 5);
                     sum++;
                 }
                 int b3 = 0;
                 if (iArr[sindex++] != 0)
                 {
                     b3 |= (1 << 0);
                     sum++;
                 }
                 if (sum == 5)
                 {
                     param.setRevSubCmd(0x01);
                 }
                 data[i++] = (byte)(b2);
                 data[i++] = (byte)(b3);
                 param.setData(data);
			}
		} else if (order.startsWith(ControlConstant.JIANTING)) {
			String[] array = order.split(",");
			if (array.length >= 2) {
				param.setCmd(0x3E);
				param.setRevSubCmd(0x18);
				param.setRevMainCmd(0x3E);
				String phone = array[1];
				byte[] data = new byte[(phone.length() >> 1) + 1];
				for (int j = 0; j < data.length*2; j++) {
					int v = 0xf;
					if (j < phone.length()) {
						v =phone.charAt(j) - '0'; 
						if (j % 2 == 1) {
							data[j >> 1] = (byte)(data[j >> 1] | (v & 0xf));
						}else {
							data[j >> 1] = (byte)(data[j >> 1] |((v & 0xf) <<4));
						}
					}
					
				}
				param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.SPEEDALARM)) {
			String[] array = order.split(",");
			int p1 = Integer.parseInt(array[1]);
			if (array.length >= 2 && isInteger(array[1])) {
				param.setCmd(0x3f);
				param.setRevMainCmd(0x3f);
				byte[] data = new byte[1];
				data[0] = (byte)p1;
				param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.OUTPOWER)) {
			String[] array = order.split(",");
			int p1 = Integer.parseInt(array[1]);
			if (array.length>=2 && isInteger(array[1])) {
				param.setCmd(0x41);
				param.setRevMainCmd(0x41);
				if (p1 == 1)
                {
                    param.setRevSubCmd(0x1);
                }
                byte[] data = new byte[1];
                data[0] = (byte)p1;
				param.setData(data);
			}
			
		}else if (order.startsWith(ControlConstant.CXCS)) {
			String[] array = order.split(",");
			int p1 = Integer.parseInt(array[1]);
			if (array.length >=2 && isInteger(array[1])) {
				param.setCmd(0x7c);
				param.setRevSubCmd(2);
				param.setRevMainCmd(0x7c);
				byte[] data = new byte[1];
				data[0] = (byte)p1;
				param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.TIMEZONE)) {
			String[] array = order.split(",");
			int p1 = Integer.parseInt(array[1]);
			if (array.length >= 2 && isInteger(array[1])) {
				param.setCmd(0x6c);
				param.setRevMainCmd(0x6c);
				byte[] data = new byte[2];
				data[0] = (byte)((Math.abs(p1) - (Math.abs(p1) % 60)) / 60);
				  // 赋值正负
                if (p1 < 0)
                {
                    data[0] = (byte)(data[0] | 0x80);
                }
                param.setRevSubCmd(data[0]);
                data[1] = (byte)(Math.abs(p1) % 60);
                
                param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.CONFIGOILCHANGE)) {
			String[] array = order.split(",");
			int p1 = Integer.parseInt(array[1]);
			if (array.length >= 2 && isInteger(array[1])) {
				param.setCmd(0x64);
				param.setRevMainCmd(0x64);
				byte[] data = new byte[3];
				data[0] = (byte)(p1 >> 8);
				data[1] = (byte)(p1);
				data[2] = 0;
				param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.STOPALARM)) {
			String[] array = order.split(",");
			int p1 = Integer.parseInt(array[1]);
			if (array.length>=2 && isInteger(array[1])) {
				param.setCmd(0x40);
				param.setRevMainCmd(0x40);
				param.setRevSubCmd(BitOperator.integerTo1Byte(p1));
				byte[] data = new byte[1];
				data[0] = (byte)p1;
				param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.SZPHONE)) {
			String[] array = order.split(",");
			if (array.length >= 2) {
				param.setCmd(0x68);
				param.setRevSubCmd(1);
				param.setRevMainCmd(0x91);
				byte[] data = new byte[AscllUtil.getLength(array[1])+1];
				data[0] =1;
				byte[] temp = AscllUtil.ToAscllByte(array[1]);
				System.arraycopy(temp, 0, data, 1, temp.length);
				param.setData(data);
			}
		}else if (order.startsWith(ControlConstant.ACCTO)) {
			String[] array = order.split(",");
			int p1 = Integer.parseInt(array[1]);
			int p2 = Integer.parseInt(array[2]);
			
			if (array.length >= 3 && isInteger(array[1])&&isInteger(array[2])) {
				param.setCmd(0x5f);
				param.setRevMainCmd(0x5f);
				param.setRevSubCmd(BitOperator.integerTo1Byte(p1));
				int i=0;
				byte[] data = new byte[2];
				data[i++] = (byte)(p1);
				data[i++] = (byte)(p2);
				param.setData(data);
			}
		} else if (order.startsWith(ControlConstant.CAPTURE)) {
			param.setCmd(ControlConstant.getCmd(ControlConstant.CAPTURE));
			String[] array = order.split(ControlConstant.CONTROL_DELIMITER);
			byte[] bodyByteArr = new byte[4];
			int index = 0;
			// 命令 拍摄图片
			bodyByteArr[index++] = 0x01;
			// 参数1 0x00（立即拍照） 0x01 (拍照但不上传)
			bodyByteArr[index++] = 0x00;
			// 参数2 图片质量(1-8) 数字越小质量越好
			bodyByteArr[index++] = BitOperator.integerTo1Byte(Integer.parseInt(array[2].replace("#","")));
			// 摄像头ID号
			int cameraId = Integer.parseInt(array[1]);
			bodyByteArr[index] = BitOperator.integerTo1Byte(cameraId);
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + control.getImei(), RedisConstant.CAMERA_ID, Objects.toString(cameraId));
			ctx.channel().attr(PacketConstant.CAPTURE_SER_NO).set(serNo);
			param.setData(bodyByteArr);
		} else if (order.startsWith(ControlConstant.SUPPLEMENT)) {
			param.setCmd(ControlConstant.getCmd(ControlConstant.SUPPLEMENT));
			String[] array = order.split(ControlConstant.CONTROL_DELIMITER);
			byte[] bodyByteArr = new byte[4];
			int index = 0;
			// 命令 读取某帧图片数据包
			bodyByteArr[index++] = 0x02;
			// 参数1 固定0x00
			bodyByteArr[index++] = 0x00;
			// 参数2 帧序号
			bodyByteArr[index++] = BitOperator.integerTo1Byte(Integer.parseInt(array[1]));
			// 摄像头ID号
			int cameraId = Integer.parseInt(array[2]);
			bodyByteArr[index] = BitOperator.integerTo1Byte(cameraId);
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + control.getImei(), RedisConstant.CAMERA_ID, Objects.toString(cameraId));
			param.setData(bodyByteArr);
		} else if (order.startsWith(ControlConstant.AUTO_CAPTURE)) {
			param.setCmd(ControlConstant.getCmd(ControlConstant.AUTO_CAPTURE));
			String[] array = order.split(ControlConstant.CONTROL_DELIMITER);
			ByteBuf buffer = Unpooled.buffer(12);
			// 摄像头
			int cameraId = Integer.parseInt(array[1]);
			buffer.writeByte(cameraId);
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD + control.getImei(), RedisConstant.CAMERA_ID, Objects.toString(cameraId));
			// 图片质量
			buffer.writeByte(Integer.parseInt(array[2]));
			// 拍照间隔
			buffer.writeShort(Integer.parseInt(array[4]));
			// ACC限制
			buffer.writeByte(Integer.parseInt(array[3]));
			// 日期限制
			buffer.writeBytes(ByteBufUtil.decodeHexDump(array[5]));
			buffer.writeBytes(ByteBufUtil.decodeHexDump(array[6]));
			// 时间限制
			buffer.writeBytes(ByteBufUtil.decodeHexDump(array[7]));
			buffer.writeBytes(ByteBufUtil.decodeHexDump(array[8].replace("#","")));
			param.setData(ByteBufUtil.getBytes(buffer));
		} else if (order.startsWith(ControlConstant.SET_RFCODE) && !isS288L) {
			param.setCmd(ControlConstant.getCmd(ControlConstant.SET_RFCODE));
			param.setData(order.getBytes(PacketShare.STRING_UTF8));
		} else if (order.startsWith(ControlConstant.DX)) {
			String smsContent = order.replaceFirst(ControlConstant.DX + ",", "");
			param.setCmd(ControlConstant.getCmd(ControlConstant.DX));
			param.setData(smsContent.getBytes(PacketShare.STRING_UTF8));
		} else if (order.startsWith(ControlConstant.SET_RFCODE_MANAGE)){
				//批量写入管理员号码
				param.setCmd(ControlConstant.getCmd(ControlConstant.SET_RFCODE_MANAGE));
				String[] managePhone = order.replaceFirst(ControlConstant.SET_RFCODE_MANAGE,"").replace("#","").split(",");
				ByteBuf buffer = Unpooled.buffer();
				buffer.writeByte(0x01);
				for (int i= 0 ; i< managePhone.length; i++){
					Long aLong = Long.valueOf(managePhone[i]);
					byte[] bytes = BitOperator.integerTo4Bytes(aLong);
					buffer.writeBytes(bytes);
				}
				String fileName = "<" + StringUtil.generateRandomString(8) + ">";
				buffer.writeBytes(fileName.getBytes(PacketShare.STRING_UTF8));
				param.setData(ByteBufUtil.getBytes(buffer));
			}else if (order.startsWith(ControlConstant.DEL_MANAGE) || order.startsWith(ControlConstant.DEL_ABNORAMAL)){
				//删除号码
				param.setCmd(ControlConstant.getCmd(ControlConstant.DEL_MANAGE));
				ByteBuf buffer = Unpooled.buffer();
				buffer.writeByte(0x02);
				//删除位
				int i = 0;
				if (order.startsWith(ControlConstant.DEL_MANAGE)){
					i = 1;
				}
				buffer.writeByte(i);
				param.setData(ByteBufUtil.getBytes(buffer));
			}else if (order.startsWith(ControlConstant.SET_RFCODE_ABNORMAL)){
				//批量普通id写入请求
				param.setCmd(0xA1);
				//			param.setRevSubCmd(0x03);
				String[] abnormalPhone = order.replaceFirst(ControlConstant.SET_RFCODE_ABNORMAL,"").replace("#","").split(",");
				ByteBuf buffer = Unpooled.buffer();

				//每100个进行一个分组
				Map<String,String> map = new HashMap<>();
				for (int i = 0; i < abnormalPhone.length; i += 100) {
					String[] group = Arrays.copyOfRange(abnormalPhone, i, Math.min(i + 100, abnormalPhone.length));
					map.put(String.valueOf(i/100), JSON.toJSONString(group));
				}
				redisService.setAll(RedisConstant.ABNORMAL_PHONE + control.getImei(), map, 7*24*3600);

				//普通号码加入redis
				//			redisService.add(RedisConstant.ABNORMAL_PHONE + control.getImei(), JSON.toJSONString(abnormalPhone),7*24*3600);

				int groupTemp = CalculateUtli.calculateTotalPages(abnormalPhone.length, 100);
				buffer.writeByte(0x03);
				buffer.writeByte(groupTemp);
				buffer.writeShort(abnormalPhone.length);
				String fileName = "<" + StringUtil.generateRandomString(8) + ">";
				buffer.writeBytes(fileName.getBytes(PacketShare.STRING_UTF8),0,10);
				param.setData(ByteBufUtil.getBytes(buffer));
		} else {
			// 自定义指令默认走3A
			param.setCmd(0x3A);
			param.setData(order.getBytes(PacketShare.STRING_UTF8));
		}
    	return param;
    }
    
    public static int[] parseParam(String order) {
    	String[] param = order.split(",");
    	int[] iArr = new int[param.length -1];
    	for (int i = 0; i < iArr.length; i++) {
		  	if (isInteger(param[i+1])) {
			  	//纯数字
				iArr[i] =  Integer.parseInt(param[i+1]);
			}else {
				iArr[i] = 0;
			}
		}
    	return iArr;
    }
    
	public static boolean isInteger(String str) {
		return PATTERN.matcher(str).matches();
	}
  
}
