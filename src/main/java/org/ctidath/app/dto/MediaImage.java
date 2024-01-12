package org.ctidath.app.dto;

public class MediaImage {
    private final String filename;
    private final byte[] imageBytes; // decoded binary, not Base64

    public MediaImage(String filename, byte[] imageBytes) {
        this.filename = filename;
        this.imageBytes = imageBytes;
    }

    public String getFilename() { return filename; }
    public byte[] getImageBytes() { return imageBytes; }
}