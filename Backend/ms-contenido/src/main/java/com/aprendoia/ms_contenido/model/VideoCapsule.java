package com.aprendoia.ms_contenido.model;

import jakarta.persistence.*;

@Entity
@Table(name = "video_capsules")
public class VideoCapsule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;
    @Column(length = 1000)
    private String description;
    private String videoUrl;
    private String creatorName;
    private int pointId;

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
    public String getCreatorName() { return creatorName; }
    public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
    public int getPointId() { return pointId; }
    public void setPointId(int pointId) { this.pointId = pointId; }
}