package com.example.docmerge.service.impl;

import com.example.docmerge.service.ExportService;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class DocumentExportService implements ExportService {

    @Override
    public byte[] exportWord(String title, String content) throws IOException {
        try (XWPFDocument document = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XWPFParagraph titleParagraph = document.createParagraph();
            XWPFRun titleRun = titleParagraph.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(18);
            titleRun.setText(title);

            for (String line : content.split("\\r?\\n")) {
                XWPFParagraph p = document.createParagraph();
                XWPFRun run = p.createRun();
                run.setFontSize(12);
                run.setText(line);
            }
            document.write(out);
            return out.toByteArray();
        }
    }

    @Override
    public byte[] exportPdf(String title, String content) throws IOException {
        StringBuilder html = new StringBuilder();
        html.append("<html><head><meta charset='utf-8'><style>")
            .append("body{font-family:Arial,Helvetica,sans-serif;padding:32px;}h1{color:#1d4ed8;}p{line-height:1.8;color:#333;}")
            .append("</style></head><body>")
            .append("<h1>").append(Jsoup.parse(title).text()).append("</h1>");
        for (String line : content.split("\\r?\\n")) {
            html.append("<p>").append(Jsoup.parse(line).text()).append("</p>");
        }
        html.append("</body></html>");

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(html.toString(), null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IOException("PDF export failed", e);
        }
    }
}
