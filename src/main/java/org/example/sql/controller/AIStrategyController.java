package org.example.sql.controller;

import com.alibaba.dashscope.app.Application;
import com.alibaba.dashscope.app.ApplicationParam;
import com.alibaba.dashscope.app.ApplicationResult;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AIStrategyController {

    private final String API_KEY = "sk-60c83528749b437897cfc8c6ed9a75c7";
    private final String APP_ID = "e37ee985cb554a9f8806b3c20fd5d4b6";
    private final String QA_APP_ID = "a34b2824bf4a4e979e839357ac05a8d4";

    @PostMapping("/generate-strategy")
    public ResponseEntity<?> generateStrategy(@RequestBody Map<String, Object> request) {
        try {
            // 从请求中获取messages
            Map<String, Object> userMessage = (Map<String, Object>) ((java.util.List<?>) request.get("messages")).get(1);
            String userInput = (String) userMessage.get("content");
            
            // 构建参数
            ApplicationParam param = ApplicationParam.builder()
                    .apiKey(API_KEY)
                    .appId(APP_ID)
                    .prompt(userInput)
                    .build();

            // 调用API
            Application application = new Application();
            ApplicationResult result = application.call(param);

            // 构建响应
            Map<String, Object> responseBody = new java.util.HashMap<>();
            Map<String, Object> choice = new java.util.HashMap<>();
            Map<String, Object> message = new java.util.HashMap<>();
            message.put("content", result.getOutput().getText());
            choice.put("message", message);
            responseBody.put("choices", java.util.Collections.singletonList(choice));

            return ResponseEntity.ok(responseBody);
        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            e.printStackTrace();
            Map<String, String> errorBody = new java.util.HashMap<>();
            errorBody.put("error", e.getMessage());
            return ResponseEntity.status(500).body(errorBody);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> errorBody = new java.util.HashMap<>();
            errorBody.put("error", "内部服务器错误: " + e.getMessage());
            return ResponseEntity.status(500).body(errorBody);
        }
    }
    
    @PostMapping("/travel-qa")
    public ResponseEntity<?> travelQnA(@RequestBody Map<String, Object> request) {
        try {
            String userQuestion = (String) request.get("question");
            
            // 构建旅游问答提示词
            String prompt = "你是一位专业的旅游顾问，擅长解答各种旅游相关问题，提供简洁明了的实用建议。\n\n# 任务\n针对用户的旅游问题，提供简洁、准确、实用的回答，避免冗长的内容。\n\n# 要求\n1. 简洁明了：回答控制在200-300字以内，重点突出核心信息\n2. 信息准确：确保景点开放时间、价格、交通等信息的准确性\n3. 实用性强：提供具体的建议和解决方案\n4. 结构清晰：使用简短的分段和列表，提高可读性\n5. 语言自然：使用口语化的语言，避免专业术语\n\n# 用户问题\n" + userQuestion;
            
            // 构建参数
            ApplicationParam param = ApplicationParam.builder()
                    .apiKey(API_KEY)
                    .appId(QA_APP_ID)
                    .prompt(prompt)
                    .build();

            // 调用API
            Application application = new Application();
            ApplicationResult result = application.call(param);

            // 构建响应
            Map<String, Object> responseBody = new java.util.HashMap<>();
            responseBody.put("answer", result.getOutput().getText());

            return ResponseEntity.ok(responseBody);
        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            e.printStackTrace();
            Map<String, String> errorBody = new java.util.HashMap<>();
            errorBody.put("error", e.getMessage());
            return ResponseEntity.status(500).body(errorBody);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> errorBody = new java.util.HashMap<>();
            errorBody.put("error", "内部服务器错误: " + e.getMessage());
            return ResponseEntity.status(500).body(errorBody);
        }
    }
}
