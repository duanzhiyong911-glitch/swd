package com.swd.ljdw.pay.service.impl;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.stripe.model.PaymentIntent;
import com.swd.ljdw.pay.constant.Platform;
import com.swd.ljdw.pay.entity.dto.OrderVO;
import com.swd.ljdw.pay.service.IStripeService;
import com.swd.ljdw.pay.service.MqService;
import com.swd.ljdw.pay.service.PayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import java.util.Date;
import java.util.Objects;

/**
 * Stripe 国际支付逻辑业务类实现类
 * @Author JohnCoding
 * @Date: 2021/10/22 14:30
 */
@Slf4j
@Service
public class StripeServiceImpl implements IStripeService {

    @Autowired
    private PayService payService;

    @Autowired
    @Qualifier("mqServiceImpl")
    private MqService mqService;


    /**
     * 处理成功的支付意图
     * @param paymentIntent
     */
    @Override
    @Transactional
    public void handlePaymentIntentSucceeded(PaymentIntent paymentIntent,String balanceTransaction) {
        String id = paymentIntent.getId();
        Long amount = paymentIntent.getAmount();
        log.info("stripe更新支付，id={}", id);
        payService.finishStripePay(id,String.valueOf(amount),id, DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss"),balanceTransaction);
        //获取最新的订单信息
        OrderVO orderVO = payService.queryOrder(id);
        log.info("stripe支付成功后的最新订单信息，orderVo={}", orderVO);
        //车联网目前不走mq
        if (!Platform.NO_KNOW.equals(Integer.parseInt(orderVO.getPlatformId())) &&
                !Platform.IOTLINK.equals(Integer.parseInt(orderVO.getPlatformId()))){
            log.info("订单号：{} 发送消息到队列",id);
            mqService.sendMessage(id);
        }
    }

    /**
     * 解析stripe返回body 可以从中获取想要的数据
     * @param body
     * @return
     */
    @Override
    public String analysisBody(String body) {
        JSONObject jsonObject = JSONObject.parseObject(body);
        log.info("解析出来的数据，body={}", jsonObject);
        JSONObject data = jsonObject.getJSONObject("data");
        JSONObject object = data.getJSONObject("object");
        JSONObject charges = object.getJSONObject("charges");
        if (Objects.isNull(charges)) {
            return "";
        }
        JSONArray data2 = charges.getJSONArray("data");
        JSONObject jsonObject1 = data2.getJSONObject(0);
        String balanceTransaction = jsonObject1.getString("balance_transaction");
        return balanceTransaction;
    }

//    public static void main(String[] args) {
//        String body = "{\n" +
//                "\"id\":\"evt_3KmFY6AIIE8Fpr8M0FpGScPE\",\n" +
//                "\"object\":\"event\",\n" +
//                "\"api_version\":\"2020-08-27\",\n" +
//                "\"created\":1649415631,\n" +
//                "\"data\":{\n" +
//                "\"object\":{\n" +
//                "\"id\":\"pi_3KmFY6AIIE8Fpr8M0zWMOyE7\",\n" +
//                "\"object\":\"payment_intent\",\n" +
//                "\"amount\":2102,\n" +
//                "\"amount_capturable\":0,\n" +
//                "\"amount_received\":2102,\n" +
//                "\"application\":null,\n" +
//                "\"application_fee_amount\":null,\n" +
//                "\"automatic_payment_methods\":null,\n" +
//                "\"canceled_at\":null,\n" +
//                "\"cancellation_reason\":null,\n" +
//                "\"capture_method\":\"automatic\",\n" +
//                "\"charges\":{\n" +
//                "\"object\":\"list\",\n" +
//                "\"data\":[\n" +
//                "{\n" +
//                "\"id\":\"ch_3KmFY6AIIE8Fpr8M0RC6sgq7\",\n" +
//                "\"object\":\"charge\",\n" +
//                "\"amount\":2102,\n" +
//                "\"amount_captured\":2102,\n" +
//                "\"amount_refunded\":0,\n" +
//                "\"application\":null,\n" +
//                "\"application_fee\":null,\n" +
//                "\"application_fee_amount\":null,\n" +
//                "\"balance_transaction\":\"txn_3KmFY6AIIE8Fpr8M0WUfWAKj\",\n" +
//                "\"billing_details\":{\n" +
//                "\"address\":{\n" +
//                "\"city\":null,\n" +
//                "\"country\":null,\n" +
//                "\"line1\":null,\n" +
//                "\"line2\":null,\n" +
//                "\"postal_code\":null,\n" +
//                "\"state\":null\n" +
//                "},\n" +
//                "\"email\":null,\n" +
//                "\"name\":null,\n" +
//                "\"phone\":null\n" +
//                "},\n" +
//                "\"calculated_statement_descriptor\":\"WWW.SEEWORLD.COM\",\n" +
//                "\"captured\":true,\n" +
//                "\"created\":1649415630,\n" +
//                "\"currency\":\"usd\",\n" +
//                "\"customer\":null,\n" +
//                "\"description\":null,\n" +
//                "\"destination\":null,\n" +
//                "\"dispute\":null,\n" +
//                "\"disputed\":false,\n" +
//                "\"failure_balance_transaction\":null,\n" +
//                "\"failure_code\":null,\n" +
//                "\"failure_message\":null,\n" +
//                "\"fraud_details\":{\n" +
//                "},\n" +
//                "\"invoice\":null,\n" +
//                "\"livemode\":false,\n" +
//                "\"metadata\":{\n" +
//                "},\n" +
//                "\"on_behalf_of\":null,\n" +
//                "\"order\":null,\n" +
//                "\"outcome\":{\n" +
//                "\"network_status\":\"approved_by_network\",\n" +
//                "\"reason\":null,\n" +
//                "\"risk_level\":\"normal\",\n" +
//                "\"risk_score\":61,\n" +
//                "\"seller_message\":\"Payment complete.\",\n" +
//                "\"type\":\"authorized\"\n" +
//                "},\n" +
//                "\"paid\":true,\n" +
//                "\"payment_intent\":\"pi_3KmFY6AIIE8Fpr8M0zWMOyE7\",\n" +
//                "\"payment_method\":\"pm_1KmFYHAIIE8Fpr8Mt23eDulQ\",\n" +
//                "\"payment_method_details\":{\n" +
//                "\"card\":{\n" +
//                "\"brand\":\"visa\",\n" +
//                "\"checks\":{\n" +
//                "\"address_line1_check\":null,\n" +
//                "\"address_postal_code_check\":null,\n" +
//                "\"cvc_check\":\"pass\"\n" +
//                "},\n" +
//                "\"country\":\"US\",\n" +
//                "\"exp_month\":12,\n" +
//                "\"exp_year\":2034,\n" +
//                "\"fingerprint\":\"tqsb0xoGXZqAkSQo\",\n" +
//                "\"funding\":\"credit\",\n" +
//                "\"installments\":null,\n" +
//                "\"last4\":\"4242\",\n" +
//                "\"mandate\":null,\n" +
//                "\"network\":\"visa\",\n" +
//                "\"three_d_secure\":null,\n" +
//                "\"wallet\":null\n" +
//                "},\n" +
//                "\"type\":\"card\"\n" +
//                "},\n" +
//                "\"receipt_email\":null,\n" +
//                "\"receipt_number\":null,\n" +
//                "\"receipt_url\":\"https://pay.stripe.com/receipts/acct_1JUSfwAIIE8Fpr8M/ch_3KmFY6AIIE8Fpr8M0RC6sgq7/rcpt_LTBwRvc8ydUh1b0J0cWuPzbYjrQNBa0\",\n" +
//                "\"refunded\":false,\n" +
//                "\"refunds\":{\n" +
//                "\"object\":\"list\",\n" +
//                "\"data\":[\n" +
//                "],\n" +
//                "\"has_more\":false,\n" +
//                "\"total_count\":0,\n" +
//                "\"url\":\"/v1/charges/ch_3KmFY6AIIE8Fpr8M0RC6sgq7/refunds\"\n" +
//                "},\n" +
//                "\"review\":null,\n" +
//                "\"shipping\":null,\n" +
//                "\"source\":null,\n" +
//                "\"source_transfer\":null,\n" +
//                "\"statement_descriptor\":null,\n" +
//                "\"statement_descriptor_suffix\":null,\n" +
//                "\"status\":\"succeeded\",\n" +
//                "\"transfer_data\":null,\n" +
//                "\"transfer_group\":null\n" +
//                "}\n" +
//                "],\n" +
//                "\"has_more\":false,\n" +
//                "\"total_count\":1,\n" +
//                "\"url\":\"/v1/charges?payment_intent=pi_3KmFY6AIIE8Fpr8M0zWMOyE7\"\n" +
//                "},\n" +
//                "\"client_secret\":\"pi_3KmFY6AIIE8Fpr8M0zWMOyE7_secret_bPCt96o5sxPorq9Y9MM0mOQQP\",\n" +
//                "\"confirmation_method\":\"automatic\",\n" +
//                "\"created\":1649415618,\n" +
//                "\"currency\":\"usd\",\n" +
//                "\"customer\":null,\n" +
//                "\"description\":null,\n" +
//                "\"invoice\":null,\n" +
//                "\"last_payment_error\":null,\n" +
//                "\"livemode\":false,\n" +
//                "\"metadata\":{\n" +
//                "},\n" +
//                "\"next_action\":null,\n" +
//                "\"on_behalf_of\":null,\n" +
//                "\"payment_method\":\"pm_1KmFYHAIIE8Fpr8Mt23eDulQ\",\n" +
//                "\"payment_method_options\":{\n" +
//                "\"card\":{\n" +
//                "\"installments\":null,\n" +
//                "\"mandate_options\":null,\n" +
//                "\"network\":null,\n" +
//                "\"request_three_d_secure\":\"automatic\"\n" +
//                "}\n" +
//                "},\n" +
//                "\"payment_method_types\":[\n" +
//                "\"card\"\n" +
//                "],\n" +
//                "\"processing\":null,\n" +
//                "\"receipt_email\":null,\n" +
//                "\"review\":null,\n" +
//                "\"setup_future_usage\":null,\n" +
//                "\"shipping\":null,\n" +
//                "\"source\":null,\n" +
//                "\"statement_descriptor\":null,\n" +
//                "\"statement_descriptor_suffix\":null,\n" +
//                "\"status\":\"succeeded\",\n" +
//                "\"transfer_data\":null,\n" +
//                "\"transfer_group\":null\n" +
//                "}\n" +
//                "},\n" +
//                "\"livemode\":false,\n" +
//                "\"pending_webhooks\":1,\n" +
//                "\"request\":{\n" +
//                "\"id\":\"req_AIrlswt6Rg4LLV\",\n" +
//                "\"idempotency_key\":\"56fb8cc5-6f57-441c-af50-06fd46db09eb\"\n" +
//                "},\n" +
//                "\"type\":\"payment_intent.succeeded\"\n" +
//                "}";
//        JSONObject jsonObject = JSONObject.parseObject(body);
//        JSONObject data = jsonObject.getJSONObject("data");
//        JSONObject object = data.getJSONObject("object");
//        JSONObject charges = object.getJSONObject("charges");
//        JSONArray data2 = charges.getJSONArray("data");
//        JSONObject jsonObject1 = data2.getJSONObject(0);
//        String balanceTransaction = jsonObject1.getString("balance_transaction");
//        System.out.println(balanceTransaction);
//    }
}
