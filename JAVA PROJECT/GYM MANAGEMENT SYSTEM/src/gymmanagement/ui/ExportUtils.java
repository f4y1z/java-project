package gymmanagement.ui;

import gymmanagement.model.ReportPreview;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.awt.Desktop;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class ExportUtils {
    private ExportUtils() {
    }

    public static void exportCsv(Component parent, String baseName, List<String> headers, List<List<String>> rows) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(baseName + ".csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = appendExtension(chooser.getSelectedFile(), ".csv");
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writeCsvLine(writer, headers);
            for (List<String> row : rows) {
                writeCsvLine(writer, row);
            }
            JOptionPane.showMessageDialog(parent, "CSV exported to:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Failed to export CSV:\n" + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void exportPdf(Component parent, String baseName, ReportPreview report) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(baseName + ".pdf"));
        chooser.setFileFilter(new FileNameExtensionFilter("PDF Files", "pdf"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = appendExtension(chooser.getSelectedFile(), ".pdf");
        try {
            writeSimplePdf(file, report);
            JOptionPane.showMessageDialog(parent, "PDF exported to:\n" + file.getAbsolutePath());
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "Failed to export PDF:\n" + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void printComponent(JComponent component) {
        try {
            if (component instanceof JTable) {
                ((JTable) component).print();
                return;
            }
            JOptionPane.showMessageDialog(component, "Printing is supported for table-based previews only.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(component, "Print failed:\n" + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static File appendExtension(File file, String extension) {
        String path = file.getAbsolutePath();
        if (path.toLowerCase().endsWith(extension)) {
            return file;
        }
        return new File(path + extension);
    }

    private static void writeCsvLine(BufferedWriter writer, List<String> values) throws IOException {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                builder.append(',');
            }
            String value = values.get(i) == null ? "" : values.get(i).replace("\"", "\"\"");
            builder.append('"').append(value).append('"');
        }
        writer.write(builder.toString());
        writer.newLine();
    }

    private static void writeSimplePdf(File file, ReportPreview report) throws IOException {
        StringBuilder text = new StringBuilder();
        text.append(report.getTitle()).append("\n\n");
        for (String column : report.getColumns()) {
            text.append(column).append("    ");
        }
        text.append("\n");
        for (List<String> row : report.getRows()) {
            for (String value : row) {
                text.append(value).append("    ");
            }
            text.append("\n");
        }
        String escaped = escapePdfText(text.toString());
        String stream = "BT /F1 12 Tf 50 780 Td 14 TL (" + escaped.replace("\n", ") Tj T* (") + ") Tj ET";
        String pdf = "%PDF-1.4\n"
                + "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n"
                + "2 0 obj << /Type /Pages /Count 1 /Kids [3 0 R] >> endobj\n"
                + "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n"
                + "4 0 obj << /Length " + stream.getBytes(StandardCharsets.US_ASCII).length + " >> stream\n"
                + stream + "\nendstream endobj\n"
                + "5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n";

        int xrefStart = pdf.getBytes(StandardCharsets.US_ASCII).length;
        String xref = "xref\n0 6\n0000000000 65535 f \n"
                + offset(pdf, "1 0 obj") + " 00000 n \n"
                + offset(pdf, "2 0 obj") + " 00000 n \n"
                + offset(pdf, "3 0 obj") + " 00000 n \n"
                + offset(pdf, "4 0 obj") + " 00000 n \n"
                + offset(pdf, "5 0 obj") + " 00000 n \n";
        String trailer = "trailer << /Size 6 /Root 1 0 R >>\nstartxref\n" + xrefStart + "\n%%EOF";
        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.US_ASCII)) {
            writer.write(pdf);
            writer.write(xref);
            writer.write(trailer);
        }
    }

    private static String offset(String pdf, String token) {
        return String.format("%010d", pdf.indexOf(token));
    }

    private static String escapePdfText(String text) {
        return text.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)").replace("\r", "");
    }
}
