package com.swd.ljdw.protocol.protoCoBan.pojo;

import io.netty.buffer.ByteBuf;
import lombok.Builder;
import lombok.Data;

/**
 * @author ch
 * @since 2024/8/12
 */
@Data
@Builder
public class CoBanPhotoMsg {
    // 照片包个数
    private static int photoPackets = 0;
    // 照片数据包
    private static ByteBuf photo;

    public static int getPhotoPackets() {
        return photoPackets;
    }

    public static void setPhotoPackets(int photoPackets) {
        CoBanPhotoMsg.photoPackets = photoPackets;
    }

    public static ByteBuf getPhoto() {
        return photo;
    }

    public static void setPhoto(ByteBuf photo) {
        CoBanPhotoMsg.photo = photo;
    }
}
