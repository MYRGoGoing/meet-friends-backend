package com.example.usercenter.utils;

import com.alibaba.fastjson2.JSON;
import java.util.HashMap;
import java.util.Map;

public class MessageUtils {
    /**
     * Generate a standardized message format for chat
     * @param isSystemMessage Whether it's a system message
     * @param fromName Sender's name
     * @param message Message content
     * @return JSON string of the message
     */
    public static String getMessage(boolean isSystemMessage, String fromName, Object message) {
        Map<String, Object> messageMap = new HashMap<>();
        messageMap.put("isSystemMessage", isSystemMessage);
        messageMap.put("fromName", fromName);
        messageMap.put("message", message);
        return JSON.toJSONString(messageMap);
    }

    /**
     * Generate a system message for user status updates
     * @param message System message content
     * @return JSON string of the system message
     */
    public static String getSystemMessage(String message) {
        return getMessage(true, "system", message);
    }
}
