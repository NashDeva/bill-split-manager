package util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.Expense;
import model.ExpenseDAO;
import util.SettlementCalculator.MemberBalance;
import util.SettlementCalculator.SettlementSuggestion;

public class PdfReportExporter {

    /**
     * Exports recorded shared expenses, member net balances, and optimal settlement plans
     * into a formatted PDF summary report using the OpenPDF third-party library.
     */
    public static String exportSettlementReport(String outputFilePath)
            throws SQLException, DocumentException, IOException {

        ExpenseDAO expenseDAO = new ExpenseDAO();
        List<Expense> expenses = expenseDAO.getAllExpenses();
        List<MemberBalance> balances = SettlementCalculator.calculateMemberBalances();
        List<SettlementSuggestion> settlements = SettlementCalculator.generateOptimalSettlements(balances);

        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        File file = new File(outputFilePath);
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // Configure font styles
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(30, 58, 138));
        Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);
        Font sectionFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, new Color(15, 23, 42));
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
        Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
        Font boldCellFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);

        // Report header
        Paragraph title = new Paragraph("Shared Expense & Bill Split Summary Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Paragraph generatedInfo = new Paragraph("Generated on: " + timestamp, subTitleFont);
        generatedInfo.setAlignment(Element.ALIGN_CENTER);
        generatedInfo.setSpacingAfter(18);
        document.add(generatedInfo);

        // 1. Recorded Shared Expenses Table
        Paragraph sec1 = new Paragraph("1. Recorded Shared Expenses", sectionFont);
        sec1.setSpacingAfter(8);
        document.add(sec1);

        PdfPTable expenseTable = new PdfPTable(5);
        expenseTable.setWidthPercentage(100);
        expenseTable.setWidths(new float[]{1.2f, 3.2f, 2.0f, 2.0f, 2.0f});
        addTableHeaders(expenseTable, headerFont, "ID", "Expense Title", "Category", "Paid By", "Amount (RM)");

        BigDecimal grandTotal = BigDecimal.ZERO;
        for (Expense e : expenses) {
            addCell(expenseTable, String.valueOf(e.getExpenseId()), cellFont, Element.ALIGN_CENTER);
            addCell(expenseTable, e.getTitle(), cellFont, Element.ALIGN_LEFT);
            addCell(expenseTable, e.getCategory(), cellFont, Element.ALIGN_CENTER);
            addCell(expenseTable, e.getPaidByName(), cellFont, Element.ALIGN_CENTER);
            addCell(expenseTable, String.format("%.2f", e.getTotalAmount()), cellFont, Element.ALIGN_RIGHT);
            grandTotal = grandTotal.add(e.getTotalAmount());
        }
        document.add(expenseTable);

        Paragraph totalText = new Paragraph(
                "Total Group Spending: RM " + String.format("%.2f", grandTotal), boldCellFont);
        totalText.setAlignment(Element.ALIGN_RIGHT);
        totalText.setSpacingBefore(6);
        totalText.setSpacingAfter(16);
        document.add(totalText);

        // 2. Member Net Balance Table
        Paragraph sec2 = new Paragraph("2. Member Net Balance Breakdown", sectionFont);
        sec2.setSpacingAfter(8);
        document.add(sec2);

        PdfPTable balanceTable = new PdfPTable(5);
        balanceTable.setWidthPercentage(100);
        balanceTable.setWidths(new float[]{2.2f, 2.0f, 2.0f, 2.0f, 2.2f});
        addTableHeaders(balanceTable, headerFont, "Member", "Total Paid (RM)", "Total Share (RM)", "Net Balance (RM)", "Status");

        for (MemberBalance mb : balances) {
            BigDecimal net = mb.getNetBalance();
            String status;
            if (net.compareTo(BigDecimal.ZERO) > 0) {
                status = "To Receive";
            } else if (net.compareTo(BigDecimal.ZERO) < 0) {
                status = "To Pay";
            } else {
                status = "Settled";
            }

            addCell(balanceTable, mb.getMemberName(), cellFont, Element.ALIGN_LEFT);
            addCell(balanceTable, String.format("%.2f", mb.getTotalPaid()), cellFont, Element.ALIGN_RIGHT);
            addCell(balanceTable, String.format("%.2f", mb.getTotalShare()), cellFont, Element.ALIGN_RIGHT);
            addCell(balanceTable, String.format("%+.2f", net), boldCellFont, Element.ALIGN_RIGHT);
            addCell(balanceTable, status, cellFont, Element.ALIGN_CENTER);
        }
        balanceTable.setSpacingAfter(16);
        document.add(balanceTable);

        // 3. Recommended Settlement Plan Table
        Paragraph sec3 = new Paragraph("3. Recommended Settlement Plan", sectionFont);
        sec3.setSpacingAfter(8);
        document.add(sec3);

        if (settlements.isEmpty()) {
            document.add(new Paragraph("All balances are settled. No transfers needed.", cellFont));
        } else {
            PdfPTable settleTable = new PdfPTable(3);
            settleTable.setWidthPercentage(100);
            settleTable.setWidths(new float[]{3.0f, 3.0f, 2.5f});
            addTableHeaders(settleTable, headerFont, "Payer (From)", "Receiver (To)", "Amount to Pay (RM)");

            for (SettlementSuggestion s : settlements) {
                addCell(settleTable, s.getPayerName(), cellFont, Element.ALIGN_LEFT);
                addCell(settleTable, s.getReceiverName(), cellFont, Element.ALIGN_LEFT);
                addCell(settleTable, String.format("%.2f", s.getAmount()), boldCellFont, Element.ALIGN_RIGHT);
            }
            document.add(settleTable);
        }

        document.close();
        return file.getAbsolutePath();
    }

    private static void addTableHeaders(PdfPTable table, Font font, String... headers) {
        Color headerBg = new Color(30, 58, 138);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, font));
            cell.setBackgroundColor(headerBg);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            table.addCell(cell);
        }
    }

    private static void addCell(PdfPTable table, String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignment);
        cell.setPadding(5);
        table.addCell(cell);
    }

    // Main method for standalone testing
    public static void main(String[] args) {
        try {
            String savedPath = exportSettlementReport("BillSplit_Summary_Report.pdf");
            System.out.println("PDF Report successfully generated at:\n" + savedPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}