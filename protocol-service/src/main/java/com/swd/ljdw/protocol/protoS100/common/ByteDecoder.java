/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.common;

import com.swd.ljdw.protocol.util.AttributeUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**自定义解析包
 *  @author gsb
 *
 * @date 2020年5月13日  
 */
@Slf4j
public class ByteDecoder extends ByteToMessageDecoder{

	@Override
	protected void decode(ChannelHandlerContext ctx, ByteBuf buffer, List<Object> out) throws Exception {
		log.debug("ip=[{}],hex=[{}]", ctx.channel().remoteAddress(), HexStringUtils.splitHexString(buffer));
		// 可读长度必须大于基本长度
		if (buffer.readableBytes() < PackageConstant.Base_Pkg_Len) {
			return;
		}
		if (buffer.readableBytes() > 2048) {
			buffer.skipBytes(buffer.readableBytes());
			return;
		}
		//粘包处理；半包处理
		while(true) {
			if (buffer.readableBytes() < PackageConstant.Base_Pkg_Len) {
				break;
			}
			buffer.markReaderIndex();
			int pktLen = buffer.readUnsignedShort();
			if (pktLen <=0 || pktLen > 2048) {
				buffer.skipBytes(buffer.readableBytes());
				return;
			}
			buffer.resetReaderIndex();
			if(buffer.readableBytes() < pktLen) {//半包
				return;
			}
			byte[] pkgData = new byte[pktLen];
			buffer.readBytes(pkgData);
			int checkSumInPkg = BitOperator.oneByteToInteger(pkgData[pkgData.length - 1]);
	        int calculatedCheckSum = BitOperator.getCheckSumTotal(pkgData, 0, pkgData.length-2);
	        if (checkSumInPkg != calculatedCheckSum) {
	        	log.warn("{}decode检验码不一致,丢弃原始报文={}", AttributeUtil.getProtocolName(ctx), HexStringUtils.splitHexString(buffer));
	        	buffer.skipBytes(buffer.readableBytes());
	            return;
	        }
			out.add(pkgData);
		}
	}

}
