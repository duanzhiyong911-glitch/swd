package com.swd.ljdw.function.pack.entity.pojo.function;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ClientFunctionOverlay
 * @Author wuyz
 * @Date 2023/4/3 10:39
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "client_function_overlay")
public class ClientFunctionOverlay {

    /**
     *主键
     */
    @TableId
    private Long id;
    /**
     *车辆id
     */
    @TableField(value = "car_id")
    private Long carId;
    /**
     *功能id
     */
    @TableField(value = "func_id")
    private Long funcId;
    /**
     *录音总时长;单位：ms
     */
    @TableField(value = "voice_total_time")
    private Long voiceTotalTime;
    /**
     *录音已用时长;单位：ms
     */
    @TableField(value = "voice_used_time")
    private Long voiceUsedTime;
    /**
     *录音套餐类型;1.会员 2.叠加包
     */
    @TableField(value = "voice_pack_type")
    private Integer voicePackType;
    /**
     *是否无限录音;1.是 0.否
     */
    @TableField(value = "unlimited")
    private Integer unlimited;
    /**
     *生效时间
     */
    @TableField(value = "valid_time")
    private Date validTime;
    /**
     *过期时间
     */
    @TableField(value = "expire_time")
    private Date expireTime;
    /**
     *创建时间
     */
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private Date createTime;
    /**
     *更新时间
     */
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
