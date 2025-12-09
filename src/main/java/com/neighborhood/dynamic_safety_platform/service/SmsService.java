package com.neighborhood.dynamic_safety_platform.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

@Service
public class SmsService {

    @Value("${fast2sms.api.key:}")
    private String apiKey;

    public boolean sendSms(String mobileNumber, String message) {
        if (apiKey == null || apiKey.isBlank()) {
            System.out.println("SMS API key not configured, skipping SMS. Msg: " + message);
            return false;
        }
        try {
            String urlStr = "https://www.fast2sms.com/dev/bulkV2";
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("authorization", apiKey);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String payload = "{"
                    + "\"route\":\"v3\","
                    + "\"sender_id\":\"TXTIND\","
                    + "\"message\":\"" + message.replace("\"","'") + "\","
                    + "\"language\":\"english\","
                    + "\"flash\":0,"
                    + "\"numbers\":\"" + mobileNumber + "\""
                    + "}";

            OutputStream os = conn.getOutputStream();
            os.write(payload.getBytes());
            os.flush();
            int code = conn.getResponseCode();
            return code >= 200 && code < 300;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
