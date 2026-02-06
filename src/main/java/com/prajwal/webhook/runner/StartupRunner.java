package com.prajwal.webhook.runner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.prajwal.webhook.dto.GenerateRequest;
import com.prajwal.webhook.dto.GenerateResponse;
import com.prajwal.webhook.dto.SubmitRequest;

@Component
public class StartupRunner implements CommandLineRunner {

    private final RestTemplate restTemplate;

    public StartupRunner(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void run(String... args) throws Exception {

       
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        GenerateRequest request = new GenerateRequest(
                "Prajwal Patil",       
                "REG12347",            
                "pp28032001@gmail.com"  
        );

        ResponseEntity<GenerateResponse> response = restTemplate.postForEntity(generateUrl, request, GenerateResponse.class);

        GenerateResponse body = response.getBody();

        String webhookUrl = body.getWebhook();
        String accessToken = body.getAccessToken();

        System.out.println("Webhook: " + webhookUrl);
        System.out.println("Token: " + accessToken);

        
        String finalQuery = solveSql("REG12347");

        
        submitAnswer(webhookUrl, accessToken, finalQuery);
    }

    private String solveSql(String regNo) {

        int lastTwo = Integer.parseInt(regNo.substring(regNo.length() - 2));

        if (lastTwo % 2 == 0) {
            
            return "";
        } else {
            
            return "WITH salary_data AS ( " + "SELECT e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, e.DOB, " +
                    "d.DEPARTMENT_ID, d.DEPARTMENT_NAME, " +
                    "SUM(p.AMOUNT) AS total_salary " + "FROM EMPLOYEE e " +
                    "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                    "JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
                    "WHERE DAY(p.PAYMENT_TIME) <> 1 " +
                    "GROUP BY e.EMP_ID, e.FIRST_NAME, e.LAST_NAME, e.DOB, " +
                    "d.DEPARTMENT_ID, d.DEPARTMENT_NAME ), " + "ranked_data AS ( " + "SELECT *, RANK() OVER (PARTITION BY DEPARTMENT_ID " +
                    "ORDER BY total_salary DESC) AS rnk " +
                    "FROM salary_data ) " + "SELECT DEPARTMENT_NAME, " +
                    "total_salary AS SALARY, " +
                    "CONCAT(FIRST_NAME, ' ', LAST_NAME) AS EMPLOYEE_NAME, " +
                    "TIMESTAMPDIFF(YEAR, DOB, CURDATE()) AS AGE " +
                    "FROM ranked_data WHERE rnk = 1;";
        }
    }


    private void submitAnswer(String url, String token, String query) {

        SubmitRequest submitRequest = new SubmitRequest(query);

        HttpHeaders headers = new HttpHeaders();
        
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        headers.set("Authorization", token);

        HttpEntity<SubmitRequest> entity = new HttpEntity<>(submitRequest, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity("https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA",entity,String.class);
        

        System.out.println("Submission Response: " + response.getBody());
    }	

}
