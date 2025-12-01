package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println(">>>>>>>>>> STARTING FINAL SUBMISSION FOR SANDEEP REDDY <<<<<<<<<<");
        
        // 1. CONFIGURATION
        String myName = "Sandeep Reddy";
        String myRegNo = "22BCE1958";
        String myEmail = "bsreddy1606@gmail.com";
        String initUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        // 2. THE CORRECT SQL QUERY (Question 2 - Even RegNo)
        // Logic: Filter > 70k, Join Dept, Calc Age, Concat Names, Limit 10, Order by Dept ID
        String finalSqlQuery = "SELECT " +
                "d.DEPARTMENT_NAME, " +
                "AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURDATE())) AS AVERAGE_AGE, " +
                "SUBSTRING_INDEX(GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) SEPARATOR ', '), ', ', 10) AS EMPLOYEE_LIST " +
                "FROM EMPLOYEE e " +
                "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "WHERE e.EMP_ID IN (SELECT DISTINCT p.EMP_ID FROM PAYMENTS p WHERE p.AMOUNT > 70000) " +
                "GROUP BY d.DEPARTMENT_NAME, d.DEPARTMENT_ID " +
                "ORDER BY d.DEPARTMENT_ID DESC";

        RestTemplate restTemplate = new RestTemplate();

        // 3. SEND FIRST REQUEST
        Map<String, String> initBody = new HashMap<>();
        initBody.put("name", myName);
        initBody.put("regNo", myRegNo);
        initBody.put("email", myEmail);

        HttpHeaders initHeaders = new HttpHeaders();
        initHeaders.setContentType(MediaType.APPLICATION_JSON);
        initHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        HttpEntity<Map<String, String>> initEntity = new HttpEntity<>(initBody, initHeaders);

        try {
            System.out.println("Step 1: Requesting Webhook...");
            ResponseEntity<Map> initResponse = restTemplate.postForEntity(initUrl, initEntity, Map.class);
            Map<String, Object> respBody = initResponse.getBody();
            
            System.out.println("Server Response: " + respBody);

            if (respBody == null) return;

            // 4. SMART TOKEN & URL EXTRACTION
            String accessToken = (String) respBody.get("accessToken");
            
            // Fail-safe logic to find the URL even if the key is weird
            String webhookUrl = null;
            if (respBody.containsKey("webhookUrl")) webhookUrl = (String) respBody.get("webhookUrl");
            else if (respBody.containsKey("url")) webhookUrl = (String) respBody.get("url");
            else if (respBody.containsKey("callbackUrl")) webhookUrl = (String) respBody.get("callbackUrl");
            else {
                // Nuclear option: Find ANY value that looks like a URL
                for (Object val : respBody.values()) {
                    if (val instanceof String && ((String) val).startsWith("http")) {
                        webhookUrl = (String) val;
                        break;
                    }
                }
            }

            if (webhookUrl == null || accessToken == null) {
                System.out.println("CRITICAL ERROR: Could not find 'webhookUrl' or 'accessToken' in response.");
                return;
            }

            System.out.println("Target Webhook: " + webhookUrl);

            // 5. SUBMIT SOLUTION
            HttpHeaders submitHeaders = new HttpHeaders();
            submitHeaders.setContentType(MediaType.APPLICATION_JSON);
            submitHeaders.set("Authorization", accessToken); // JWT Token

            Map<String, String> submitBody = new HashMap<>();
            submitBody.put("finalQuery", finalSqlQuery);

            HttpEntity<Map<String, String>> submitEntity = new HttpEntity<>(submitBody, submitHeaders);

            System.out.println("Step 2: Submitting SQL Solution...");
            ResponseEntity<String> finalResponse = restTemplate.postForEntity(webhookUrl, submitEntity, String.class);
            
            System.out.println(">>>>>>>>>> MISSION SUCCESS! RESPONSE BELOW: <<<<<<<<<<");
            System.out.println(finalResponse.getBody());
            System.out.println(">>>>>>>>>> END OF AUTOMATION <<<<<<<<<<");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}