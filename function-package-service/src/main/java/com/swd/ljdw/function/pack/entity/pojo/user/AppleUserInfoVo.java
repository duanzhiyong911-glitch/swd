package com.swd.ljdw.function.pack.entity.pojo.user;

public class AppleUserInfoVo {

    //    颁发者注册的声明标识颁发标识令牌的主体。由于 Apple 生成令牌，因此值为 。https://appleid.apple.com
    private String iss;

    //    使用者注册的声明标识作为标识令牌使用者的主体。由于此令牌适用于你的应用，因此该值是用户的唯一标识符。
    private String sub;

    //    受众注册声明标识标识令牌的接收者。由于令牌适用于你的应用，因此该值是来自你的开发者帐户的值。client_id
    private String aud;

    //    在注册时颁发的声明表示 Apple 颁发身份令牌的时间，以自 UTC 格式的 Unix 纪元以来的秒数表示。
    private String iat;

    //    过期时间注册声明标识标识令牌过期的时间，以自 UTC 格式的 Unix 纪元以来的秒数表示。验证令牌时，该值必须大于当前日期和时间。
    private String exp;

    //    用于将客户端会话与标识令牌相关联的字符串。此值可缓解重播攻击，并且仅在授权请求中传递该值时才存在。
    private String nonce;

    //一个布尔值，指示事务是否位于随机数支持的平台上。如果在授权请求中发送随机数，但在标识令牌中看不到随机数声明，
    // 请检查此声明以确定如何继续。如果此声明返回 true，则将 nonce 视为必需并导致交易失败;否则，您可以继续将随机数视为可选。
    private String nonce_supported;

    // 表示用户的电子邮件地址的字符串值。电子邮件地址是用户的真实电子邮件地址或代理地址，具体取决于其私人电子邮件中继服务。
    // 对于“使用 Apple at Work & School 登录”用户，此值可能为空。例如，年龄较小的学生可能没有电子邮件地址。
    private String email;

    //一个字符串或布尔值，指示服务是否验证电子邮件。该值可以是字符串 （） 或布尔值 （ 或 ）。
    // 系统可能不会验证“使用 Apple at Work & School 登录”用户的电子邮件地址，此声明适用于这些用户。"true" or "false"truefalse"false"false
    private String email_verified;

    //    一个字符串或布尔值，指示用户共享的电子邮件是否为代理地址。
    //    该值可以是字符串 （ 或 ） 或布尔值 （ 或 ）。"true""false"truefalse
    private String is_private_email;

    //    一个整数值，指示用户是否显示为真人。使用此声明的价值来减少欺诈。可能的值为：（或）、（或）、（或）。
    //    有关详细信息，请参阅 ASU ser检测状态。此声明仅在 iOS 14 及更高版本、macOS 11 及更高版本、watchOS 7 及更高版本、tvOS 14 及更高版本中存在。基于 Web 的应用不存在或不支持该声明。0Unsupported1 Unknown2 LikelyReal
    private String real_user_status;

    //    一个字符串值，表示用于将用户迁移到团队的传输标识符。
    //    此声明仅在您转移应用后的 60 天内存在。有关详细信息
    private String transfer_sub;
}
