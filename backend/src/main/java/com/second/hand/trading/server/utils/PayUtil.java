package com.second.hand.trading.server.utils;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.second.hand.trading.server.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PayUtil {
    @Autowired
    private OrderService orderService;
    private final String APP_ID = "9021000160608906";
    private final String APP_PRIVATE_KEY = "MIIEvAIBADANBgkqhkiG9w0BAQEFAASCBKYwggSiAgEAAoIBAQCPuPT62QYp6qSMRnkfCC+0vcK1sKAcdQMalXOovQbSG7Zi90ir4Wz0Se8H2ZnbIfCZsGVIPH625zCRj9KKNSOq9hQ1hDyDP2xBVvdCE9aQZtQcxxAbKIiu2QC6WyJkIa0o2jOJgR3aR8NK0C7CIs2OWrVi+GYjkupiOJhAGubJM98fetxfL5x1+1hJgJEteD5FFCuJmWQ1USXRVImEq7vPqx7yjg3BkKrKmVyrocraDuQRBbZqI0NXsWd42eYnwth8facB4qjEvmUF8Zr9EgfcCvMTsoYYxBL/gXGw6xZYvfsJmTLnQPzlZzZy/vOD0NfKSZBsXNdQv/uVn9n8AtApAgMBAAECggEABkUQUt0i2rNEyGXOpN7rjdv1YY25/mPQZdl9OTA92u6gj0KwZecopKORDOuePaQGZf3+/R6+fGYrhT4b9jGJQ80GZqtFJIigxVzw3m4VHymNOVAp0LV8+Pu4f2i4YFvjvPN/6hC656nXyCy6zXdNNleYsB+b/RNMrEpBwhIqXT6YNbyRLZkIOJWiKs4VbBAeYWsZV0UHqpvMqAQjE75s8ikykMdrcYGqoYedSlBzILM3XJ3ddjBFP1b4EKXYAwjCy/dhN1AepAe0V/1UOIQc3j20SMvMyseRsQmpHEl/OaFJtqSN0WZVsGOkQQ3l99PXYKOv78/NoPAo3MZTCkkKHQKBgQDXF6tO1ATIUbDsHCvwWYPJvLw6jMttYQEehphZAipnyKz8vaOgPsotnwUFe10lNuwVn1dDRPryHGL/JcGrd8w+7sVbal4mT62b6bM3zON/WsbLeJO7LzRrbZVSN4cIwPQ2LGXx4v2mpHIcjzwQIf1P3AtBc46mZESi3Ux4Wa8/1wKBgQCrDnTxueOov5G4Vn9Rv9lftfeGwggsDK6mg4XrNxDkOgTIwa1ANZSaExzRgk/M19hkQzBeMAQad4xselJ2Plrm2kMohNzkOTiCOHqKa+BULkydOBRaZV14DvsQKs7rjkAzuRdGkogB7hoGN7zjDGuk5i3H/NusKAvLm6fV+9xv/wKBgCNZtYLwH5UYr/4uJx6KZ7l5NmpdB3YDkl6E+nbufy+tcJjdRg4pI6tZzkZ3XvilzSlEld/tb1zpQ2/xsaHPv5a8QV1j3vNm9v5/6z+Jgf5FWhTIzWbfPDtHuFnZ3GyY4cohg+O8TbncnxCIjfOM0ogUfxkTt+cq5Yjq3A2Pl9jjAoGADxIQ/5MPGbj3D7SfNwaeEi6oBjlmGutrH8SKsfSCCnmKHl3h87xEwWZZraO7gCKsL/kzc7jrQ6Gwv4XvafeIbrpgHFvIUlswPVjYgwWKGCCUI23jbSttFrzLJdt/q4U25tex00fpr7HYnR+gBqj7euXEts/yUrKch23JVbMA8uUCgYADgO+XZ4R5qFfwzh14UflEOOBsCaTNwbvA01IuQQxCUar2Hcy9zDHBPOeIDSne35WbBNMtWSqRikCrUwkcysPMObTGoqfc9pzXjn5HPtILp4kvXSBeRoRvcefA8n1HoNt6o4TWospXslivDBJpFd6UA1rgaQTm5c8z/Hx+06rFAw==";

    private final String CHARSET = "UTF-8";
    private final String ALIPAY_PUBLIC_KEY = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA0XFfw9J+LSq7I9BJnQsvsrT9PYGC0xulkAUEqhUEs7pdQTDMcbtTnbYPsTuMDx9K20aeApoRRQ3703QfdAMlKdpG2GccZmYgAeETZwIDjP3KovzvJDAlre6QgOviQWRnPp5X6vZxu3ulEejZQA07r7fmA4cU5h8Gt7+d1hkc2O36ga87kzvmmr/cbk+dvLUaTag1VZB6rkOWR5MzBsIXdQQ1mgdsE5dEm7rj2RHt/E53kvN0u0+NYSZiknzAK9UI1hhORO/UEzt1I5mFN5fY/YdxDzif2ZTixMe7qtSrci/F9xxxLkMbGq8d45ugG6vCc2dck7hayH8SdG37zF6RhwIDAQAB";
    private final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private final String FORMAT = "JSON";
    private final String SIGN_TYPE = "RSA2";
    private final String NOTIFY_URL = "http://a22fe8a9.natappfree.cc/api/alipay/toSuccess";
    private final String RETURN_URL = "http://localhost:8080/api/alipay/toSuccess";
    private AlipayClient alipayClient = null;

    public String sendRequestToAlipay(String outTradeNo, Float totalAmount, String subject) throws AlipayApiException {
        alipayClient = new DefaultAlipayClient(GATEWAY_URL, APP_ID, APP_PRIVATE_KEY, FORMAT, CHARSET, ALIPAY_PUBLIC_KEY, SIGN_TYPE);

        AlipayTradePagePayRequest alipayRequest = new AlipayTradePagePayRequest();
        alipayRequest.setReturnUrl(RETURN_URL);
        alipayRequest.setNotifyUrl(NOTIFY_URL);

        String body = "";
        alipayRequest.setBizContent("{\"out_trade_no\":\"" + outTradeNo + "\","
                + "\"total_amount\":\"" + totalAmount + "\","
                + "\"subject\":\"" + subject + "\","
                + "\"body\":\"" + body + "\","
                + "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"}");

        String result = alipayClient.pageExecute(alipayRequest).getBody();
        System.out.println("返回的结果是"+result );
        return result;
    }

    public String query(String id){
        AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", id);
        request.setBizContent(bizContent.toString());
        AlipayTradeQueryResponse response = null;
        String body=null;
        try {
            response = alipayClient.execute(request);
            body = response.getBody();
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
        if(response.isSuccess()){
            System.out.println("调用成功");
        } else {
            System.out.println("调用失败");
        }
        return body;
    }
}
