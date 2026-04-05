package com.taskqueue.worker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Random;

/**
 * Processor for "email_send" task type.
 *
 * This SIMULATES sending an email (doesn't actually send one).
 * It logs the email details, sleeps for 2-5 seconds (to simulate work),
 * and returns a success message.
 */
@Component
public class EmailSendProcessor implements TaskProcessor {

    private static final Logger log = LoggerFactory.getLogger(EmailSendProcessor.class);
    private final Random random = new Random();

    @Override
    public String getTaskType() {
        return "email_send";
    }

    @Override
    public String process(String taskId, Map<String, Object> payload) throws Exception {
        // Extract email fields from payload
        String to = payload.get("to").toString();
        String subject = payload.get("subject").toString();
        String body = payload.get("body").toString();

        log.info("[Task:{}] Sending email to: {}", taskId, to);
        log.info("[Task:{}] Subject: {}", taskId, subject);
        log.info("[Task:{}] Body: {}", taskId, body);

        // Simulate email sending delay (2-5 seconds as per requirements)
        int sleepTime = 2000 + random.nextInt(3000); // 2000-5000 ms
        log.info("[Task:{}] Simulating email delivery... ({}ms)", taskId, sleepTime);
        Thread.sleep(sleepTime);

        // Return success result
        String result = String.format(
                "{\"status\": \"sent\", \"to\": \"%s\", \"subject\": \"%s\", \"delivery_time_ms\": %d}",
                to, subject, sleepTime);

        log.info("[Task:{}] Email sent successfully to {}", taskId, to);
        return result;
    }
}
