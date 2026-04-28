/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.common;

import java.util.List;

import com.swd.ljdw.protocol.protoKKS.common.PacketConstant;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;


import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

/**
 *  @author gsb
 *
 * @date 2020年5月26日  
 */
@Slf4j
public class ByteDecoder extends ByteToMessageDecoder{

	@Override
	protected void decode(ChannelHandlerContext ctx, ByteBuf buffer, List<Object> out) throws Exception {
		
		//可读长度必须大于基本长度
		if (buffer.readableBytes() < PacketConstant.LEN_BASEPKG) {
			return;
		}
		// 防止socket字节攻击或者缓存过大
		if (buffer.readableBytes() >2048) {
			buffer.skipBytes(buffer.readableBytes());
			return;
		}
		log.debug("ip=[{}],hex=[{}]", ctx.channel().remoteAddress(), HexStringUtils.splitHexString(buffer));
         //粘包处理
		while(true) {
			if (buffer.readableBytes() < PacketConstant.LEN_BASEPKG) {
				break;
			}
			buffer.markReaderIndex();
			byte[] startCode = {buffer.readByte(),buffer.readByte()};
			boolean startMatch = BitOperator.byteMatch(startCode,0, 1, PacketConstant.START_CORE);
			boolean startMatchIp = BitOperator.byteMatch(startCode,0, 1, PacketConstant.START_CORE_IP);
			if (!startMatch && !startMatchIp) {
				buffer.skipBytes(buffer.readableBytes());
				return;
			}
			int pkgLen = buffer.readUnsignedByte() +1;//1个字节

			//读取包内容，含头尾
			byte[] pkgData = new byte[0];
			buffer.resetReaderIndex();
			if (buffer.readableBytes() < pkgLen +4) {
				return;
			}
			
			pkgData = new byte[pkgLen+4];
			buffer.readBytes(pkgData);
			boolean endMatch = BitOperator.byteMatch(pkgData, pkgData.length-2,pkgData.length-1, PacketConstant.END_CORE);
			if (endMatch) {
				out.add(pkgData);	
			}
		}
		
	}
}
