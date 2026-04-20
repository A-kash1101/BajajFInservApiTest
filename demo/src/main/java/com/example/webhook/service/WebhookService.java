package com.example.webhook.service;

import com.example.webhook.dto.GenerateWebhookRequest;
import com.example.webhook.dto.GenerateWebhookResponse;
import com.example.webhook.dto.SubmitSolutionRequest;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WebhookService {

    private final RestTemplate restTemplate;

    // Replace this with your actual API URL
    private static final String GENERATE_WEBHOOK_URL =
            "https :// bfhldevapigw . healthrx . co . in / hiring / generateWebhook / JAVA";

    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void executeFlow() {

        // Step 1: Create request body
        GenerateWebhookRequest request = new GenerateWebhookRequest(
                "Your Name",
                "Your Registration Number",
                "your@email.com"
        );

        // Step 2: Send POST request
        GenerateWebhookResponse response = restTemplate.postForObject(
                GENERATE_WEBHOOK_URL,
                request,
                GenerateWebhookResponse.class
        );

        if (response == null) {
            throw new RuntimeException("Webhook generation failed");
        }

        // Step 3: Solve SQL problem
        String finalSqlQuery = solveSqlProblem();

        // Step 4: Send final SQL query
        sendFinalQuery(
                response.getWebhook(),
                response.getAccessToken(),
                finalSqlQuery
        );
    }

    private String solveSqlProblem() {

        // Replace this SQL with your actual final SQL query

        return "SELECT * FROM EMPLOYEE;";
    }

    private void sendFinalQuery(
            String webhookUrl,
            String jwtToken,
            String query
    ) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // JWT token in Authorization header
        headers.setBearerAuth(jwtToken);

        SubmitSolutionRequest body =
                new SubmitSolutionRequest(query);

        HttpEntity<SubmitSolutionRequest> entity =
                new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                webhookUrl,
                HttpMethod.POST,
                entity,
                String.class
        );

        System.out.println("Submission Response: " + response.getBody());
    }
}