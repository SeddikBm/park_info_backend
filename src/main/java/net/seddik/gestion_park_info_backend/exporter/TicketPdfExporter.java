package net.seddik.gestion_park_info_backend.exporter;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.Color;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import net.seddik.gestion_park_info_backend.entities.Intervention;
import net.seddik.gestion_park_info_backend.entities.Ticket;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.stream.Stream;

public class TicketPdfExporter {
    public ByteArrayInputStream exportTicket(Ticket ticket){
        try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document document = new Document(pdfDocument);
            Paragraph title = new Paragraph("Détail du Ticket de Maintenance")
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);
            document.add(title);
            document.add(new Paragraph("\n"));

            PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            PdfFont bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

            Table ticketTable = new Table(UnitValue.createPercentArray(new float[]{30,70})).useAllAvailableWidth();
            addRow(ticketTable,"Id du ticket",ticket.getId().toString(),font,bold);
            addRow(ticketTable,"Fonctionnaire",ticket.getFunctionalUser().getFirstName()+" " +ticket.getFunctionalUser().getLastName(),font,bold);
            addRow(ticketTable,"Date de Création",sdf.format(ticket.getCreationDate()),font,bold);
            addRow(ticketTable,"Statut",ticket.getStatus().name(),font,bold);
            addRow(ticketTable,"Sujet",ticket.getSubject(),font,bold);
            addRow(ticketTable,"Description",ticket.getDescription(),font,bold);
            document.add(ticketTable);
            document.add(new Paragraph("\n"));
            document.add(new Paragraph("Liste des Interventions")
                    .setFontSize(14)
                    .setBold().setUnderline()
                    .setTextAlignment(TextAlignment.LEFT));
            if(ticket.getInterventions()!=null && !ticket.getInterventions().isEmpty()){
                Table interventionTable = new Table(UnitValue.createPercentArray(new float[]{20,50,30})).useAllAvailableWidth();
                Stream.of("Technicien","Description","Date").forEach(header -> {
                    Cell headerCell = new Cell().add(new Paragraph(header).setBold()
                            .setBackgroundColor(new DeviceRgb(230,230,250))
                            .setTextAlignment(TextAlignment.CENTER)
                            .setPadding(5)
                    );
                    interventionTable.addHeaderCell(headerCell);
                });
                for(Intervention intervention : ticket.getInterventions()){
                    interventionTable.addCell(new Cell().add(new Paragraph(intervention.getFunctionalUser().getFirstName()+" " +intervention.getFunctionalUser().getLastName())));
                    interventionTable.addCell(new Cell().add(new Paragraph(intervention.getDescription())));
                    interventionTable.addCell(new Cell().add(new Paragraph(sdf.format(intervention.getInterventionDate()))));
                }
                document.add(interventionTable);
            }else{
                document.add(new Paragraph("Aucune Intervention Enregistrée").setItalic());
            }
            document.close();
            return new ByteArrayInputStream(out.toByteArray());

        } catch (IOException e) {
            throw new RuntimeException("Echec de générartion du PDF",e);
        }
    }
    private void addRow(Table table, String label, String value, PdfFont bold, PdfFont font) {
        table.addCell(new Cell().add(new Paragraph(label).setFont(bold)).setFontColor(ColorConstants.WHITE))
                .setBackgroundColor(ColorConstants.GRAY)
                .setPadding(5)
                .setTextAlignment(TextAlignment.CENTER);
        table.addCell(new Cell().add(new Paragraph(value).setFont(font)).setPadding(5).setTextAlignment(TextAlignment.CENTER).setBackgroundColor(ColorConstants.WHITE));
    }
    public ByteArrayInputStream exportAllTickets(List<Ticket> tickets) {

        try(ByteArrayOutputStream out = new ByteArrayOutputStream()){
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Fonts
            PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            PdfFont bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);

            // Title
            Paragraph title = new Paragraph("Liste des Tickets de Maintenance")
                    .setFont(bold)
                    .setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);

            // Table
            float[] columnWidths = {1, 2, 2.5f, 3, 2.5f, 1.5f};
            Table table = new Table(UnitValue.createPercentArray(columnWidths)).useAllAvailableWidth();

            // Table Header
            String[] headers = {"ID", "Matériel", "Utilisateur", "Motif", "Date Création", "Statut"};
            for (String header : headers) {
                Cell headerCell = new Cell().add(new Paragraph(header).setFont(bold).setFontColor(ColorConstants.WHITE))
                        .setBackgroundColor(ColorConstants.GRAY)
                        .setPadding(5)
                        .setTextAlignment(TextAlignment.CENTER);
                table.addHeaderCell(headerCell);
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            Color bgColor = ColorConstants.WHITE;

            for (Ticket ticket : tickets) {
                Stream.of(ticket.getId().toString(),
                                ticket.getSubject(),
                                ticket.getFunctionalUser().getFirstName() + " " + ticket.getFunctionalUser().getLastName(),
                                ticket.getDescription(),
                                sdf.format(ticket.getCreationDate()),
                                ticket.getStatus().name())
                        .forEach(cell -> {
                            table.addCell(new Cell().add(new Paragraph(cell)).setFont(font)
                                    .setBackgroundColor(bgColor).setPadding(5));
                        });


            }
            document.add(table);
            document.close();
            return new ByteArrayInputStream(out.toByteArray());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

}
