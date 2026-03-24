package com.example.docmerge.ollama;

public class OllamaGenerateRequest {
    private String model;
    private String prompt;
    private boolean stream = false;

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }
    public boolean isStream() { return stream; }
    public void setStream(boolean stream) { this.stream = stream; }
}
