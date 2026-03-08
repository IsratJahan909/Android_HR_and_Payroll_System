package com.israt.hrmngt.entity;

public class Message {
    public String senderUid;
    public String receiverUid;
    public String text;

    public Message() {}

    public Message(String senderUid, String receiverUid, String text) {
        this.senderUid = senderUid;
        this.receiverUid = receiverUid;
        this.text = text;
    }
}
