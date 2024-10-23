package com.example.login;
public class UploadedFile {
    private String fileName;
    private String fileUrl;
    private String uploaderName;
    private String uploaderEmail;
    private String originalFileName; // Add this field

    public UploadedFile() {
        // Default constructor required for calls to DataSnapshot.getValue(UploadedFile.class)
    }

    public UploadedFile(String fileName, String fileUrl, String uploaderName, String uploaderEmail, String originalFileName) {
        this.fileName = fileName;
        this.fileUrl = fileUrl;
        this.uploaderName = uploaderName;
        this.uploaderEmail = uploaderEmail;
        this.originalFileName = originalFileName; // Initialize original file name
    }

    // Getters
    public String getFileName() { return fileName; }
    public String getFileUrl() { return fileUrl; }
    public String getUploaderName() { return uploaderName; }
    public String getUploaderEmail() { return uploaderEmail; }
    public String getOriginalFileName() { return originalFileName; } // Getter for original file name
}
