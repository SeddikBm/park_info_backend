package net.seddik.gestion_park_info_backend.exporter;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.LineSeparator;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import net.seddik.gestion_park_info_backend.entities.Assignment;
import net.seddik.gestion_park_info_backend.entities.Division;
import net.seddik.gestion_park_info_backend.entities.FunctionalUser;
import net.seddik.gestion_park_info_backend.entities.Material;
import net.seddik.gestion_park_info_backend.exception.AssignmentNotFoundException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;

public class AssignmentPdfExporter {
    public ByteArrayInputStream exportAssignment(Assignment assignment,Material material,FunctionalUser functionalUser,Division division) throws AssignmentNotFoundException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            document.setMargins(30, 30, 30, 30);

            PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            PdfFont bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

            String formattedDate = new SimpleDateFormat("dd/MM/yyyy").format(assignment.getAssignmentDate());

            Paragraph title = new Paragraph(" DÉCHARGE DE MISE À DISPOSITION DE MATÉRIEL")
                    .setFont(bold)
                    .setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);

            document.add(new Paragraph("Date d'affectation : " + formattedDate)
                    .setFont(font)
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(15));

            document.add(new LineSeparator(new SolidLine()));

            document.add(sectionTitle("MATÉRIEL", bold));

            Table materialTable = styledInfoTable();
            addRow(materialTable, "Numéro d'inventaire", material.getInventoryNumber(), bold, font);
            addRow(materialTable, "Catégorie", material.getCategory().name(), bold, font);
            addRow(materialTable, "Type", safe(material.getDetailByName("type")), bold, font);
            addRow(materialTable, "Modèle", safe(material.getDetailByName("brand")), bold, font);
            addRow(materialTable, "Numéro de série", safe(material.getSerialNumber()), bold, font);
            document.add(materialTable);

            document.add(sectionTitle("FONCTIONNAIRE", bold));

            Table userTable = styledInfoTable();
            addRow(userTable, "Nom/Prénom", functionalUser.getFirstName() + " " + functionalUser.getLastName(), bold, font);
            addRow(userTable, "CIN", safe(functionalUser.getCin()), bold, font);
            document.add(userTable);

            document.add(sectionTitle("DIVISION", bold));

            Table divisionTable = styledInfoTable();
            addRow(divisionTable, "Nom de la division", safe(division.getName()), bold, font);
            //addRow(divisionTable, "Chef de division", safe(division.getDivisionHead()), bold, font);
            document.add(divisionTable);

            // SECTION : REMARQUE
            document.add(sectionTitle("REMARQUE", bold));
            document.add(new Paragraph(assignment.getRemark() != null ? assignment.getRemark() : "Aucune remarque")
                    .setFont(font)
                    .setFontSize(11)
                    .setTextAlignment(TextAlignment.LEFT)
                    .setMarginBottom(20));

            // Signatures
            Table signatureTable = new Table(UnitValue.createPercentArray(new float[]{1, 1}))
                    .useAllAvailableWidth()
                    .setMarginTop(30);

            signatureTable.addCell(new Cell().add(new Paragraph("Signature du Chef de Division").setFont(bold))
                    .setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.LEFT));
            signatureTable.addCell(new Cell().add(new Paragraph("Signature du Fonctionnaire").setFont(bold))
                    .setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.RIGHT));

            signatureTable.addCell(new Cell().add(new Paragraph("\n\n__________________________"))
                    .setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.LEFT));
            signatureTable.addCell(new Cell().add(new Paragraph("\n\n__________________________"))
                    .setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.RIGHT));

            document.add(signatureTable);
            document.close();

            return new ByteArrayInputStream(out.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("Échec de génération du PDF", e);
        }

    }
    private Paragraph sectionTitle(String title, PdfFont bold) {
        return new Paragraph("\n" + title)
                .setFont(bold)
                .setFontSize(13)
                .setUnderline()
                .setTextAlignment(TextAlignment.LEFT)
                .setMarginBottom(8);
    }

    private void addRow(Table table, String label, String value, PdfFont bold, PdfFont font) {
        table.addCell(new Cell().add(new Paragraph(label).setFont(bold)).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(ColorConstants.GRAY)
                .setPadding(5)
                .setTextAlignment(TextAlignment.CENTER);
        table.addCell(new Cell().add(new Paragraph(safe(value)).setFont(font)).setPadding(5).setTextAlignment(TextAlignment.CENTER).setBackgroundColor(ColorConstants.WHITE));
    }

    private Table styledInfoTable() {
        return new Table(UnitValue.createPercentArray(new float[]{3, 7}))
                .useAllAvailableWidth()
                .setFontSize(12)
                .setMarginBottom(15);
    }

    private String safe(String val) {
        return val != null ? val : "";
    }
}
