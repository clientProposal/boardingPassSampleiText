package com.getHtml;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class GetHtml {
    public static void main(String[] args) {
        String htmlSource = System.getProperty("user.dir") + "/src/main/resources/index.html";
        String pdfDest = System.getProperty("user.dir") + "/src/main/resources/output/htmlAsPdf.pdf";
        try {
            File htmlFile = new File(htmlSource);
            File pdfFile = new File(pdfDest);
            ConverterProperties converterProperties = new ConverterProperties();
            HtmlConverter.convertToPdf(new FileInputStream(htmlSource), 
            new FileOutputStream(pdfDest), converterProperties);

            // pdfDoc.close();
            // htmlStream.close();
            // pdfStream.close();

            // System.out.println("PDF created: " + pdfPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}