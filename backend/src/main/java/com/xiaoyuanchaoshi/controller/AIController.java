package com.xiaoyuanchaoshi.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.xiaoyuanchaoshi.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AIController {

    private static final String API_KEY = "sk-cp-GWtV-PDyWzwtqi8kpY2ktqmMog_PymI_SdpDNXn0UdXoGAOjvPJPfxxykbtFBTFbkpprA06glVh0tT_VcYu0KAUHrfgbw-evVH8QEJuKz4Gs_8q05TjhCZg";
    private static final String API_URL = "https://api.minimaxi.com/v1/text/chatcompletion_v2";

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping("/chat")
    public Result<String> chat(@RequestBody Map<String, String> request) {
        String prompt = request.get("prompt");
        
        if (prompt == null || prompt.trim().isEmpty()) {
            return Result.error("请输入问题内容");
        }

        System.out.println("========== AI 请求开始 ==========");
        System.out.println("请求提示词: " + prompt);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + API_KEY);

            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);

            Map<String, Object> body = new HashMap<>();
            body.put("model", "MiniMax-M2.7");
            body.put("max_tokens", 1024);
            body.put("messages", new Object[]{message});

            System.out.println("请求URL: " + API_URL);
            System.out.println("请求体: " + JSON.toJSONString(body));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(API_URL, entity, String.class);

            System.out.println("响应状态码: " + response.getStatusCode());
            System.out.println("响应体: " + response.getBody());

            if (response.getStatusCode() == HttpStatus.OK) {
                JSONObject json = JSON.parseObject(response.getBody());
                
                if (json.containsKey("base_resp")) {
                    JSONObject baseResp = json.getJSONObject("base_resp");
                    int statusCode = baseResp.getIntValue("status_code");
                    String statusMsg = baseResp.getString("status_msg");
                    
                    if (statusCode != 0) {
                        System.out.println("AI API返回错误: " + statusCode + " - " + statusMsg);
                        return Result.error("AI服务返回错误: " + statusMsg);
                    }
                }
                
                String content = parseAIResponse(json);
                if (content != null) {
                    System.out.println("AI响应解析成功: " + content.substring(0, Math.min(100, content.length())) + "...");
                    System.out.println("========== AI 请求完成 ==========");
                    return Result.success(content);
                } else {
                    System.out.println("AI响应格式不匹配，原始响应: " + json.toJSONString());
                    return Result.error("AI响应格式解析失败，请检查API配置");
                }
            } else if (response.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                System.out.println("API密钥无效或已过期");
                return Result.error("API密钥无效，请检查配置");
            } else if (response.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                System.out.println("请求频率超限");
                return Result.error("请求过于频繁，请稍后再试");
            } else if (response.getStatusCode() == HttpStatus.PAYMENT_REQUIRED) {
                System.out.println("账户余额不足");
                return Result.error("账户余额不足，请充值");
            } else {
                System.out.println("未知HTTP状态码: " + response.getStatusCode());
                return Result.error("AI服务异常，状态码: " + response.getStatusCode());
            }
        } catch (ResourceAccessException e) {
            System.out.println("网络连接失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("网络连接失败，请检查网络或API地址配置");
        } catch (RestClientException e) {
            System.out.println("REST客户端错误: " + e.getMessage());
            e.printStackTrace();
            return Result.error("AI服务调用失败: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("未知异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("系统错误: " + e.getMessage());
        }
    }

    private String parseAIResponse(JSONObject json) {
        if (json.containsKey("choices")) {
            com.alibaba.fastjson2.JSONArray choices = json.getJSONArray("choices");
            if (choices != null && choices.size() > 0) {
                JSONObject choice = choices.getJSONObject(0);
                if (choice.containsKey("message")) {
                    return choice.getJSONObject("message").getString("content");
                }
                if (choice.containsKey("text")) {
                    return choice.getString("text");
                }
            }
        }
        
        if (json.containsKey("data")) {
            JSONObject data = json.getJSONObject("data");
            if (data != null && data.containsKey("choices")) {
                com.alibaba.fastjson2.JSONArray choices = data.getJSONArray("choices");
                if (choices != null && choices.size() > 0) {
                    JSONObject choice = choices.getJSONObject(0);
                    if (choice.containsKey("text")) {
                        return choice.getString("text");
                    }
                    if (choice.containsKey("message")) {
                        return choice.getJSONObject("message").getString("content");
                    }
                }
            }
        }
        
        if (json.containsKey("content")) {
            return json.getString("content");
        }
        
        return null;
    }

    @GetMapping("/test")
    public Result<Map<String, Object>> testConnection() {
        Map<String, Object> result = new HashMap<>();
        result.put("api_url", API_URL);
        result.put("api_key_configured", API_KEY != null && !API_KEY.isEmpty());
        result.put("api_key_length", API_KEY != null ? API_KEY.length() : 0);
        result.put("status", "ok");
        result.put("message", "AI接口配置正常");
        return Result.success(result);
    }

    @PostMapping("/test/prompt")
    public Result<String> testPrompt(@RequestBody Map<String, String> request) {
        String testType = request.getOrDefault("type", "simple");
        
        String prompt;
        switch (testType) {
            case "simple":
                prompt = "你好，请简单介绍一下自己";
                break;
            case "math":
                prompt = "请计算 123 + 456 等于多少";
                break;
            case "chinese":
                prompt = "请用一句话介绍校园超市";
                break;
            case "long":
                prompt = "请写一段关于校园超市运营的建议，不超过100字";
                break;
            default:
                prompt = "Hello, this is a test";
        }
        
        Map<String, String> chatRequest = new HashMap<>();
        chatRequest.put("prompt", prompt);
        return chat(chatRequest);
    }
}
