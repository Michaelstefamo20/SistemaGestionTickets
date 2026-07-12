package pe.gob.csjl.soporte.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;
import pe.gob.csjl.soporte.dto.ReporteEstadisticoDTO;
import pe.gob.csjl.soporte.model.Ticket;
import pe.gob.csjl.soporte.service.ReporteEstadisticoService;

@Controller
public class ReporteFinancieroController {

    private final ReporteEstadisticoService reporteService;

    public ReporteFinancieroController(
            ReporteEstadisticoService reporteService) {

        this.reporteService = reporteService;
    }

    @GetMapping("/admin/panel/reportes-estadisticos")
    public String panelEstadistico(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate inicio,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin,

            Model model) {

        if (inicio == null) {
            inicio = LocalDate.now()
                    .withDayOfMonth(1);
        }

        if (fin == null) {
            fin = LocalDate.now();
        }

        model.addAttribute(
                "resumen",
                reporteService.generarResumen(
                        inicio,
                        fin
                )
        );

        model.addAttribute(
                "tickets",
                reporteService.obtenerTickets(
                        inicio,
                        fin
                )
        );

        model.addAttribute("inicio", inicio);
        model.addAttribute("fin", fin);

        return "admin/fragments/reportes-estadisticos";
    }

    @GetMapping("/admin/reportes/estadistico/pdf")
    public void generarPdf(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin,

            HttpServletResponse response)
            throws IOException, DocumentException {

        ReporteEstadisticoDTO resumen =
                reporteService.generarResumen(
                        inicio,
                        fin
                );

        List<Ticket> tickets =
                reporteService.obtenerTickets(
                        inicio,
                        fin
                );

        response.setContentType(
                "application/pdf"
        );

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=reporte-estadistico-tickets.pdf"
        );

        Document documento = new Document();

        PdfWriter.getInstance(
                documento,
                response.getOutputStream()
        );

        documento.open();

        Paragraph titulo = new Paragraph(
                "REPORTE ESTADÍSTICO Y FINANCIERO",
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        17
                )
        );

        titulo.setAlignment(Element.ALIGN_CENTER);

        documento.add(titulo);

        Paragraph periodo = new Paragraph(
                "Periodo: "
                + inicio.format(
                        DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy"
                        )
                )
                + " - "
                + fin.format(
                        DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy"
                        )
                )
        );

        periodo.setAlignment(Element.ALIGN_CENTER);

        documento.add(periodo);
        documento.add(new Paragraph(" "));

        PdfPTable resumenTabla =
                new PdfPTable(2);

        resumenTabla.setWidthPercentage(100);

        agregarFila(
                resumenTabla,
                "Total de tickets",
                String.valueOf(
                        resumen.getTotalTickets()
                )
        );

        agregarFila(
                resumenTabla,
                "Abiertos",
                String.valueOf(
                        resumen.getAbiertos()
                )
        );

        agregarFila(
                resumenTabla,
                "En proceso",
                String.valueOf(
                        resumen.getEnProceso()
                )
        );

        agregarFila(
                resumenTabla,
                "Resueltos",
                String.valueOf(
                        resumen.getResueltos()
                )
        );

        agregarFila(
                resumenTabla,
                "Ingresos",
                moneda(resumen.getTotalIngresos())
        );

        agregarFila(
                resumenTabla,
                "Costos",
                moneda(resumen.getTotalCostos())
        );

        agregarFila(
                resumenTabla,
                "Utilidad",
                moneda(resumen.getUtilidadTotal())
        );

        agregarFila(
                resumenTabla,
                "Ingreso máximo",
                moneda(resumen.getIngresoMaximo())
        );

        agregarFila(
                resumenTabla,
                "Ingreso mínimo",
                moneda(resumen.getIngresoMinimo())
        );

        agregarFila(
                resumenTabla,
                "Ingreso promedio",
                moneda(resumen.getIngresoPromedio())
        );

        documento.add(resumenTabla);
        documento.add(new Paragraph(" "));

        PdfPTable tabla =
                new PdfPTable(7);

        tabla.setWidthPercentage(100);

        String[] columnas = {
                "Código",
                "Título",
                "Estado",
                "Mano obra",
                "Repuestos",
                "Ingreso",
                "Utilidad"
        };

        for (String columna : columnas) {

            PdfPCell celda =
                    new PdfPCell(
                            new Paragraph(
                                    columna,
                                    FontFactory.getFont(
                                            FontFactory.HELVETICA_BOLD,
                                            9
                                    )
                            )
                    );

            celda.setHorizontalAlignment(
                    Element.ALIGN_CENTER
            );

            tabla.addCell(celda);
        }

        for (Ticket ticket : tickets) {

            tabla.addCell(valor(ticket.getCodigo()));
            tabla.addCell(valor(ticket.getTitulo()));

            tabla.addCell(
                    ticket.getEstado() != null
                            ? ticket.getEstado()
                                    .getNombre()
                            : ""
            );

            tabla.addCell(
                    moneda(ticket.getCostoManoObra())
            );

            tabla.addCell(
                    moneda(ticket.getCostoRepuestos())
            );

            tabla.addCell(
                    moneda(ticket.getPrecioServicio())
            );

            tabla.addCell(
                    moneda(ticket.getUtilidad())
            );
        }

        documento.add(tabla);

        documento.close();
    }

    @GetMapping("/admin/reportes/estadistico/excel")
    public void generarExcel(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fin,

            HttpServletResponse response)
            throws IOException {

        ReporteEstadisticoDTO resumen =
                reporteService.generarResumen(
                        inicio,
                        fin
                );

        List<Ticket> tickets =
                reporteService.obtenerTickets(
                        inicio,
                        fin
                );

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );

        response.setHeader(
                "Content-Disposition",
                "attachment; filename=reporte-estadistico-tickets.xlsx"
        );

        try (Workbook workbook =
                     new XSSFWorkbook()) {

            Sheet resumenHoja =
                    workbook.createSheet("Resumen");

            Font fuenteTitulo =
                    workbook.createFont();

            fuenteTitulo.setBold(true);

            CellStyle estiloTitulo =
                    workbook.createCellStyle();

            estiloTitulo.setFont(fuenteTitulo);

            int fila = 0;

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Indicador",
                    "Valor",
                    estiloTitulo
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Total tickets",
                    resumen.getTotalTickets(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Abiertos",
                    resumen.getAbiertos(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "En proceso",
                    resumen.getEnProceso(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Resueltos",
                    resumen.getResueltos(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Cerrados",
                    resumen.getCerrados(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Eliminados",
                    resumen.getEliminados(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Ingresos",
                    resumen.getTotalIngresos(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Costos",
                    resumen.getTotalCostos(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Utilidad",
                    resumen.getUtilidadTotal(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Máximo",
                    resumen.getIngresoMaximo(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Mínimo",
                    resumen.getIngresoMinimo(),
                    null
            );

            filaResumen(
                    resumenHoja,
                    fila++,
                    "Promedio",
                    resumen.getIngresoPromedio(),
                    null
            );

            resumenHoja.autoSizeColumn(0);
            resumenHoja.autoSizeColumn(1);

            Sheet detalle =
                    workbook.createSheet(
                            "Detalle tickets"
                    );

            String[] encabezados = {
                    "ID",
                    "Código",
                    "Título",
                    "Estado",
                    "Técnico",
                    "Horas",
                    "Mano de obra",
                    "Repuestos",
                    "Costo total",
                    "Precio servicio",
                    "Utilidad"
            };

            Row encabezado =
                    detalle.createRow(0);

            for (int i = 0;
                 i < encabezados.length;
                 i++) {

                encabezado.createCell(i)
                        .setCellValue(
                                encabezados[i]
                        );

                encabezado.getCell(i)
                        .setCellStyle(
                                estiloTitulo
                        );
            }

            int numeroFila = 1;

            for (Ticket ticket : tickets) {

                Row row =
                        detalle.createRow(
                                numeroFila++
                        );

                row.createCell(0)
                        .setCellValue(
                                ticket.getId()
                        );

                row.createCell(1)
                        .setCellValue(
                                valor(ticket.getCodigo())
                        );

                row.createCell(2)
                        .setCellValue(
                                valor(ticket.getTitulo())
                        );

                row.createCell(3)
                        .setCellValue(
                                ticket.getEstado() != null
                                        ? ticket.getEstado()
                                                .getNombre()
                                        : ""
                        );

                row.createCell(4)
                        .setCellValue(
                                ticket.getTecnico() != null
                                        ? ticket.getTecnico()
                                                .getNombres()
                                        : "Sin asignar"
                        );

                row.createCell(5)
                        .setCellValue(
                                numero(ticket.getHorasTrabajo())
                        );

                row.createCell(6)
                        .setCellValue(
                                numero(ticket.getCostoManoObra())
                        );

                row.createCell(7)
                        .setCellValue(
                                numero(ticket.getCostoRepuestos())
                        );

                row.createCell(8)
                        .setCellValue(
                                numero(ticket.getCostoTotal())
                        );

                row.createCell(9)
                        .setCellValue(
                                numero(ticket.getPrecioServicio())
                        );

                row.createCell(10)
                        .setCellValue(
                                numero(ticket.getUtilidad())
                        );
            }

            for (int i = 0;
                 i < encabezados.length;
                 i++) {

                detalle.autoSizeColumn(i);
            }

            workbook.write(
                    response.getOutputStream()
            );
        }
    }

    private void agregarFila(
            PdfPTable tabla,
            String nombre,
            String valor) {

        tabla.addCell(nombre);
        tabla.addCell(valor);
    }

    private void filaResumen(
            Sheet hoja,
            int numeroFila,
            String indicador,
            Object valor,
            CellStyle estilo) {

        Row fila =
                hoja.createRow(numeroFila);

        fila.createCell(0)
                .setCellValue(indicador);

        if (valor instanceof Number numero) {

            fila.createCell(1)
                    .setCellValue(
                            numero.doubleValue()
                    );

        } else {

            fila.createCell(1)
                    .setCellValue(
                            String.valueOf(valor)
                    );
        }

        if (estilo != null) {

            fila.getCell(0)
                    .setCellStyle(estilo);

            fila.getCell(1)
                    .setCellStyle(estilo);
        }
    }

    private String moneda(BigDecimal valor) {

        BigDecimal seguro =
                valor != null
                        ? valor
                        : BigDecimal.ZERO;

        return "S/ "
                + seguro.setScale(
                        2,
                        java.math.RoundingMode.HALF_UP
                );
    }

    private double numero(BigDecimal valor) {

        return valor != null
                ? valor.doubleValue()
                : 0;
    }

    private String valor(String texto) {

        return texto != null
                ? texto
                : "";
    }
}