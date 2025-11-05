package com.sky.utils;

import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * HTTP客户端工具类
 * 封装Apache HttpClient，用于发送HTTP请求，支持GET、POST等方式
 * 
 * @author sky
 * @since 2024-01-01
 */
public class HttpClientUtil {

    /**
     * 请求超时时间（毫秒），默认5秒
     */
    static final int TIMEOUT_MSEC = 5 * 1000;

    /**
     * 发送GET方式请求
     * 
     * @param url 请求URL
     * @param paramMap URL参数Map，key为参数名，value为参数值
     * @return String 响应体内容，如果请求失败返回空字符串
     */
    public static String doGet(String url, Map<String, String> paramMap) {
        // 创建Httpclient对象
        CloseableHttpClient httpClient = HttpClients.createDefault();
        String result = "";
        CloseableHttpResponse response = null;

        try {
            // 创建访问的地址
            URIBuilder builder = new URIBuilder(url);
            if (paramMap != null) {
                for (String key : paramMap.keySet()) {
                    builder.addParameter(key, paramMap.get(key));
                }
            }
            URI uri = builder.build();

            // 创建http GET请求
            HttpGet httpGet = new HttpGet(uri);

            // 设置请求的配置
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(TIMEOUT_MSEC)
                    .setSocketTimeout(TIMEOUT_MSEC)
                    .setConnectionRequestTimeout(TIMEOUT_MSEC)
                    .build();
            httpGet.setConfig(requestConfig);

            // 执行请求
            response = httpClient.execute(httpGet);

            // 判断响应状态
            if (response.getStatusLine().getStatusCode() == 200) {
                result = EntityUtils.toString(response.getEntity(), "UTF-8");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return result;
    }

    /**
     * 发送POST方式请求（表单格式）
     * 以application/x-www-form-urlencoded格式发送POST请求
     * 
     * @param url 请求URL
     * @param paramMap 表单参数Map，key为参数名，value为参数值
     * @return String 响应体内容，如果请求失败返回空字符串
     */
    public static String doPost(String url, Map<String, String> paramMap) {
        // 创建Httpclient对象
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        String result = "";

        try {
            // 创建Http Post请求
            HttpPost httpPost = new HttpPost(url);

            // 设置请求的配置
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(TIMEOUT_MSEC)
                    .setSocketTimeout(TIMEOUT_MSEC)
                    .setConnectionRequestTimeout(TIMEOUT_MSEC)
                    .build();
            httpPost.setConfig(requestConfig);

            if (paramMap != null) {
                // 创建参数列表
                List<NameValuePair> paramList = new ArrayList<>();
                for (Map.Entry<String, String> param : paramMap.entrySet()) {
                    paramList.add(new BasicNameValuePair(param.getKey(), param.getValue()));
                }
                // 模拟表单
                UrlEncodedFormEntity entity = new UrlEncodedFormEntity(paramList);
                httpPost.setEntity(entity);
            }

            // 执行http请求
            response = httpClient.execute(httpPost);
            result = EntityUtils.toString(response.getEntity(), "UTF-8");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return result;
    }

    /**
     * 发送POST方式请求，发送JSON数据
     * 以application/json格式发送POST请求
     * 
     * @param url 请求URL
     * @param json JSON格式的请求体字符串
     * @return String 响应体内容，如果请求失败返回空字符串
     */
    public static String doPostJSON(String url, String json) {
        // 创建Httpclient对象
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;
        String result = "";

        try {
            // 创建Http Post请求
            HttpPost httpPost = new HttpPost(url);

            // 设置请求的配置
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(TIMEOUT_MSEC)
                    .setSocketTimeout(TIMEOUT_MSEC)
                    .setConnectionRequestTimeout(TIMEOUT_MSEC)
                    .build();
            httpPost.setConfig(requestConfig);

            if (json != null) {
                // 设置请求头
                httpPost.setHeader("Content-Type", "application/json");
                // 设置请求体
                StringEntity entity = new StringEntity(json, "UTF-8");
                httpPost.setEntity(entity);
            }

            // 执行http请求
            response = httpClient.execute(httpPost);
            result = EntityUtils.toString(response.getEntity(), "UTF-8");

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (response != null) {
                    response.close();
                }
                httpClient.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return result;
    }
}