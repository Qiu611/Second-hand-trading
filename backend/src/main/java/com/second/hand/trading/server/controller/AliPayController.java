package com.second.hand.trading.server.controller;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.second.hand.trading.server.enums.ErrorMsg;
import com.second.hand.trading.server.model.OrderModel;
import com.second.hand.trading.server.service.OrderService;
import com.second.hand.trading.server.utils.PayUtil;
import com.second.hand.trading.server.vo.ResultVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;


import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/api/alipay")
public class AliPayController {
    @Autowired
    private PayUtil payUtil;
    @Autowired
    private OrderService orderService;

    private OrderModel orderModels = null;
    private Long userId = null;
    private String orderNumber = null;
    private Float totalAmount = null;

    @ResponseBody
    @PostMapping("/pay")
    public String alipay(@CookieValue("shUserId") Long userId, @RequestBody OrderModel orderModel) throws AlipayApiException {
        this.userId = userId;
        orderModels = orderModel;
        String time = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String user = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        OrderModel order = orderService.getOrder(orderModel.getId());
        String OrderNum = time + user;
        float oderValue = order.getOrderPrice().floatValue();
        this.totalAmount = oderValue;
        System.out.println("商品名字" + orderModel.getIdleItem().getIdleName());
        System.out.println("用户ID: " + userId);
        System.out.println("生成的订单号: " + OrderNum);
        System.out.println("订单金额: " + oderValue);
        this.orderNumber = OrderNum;
        return payUtil.sendRequestToAlipay(OrderNum, oderValue, orderModel.getIdleItem().getIdleName());

    }

    @GetMapping("/toSuccess")
    public String returns(String out_trade_no) throws ParseException {
        System.out.println("收到支付宝回调，订单号: " + out_trade_no);
        String query = payUtil.query(out_trade_no);
        System.out.println("查询结果: " + query);
        
        JSONObject jsonObject = JSONObject.parseObject(query);
        Object o = jsonObject.get("alipay_trade_query_response");
        
        if (o == null) {
            System.out.println("查询失败，无法获取响应数据");
            return "redirect:http://localhost:8081/#/order";
        }
        
        Map map = (Map) o;
        System.out.println("支付宝返回数据: " + map);
        
        Object s = map.get("trade_status");
        Object code = map.get("code");
        Object totalAmountObj = map.get("total_amount");
        
        if (code != null && code.equals("10000") && s != null && s.equals("TRADE_SUCCESS")) {
            System.out.println("订单支付成功");
            
            if (orderModels != null) {
                orderModels.setUserId(userId);
                orderModels.setOrderNumber(out_trade_no);
                orderModels.setPaymentStatus((byte) 1);
                orderModels.setOrderStatus((byte) 1);
                orderModels.setPaymentTime(new Date());
                orderModels.setPaymentWay("支付宝");
                
                System.out.println("准备更新订单: " + orderModels.getId());
                System.out.println("用户ID: " + userId);
                System.out.println("订单号: " + out_trade_no);
                System.out.println("支付状态: " + orderModels.getPaymentStatus());
                System.out.println("订单状态: " + orderModels.getOrderStatus());
                System.out.println("支付时间: " + orderModels.getPaymentTime());
                
                boolean result = orderService.updateOrder(orderModels);
                System.out.println("订单更新结果: " + result);
            } else {
                System.out.println("订单对象为空，无法更新");
            }

            String redirectUrl = "http://localhost:8081/#/alipay/pay?out_trade_no=" + out_trade_no;
            
            if (totalAmountObj != null) {
                redirectUrl += "&total_amount=" + totalAmountObj.toString();
            } else if (totalAmount != null) {
                redirectUrl += "&total_amount=" + totalAmount.toString();
            }
            
            if (orderModels != null && orderModels.getId() != null) {
                redirectUrl += "&orderId=" + orderModels.getId();
            }
            
            System.out.println("重定向URL: " + redirectUrl);
            return "redirect:" + redirectUrl;
        } else {
            System.out.println("订单支付失败或未完成");
            System.out.println("返回码: " + code);
            System.out.println("交易状态: " + s);
            return "redirect:http://localhost:8081/#/order";
        }
    }
}
