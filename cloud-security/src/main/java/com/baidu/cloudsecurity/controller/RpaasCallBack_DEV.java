package com.baidu.cloudsecurity.controller;



import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Formatter;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class RpaasCallBack_DEV {
    public static void main(String[] args) throws Exception {

        // 请求地址
        String appEnvConfigApiDomain = "https://rpaas.antdigital.com/r/api/invoke";

        // AK
        String ak = "DuQh8xr6PhjyebZC";

        // SK
        String realSk = "UBvW4Xn0A2ZkW9oi";

        // 时间戳，需要用来加签
        long timestamp = 10000;
        String reqId = UUID.randomUUID().toString().replace("-", "");

        // 此为开发应用配置，生产需调整配置，生产配置会连同上面的ak、sk一并发送
        String appId = "20048";
        String envName = "dev";

        JSONObject jsonObject = new JSONObject()
                .fluentPut("blueprintId", "action_tXvEVDKM")
                .fluentPut("user", new JSONObject())
                .fluentPut("params", JSONObject.parseObject("{\"key\":\"json格式推送内容\"}"));


        String requestBody = jsonObject.toJSONString();
        String sign = buildSign(timestamp,JSONObject.toJSONString(jsonObject),realSk);
        System.out.println("sign:"+sign);

        Map<String, String> headers = ImmutableMap.<String, String>builder()
                .put("x-access-key", ak)
                .put("x-sign", sign)
                .put("x-timestamp", Long.toString(timestamp))
                .put("x-request-id", reqId)
                .put("x-rs-app-id", appId)
                .put("x-rs-env", envName)
                .build();

        try {
            String response = sendHttpPostRequest(appEnvConfigApiDomain, headers, requestBody);
            System.out.println("Response: " + response);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String sendHttpPostRequest(String url, Map<String, String> headers, String requestBody) throws IOException {
        try (CloseableHttpClient httpClient = HttpClients.createDefault
                ()) {
            HttpPost httpPost = new HttpPost(url);
            // 设置请求头
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                httpPost.setHeader(entry.getKey(), entry.getValue());
            }
            // 设置请求体和内容类型
            httpPost.setEntity(new StringEntity(requestBody, "UTF-8"));

            httpPost.setHeader("Content-Type", "application/json");
            // 设置超时
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(10000)
                    .setSocketTimeout(10000)
                    .build();
            httpPost.setConfig(requestConfig);
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getStatusLine().getStatusCode
                        ();
                HttpEntity responseEntity = response.getEntity();
                String responseString = responseEntity != null ? EntityUtils.toString(responseEntity):
                        null;
                if (statusCode >= 200 && statusCode < 300) {
                    return responseString;
                } else {
                    throw new IOException("HTTP error code: " + statusCode + ", Response: " + responseString);
                }
            }
        }
    }
    public static String buildSign(long timestamp, String body, String realSk) throws Exception {
        String canonicalRequest = "POST." + "\n"
                + "/r/api/invoke" + "\n"
                + sha256hex(body.getBytes(StandardCharsets.UTF_8)) +
                "\n";
        String stringToSign = "HMAC-SHA256" + "\n"
                + timestamp + "\n"
                + sha256hex(canonicalRequest.getBytes(StandardCharsets.UTF_8)) + "\n";
        return sign(
                stringToSign.getBytes(StandardCharsets.UTF_8),realSk.getBytes(StandardCharsets.UTF_8)
        );
    }
    /**
     * sha256hex
     *
     * @param input input

     * @return digest
     */
    public static String sha256hex(byte[] input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input);
            StringBuilder sb = new StringBuilder();
            Formatter formatter = new Formatter(sb);
            for (byte b : hash) {
                formatter.format("%02X", b);
            }
            return sb.toString().toLowerCase(Locale.ROOT);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
    /**
     * 签名
     *
     * @param message msg
     * @param key key
     * @return sign
     * @throws Exception ex
     */
    public static String sign(byte[] message, byte[] key) throws Exception {
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, "HmacSHA256");
        sha256Hmac.init(secretKeySpec);
        byte[] signatureBytes = sha256Hmac.doFinal(message);
        StringBuilder sb = new StringBuilder();
        Formatter formatter = new Formatter(sb);
        for (byte b : signatureBytes) {
            formatter.format("%02X", b);
        }
        return sb.toString().toLowerCase(Locale.ROOT);
    }
}

