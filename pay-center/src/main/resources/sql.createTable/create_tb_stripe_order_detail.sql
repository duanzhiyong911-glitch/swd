/*
 Navicat Premium Data Transfer

 Source Server         : simcard
 Source Server Type    : SQL Server
 Source Server Version : 10001600
 Source Host           : 39.107.103.34:1433
 Source Catalog        : Recharge
 Source Schema         : dbo

 Target Server Type    : SQL Server
 Target Server Version : 10001600
 File Encoding         : 65001

 Date: 02/11/2022 11:41:35
*/


-- ----------------------------
-- Table structure for tb_stripe_order_detail
-- ----------------------------
IF EXISTS (SELECT * FROM sys.all_objects WHERE object_id = OBJECT_ID(N'[dbo].[tb_stripe_order_detail]') AND type IN ('U'))
DROP TABLE [dbo].[tb_stripe_order_detail]
    GO

CREATE TABLE [dbo].[tb_stripe_order_detail] (
    [id] varchar(150) COLLATE Chinese_PRC_CI_AS  NOT NULL,
    [stripe_trade_no] varchar(150) COLLATE Chinese_PRC_CI_AS  NOT NULL,
    [stripe_amount] decimal(18,2)  NOT NULL,
    [stripe_real_amount] decimal(18,2)  NOT NULL,
    [stripe_charge] decimal(18,2)  NOT NULL,
    [remark] varchar(50) COLLATE Chinese_PRC_CI_AS  NULL,
    [create_time] datetime  NOT NULL,
    [update_time] datetime  NOT NULL,
    [platform_id] int NOT NULL
    )
    GO

ALTER TABLE [dbo].[tb_stripe_order_detail] SET (LOCK_ESCALATION = TABLE)
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'主键-订单id-对应WeChatPay中的OutTradeNo',
    'SCHEMA', N'dbo',
    'TABLE', N'tb_stripe_order_detail',
    'COLUMN', N'id'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'balanceTradeNo获取手续费的id',
    'SCHEMA', N'dbo',
    'TABLE', N'tb_stripe_order_detail',
    'COLUMN', N'stripe_trade_no'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'净额（对应充值金额）',
    'SCHEMA', N'dbo',
    'TABLE', N'tb_stripe_order_detail',
    'COLUMN', N'stripe_amount'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'收款金额（对应实际支付金额）',
    'SCHEMA', N'dbo',
    'TABLE', N'tb_stripe_order_detail',
    'COLUMN', N'stripe_real_amount'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'stripe手续费',
    'SCHEMA', N'dbo',
    'TABLE', N'tb_stripe_order_detail',
    'COLUMN', N'stripe_charge'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'备注',
    'SCHEMA', N'dbo',
    'TABLE', N'tb_stripe_order_detail',
    'COLUMN', N'remark'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'创建时间',
    'SCHEMA', N'dbo',
    'TABLE', N'tb_stripe_order_detail',
    'COLUMN', N'create_time'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'更新时间',
    'SCHEMA', N'dbo',
    'TABLE', N'tb_stripe_order_detail',
    'COLUMN', N'update_time'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'平台标识（0未知，1车联网，2立即定位）',
    'SCHEMA', N'dbo',
    'TABLE', N'tb_stripe_order_detail',
    'COLUMN', N'platform_id'
    GO


-- ----------------------------
-- Primary Key structure for table tb_stripe_order_detail
-- ----------------------------
ALTER TABLE [dbo].[tb_stripe_order_detail] ADD CONSTRAINT [PK__stripe___3213E83F16EE5E27] PRIMARY KEY CLUSTERED ([id])
    WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON)
    ON [PRIMARY]
    GO

