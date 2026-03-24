package com.example.docmerge.ollama;

import java.util.List;

public class OllamaTagsResponse {
    private List<OllamaTagInfo> models;

    public List<OllamaTagInfo> getModels() { return models; }
    public void setModels(List<OllamaTagInfo> models) { this.models = models; }
}
