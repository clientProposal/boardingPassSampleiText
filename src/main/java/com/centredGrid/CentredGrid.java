package com.centredGrid;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Div;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.DashedBorder;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.addBarcode.AddBarcode;

import java.net.MalformedURLException;
import java.util.List;
import java.util.ArrayList;

public class CentredGrid {

    public static Cell getCellWithContent(String content, float maxWidth, float maxHeight,
            com.itextpdf.kernel.colors.Color fontColor, int fontSize,
            PdfDocument pdfDoc)
            throws MalformedURLException {
        if (content == null || content.trim().isEmpty()) {
            return getEmptyCell();
        }
        if (content.contains("¡barcode!")) {
            String barcodeText = content.replace("¡barcode!", "").trim();
            Image barcodeImg = AddBarcode.createBarcode(1f, 1f, pdfDoc, barcodeText);
            barcodeImg.setMargins(0, 0, 0, 0);
            return new Cell().add(barcodeImg).setBorder(Border.NO_BORDER);
        }
        boolean isImage = content.contains("png");
        return isImage ? getCellWithImage(content.replace("\"", ""), maxWidth, maxHeight)
                : getCellWithText(content, fontColor, fontSize);
    }

    public static Cell getEmptyCell() {
        return new Cell().setBorder(Border.NO_BORDER);
    }

    public static Cell getCellWithText(String text) {
        return getCellWithText(text, ColorConstants.BLACK, 10);
    }

    public static Cell getCellWithText(String text, com.itextpdf.kernel.colors.Color fontColor, int fontSize) {
        return new Cell()
                .add(new Paragraph(text).setMargin(0).setPadding(0).setFontSize(fontSize).setFontColor(fontColor))
                .setBorder(Border.NO_BORDER);
    }

    public static Cell getCellWithImage(String imageName) throws MalformedURLException {
        Image img = new Image(ImageDataFactory
                .create(System.getProperty("user.dir") + "/src/main/resources/" + imageName.replace("\"", "")));
        img.setMargins(0, 0, 0, 0).setAutoScale(true);
        return new Cell()
                .add(img)
                .setBorder(Border.NO_BORDER);
    }

    public static Cell getCellWithImage(String imageName, float maxWidth, float maxHeight)
            throws MalformedURLException {
        Image img = new Image(ImageDataFactory
                .create(System.getProperty("user.dir") + "/src/main/resources/" + imageName.replace("\"", "")));
        img.setMargins(0, 0, 0, 0);

        if (maxWidth > 0 || maxHeight > 0) {
            float w = (maxWidth > 0) ? maxWidth : Float.MAX_VALUE;
            float h = (maxHeight > 0) ? maxHeight : Float.MAX_VALUE;
            img.scaleToFit(w, h);
        } else {
            img.setAutoScale(true);
        }
        return new Cell()
                .add(img)
                .setBorder(Border.NO_BORDER);
    }

    public static Cell getCellWithContent(String content, float maxWidth, float maxHeight)
            throws MalformedURLException {
        return getCellWithContent(content, maxWidth, maxHeight, ColorConstants.BLACK, 10, null);
    }

    public static Cell getCellWithContent(String content, float maxWidth, float maxHeight,
            com.itextpdf.kernel.colors.Color fontColor, int fontSize)
            throws MalformedURLException {
        return getCellWithContent(content, maxWidth, maxHeight, fontColor, fontSize, null);
    }

    public static Table createCenteredTable(Document document, int cols, int rows, List<String> cellContents,
            List<Float> cellWidths) throws MalformedURLException {
        return createCenteredTable(document, cols, rows, cellContents, cellWidths, 0, 0, ColorConstants.BLACK, 10);
    }

    public static Table createCenteredTable(Document document, int cols, int rows, List<String> cellContents,
            List<Float> cellWidths, float maxWidth, float maxHeight, com.itextpdf.kernel.colors.Color fontColor,
            int fontSize)
            throws MalformedURLException {
        float availableWidth = document.getPdfDocument().getDefaultPageSize().getWidth()
                - document.getLeftMargin() - document.getRightMargin();
        float tableWidth = 500f;
        float leftMargin = (availableWidth - tableWidth) / 2f;

        float[] widths = null;
        if (cellWidths != null && cellWidths.size() == cols) {
            widths = new float[cols];
            for (int i = 0; i < cols; i++) {
                widths[i] = cellWidths.get(i);
            }
        }

        Table table;
        if (widths != null) {
            table = new Table(UnitValue.createPercentArray(widths))
                    .setWidth(UnitValue.createPointValue(tableWidth))
                    .setMarginLeft(leftMargin);
        } else {
            table = new Table(cols)
                    .setWidth(UnitValue.createPointValue(tableWidth))
                    .setMarginLeft(leftMargin);
        }

        int totalCells = cols * rows;
        PdfDocument pdfDoc = document.getPdfDocument();
        for (int i = 0; i < totalCells; i++) {
            String content = (cellContents != null && i < cellContents.size()) ? cellContents.get(i) : "";
            table.addCell(getCellWithContent(content, maxWidth, maxHeight, fontColor, fontSize, pdfDoc));
        }
        return table;
    }

    public static Table createCenteredTable(Document document, int cols, int rows, List<String> cellContents)
            throws MalformedURLException {
        return createCenteredTable(document, cols, rows, cellContents, null, 0, 0, ColorConstants.BLACK, 10);
    }

    public static Table createCenteredTable(Document document, int cols, int rows, List<String> cellContents,
            float maxWidth, float maxHeight)
            throws MalformedURLException {
        return createCenteredTable(document, cols, rows, cellContents, null, maxWidth, maxHeight, ColorConstants.BLACK,
                10);
    }

    public static void main(String[] args) throws Exception {
        DeviceRgb navy = new DeviceRgb(0, 0, 128);
        Div dashedSeparator = new Div().setBorderBottom(new DashedBorder(1)).setMarginBottom(10).setMarginTop(0);
        String dest = System.getProperty("user.dir") + "/src/main/resources/output/centred_grid.pdf";
        PdfWriter writer = new PdfWriter(dest);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf, PageSize.A4);

        List<String> rows1 = new ArrayList<>(List.of(
                "",
                "Seq. No. 001 \n e-ticket - no coupon",
                "british_airways_icon.png",
                "¡barcode! This is a barcode about a flight",
                "Joe Bloggs, you're ready to fly",
                "", "", ""));

        List<Float> widths1 = List.of(50f, 40f);

        document.add(createCenteredTable(document, 2, 4, rows1, widths1));


        document.add(dashedSeparator);

        List<String> rows2 = new ArrayList<>(
                List.of("Flight", "From", "To", "Group", "Seat", "BA1234", "London", "Madrid", "2", "10A", "Date", "",
                        "Boarding At", "Departure Time", "", "1 January", "", "13:00", "13:40", "", "Airline", "Class",
                        "Reference", "", "", "British Airways", "Euro Traveller", "7RX8CC", "", "", "", "", "", "",
                        ""));

        List<Float> widths2 = List.of(20f, 20f, 20f, 20f, 20f);
        System.out.println(rows2.size());
        document.add(createCenteredTable(document, 5, 1, rows2.subList(0, 4), widths2, 0, 0, navy, 12));
        document.add(createCenteredTable(document, 5, 1, rows2.subList(5, 9), widths2));
        document.add(createCenteredTable(document, 5, 1, rows2.subList(10, 14), widths2, 0, 0, navy, 12));
        document.add(createCenteredTable(document, 5, 1, rows2.subList(15, 19), widths2));
        document.add(createCenteredTable(document, 5, 1, rows2.subList(20, 24), widths2, 0, 0, navy, 12));
        document.add(createCenteredTable(document, 5, 1, rows2.subList(25, 29), widths2));
        document.add(createCenteredTable(document, 5, 1, rows2.subList(30, 34), widths2));

        document.add(dashedSeparator);

        List<String> rows3 = new ArrayList<>(
                List.of("Bag Drop", "Security", "Boarding", "arrow_right.png", "arrow_right.png", "arrow_right.png"));

        List<Float> widths3 = List.of(40f, 40f, 40f);

        document.add(createCenteredTable(document, 3, 2, rows3, widths3, 0, 0, navy, 12));

        List<String> rows4 = new ArrayList<>(
                List.of("bag_drop_your_checked_allowance.png", "security.png", "boarding.png"));
        document.add(createCenteredTable(document, 3, 2, rows4, widths3, 50f, 0f, ColorConstants.BLACK, 10));

        List<String> rows5 = new ArrayList<>(
                List.of("arrow_right.png", "arrow_right.png", "arrow_right.png",
                        "Checked baggage to: Bag Drop \n Closes: 60 minutes before departure \n Location - Departures area. If you have \n bags to check in, you can print your \n bag tag at a check-in kiosk and take \n your tagged bag to a bag drop desk",
                        "Allow enough time to get through \n departures (security) so you arrive at \n your gate on time",
                        "If you arrive late at the gate, your bags might be taken off the plane and you may not be allowed to board.",
                        "", "", ""));

        document.add(createCenteredTable(document, 3, 3, rows5, widths3, 0, 0, ColorConstants.DARK_GRAY, 8));

        List<String> rows6 = new ArrayList<>(List.of("Hand baggage only", "",
                "Unless otherwise indicated, please go straight to departures (security).", "arrow_right.png", ""));

        List<Float> widths4 = List.of(20f, 20f, 40f);
        document.add(dashedSeparator);

        document.add(createCenteredTable(document, 3, 2, rows6, widths4));
        List<String> rows7 = new ArrayList<>(List.of("hand_baggage_allowance.png",
                "Hand baggage allowance \n Please see ba.com", "", "bag_drop_your_checked_allowance.png",
                "Your checked baggage allowance\n 2 (No bag to exceed 23kg/51lbs)"));
        List<Float> widths5 = List.of(10f, 40f, 10f, 10f, 40f);
        document.add(createCenteredTable(document, 5, 1, rows7, widths5, 50f, 0f, ColorConstants.DARK_GRAY, 8));
        document.close();
        System.out.println("PDF created: " + dest);
    }
}