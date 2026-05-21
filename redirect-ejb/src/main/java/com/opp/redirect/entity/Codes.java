package com.opp.redirect.entity;

import javax.persistence.*;

@Entity
@Table(name = "seguimientopublicados", schema = "public")
public class Codes {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "url", nullable = false, length = 4096)
    private String url;

    public Codes() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}

