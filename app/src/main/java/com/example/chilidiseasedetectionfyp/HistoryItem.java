package com.example.chilidiseasedetectionfyp;

public class HistoryItem {
    private String imageUri;
    private String disease;
    private String timestamp;

    public HistoryItem(String imageUri, String disease, String timestamp) {
        this.imageUri = imageUri;
        this.disease = disease;
        this.timestamp = timestamp;
    }

    public String getImageUri() { return imageUri; }
    public String getDisease() { return disease; }
    public String getTimestamp() { return timestamp; }
}
