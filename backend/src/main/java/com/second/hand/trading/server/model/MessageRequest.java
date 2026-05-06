package com.second.hand.trading.server.model;

import java.io.Serializable;

public class MessageRequest implements Serializable {
    private String sessionId;
    private String message;

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    private static final long serialVersionUID = 1L;
}
