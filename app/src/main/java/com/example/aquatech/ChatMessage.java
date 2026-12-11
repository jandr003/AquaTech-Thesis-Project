package com.example.aquatech;

public class ChatMessage {

    private String text;
    private String message;
    private String senderId;
    private String senderName;
    private long timestamp;
    private boolean isSystem;

    private boolean isUser;

    private boolean isFile;
    private String fileName;
    private String fileSize;
    private String fileUrl;
    private String fileUri;

    private boolean isReceipt;
    private String ticketId;

    public ChatMessage() {
    }

    public ChatMessage(String text, String senderId, boolean isSystem) {
        this.text = text;
        this.senderId = senderId;
        this.isSystem = isSystem;
        this.timestamp = System.currentTimeMillis();
    }

    public ChatMessage(String text, boolean isUser, boolean isSystem) {
        this.text = text;
        this.isUser = isUser;
        this.isSystem = isSystem;
        this.senderId = isUser ? "user" : "aquaBuddy";
        this.timestamp = System.currentTimeMillis();
    }

    public ChatMessage(String text, String fileName, String fileSize, String fileUrl, String senderId) {
        this.text = text;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.fileUrl = fileUrl;
        this.senderId = senderId;
        this.isFile = true;
        this.timestamp = System.currentTimeMillis();
    }

    public ChatMessage(String text, String fileName, String fileSize, String fileUrl) {
        this.text = text;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.fileUrl = fileUrl;
        this.isFile = true;
        this.senderId = "";
        this.timestamp = System.currentTimeMillis();
    }

    public String getText() {
        if (text != null) {
            return text;
        }
        return message;
    }

    public void setText(String text) {
        this.text = text;
        this.message = text;
    }

    public String getMessage() {
        if (message != null) {
            return message;
        }
        return text;
    }

    public void setMessage(String message) {
        this.message = message;
        this.text = message;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public long getTimestamp() {
        if (timestamp <= 0) {
            return System.currentTimeMillis();
        }
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isSystem() {
        return isSystem;
    }

    public void setSystem(boolean system) {
        isSystem = system;
    }

    public boolean isUser() {
        return isUser;
    }

    public void setUser(boolean user) {
        isUser = user;
    }

    public boolean isFile() {
        return isFile;
    }

    public void setFile(boolean file) {
        isFile = file;
    }

    public String getFileName() {
        if (fileName != null && !fileName.isEmpty()) {
            return fileName;
        }
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilename() {
        return getFileName();
    }

    public void setFilename(String filename) {
        this.fileName = filename;
    }

    public String getFile_name() {
        return getFileName();
    }

    public void setFile_name(String file_name) {
        this.fileName = file_name;
    }

    public String getFileSize() {
        return fileSize;
    }

    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }

    public String getFileUrl() {
        if (fileUrl != null) {
            return fileUrl;
        }
        return fileUri;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public String getFileUri() {
        if (fileUri != null) {
            return fileUri;
        }
        return fileUrl;
    }

    public void setFileUri(String fileUri) {
        this.fileUri = fileUri;
    }

    public boolean isReceipt() {
        return isReceipt;
    }

    public void setReceipt(boolean receipt) {
        isReceipt = receipt;
    }

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }
}
