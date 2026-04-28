/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.common;

import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 *  @author gsb
 *
 * @date 2020年5月20日  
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
//		log.debug("包长度={}", buffer.readableBytes());
		while(true) {
			if (buffer.readableBytes() < PacketConstant.LEN_BASEPKG) {
				break;
			}
			buffer.markReaderIndex();
			byte[] startCode = {buffer.readByte(),buffer.readByte()};
			boolean startMatch = BitOperator.byteMatch(startCode,0, 1, PacketConstant.START_CODE);
			int pkgLen =0;
			log.debug("读取长度={}", buffer.readUnsignedByte());
			if (startMatch) {
				pkgLen = buffer.readUnsignedShort() +2; 
			}
			if (!startMatch) {
				buffer.skipBytes(buffer.readableBytes());
				return;
			}
						
			//读取包内容，含头尾
			byte[] pkgData = new byte[0];
			buffer.resetReaderIndex();
			if (buffer.readableBytes() < pkgLen +3) {
				return;
			}
			
			pkgData = new byte[pkgLen+3];
			buffer.readBytes(pkgData);
			boolean endMatch = BitOperator.byteMatch(pkgData, pkgData.length-1, PacketConstant.END_CODE);
			if (endMatch) {
				out.add(pkgData);	
			}
		}
		
	}
			
}
