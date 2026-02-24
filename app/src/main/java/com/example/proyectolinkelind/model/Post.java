package com.example.proyectolinkelind.model;

public class Post {
    private String postId;
    private String publisherId; // Quién lo publicó
    private String publisherName;
    private String publisherHeadline; // Titular del que publica
    private String postDescription; // El texto del post
    private String postImageUrl; // URL de la imagen (si tiene)
    private long timestamp; // La hora de publicación

    // Constructor vacío (Obligatorio para Firebase)
    public Post() { }

    // Constructor completo
    public Post(String postId, String publisherId, String publisherName, String publisherHeadline, String postDescription, String postImageUrl, long timestamp) {
        this.postId = postId;
        this.publisherId = publisherId;
        this.publisherName = publisherName;
        this.publisherHeadline = publisherHeadline;
        this.postDescription = postDescription;
        this.postImageUrl = postImageUrl;
        this.timestamp = timestamp;
    }

    // Getters
    public String getPostId() { return postId; }
    public String getPublisherId() { return publisherId; }
    public String getPublisherName() { return publisherName; }
    public String getPublisherHeadline() { return publisherHeadline; }
    public String getPostDescription() { return postDescription; }
    public String getPostImageUrl() { return postImageUrl; }
    public long getTimestamp() { return timestamp; }
}