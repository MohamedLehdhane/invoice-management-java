package com.example.demoApp.service;

import com.example.demoApp.model.Client;
import com.example.demoApp.model.ClientEntreprise;
import com.example.demoApp.model.Facture;
import com.example.demoApp.model.PosteFacturable;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;// package
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.awt.Color;

@Service
public class PdfService {

    private static final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private static final Color LIGHT_BLUE = new Color(219, 234, 254);
    private static final Color TEXT_GRAY = new Color(71, 85, 105);
    private static final Color SUCCESS_GREEN = new Color(16, 185, 129);

    public byte[] generateInvoicePdf(Facture facture) throws DocumentException, IOException {
        Document document = new Document(PageSize.A4, 40, 40, 50, 50);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        PdfWriter writer = PdfWriter.getInstance(document, baos);
        document.open();

        // Add content
        addHeader(document);
        addInvoiceInfo(document, facture);
        addClientInfo(document, facture.getClient());
        addItemsTable(document, facture);
        addTotals(document, facture);
        addFooter(document);

        document.close();
        return baos.toByteArray();
    }

    private void addHeader(Document document) throws DocumentException {
        // Company name with icon
        Font titleFont = new Font(Font.HELVETICA, 28, Font.BOLD, PRIMARY_BLUE);
        Paragraph title = new Paragraph("🧾 Système de Facturation", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(5);
        document.add(title);

        Font subtitleFont = new Font(Font.HELVETICA, 12, Font.NORMAL, TEXT_GRAY);
        Paragraph subtitle = new Paragraph("Gestion Complète des Clients et Factures", subtitleFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(25);
        document.add(subtitle);

        // Separator line
        addLine(document, PRIMARY_BLUE);
    }

    private void addInvoiceInfo(Document document, Facture facture) throws DocumentException {
        Font labelFont = new Font(Font.HELVETICA, 10, Font.BOLD, TEXT_GRAY);
        Font valueFont = new Font(Font.HELVETICA, 16, Font.BOLD, PRIMARY_BLUE);

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setSpacingAfter(20);

        // Invoice number
        PdfPCell cell1 = createInfoCell("FACTURE N°", labelFont);
        cell1.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell1);

        PdfPCell cell2 = createInfoCell("# " + facture.getId(), valueFont);
        cell2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cell2);

        // Date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        PdfPCell cell3 = createInfoCell("DATE", labelFont);
        cell3.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell3);

        PdfPCell cell4 = createInfoCell(facture.getDateFacture().format(formatter), valueFont);
        cell4.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cell4);

        document.add(table);
    }

    private void addClientInfo(Document document, Client client) throws DocumentException {
        Font headerFont = new Font(Font.HELVETICA, 14, Font.BOLD, PRIMARY_BLUE);
        Font labelFont = new Font(Font.HELVETICA, 10, Font.BOLD, TEXT_GRAY);
        Font valueFont = new Font(Font.HELVETICA, 11, Font.NORMAL, Color.BLACK);

        // Section header
        Paragraph clientHeader = new Paragraph("👤 INFORMATIONS CLIENT", headerFont);
        clientHeader.setSpacingBefore(10);
        clientHeader.setSpacingAfter(10);
        document.add(clientHeader);

        // Client details in a colored box
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingAfter(20);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(LIGHT_BLUE);
        cell.setPadding(15);
        cell.setBorder(Rectangle.NO_BORDER);

        Paragraph clientInfo = new Paragraph();
        clientInfo.add(new Chunk("ID Client: ", labelFont));
        clientInfo.add(new Chunk(client.getIdClient() + "\n", valueFont));
        clientInfo.add(new Chunk("Nom: ", labelFont));
        clientInfo.add(new Chunk(client.getNom() + "\n", valueFont));
        clientInfo.add(new Chunk("Type: ", labelFont));

        String typeEmoji = client.getTypeClient().equals("Entreprise") ? "🏢" : "👨‍💼";
        clientInfo.add(new Chunk(typeEmoji + " " + client.getTypeClient(), valueFont));

        if (client instanceof ClientEntreprise) {
            ClientEntreprise entreprise = (ClientEntreprise) client;
            clientInfo.add(new Chunk("\nFidélité: ", labelFont));
            clientInfo.add(new Chunk(entreprise.getFidelite() + " ans", valueFont));
            clientInfo.add(new Chunk("\nRemise: ", labelFont));
            Font discountFont = new Font(Font.HELVETICA, 11, Font.BOLD, SUCCESS_GREEN);
            clientInfo.add(new Chunk(entreprise.getRemisePourcentage(), discountFont));
        }

        cell.addElement(clientInfo);
        table.addCell(cell);
        document.add(table);
    }

    private void addItemsTable(Document document, Facture facture) throws DocumentException {
        Font headerFont = new Font(Font.HELVETICA, 14, Font.BOLD, PRIMARY_BLUE);
        Paragraph itemsHeader = new Paragraph("📋 DÉTAILS DE LA FACTURE", headerFont);
        itemsHeader.setSpacingBefore(10);
        itemsHeader.setSpacingAfter(10);
        document.add(itemsHeader);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3, 1, 1, 1.5f});
        table.setSpacingAfter(20);

        // Table header
        Font tableHeaderFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
        addTableHeader(table, "DESCRIPTION", tableHeaderFont);
        addTableHeader(table, "QTÉ", tableHeaderFont);
        addTableHeader(table, "PRIX UNIT.", tableHeaderFont);
        addTableHeader(table, "TOTAL", tableHeaderFont);

        // Table rows
        Font cellFont = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
        Font amountFont = new Font(Font.HELVETICA, 10, Font.BOLD, SUCCESS_GREEN);

        for (PosteFacturable poste : facture.getPostes()) {
            // Description
            PdfPCell cell1 = new PdfPCell(new Phrase(poste.getDescription(), cellFont));
            cell1.setPadding(8);
            cell1.setBorder(Rectangle.BOTTOM);
            cell1.setBorderColor(LIGHT_BLUE);
            table.addCell(cell1);

            // Quantity
            PdfPCell cell2 = new PdfPCell(new Phrase(String.valueOf(poste.getQuantite()), cellFont));
            cell2.setPadding(8);
            cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell2.setBorder(Rectangle.BOTTOM);
            cell2.setBorderColor(LIGHT_BLUE);
            table.addCell(cell2);

            // Unit price
            PdfPCell cell3 = new PdfPCell(new Phrase(String.format("%.2f DH", poste.getPrixUnitaire()), cellFont));
            cell3.setPadding(8);
            cell3.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cell3.setBorder(Rectangle.BOTTOM);
            cell3.setBorderColor(LIGHT_BLUE);
            table.addCell(cell3);

            // Total
            PdfPCell cell4 = new PdfPCell(new Phrase(String.format("%.2f DH", poste.calculerTotal()), amountFont));
            cell4.setPadding(8);
            cell4.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cell4.setBorder(Rectangle.BOTTOM);
            cell4.setBorderColor(LIGHT_BLUE);
            table.addCell(cell4);
        }

        document.add(table);
    }

    private void addTotals(Document document, Facture facture) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(50);
        table.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.setSpacingAfter(30);

        Font labelFont = new Font(Font.HELVETICA, 11, Font.NORMAL, TEXT_GRAY);
        Font valueFont = new Font(Font.HELVETICA, 11, Font.BOLD, Color.BLACK);
        Font totalFont = new Font(Font.HELVETICA, 14, Font.BOLD, SUCCESS_GREEN);

        // Subtotal HT
        addTotalRow(table, "Total HT:", String.format("%.2f DH", facture.calculerTotalHT()), labelFont, valueFont);

        // Discount if applicable
        if (facture.getMontantRemise() > 0) {
            Font discountFont = new Font(Font.HELVETICA, 11, Font.BOLD, new Color(239, 68, 68));
            addTotalRow(table, "Remise (" + facture.getPourcentageRemise() + "):",
                    String.format("-%.2f DH", facture.getMontantRemise()), labelFont, discountFont);
        }

        // Total TTC
        PdfPCell labelCell = new PdfPCell(new Phrase("TOTAL TTC:", totalFont));
        labelCell.setBorder(Rectangle.TOP);
        labelCell.setBorderColor(PRIMARY_BLUE);
        labelCell.setBorderWidth(2);
        labelCell.setPadding(10);
        labelCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(String.format("%.2f DH", facture.calculerTotalTTC()), totalFont));
        valueCell.setBorder(Rectangle.TOP);
        valueCell.setBorderColor(PRIMARY_BLUE);
        valueCell.setBorderWidth(2);
        valueCell.setPadding(10);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(valueCell);

        document.add(table);
    }

    private void addFooter(Document document) throws DocumentException {
        addLine(document, LIGHT_BLUE);

        Font footerFont = new Font(Font.HELVETICA, 9, Font.ITALIC, TEXT_GRAY);
        Paragraph footer = new Paragraph("Merci pour votre confiance | Système de Facturation © 2025", footerFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(10);
        document.add(footer);
    }

    // Helper methods
    private PdfPCell createInfoCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(5);
        return cell;
    }

    private void addTableHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(PRIMARY_BLUE);
        cell.setPadding(10);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);
    }

    private void addTotalRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPadding(5);
        labelCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPadding(5);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(valueCell);
    }

    private void addLine(Document document, Color color) throws DocumentException {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingAfter(10);

        PdfPCell cell = new PdfPCell();
        cell.setFixedHeight(3);
        cell.setBackgroundColor(color);
        cell.setBorder(Rectangle.NO_BORDER);
        table.addCell(cell);

        document.add(table);
    }
}