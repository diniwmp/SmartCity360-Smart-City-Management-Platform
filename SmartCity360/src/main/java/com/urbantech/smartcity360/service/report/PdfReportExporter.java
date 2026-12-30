package com.urbantech.smartcity360.service.report;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.urbantech.smartcity360.exception.ReportExportException;

import java.awt.*;
import java.io.ByteArrayOutputStream;


public class PdfReportExporter implements ReportExporter {

    private static final Color NAVY = new Color(0x0B, 0x1F, 0x3A);
    private static final Color TEAL = new Color(0x0E, 0x94, 0x88);
    private static final Color ZEBRA = new Color(0xF4, 0xF7, 0xFA);
    private static final Color GRID = new Color(0xE5, 0xE7, 0xEB);
    private static final Color MUTED = new Color(0x6B, 0x72, 0x80);

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Font.BOLD, NAVY);
    private static final Font META_FONT = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.NORMAL, MUTED);
    private static final Font SECTION_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Font.BOLD, TEAL);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Font.BOLD, Color.WHITE);
    private static final Font CELL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, Font.NORMAL, Color.BLACK);
    private static final Font NOTE_FONT = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Font.ITALIC, MUTED);

    private static final float FIRST_COLUMN_WEIGHT = 2f;
    private static final float CELL_PADDING = 6f;

    @Override
    public byte[] export(CityReport report) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 40, 44);
        try {
            PdfWriter.getInstance(document, out);

            HeaderFooter footer = new HeaderFooter(new Phrase("SmartCity360 - UrbanTech Solutions   |   Page ", META_FONT), true);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setBorder(Rectangle.NO_BORDER);
            document.setFooter(footer);

            document.open();
            addHeader(document, report);
            for (ReportSection section : report.getSections()) {
                addSection(document, section);
            }
            document.close();
        } catch (DocumentException e) {
            throw new ReportExportException("Could not create the PDF report", e);
        }
        return out.toByteArray();
    }

    private void addHeader(Document document, CityReport report) throws DocumentException {
        Paragraph title = new Paragraph(report.getTitle(), TITLE_FONT);
        title.setSpacingAfter(4f);
        document.add(title);

        Paragraph meta = new Paragraph("Generated on " + report.getGeneratedAtLabel() + " by " + report.getGeneratedBy(), META_FONT);
        meta.setSpacingAfter(10f);
        document.add(meta);
    }

    private void addSection(Document document, ReportSection section) throws DocumentException {
        Paragraph heading = new Paragraph(section.getTitle(), SECTION_FONT);
        heading.setSpacingBefore(14f);
        heading.setSpacingAfter(4f);
        heading.setKeepTogether(true);
        document.add(heading);

        int columns = section.getHeaders().size();
        PdfPTable table = new PdfPTable(columns);
        table.setWidthPercentage(100);
        table.setHeaderRows(1);

        table.setSpacingBefore(8f);
        table.setSpacingAfter(10f);

        table.setWidths(columnWidths(section));

        for (int c = 0; c < columns; c++) {
            table.addCell(cell(section.getHeaders().get(c), HEADER_FONT, NAVY, section.isNumeric(c)));
        }
        for (int r = 0; r < section.getRows().size(); r++) {
            Color background = r % 2 == 1 ? ZEBRA : Color.WHITE;
            for (int c = 0; c < columns; c++) {
                table.addCell(cell(section.getRows().get(r).get(c), CELL_FONT, background, section.isNumeric(c)));
            }
        }
        document.add(table);

        if (!section.getNote().isEmpty()) {
            Paragraph note = new Paragraph(section.getNote(), NOTE_FONT);
            note.setSpacingBefore(3f);
            note.setSpacingAfter(8f);
            document.add(note);
        }
    }

    private PdfPCell cell(String text, Font font, Color background, boolean alignRight) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(background);
        cell.setBorderColor(GRID);
        cell.setPadding(CELL_PADDING);
        cell.setPaddingTop(5f);
        cell.setPaddingBottom(5f);
        cell.setPaddingLeft(6f);
        cell.setPaddingRight(6f);
        cell.setHorizontalAlignment(alignRight ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    private float[] columnWidths(ReportSection section) {
        String title = section.getTitle();
        int columns = section.getHeaders().size();

        if ("City summary".equalsIgnoreCase(title)) {
            return new float[]{ 1.3f, 2.3f, 1.6f };
        }
        if (title != null && title.toLowerCase().contains("buildings by maintenance cost")) {
            return new float[]{ 2.0f, 2.0f, 1.5f };
        }
        if ("Energy meters".equalsIgnoreCase(title)) {
            return new float[]{ 1.4f, 2.0f, 1.0f, 1.0f, 1.4f, 1.5f };
        }
        if ("Complaints".equalsIgnoreCase(title)) {
            return new float[]{ 1.6f, 1.0f, 1.5f, 1.0f };
        }
        if ("Street lights".equalsIgnoreCase(title) || "Waste bins".equalsIgnoreCase(title)) {
            return new float[]{ 1.4f, 1.2f, 1.0f };
        }
        if ("Sensors".equalsIgnoreCase(title)) {
            return new float[]{ 1.3f, 1.3f, 1.8f, 1.2f, 1.4f };
        }

        float[] widths = new float[columns];
        for (int i = 0; i < columns; i++) {
            widths[i] = i == 0 ? FIRST_COLUMN_WEIGHT : 1f;
        }
        return widths;
    }
}