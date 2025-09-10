package com.arthur.pokedex.model;

public class Pokemon {
    public String name;
    public String url;
    public String id;

    public void setUrl(String url) {
        this.url = url;
        if (url != null && !url.isEmpty()) {
            String[] parts = url.split("/");
            this.id = parts[parts.length - 1];
        }
    }
}
