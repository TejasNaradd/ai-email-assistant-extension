package com.email.generator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailGeneratorService {

    private final WebClient webClient;

    @Value("${GEMINI_URL}")
    private String geminiApiUrl;
    @Value("${GEMINI_KEY}")
    private String geminiApiKey;

    public String generateEmailReply(EmailRequest emailRequest) {
        String detail=buildPrompt(emailRequest);
        String aiResponse=genrateEmailContent(detail);
        String processResponse=processAiResponse(aiResponse);
        return processResponse;
    }

    public String genrateEmailContent(String details) {

        Map<String, Object> requestBody = Map.of(
                "model", "gemini-3.5-flash",
                "input", details
        );

        String response = webClient.post()
                .uri(geminiApiUrl)
                .header("Content-Type", "application/json")
                .header("X-goog-api-key", geminiApiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        log.info("response={}", response);

        return response;
    }



    private String processAiResponse(String aiResponse) {
        try{
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode=objectMapper.readTree(aiResponse);
            JsonNode textNode=rootNode.path("steps")
                    .get(1)
                    .path("content")
                    .get(0)
                    .path("text");
            String reply=textNode.asText()
                    .replaceAll("```json\\n", "")
                    .replaceAll("\\n```", "")
                    .trim();

            log.info("Response from Cleaning ai {} ",reply);

            return reply;

        } catch (Exception e) {
            e.printStackTrace();
            return "Error Processing AI Response "+e.getMessage();

        }
    }

    private String buildPrompt(EmailRequest emailRequest) {
        StringBuilder prompt=new StringBuilder();
        prompt.append("""
        You are an AI Email Reply Assistant.
        
        Your task is to generate ONLY a professional email reply.
        
        Rules:
        1. Return only the email reply Donot give subject again in reply.
        2. Do NOT explain your reasoning.
        3. Do NOT provide multiple options.
        4. Do NOT say things like "Here are three options", "Use this if...", or "Since this is an automated email...".
        5. Do NOT use Markdown.
        6. Do NOT wrap the response in ``` blocks.
        7. Keep the reply concise and natural.
        8. Use exactly one blank line between paragraphs.
        9. Include a subject line only if appropriate.
        10. If the original email is from a no-reply or automated address, politely explain that no reply is necessary, or generate a reply only if the user's request implies contacting customer support.
        
        """);

        prompt.append("Generate a professional email reply for following email ");
        if(emailRequest.getTone()!=null && emailRequest.getTone().length()>0){
            prompt.append("Use a ").append(emailRequest.getTone()).append(" tone\n");
        }else{
            prompt.append("Use Professional tone ");
        }
        prompt.append("Original Email : \n").append(emailRequest.getEmailContent());

        log.info("prompt={}", prompt.toString());
        return prompt.toString();
    }

}
