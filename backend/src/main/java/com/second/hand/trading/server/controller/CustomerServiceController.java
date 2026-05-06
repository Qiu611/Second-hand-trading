package com.second.hand.trading.server.controller;

import com.alibaba.fastjson.JSONObject;
import com.second.hand.trading.server.model.MessageRequest;
import com.second.hand.trading.server.vo.ResponseVO;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/customerService")
public class CustomerServiceController {

    @Resource
    private OllamaChatModel ollamaChatModel;
    @Resource
    private RestTemplate restTemplate;

    @PostMapping("/message")
    public ResponseVO<String> receiveMessage(@RequestBody MessageRequest message) {
        String sessionId = message.getSessionId();
        String message1 = message.getMessage();
        String messages = "请使用中文简体回答,并控制字数在30字以内：" + message.getMessage();
        Prompt prompt = new Prompt(new UserMessage(messages));
        ChatResponse chatResponse = ollamaChatModel.call(prompt);
        String content = chatResponse.getResult().getOutput().getContent();
        content = content.split("```")[1];
        System.out.println("content = " + content);
        return ResponseVO.ok(content);
    }


    @PostMapping("/message2")
    public ResponseVO<String> receiveMessage2 (@RequestBody MessageRequest message) {
        Map<String, Object> requestBody = new HashMap<>();
        String message1 = message.getMessage();
        requestBody.put("message", message1);
        requestBody.put("mode", "chat");
        requestBody.put("userId", 1);
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.setContentType(MediaType.APPLICATION_JSON);
        requestHeaders.set("Authorization","7J8T4AM-FRY4VS3-HJAC0GS-RAWN40D");
        requestHeaders.set("accept", "application/json");
        HttpEntity<Map<String, Object>> r = new HttpEntity<Map<String, Object>>(requestBody, requestHeaders);

        String url = "http://localhost:3001/api/v1/workspace/ai/thread/2f5b723f-37b2-4546-a4b4-1812c229c900/chat";
        String content = restTemplate.postForObject(url, r, String.class);

        JSONObject jsonObject = JSONObject.parseObject(content);
        String aiAnswer = (String)jsonObject.get("textResponse");
        content = aiAnswer.split("```")[1];
        return ResponseVO.ok(content);
    }

}
