package com.ecommerce.order.service;

import com.ecommerce.order.dto.OrderDTOs.CustomerResponse;
import com.ecommerce.order.dto.OrderDTOs.ProductResponse;
import com.ecommerce.order.entity.Order;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class InvoiceGeneratorService {

    @Value("${invoice.storage.dir}")
    private String storageDir;

    public String generateInvoice(Order order, CustomerResponse customer, ProductResponse product) {
        try {
            Path dirPath = Paths.get(storageDir);
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            String fileName = "Invoice_" + order.getOrderNumber() + ".pdf";
            Path filePath = dirPath.resolve(fileName);

            Document document = new Document(PageSize.A4, 40, 40, 50, 50);
            PdfWriter.getInstance(document, new FileOutputStream(filePath.toFile()));
            document.open();

            // Fonts
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.BLACK);

            // Title
            Paragraph title = new Paragraph("TAX INVOICE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Order & Customer Metadata
            String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm"));
            document.add(new Paragraph("Order Number: " + order.getOrderNumber(), boldFont));
            document.add(new Paragraph("Invoice Date: " + dateStr, regularFont));
            document.add(new Paragraph("Order Status: " + order.getStatus(), regularFont));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Billed To:", boldFont));
            document.add(new Paragraph(customer.fullName() + " (" + customer.email() + ")", regularFont));
            document.add(Chunk.NEWLINE);

            // Line Items Table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4f, 1.5f, 2f, 2.5f});
            table.setSpacingBefore(10);

            String[] headers = {"Product", "Qty", "Unit Price", "Total"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(45, 55, 72));
                cell.setPadding(8);
                table.addCell(cell);
            }

            table.addCell(createCell(product.name(), regularFont));
            table.addCell(createCell(String.valueOf(order.getQuantity()), regularFont));
            table.addCell(createCell("$" + product.price(), regularFont));
            table.addCell(createCell("$" + order.getTotalAmount(), boldFont));

            document.add(table);

            // Footer
            Paragraph footer = new Paragraph("\nThank you for your business!", regularFont);
            footer.setSpacingBefore(20);
            document.add(footer);

            document.close();
            log.info("PDF invoice saved to: {}", filePath.toAbsolutePath());
            return filePath.toAbsolutePath().toString();

        } catch (Exception e) {
            log.error("Failed to generate PDF invoice for order {}", order.getOrderNumber(), e);
            throw new RuntimeException("Invoice generation failed", e);
        }
    }

    private PdfPCell createCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(8);
        return cell;
    }
}
