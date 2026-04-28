package com.swd.ljdw.device.entity.pojo.business;

import java.util.List;

/**
 * saiuna
 * @author: saiuna
 * @Date: 2020/12/4  11:33
 */
public class UserTree {
    
    private Long userId;

    private List<UserTree> children;


    public UserTree() {
    }

    public UserTree(Long userId) {
        this.userId = userId;
    }

    public UserTree(Long userId, List<UserTree> children) {
        this.userId = userId;
        this.children = children;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<UserTree> getChildren() {
        return children;
    }

    public void setChildren(List<UserTree> children) {
        this.children = children;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("UserTree{");
        sb.append("userId=").append(userId);
        sb.append(", children=").append(children);
        sb.append('}');
        return sb.toString();
    }
}
