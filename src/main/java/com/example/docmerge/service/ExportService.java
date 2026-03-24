package com.example.docmerge.service;

import java.io.IOException;

public interface ExportService {
    byte[] exportWord(String title, String content) throws IOException;
    byte[] exportPdf(String title, String content) throws IOException;
}
