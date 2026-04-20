package com.mi.ayurguru;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SettingHelpSupport extends AppCompatActivity {

    RecyclerView chatRecycler;
    EditText userInput;
    Button sendButton;
    SettingChatAdapter chatAdapter;
    List<SettingBotMessage> chatList = new ArrayList<>();
    JSONObject chatbotData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting_help_support);

        chatRecycler = findViewById(R.id.chat_recycler);
        userInput = findViewById(R.id.user_input);
        sendButton = findViewById(R.id.send_btn);

        chatAdapter = new SettingChatAdapter(chatList);
        chatRecycler.setLayoutManager(new LinearLayoutManager(this));
        chatRecycler.setAdapter(chatAdapter);

        chatbotData = loadChatbotData();

        sendButton.setOnClickListener(v -> {
            String input = userInput.getText().toString().trim();
            if (!input.isEmpty()) {
                chatList.add(new SettingBotMessage(input, true));
                String reply = getBotReply(input);
                chatList.add(new SettingBotMessage(reply, false));
                chatAdapter.notifyItemRangeInserted(chatList.size() - 2, 2);
                chatRecycler.scrollToPosition(chatList.size() - 1);
                userInput.setText("");
            }
        });
    }

    // Load JSON data from assets
    private JSONObject loadChatbotData() {
        try {
            InputStream is = getAssets().open("responses.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String jsonStr = new String(buffer, StandardCharsets.UTF_8);
            return new JSONObject(jsonStr);
        } catch (IOException | JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Main bot logic
    private String getBotReply(String userMessage) {
        if (chatbotData == null) return "Error loading chatbot data.";

        userMessage = normalizeInput(userMessage); // Clean and normalize

        try {
            JSONArray intents = chatbotData.getJSONArray("intents");

            for (int i = 0; i < intents.length(); i++) {
                JSONObject intent = intents.getJSONObject(i);
                JSONArray patterns = intent.getJSONArray("patterns");

                for (int j = 0; j < patterns.length(); j++) {
                    String pattern = patterns.getString(j).toLowerCase();
                    int distance = levenshteinDistance(userMessage, pattern);

                    if (distance <= 2 || userMessage.contains(pattern)) {
                        JSONArray responses = intent.getJSONArray("responses");
                        int randomIndex = new Random().nextInt(responses.length());
                        return responses.getString(randomIndex);
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return "Sorry, I didn't understand that.";
    }

    // Simple typo-correction using Levenshtein Distance
    private int levenshteinDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) {
            for (int j = 0; j <= b.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    dp[i][j] = Math.min(
                            dp[i - 1][j - 1] + (a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1),
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1)
                    );
                }
            }
        }
        return dp[a.length()][b.length()];
    }

    // Replace short forms and normalize input
    private String normalizeInput(String input) {
        input = input.toLowerCase();
        input = input.replace("pls", "please");
        input = input.replace("plz", "please");
        input = input.replace("u", "you");
        input = input.replace("r", "are");
        input = input.replace("btw", "by the way");
        input = input.replace("thx", "thanks");
        input = input.replace("helo", "hello");
        return input;
    }
}
