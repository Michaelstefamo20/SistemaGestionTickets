package pe.gob.csjl.soporte.controller;

import java.io.ByteArrayOutputStream;
import java.util.List;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import pe.gob.csjl.soporte.model.Ticket;
import pe.gob.csjl.soporte.model.Usuario;
import pe.gob.csjl.soporte.repository.TicketRepository;
import pe.gob.csjl.soporte.repository.UsuarioRepository;

@Controller
public class ReporteController {

    private final UsuarioRepository usuarioRepository;
    private final TicketRepository ticketRepository;

    public ReporteController(
            UsuarioRepository usuarioRepository,
            TicketRepository ticketRepository) {

        this.usuarioRepository = usuarioRepository;
        this.ticketRepository = ticketRepository;
    }

    @GetMapping("/admin/reportes")
    public String reportes() {
        return "admin/reportes";
    }

    @GetMapping("/admin/reportes/usuarios/pdf")
    public ResponseEntity<byte[]> usuariosPdf() throws Exception {

        List<Usuario> usuarios = usuarioRepository.findAll();

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, out);

        document.open();

        document.add(new Paragraph("Reporte de Usuarios"));
        document.add(new Paragraph("Sistema de Soporte Tecnologico"));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);

        table.addCell("ID");
        table.addCell("Nombres");
        table.addCell("Apellidos");
        table.addCell("Correo");
        table.addCell("Rol");

        for (Usuario u : usuarios) {

            table.addCell(String.valueOf(u.getId()));
            table.addCell(u.getNombres() != null ? u.getNombres() : "");
            table.addCell(u.getApellidos() != null ? u.getApellidos() : "");
            table.addCell(u.getCorreo() != null ? u.getCorreo() : "");
            table.addCell(u.getRol() != null ? u.getRol().getNombre() : "");
        }

        document.add(table);
        document.close();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=usuarios.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(out.toByteArray());
    }

    @GetMapping("/admin/reportes/tickets/pdf")
    public ResponseEntity<byte[]> ticketsPdf() throws Exception {

        List<Ticket> tickets = ticketRepository.findAll();

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, out);

        document.open();

        document.add(new Paragraph("Reporte de Tickets"));
        document.add(new Paragraph("Sistema de Soporte Tecnologico"));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);

        table.addCell("ID");
        table.addCell("Codigo");
        table.addCell("Titulo");
        table.addCell("Usuario");
        table.addCell("Prioridad");
        table.addCell("Estado");

        for (Ticket t : tickets) {

            table.addCell(String.valueOf(t.getId()));
            table.addCell(t.getCodigo() != null ? t.getCodigo() : "");
            table.addCell(t.getTitulo() != null ? t.getTitulo() : "");
            table.addCell(t.getUsuario() != null ? t.getUsuario().getNombres() : "");
            table.addCell(t.getPrioridad() != null ? t.getPrioridad().getNombre() : "");
            table.addCell(t.getEstado() != null ? t.getEstado().getNombre() : "");
        }

        document.add(table);
        document.close();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tickets.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(out.toByteArray());
    }

    @GetMapping("/admin/reportes/usuarios/excel")
    public ResponseEntity<byte[]> usuariosExcel() throws Exception {

        List<Usuario> usuarios = usuarioRepository.findAll();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Usuarios");

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Nombres");
        header.createCell(2).setCellValue("Apellidos");
        header.createCell(3).setCellValue("Correo");
        header.createCell(4).setCellValue("Rol");

        int rowNum = 1;

        for (Usuario u : usuarios) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(u.getId());
            row.createCell(1).setCellValue(u.getNombres() != null ? u.getNombres() : "");
            row.createCell(2).setCellValue(u.getApellidos() != null ? u.getApellidos() : "");
            row.createCell(3).setCellValue(u.getCorreo() != null ? u.getCorreo() : "");
            row.createCell(4).setCellValue(u.getRol() != null ? u.getRol().getNombre() : "");
        }

        for (int i = 0; i < 5; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        workbook.write(out);
        workbook.close();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=usuarios.xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(out.toByteArray());
    }

    @GetMapping("/admin/reportes/tickets/excel")
    public ResponseEntity<byte[]> ticketsExcel() throws Exception {

        List<Ticket> tickets = ticketRepository.findAll();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Tickets");

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("ID");
        header.createCell(1).setCellValue("Codigo");
        header.createCell(2).setCellValue("Titulo");
        header.createCell(3).setCellValue("Usuario");
        header.createCell(4).setCellValue("Prioridad");
        header.createCell(5).setCellValue("Estado");

        int rowNum = 1;

        for (Ticket t : tickets) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(t.getId());
            row.createCell(1).setCellValue(t.getCodigo() != null ? t.getCodigo() : "");
            row.createCell(2).setCellValue(t.getTitulo() != null ? t.getTitulo() : "");
            row.createCell(3).setCellValue(t.getUsuario() != null ? t.getUsuario().getNombres() : "");
            row.createCell(4).setCellValue(t.getPrioridad() != null ? t.getPrioridad().getNombre() : "");
            row.createCell(5).setCellValue(t.getEstado() != null ? t.getEstado().getNombre() : "");
        }

        for (int i = 0; i < 6; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        workbook.write(out);
        workbook.close();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=tickets.xlsx")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(out.toByteArray());
    }
}