package com.aprendoia.ms_jugadores.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "players")
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String alias;
    private String avatar;
    private int points = 0;
    private int qrCount = 0;
    private String pass;

    @JsonProperty("isAdmin")
    private boolean isAdmin = false;

    @JsonProperty("isCreator")
    private boolean isCreator = false;

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public int getQrCount() { return qrCount; }
    public void setQrCount(int qrCount) { this.qrCount = qrCount; }
    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }
    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean admin) { isAdmin = admin; }
    public boolean isCreator() { return isCreator; }
    public void setCreator(boolean creator) { isCreator = creator; }
}