package com.example.iphone;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiService {

    public interface ApiResponseListener {
        void onSuccess(String response);
        void onError(String error);
    }

    public static void getApiResponse(String urlString, ApiResponseListener listener) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            HttpURLConnection urlConnection = null;
            try {
                URL url = new URL(urlString);
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("GET");
                urlConnection.setReadTimeout(10000 /* milliseconds */);
                urlConnection.setConnectTimeout(15000 /* milliseconds */);
                urlConnection.connect();

                BufferedReader br = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
                StringBuilder sb = new StringBuilder();

                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                br.close();
                // Báo cáo kết quả thành công
                if (listener != null) {
                    // Chuyển về luồng chính để cập nhật UI
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        listener.onSuccess(sb.toString());
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                // Báo cáo lỗi
                if (listener != null) {
                    // Chuyển về luồng chính để cập nhật UI
                     new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        listener.onError(e.getMessage());
                    });
                }
            } finally {
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
            }
        });
    }
}
