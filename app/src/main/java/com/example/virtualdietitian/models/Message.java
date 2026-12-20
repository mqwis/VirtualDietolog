package com.example.virtualdietitian.models;

public class Message {
    public int id;
    public int senderId;
    public int receiverId;
    public String text;
    public String timestamp;
    public boolean isRead;

    public Message() {}
}