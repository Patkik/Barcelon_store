package com.example.barcelonastore.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.example.barcelonastore.R;
import com.example.barcelonastore.data.entity.Product;
import com.example.barcelonastore.data.entity.Sale;
import com.example.barcelonastore.data.entity.SaleItem;
import com.example.barcelonastore.data.entity.SaleWithItems;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PdfGenerator {

    public static void generateSalesReport(Context context, List<SaleWithItems> salesWithItems, Map<Long, String> productNameCache) {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String fileName = "Sales_Report_" + timeStamp + ".pdf";
        
        File file = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName);

        try {
            PdfWriter writer = new PdfWriter(new FileOutputStream(file));
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            PdfFont regularFont = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
            document.setFont(regularFont);
            document.setFontSize(8);

            DeviceRgb primaryColor = new DeviceRgb(46, 125, 141); // #2E7D8D

            // Header with Logo and Centered Text
            // We use a 3-column table: Logo | Centered Text | Empty Space
            // This ensures the text stays perfectly centered relative to the page
            float[] headerWidths = {1, 4, 1};
            Table headerTable = new Table(UnitValue.createPercentArray(headerWidths)).useAllAvailableWidth();
            
            // 1. Logo Cell
            try {
                Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.ic_logo);
                if (bitmap == null) bitmap = BitmapFactory.decodeResource(context.getResources(), R.drawable.logo);
                
                if (bitmap != null) {
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                    ImageData imageData = ImageDataFactory.create(stream.toByteArray());
                    Image logo = new Image(imageData).setWidth(40);
                    headerTable.addCell(new Cell().add(logo).setBorder(null).setVerticalAlignment(com.itextpdf.layout.properties.VerticalAlignment.MIDDLE));
                } else {
                    headerTable.addCell(new Cell().setBorder(null));
                }
            } catch (Exception e) {
                headerTable.addCell(new Cell().setBorder(null));
            }

            // 2. Centered Text Cell
            Cell textCell = new Cell().add(new Paragraph("BARCELON STORE")
                    .setFontSize(16)
                    .setFont(boldFont)
                    .setFontColor(primaryColor)
                    .setTextAlignment(TextAlignment.CENTER))
                    .add(new Paragraph("Inventory & Sales Management System")
                            .setFontSize(8)
                            .setItalic()
                            .setTextAlignment(TextAlignment.CENTER)
                            .setMarginTop(-2))
                    .setBorder(null)
                    .setVerticalAlignment(com.itextpdf.layout.properties.VerticalAlignment.MIDDLE);
            headerTable.addCell(textCell);

            // 3. Empty Balance Cell (to keep text centered)
            headerTable.addCell(new Cell().setBorder(null));
            
            document.add(headerTable);
            
            // Horizontal Line
            document.add(new Paragraph("\n").setFontSize(1));
            Table line = new Table(1).useAllAvailableWidth();
            line.addCell(new Cell().setHeight(1.5f).setBackgroundColor(primaryColor).setBorder(null));
            document.add(line);

            document.add(new Paragraph("SALES REPORT")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(12)
                    .setFont(boldFont)
                    .setMarginTop(5));

            document.add(new Paragraph("Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()))
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setFontSize(7)
                    .setMarginBottom(10));

            float[] columnWidths = {2, 5, 1.5f, 2, 2.5f};
            Table table = new Table(UnitValue.createPercentArray(columnWidths)).useAllAvailableWidth();
            table.setFontSize(8);
            
            // Table Header Styling
            table.addHeaderCell(new Cell().add(new Paragraph("Date")).setBackgroundColor(primaryColor).setFontColor(ColorConstants.WHITE).setFont(boldFont).setTextAlignment(TextAlignment.CENTER));
            table.addHeaderCell(new Cell().add(new Paragraph("Product")).setBackgroundColor(primaryColor).setFontColor(ColorConstants.WHITE).setFont(boldFont).setTextAlignment(TextAlignment.CENTER));
            table.addHeaderCell(new Cell().add(new Paragraph("Qty")).setBackgroundColor(primaryColor).setFontColor(ColorConstants.WHITE).setFont(boldFont).setTextAlignment(TextAlignment.CENTER));
            table.addHeaderCell(new Cell().add(new Paragraph("Price")).setBackgroundColor(primaryColor).setFontColor(ColorConstants.WHITE).setFont(boldFont).setTextAlignment(TextAlignment.CENTER));
            table.addHeaderCell(new Cell().add(new Paragraph("Subtotal")).setBackgroundColor(primaryColor).setFontColor(ColorConstants.WHITE).setFont(boldFont).setTextAlignment(TextAlignment.CENTER));

            double grandTotal = 0;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            
            for (SaleWithItems saleWith : salesWithItems) {
                Sale sale = saleWith.sale;
                List<SaleItem> items = saleWith.items;
                
                String dateStr = sdf.format(new Date(sale.getSaleDate()));
                
                if (items != null && !items.isEmpty()) {
                    for (int i = 0; i < items.size(); i++) {
                        SaleItem item = items.get(i);
                        table.addCell(new Cell().add(new Paragraph(i == 0 ? dateStr : "")).setTextAlignment(TextAlignment.CENTER));
                        
                        String productName = productNameCache != null ? productNameCache.get(item.getProductId()) : null;
                        if (productName == null) productName = "Product #" + item.getProductId();
                        
                        table.addCell(new Cell().add(new Paragraph(productName)).setTextAlignment(TextAlignment.CENTER));
                        table.addCell(new Cell().add(new Paragraph(String.valueOf(item.getQuantity()))).setTextAlignment(TextAlignment.CENTER));
                        table.addCell(new Cell().add(new Paragraph(String.format("%.2f", item.getUnitPrice()))).setTextAlignment(TextAlignment.CENTER));
                        table.addCell(new Cell().add(new Paragraph(String.format("%.2f", item.getSubtotal()))).setTextAlignment(TextAlignment.CENTER));
                    }
                } else {
                    table.addCell(new Cell().add(new Paragraph(dateStr)).setTextAlignment(TextAlignment.CENTER));
                    table.addCell(new Cell().add(new Paragraph("No items")).setItalic().setTextAlignment(TextAlignment.CENTER));
                    table.addCell(new Cell().setBorder(null));
                    table.addCell(new Cell().setBorder(null));
                    table.addCell(new Cell().add(new Paragraph(String.format("%.2f", sale.getTotalAmount()))).setTextAlignment(TextAlignment.CENTER));
                }
                grandTotal += sale.getTotalAmount();
            }

            document.add(table);
            
            document.add(new Paragraph("\nGrand Total: PHP " + String.format("%.2f", grandTotal))
                    .setFont(boldFont)
                    .setFontSize(10)
                    .setFontColor(primaryColor)
                    .setTextAlignment(TextAlignment.RIGHT));

            // Footer
            document.add(new Paragraph("\n\n--- End of Report ---")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(7)
                    .setFontColor(ColorConstants.GRAY));

            document.close();
            
            new Handler(Looper.getMainLooper()).post(() -> {
                Toast.makeText(context, "Sales Report Generated Successfully", Toast.LENGTH_LONG).show();
            });

        } catch (Exception e) {
            e.printStackTrace();
            new Handler(Looper.getMainLooper()).post(() -> {
                Toast.makeText(context, "Error generating PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        }
    }
}
