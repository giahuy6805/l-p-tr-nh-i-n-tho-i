package com.example.iphone;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private Button buttonFetch;
    private TextView textViewApiResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        buttonFetch = findViewById(R.id.buttonFetch);
        textViewApiResult = findViewById(R.id.textViewApiResult);

        buttonFetch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Sử dụng ApiService để lấy dữ liệu
                ApiService.getApiResponse("https://jsonplaceholder.typicode.com/posts", new ApiService.ApiResponseListener() {
                    @Override
                    public void onSuccess(String response) {
                        try {
                            // Parse chuỗi JSON thành một mảng theo cách thủ công
                            JSONArray jsonArray = new JSONArray(response);
                            StringBuilder formattedResult = new StringBuilder();

                            // Lặp qua 5 post đầu tiên và chỉ lấy tiêu đề
                            for (int i = 0; i < 5 && i < jsonArray.length(); i++) {
                                JSONObject post = jsonArray.getJSONObject(i);
                                String title = post.getString("title");
                                formattedResult.append("Post ").append(i + 1).append(": ").append(title).append("\n\n");
                            }

                            textViewApiResult.setText(formattedResult.toString());

                        } catch (Exception e) {
                            e.printStackTrace();
                            textViewApiResult.setText("Lỗi khi xử lý dữ liệu JSON.");
                        }
                    }

                    @Override
                    public void onError(String error) {
                        textViewApiResult.setText("Lỗi khi lấy dữ liệu: " + error);
                    }
                });
            }
        });
    }
}
