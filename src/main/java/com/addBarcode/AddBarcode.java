package com.addBarcode;

import com.itextpdf.barcodes.BarcodePDF417;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.xobject.PdfFormXObject;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Image;

public class AddBarcode {
        static public Image createBarcode(float xScale, float yScale, PdfDocument pdfDoc, String textContent) {
        BarcodePDF417 barcode = new BarcodePDF417();
        barcode.setCode(textContent);
        PdfFormXObject barcodeObject = barcode.createFormXObject(ColorConstants.BLACK, pdfDoc);
        Image barcodeImage = new Image(barcodeObject).scale(xScale, yScale);
        return barcodeImage;
    }
    static protected void manipulatePdf(String dest, String textContent) throws Exception {
        PdfDocument pdfDoc = new PdfDocument(new PdfWriter(dest));
        Document doc = new Document(pdfDoc);
        Image img = createBarcode(1, 1, pdfDoc, textContent);
        doc.add(img);
        doc.close();
    }
    public static void main(String[] args) {
        String outputPath = System.getProperty("user.dir") + "/src/main/resources/output";
        String newFileForTesting = outputPath + "/barcodeTest.pdf";
        try {
            manipulatePdf(newFileForTesting, "These are some details about Jane Doe's flight to Costa Rica");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
