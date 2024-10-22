package com.example.login;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AIActivity extends AppCompatActivity {

    private EditText etSymptoms;
    private Button btnSubmit;
    private TextView tvResponse;
    private static final String GEMINI_API_KEY = "AIzaSyAyVtzmwuT_lcUpmSZrcRTdMcdK6a1Fmhk";

    // Replace with your actual API key
    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta2/models/gemini-pro:generateText";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai);

        etSymptoms = findViewById(R.id.etSymptoms);
        btnSubmit = findViewById(R.id.btnSubmit);
        final String GEMINI_API_KEY = "AIzaSyCtTk1fljFpKiSXvZISmsATUb-odzudZXA";
        tvResponse = findViewById(R.id.tvResponse);

        btnSubmit.setOnClickListener(v -> getSuggestions());
    }

    private void getSuggestions() {
        String symptoms = etSymptoms.getText().toString().trim();

        if (symptoms.isEmpty()) {
            Toast.makeText(this, "Please enter your symptoms.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Call Gemini API
        queryGemini(symptoms);
    }

    private void queryGemini(String symptoms) {
        OkHttpClient client = new OkHttpClient();

        // Create the JSON request body
        String json = "{\"prompt\":{\"text\":\"" + symptoms + "\"},\"temperature\":0.7,\"top_k\":40,\"top_p\":0.95,\"candidate_count\":1,\"max_output_tokens\":1024,\"stop_sequences\":[\"\\n\"]}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));

        Request request = new Request.Builder()
                .url(GEMINI_URL)
                .post(body)
                .addHeader("Authorization", "Bearer " + GEMINI_API_KEY)
                .build();

        Log.d("AIActivity", "Request URL: " + request.url());
        Log.d("AIActivity", "Request Headers: " + request.headers());

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String responseData = response.body().string();
                    Log.d("AIActivity", "Response Code: " + response.code());
                    Log.d("AIActivity", "Response Body: " + responseData);
                    // Extract the message content from the response
                    String aiResponse = parseGeminiResponse(responseData);
                    runOnUiThread(() -> tvResponse.setText(aiResponse));
                } else {
                    // Log the error response code and message
                    String errorResponse = response.body() != null ? response.body().string() : "No response body";
                    runOnUiThread(() -> {
                        Toast.makeText(AIActivity.this, "Error: " + response.code() + " " + errorResponse, Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onFailure(Call call, IOException e) {
                Log.e("AIActivity", "API Request Failed: " + e.getMessage());
                runOnUiThread(() -> Toast.makeText(AIActivity.this, "Network Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private String parseGeminiResponse(String responseData) {
        try {
            JSONObject jsonObject = new JSONObject(responseData);
            // Assuming the AI response is within the "candidates" array
            if (jsonObject.has("candidates")) {
                org.json.JSONArray candidates = jsonObject.getJSONArray("candidates");
                if (candidates.length() > 0) {
                    JSONObject candidate = candidates.getJSONObject(0);
                    if (candidate.has("output")) {
                        return candidate.getString("output");
                    } else {
                        //Handle missing "output" here:
                        Log.e("AIActivity", "Response doesn't contain 'output' field: " + responseData);
                        return "No response from model"; //or any appropriate message
                    }
                } else {
                    //Handle empty candidates array here:
                    Log.e("AIActivity", "Candidates array is empty: " + responseData);
                    return "No response from model";
                }
            } else {
                //Handle missing "candidates" here:
                Log.e("AIActivity", "Response doesn't contain 'candidates' field: " + responseData);
                return "No response from model";
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Log.e("AIActivity", "Error parsing response: " + e.getMessage());
        }

        return "Could not parse response";
    }
}