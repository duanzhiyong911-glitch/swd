package com.swd.ljdw.api.pojo.user.serviceProvider;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.ToString;

/**
 * 前端获取服务商用户树
 * @author LiuYadai 2023年1月31日11:06:08
 */
@Data
@ToString
public class RemoteTreeServiceProvider implements Comparable<RemoteTreeServiceProvider> {

    /** 服务商id */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /** 父id */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long parentId;
    /** b端用户id */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    /** 服务商名称 */
    private String name;
    /** 是否有子用户 */
    private Boolean hasChild = true;
    /**
     * 含下级总数
     */
    private long totalNum;
    /**
     * 直属数量
     */
    private long underNum;

    public RemoteTreeServiceProvider() {
    }

    public RemoteTreeServiceProvider(Long id, Long parentId, Long userId, String name) {
        this.id = id;
        this.parentId = parentId;
        this.userId = userId;
        this.name = name;
    }

    @Override
    public int compareTo(RemoteTreeServiceProvider o) {
        return this.getName().compareTo(o.getName());
    }
}
