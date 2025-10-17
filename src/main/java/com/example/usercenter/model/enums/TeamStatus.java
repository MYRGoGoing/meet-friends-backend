package com.example.usercenter.model.enums;

public enum TeamStatus {
    PUBLIC("公开", 0),
    PRIVATE("私有", 1),
    SECRET("加密", 2);
    private int value;
    private String text;
    public static TeamStatus getEnumValue(Integer value) {
        if(value == null) {
            return null;
        }
        TeamStatus[] values = TeamStatus.values();
        for(TeamStatus status : values) {
            if(status.value == value) {
                return status;
            }
        }
        return null;
    }

    TeamStatus(String text, int value) {
        this.text = text;
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public String getText() {
        return text;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public void setText(String text) {
        this.text = text;
    }
}
