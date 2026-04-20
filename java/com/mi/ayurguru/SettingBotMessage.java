package com.mi.ayurguru;

public class SettingBotMessage {
    private String message;
    private boolean isUser;

    public SettingBotMessage(String message, boolean isUser) {
        this.message = message;
        this.isUser = isUser;
    }

    public String getMessage() {
        return message;
    }

    public boolean isUser() {
        return isUser;
    }
}

