CREATE TABLE [dbo].[tb_mq_sendNotify] (
    [id] varchar(255) NOT NULL,
    [correlationData_id] varchar(255) NOT NULL,
    [send_status] int NOT NULL,
    [send_notity] int NOT NULL,
    [out_trade_no] varchar(255) NOT NULL,
    [create_time] datetime NOT NULL,
    [end_time] datetime NULL,
    [order_type] int NOT NULL,
    [platform] int NOT NULL,
    [retry_count] int DEFAULT 0 NULL,
    PRIMARY KEY CLUSTERED ([id])
    WITH (PAD_INDEX = OFF, STATISTICS_NORECOMPUTE = OFF, IGNORE_DUP_KEY = OFF, ALLOW_ROW_LOCKS = ON, ALLOW_PAGE_LOCKS = ON)
    )
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'主键id',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'id'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'消息唯一id',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'correlationData_id'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'发送状态，0未发送 1发送成功 2发送失败',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'send_status'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'1支付成功 2支付失败',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'send_notity'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'商户单号',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'out_trade_no'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'创建时间',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'create_time'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'发送成功时间',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'end_time'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'订单类型  1微信  2支付宝  3stripe',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'order_type'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'平台标识（0未知，1车联网，2立即定位）',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'platform'
    GO

    EXEC sp_addextendedproperty
    'MS_Description', N'重试次数',
    'SCHEMA', N'dbo',
    'TABLE', N'Untitled',
    'COLUMN', N'retry_count'


CREATE NONCLUSTERED INDEX [idx_outTradeNo]
ON [dbo].[tb_mq_sendNotify] (
  [out_trade_no] ASC
)