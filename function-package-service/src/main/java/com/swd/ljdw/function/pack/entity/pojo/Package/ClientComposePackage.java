package com.swd.ljdw.function.pack.entity.pojo.Package;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName ClientComposePackage
 * @Author wuyz
 * @Date 2022/12/11 13:39
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientComposePackage {

    /**
     *捆绑套餐主键id
     */
    private Long composePackId;
    /**
     *套餐ids
     */
    private String packIds;
    /**
     *捆绑套餐名称
     */
    private String composePackName;
    /**
     *捆绑套餐类型：1.会员套餐服务
     */
    private Integer composePackType;
    /**
     *捆绑套餐等级：1.普通版 2.黄金版 3.白金版
     */
    private Integer composePackLevel;
    /**
     *捆绑套餐价格
     */
    private BigDecimal composePackPrice;
    /**
     *捆绑套餐月份
     */
    private Integer composePackMonth;
    /**
     *捆绑套餐内容
     */
    private String composePackContent;
    /**
     *捆绑套餐状态：0.失效 1.生效
     */
    private Integer status;
    /**
     *捆绑套餐说明
     */
    private String remark;
    /**
     *创建时间
     */
    private Date createTime;
    /**
     *更新时间
     */
    private Date updateTime;
}
