package com.produk.saw.util;

import com.produk.saw.model.HasilSaw;
import com.produk.saw.model.Kriteria;
import com.produk.saw.model.NilaiProduk;
import com.produk.saw.model.Produk;
import com.produk.saw.model.User;
import com.itextpdf.text.BadElementException;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class for generating PDF reports
 */
public class PDFReportGenerator {
    private static final Logger LOGGER = Logger.getLogger(PDFReportGenerator.class.getName());
    
    // Fonts for PDF document
    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.BLACK);
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLACK);
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.BLACK);
    private static final Font NORMAL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
    
    /**
     * Generate a PDF report with SAW calculation results
     * @param hasilList List of HasilSaw objects containing calculation results
     * @param filePath Path where the PDF file should be saved
     * @param currentUser User who is generating the report
     * @param leaderName Name of the leader/director to appear in the signature
     * @return true if PDF generation succeeded, false otherwise
     */
    public boolean generateSAWReport(List<HasilSaw> hasilList, String filePath, User currentUser, String leaderName) {
        if (hasilList == null || hasilList.isEmpty()) {
            LOGGER.log(Level.WARNING, "Cannot generate report: No results available");
            return false;
        }
        
        Document document = new Document(PageSize.A4);
        
        try {
            PdfWriter.getInstance(document, new FileOutputStream(new File(filePath)));
            document.open();
            
            // Add header with logo and title
            addHeaderWithLogo(document, "LAPORAN HASIL PERHITUNGAN SAW", 
                    "Sistem Pendukung Keputusan Pemilihan Produk Terbaik Pada Safa Outdoor");
            
            document.add(new Paragraph(" ")); // Add empty line
            
            //Paragraph userInfo = new Paragraph("Dibuat oleh: " + currentUser.getNamaLengkap(), NORMAL_FONT);
            //document.add(userInfo);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add results table
            addResultsTable(document, hasilList);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add explanation of calculation
            addCalculationExplanation(document);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add conclusion
            if (!hasilList.isEmpty()) {
                HasilSaw bestResult = hasilList.get(0); // First result is the best (sorted by ranking)
                Paragraph conclusion = new Paragraph("Kesimpulan:", HEADER_FONT);
                document.add(conclusion);
                
                Paragraph conclusionText = new Paragraph(
                        "Berdasarkan perhitungan menggunakan metode Simple Additive Weighting (SAW), " +
                        "produk \"" + bestResult.getNamaProduk() + "\" (ID: " + bestResult.getIdProduk() + ") " +
                        "merupakan pilihan terbaik dengan nilai akhir " + String.format("%.4f", bestResult.getNilaiAkhir()) + ".",
                        NORMAL_FONT);
                document.add(conclusionText);
            }
            
            // Add signature section at the end of the document
            addSignatureSection(document, leaderName);
            
            document.close();
            return true;
            
        } catch (DocumentException | IOException e) {
            LOGGER.log(Level.SEVERE, "Error generating PDF report", e);
            if (document.isOpen()) {
                document.close();
            }
            return false;
        }
    }
    
    /**
     * Add header with logo and title to the document
     * @param document PDF document
     * @param title Report title
     * @param subtitle Report subtitle
     * @throws DocumentException if an error occurs
     * @throws IOException if an error occurs while loading the logo
     */
    private void addHeaderWithLogo(Document document, String title, String subtitle) 
            throws DocumentException, IOException {
        // Create a table with 2 columns for logo and title
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        
        // Set column widths - 20% for logo, 80% for title
        float[] columnWidths = {20f, 80f};
        headerTable.setWidths(columnWidths);
        
        // Load and add the logo image
        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(PdfPCell.NO_BORDER);
        
        try {
            // Try to load from resources folder
            URL imgURL = getClass().getClassLoader().getResource("images/logo.png");
            Image logo;
            
            if (imgURL != null) {
                logo = Image.getInstance(imgURL);
            } else {
                // Try to load from file system as fallback
                logo = Image.getInstance("src/main/java/resources/images/logo.png");
            }
            
            // Scale the logo to fit nicely
            logo.scaleToFit(70, 70); // Adjust size as needed
            
            logoCell.addElement(logo);
            logoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            logoCell.setPadding(5);
            
        } catch (BadElementException | IOException e) {
            LOGGER.log(Level.WARNING, "Could not load logo image", e);
            // Add an empty cell if logo couldn't be loaded
            logoCell.addElement(new Paragraph(""));
        }
        
        headerTable.addCell(logoCell);
        
        // Add title and subtitle
        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(PdfPCell.NO_BORDER);
        
        Paragraph titleParagraph = new Paragraph(title, TITLE_FONT);
        titleParagraph.setAlignment(Element.ALIGN_CENTER);
        titleCell.addElement(titleParagraph);
        
        Paragraph subtitleParagraph = new Paragraph(subtitle, SUBTITLE_FONT);
        subtitleParagraph.setAlignment(Element.ALIGN_CENTER);
        titleCell.addElement(subtitleParagraph);
        
        // Make sure address is added with proper formatting
        Font addressFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.ITALIC, BaseColor.BLACK);
        Paragraph addressParagraph = new Paragraph(
                "Jl. Raya Bogor No.KM.28 No.34, RT.3/RW.2, Pekayon, Jakarta, Kota Jakarta Timur, Daerah Khusus Ibukota Jakarta 1371", 
                addressFont);
        addressParagraph.setAlignment(Element.ALIGN_CENTER);
        titleCell.addElement(addressParagraph);
        
        // Add some space after address
        Paragraph spacer = new Paragraph(" ");
        spacer.setSpacingAfter(5);
        titleCell.addElement(spacer);
        
        titleCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        titleCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        titleCell.setPadding(5);
        
        headerTable.addCell(titleCell);
        
        document.add(headerTable);
    }
    
    /**
     * Add report header with logo and title
     * @param document PDF document
     * @param currentUser current user
     * @throws DocumentException if an error occurs
     */
   // private void addReportHeader(Document document, User currentUser) throws DocumentException {
        // Add report header - you can add a logo image here if available
       // Paragraph header = new Paragraph("SISTEM PENDUKUNG KEPUTUSAN", TITLE_FONT);
       // header.setAlignment(Element.ALIGN_CENTER);
       // document.add(header);
        
       // document.add(new Paragraph(" ")); // Add empty line
    //}
    
    /**
     * Add results table to the document
     * @param document PDF document
     * @param hasilList List of HasilSaw objects
     * @throws DocumentException if an error occurs
     */
    private void addResultsTable(Document document, List<HasilSaw> hasilList) throws DocumentException {
        Paragraph tableTitle = new Paragraph("Hasil Perankingan Produk :", HEADER_FONT);
        document.add(tableTitle);
        
        document.add(new Paragraph(" ")); // Add empty line
        
        // Create table with 4 columns
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        
        // Set table header
        PdfPCell cell;
        
        // Table headers
        String[] headers = {"Peringkat", "ID Produk", "Nama Produk", "Nilai Akhir"};
        for (String header : headers) {
            cell = new PdfPCell(new Phrase(header, HEADER_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setPadding(5);
            table.addCell(cell);
        }
        
        // Table data
        for (HasilSaw hasil : hasilList) {
            // Peringkat
            cell = new PdfPCell(new Phrase(String.valueOf(hasil.getPeringkat()), NORMAL_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
            
            // ID Produk
            cell = new PdfPCell(new Phrase(hasil.getIdProduk(), NORMAL_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
            
            // Nama Produk
            cell = new PdfPCell(new Phrase(hasil.getNamaProduk(), NORMAL_FONT));
            cell.setPadding(5);
            table.addCell(cell);
            
            // Nilai Akhir
            cell = new PdfPCell(new Phrase(String.format("%.4f", hasil.getNilaiAkhir()), NORMAL_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cell.setPadding(5);
            table.addCell(cell);
        }
        
        document.add(table);
    }
    
    /**
     * Add explanation of the SAW calculation method
     * @param document PDF document
     * @throws DocumentException if an error occurs
     */
    private void addCalculationExplanation(Document document) throws DocumentException {
        Paragraph explTitle = new Paragraph("Penjelasan Metode Perhitungan:", HEADER_FONT);
        document.add(explTitle);
        
        document.add(new Paragraph(" ")); // Add empty line
        
        String explanation = 
                "Simple Additive Weighting (SAW) adalah salah satu metode sistem pendukung keputusan " +
                "yang menentukan nilai bobot untuk setiap atribut, kemudian dilanjutkan dengan proses perankingan. " +
                "Metode ini menggunakan langkah-langkah berikut:\n\n" +
                "1. Menentukan kriteria-kriteria yang akan dijadikan acuan dalam pengambilan keputusan.\n" +
                "2. Menentukan rating kecocokan setiap alternatif pada setiap kriteria.\n" +
                "3. Membuat matriks keputusan berdasarkan kriteria, kemudian melakukan normalisasi matriks.\n" +
                "4. Hasil akhir diperoleh dari proses perankingan yaitu penjumlahan dari perkalian matriks " +
                "ternormalisasi dengan bobot kriteria sehingga diperoleh nilai terbesar yang dipilih sebagai alternatif terbaik.";
        
        Paragraph explanationText = new Paragraph(explanation, NORMAL_FONT);
        document.add(explanationText);
    }
    
    /**
     * Generate a detailed PDF report for a specific insurance product
     * @param produk Product details
     * @param nilaiList List of product values for each criteria
     * @param kriteriaList List of criteria
     * @param filePath Path where the PDF file should be saved
     * @param currentUser User who is generating the report
     * @param leaderName Name of the leader/director to appear in the signature
     * @return true if PDF generation succeeded, false otherwise
     */
    public boolean generateProductDetailReport(Produk produk, List<NilaiProduk> nilaiList, 
                                            List<Kriteria> kriteriaList, String filePath, User currentUser, String leaderName) {
        if (produk == null || nilaiList == null || nilaiList.isEmpty()) {
            LOGGER.log(Level.WARNING, "Cannot generate report: No product data available");
            return false;
        }
        
        Document document = new Document(PageSize.A4);
        
        try {
            PdfWriter.getInstance(document, new FileOutputStream(new File(filePath)));
            document.open();
            
            // Add header with logo and title
            addHeaderWithLogo(document, "LAPORAN DETAIL PRODUK ", 
                    "Sistem Pendukung Keputusan Pemilihan Produk Terbaik Pada Safa Outdoor");
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add date information
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy HH:mm:ss");
            Paragraph dateInfo = new Paragraph("Tanggal: " + dateFormat.format(new Date()), NORMAL_FONT);
            document.add(dateInfo);
            
            //Paragraph userInfo = new Paragraph("Dibuat oleh: " + currentUser.getNamaLengkap(), NORMAL_FONT);
            //document.add(userInfo);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add product details
            Paragraph produkTitle = new Paragraph("Detail Produk:", HEADER_FONT);
            document.add(produkTitle);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Create table for product details
            PdfPTable produkTable = new PdfPTable(2);
            produkTable.setWidthPercentage(100);
            
            // Set column widths
            float[] columnWidths = {30f, 70f};
            produkTable.setWidths(columnWidths);
            
            // Add product details
            addProductDetailRow(produkTable, "ID Produk", produk.getIdProduk());
            addProductDetailRow(produkTable, "Nama Produk", produk.getNamaProduk());
            addProductDetailRow(produkTable, "Kategori", produk.getKategoriProduk());
            addProductDetailRow(produkTable, "Deskripsi", produk.getDeskripsi() != null ? produk.getDeskripsi() : "");
            
            document.add(produkTable);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add nilai produk table
            Paragraph nilaiTitle = new Paragraph("Nilai Kriteria:", HEADER_FONT);
            document.add(nilaiTitle);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Create table for nilai produk
            PdfPTable nilaiTable = new PdfPTable(4);
            nilaiTable.setWidthPercentage(100);
            
            // Table headers
            String[] headers = {"ID Kriteria", "Nama Kriteria", "Bobot (%)", "Nilai"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, HEADER_FONT));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setPadding(5);
                nilaiTable.addCell(cell);
            }
            
            // Table data
            for (NilaiProduk nilai : nilaiList) {
                // Find corresponding kriteria for this nilai
                Kriteria kriteria = kriteriaList.stream()
                        .filter(k -> k.getIdKriteria().equals(nilai.getIdKriteria()))
                        .findFirst()
                        .orElse(null);
                
                if (kriteria != null) {
                    // ID Kriteria
                    PdfPCell cell = new PdfPCell(new Phrase(nilai.getIdKriteria(), NORMAL_FONT));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setPadding(5);
                    nilaiTable.addCell(cell);
                    
                    // Nama Kriteria
                    cell = new PdfPCell(new Phrase(nilai.getNamaKriteria(), NORMAL_FONT));
                    cell.setPadding(5);
                    nilaiTable.addCell(cell);
                    
                    // Bobot
                    cell = new PdfPCell(new Phrase(String.valueOf(kriteria.getBobot()), NORMAL_FONT));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setPadding(5);
                    nilaiTable.addCell(cell);
                    
                    // Nilai
                    String nilaiText = nilai.getKeterangan() + " (" + nilai.getNilai() + ")";
                    cell = new PdfPCell(new Phrase(nilaiText, NORMAL_FONT));
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setPadding(5);
                    nilaiTable.addCell(cell);
                }
            }
            
            // Add signature section at the end of the document
            addSignatureSection(document, leaderName);
            
            document.close();
            return true;
            
        } catch (DocumentException | IOException e) {
            LOGGER.log(Level.SEVERE, "Error generating PDF report", e);
            if (document.isOpen()) {
                document.close();
            }
            return false;
        }
    }
    
    /**
     * Add a row to the product detail table
     * @param table Table to add the row to
     * @param label Label for the row
     * @param value Value for the row
     */
    private void addProductDetailRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, HEADER_FONT));
        labelCell.setPadding(5);
        labelCell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        table.addCell(labelCell);
        
        PdfPCell valueCell = new PdfPCell(new Phrase(value, NORMAL_FONT));
        valueCell.setPadding(5);
        table.addCell(valueCell);
    }
    
    /**
     * Add signature section at the end of the document
     * @param document PDF document
     * @param leaderName Name of the leader/director
     * @throws DocumentException if an error occurs
     */
    private void addSignatureSection(Document document, String leaderName) throws DocumentException {
        document.add(new Paragraph(" ")); // Add empty line
        document.add(new Paragraph(" ")); // Add empty line
        
        // Get current date with day name
        SimpleDateFormat fullDateFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy");
        String dateString = fullDateFormat.format(new Date());
        
        // Add city and date
        Paragraph datePlace = new Paragraph("Jakarta, " + dateString, NORMAL_FONT);
        datePlace.setAlignment(Element.ALIGN_RIGHT);
        document.add(datePlace);
        
        document.add(new Paragraph(" ")); // Add empty line
        
        // Add leader title
        Paragraph leaderTitle = new Paragraph("Pemilik", NORMAL_FONT);
        leaderTitle.setAlignment(Element.ALIGN_RIGHT);
        document.add(leaderTitle);
        
        document.add(new Paragraph(" ")); // Add empty line
        document.add(new Paragraph(" ")); // Add empty line
        document.add(new Paragraph(" ")); // Add empty line
        
        // Add leader name
        Paragraph leaderNameParagraph = new Paragraph(leaderName, HEADER_FONT);
        leaderNameParagraph.setAlignment(Element.ALIGN_RIGHT);
        document.add(leaderNameParagraph);
    }
    
    /**
     * Generate a PDF report with all criteria
     * @param kriteriaList List of Kriteria objects
     * @param filePath Path where the PDF file should be saved
     * @param currentUser User who is generating the report
     * @param leaderName Name of the leader/director to appear in the signature
     * @return true if PDF generation succeeded, false otherwise
     */
    public boolean generateKriteriaReport(List<Kriteria> kriteriaList, String filePath, User currentUser, String leaderName) {
        if (kriteriaList == null || kriteriaList.isEmpty()) {
            LOGGER.log(Level.WARNING, "Cannot generate report: No criteria available");
            return false;
        }
        
        Document document = new Document(PageSize.A4);
        
        try {
            PdfWriter.getInstance(document, new FileOutputStream(new File(filePath)));
            document.open();
            
            // Add header with logo and title
            addHeaderWithLogo(document, "LAPORAN DAFTAR KRITERIA", 
                    "Sistem Pendukung Keputusan Pemilihan Produk Terbaik Pada Safa Outdoor");
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add user info
           // Paragraph userInfo = new Paragraph("Dibuat oleh: " + currentUser.getNamaLengkap(), NORMAL_FONT);
            //document.add(userInfo);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add criteria table
            addKriteriaTable(document, kriteriaList);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add explanation of criteria
            Paragraph explanation = new Paragraph(
                    "Kriteria di atas digunakan dalam perhitungan Simple Additive Weighting (SAW) untuk " +
                    "menentukan produk terbaik. Setiap kriteria memiliki bobot yang menunjukkan " +
                    "tingkat kepentingannya dalam proses pengambilan keputusan.", NORMAL_FONT);
            document.add(explanation);
            
            // Add signature section at the end of the document
            addSignatureSection(document, leaderName);
            
            document.close();
            return true;
            
        } catch (DocumentException | IOException e) {
            LOGGER.log(Level.SEVERE, "Error generating PDF report", e);
            if (document.isOpen()) {
                document.close();
            }
            return false;
        }
    }
    
    /**
     * Generate a PDF report with all product values
     * @param nilaiProdukList List of NilaiProduk objects
     * @param filePath Path where the PDF file should be saved
     * @param currentUser User who is generating the report
     * @param leaderName Name of the leader/director to appear in the signature
     * @return true if PDF generation succeeded, false otherwise
     */
    public boolean generateNilaiProdukReport(List<NilaiProduk> nilaiProdukList, String filePath, User currentUser, String leaderName) {
        if (nilaiProdukList == null || nilaiProdukList.isEmpty()) {
            LOGGER.log(Level.WARNING, "Cannot generate report: No product values available");
            return false;
        }
        
        Document document = new Document(PageSize.A4, 36, 36, 54, 36); // Wider margins
        
        try {
            PdfWriter.getInstance(document, new FileOutputStream(new File(filePath)));
            document.open();
            
            // Add header with logo and title
            addHeaderWithLogo(document, "LAPORAN NILAI PRODUK PER KRITERIA", 
                    "Sistem Pendukung Keputusan Pemilihan Terbaik Pada Safa Outdoor");
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add user info
            //Paragraph userInfo = new Paragraph("Dibuat oleh: " + currentUser.getNamaLengkap(), NORMAL_FONT);
            //document.add(userInfo);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add nilai produk table
            addNilaiProdukTable(document, nilaiProdukList);
            
            document.add(new Paragraph(" ")); // Add empty line
            
            // Add explanation
            Paragraph explanation = new Paragraph(
                    "Tabel di atas menunjukkan nilai yang diberikan untuk setiap produk pada " +
                    "masing-masing kriteria. Nilai ini digunakan dalam perhitungan Simple Additive Weighting (SAW) " +
                    "untuk menentukan peringkat produk .", NORMAL_FONT);
            document.add(explanation);
            
            // Add signature section at the end of the document
            addSignatureSection(document, leaderName);
            
            document.close();
            return true;
            
        } catch (DocumentException | IOException e) {
            LOGGER.log(Level.SEVERE, "Error generating PDF report", e);
            if (document.isOpen()) {
                document.close();
            }
            return false;
        }
    }
    
    /**
     * Add criteria table to the document
     * @param document PDF document
     * @param kriteriaList List of Kriteria objects
     * @throws DocumentException if an error occurs
     */
    private void addKriteriaTable(Document document, List<Kriteria> kriteriaList) throws DocumentException {
        Paragraph tableTitle = new Paragraph("Daftar Kriteria:", HEADER_FONT);
        document.add(tableTitle);
        
        document.add(new Paragraph(" ")); // Add empty line
        
        // Create table with 4 columns
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        
        // Set column widths
        float[] columnWidths = {15f, 45f, 20f, 20f};
        table.setWidths(columnWidths);
        
        // Set table header
        PdfPCell cell;
        
        // Table headers
        String[] headers = {"ID Kriteria", "Nama Kriteria", "Atribut", "Bobot (%)"};
        for (String header : headers) {
            cell = new PdfPCell(new Phrase(header, HEADER_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setPadding(5);
            table.addCell(cell);
        }
        
        // Table data
        for (Kriteria kriteria : kriteriaList) {
            // ID Kriteria
            cell = new PdfPCell(new Phrase(kriteria.getIdKriteria(), NORMAL_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
            
            // Nama Kriteria
            cell = new PdfPCell(new Phrase(kriteria.getNamaKriteria(), NORMAL_FONT));
            cell.setPadding(5);
            table.addCell(cell);
            
            // Atribut
            cell = new PdfPCell(new Phrase(kriteria.getAtribut(), NORMAL_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
            
            // Bobot
            cell = new PdfPCell(new Phrase(String.valueOf(kriteria.getBobot()), NORMAL_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
        }
        
        document.add(table);
    }
    
    /**
     * Add nilai produk table to the document
     * @param document PDF document
     * @param nilaiProdukList List of NilaiProduk objects
     * @throws DocumentException if an error occurs
     */
    private void addNilaiProdukTable(Document document, List<NilaiProduk> nilaiProdukList) throws DocumentException {
        Paragraph tableTitle = new Paragraph("Nilai Produk Per Kriteria:", HEADER_FONT);
        document.add(tableTitle);
        
        document.add(new Paragraph(" ")); // Add empty line
        
        // Create table with 6 columns
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        
        // Set table header
        PdfPCell cell;
        
        // Table headers
        String[] headers = {"ID Produk", "Nama Produk", "ID Kriteria", "Nama Kriteria", "Nilai", "Keterangan"};
        for (String header : headers) {
            cell = new PdfPCell(new Phrase(header, HEADER_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setPadding(5);
            table.addCell(cell);
        }
        
        // Table data
        for (NilaiProduk nilai : nilaiProdukList) {
            // ID Produk
            cell = new PdfPCell(new Phrase(nilai.getIdProduk(), NORMAL_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
            
            // Nama Produk
            cell = new PdfPCell(new Phrase(nilai.getNamaProduk(), NORMAL_FONT));
            cell.setPadding(5);
            table.addCell(cell);
            
            // ID Kriteria
            cell = new PdfPCell(new Phrase(nilai.getIdKriteria(), NORMAL_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
            
            // Nama Kriteria
            cell = new PdfPCell(new Phrase(nilai.getNamaKriteria(), NORMAL_FONT));
            cell.setPadding(5);
            table.addCell(cell);
            
            // Nilai
            cell = new PdfPCell(new Phrase(String.valueOf(nilai.getNilai()), NORMAL_FONT));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(5);
            table.addCell(cell);
            
            // Keterangan
            cell = new PdfPCell(new Phrase(nilai.getKeterangan() + " (" + nilai.getSingkatan() + ")", NORMAL_FONT));
            cell.setPadding(5);
            table.addCell(cell);
        }
        
        document.add(table);
    }
}
