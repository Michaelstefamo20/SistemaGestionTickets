package pe.gob.csjl.soporte.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;
import pe.gob.csjl.soporte.model.Ticket;
import pe.gob.csjl.soporte.service.ReporteEstadisticoService;

@Controller
public class ReporteEstadisticoController {

    private final ReporteEstadisticoService reporteService;

    public ReporteEstadisticoController(
            ReporteEstadisticoService reporteService) {

        this.reporteService = reporteService;
    }

    @GetMapping("/admin/panel/reportes-estadisticos")
    public String mostrarPanel(Model model) {

        LocalDate fin = LocalDate.now();

        LocalDate inicio =
                fin.withDayOfYear(1);

        model.addAttribute("inicio", inicio);
        model.addAttribute("fin", fin);

        return "admin/fragments/reportes-estadisticos";
    }

    @GetMapping("/admin/reportes/estadisticas/datos")
    @ResponseBody
    public ResponseEntity<Map<String, Object>>
            obtenerDatos(
                    @RequestParam
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE
                    )
                    LocalDate inicio,

                    @RequestParam
                    @DateTimeFormat(
                            iso = DateTimeFormat.ISO.DATE
                    )
                    LocalDate fin) {

        return ResponseEntity.ok(
                reporteService.generarDatos(
                        inicio,
                        fin
                )
        );
    }

    @GetMapping("/admin/reportes/estadisticas/pdf")
    public void descargarPdf(
            @RequestParam
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate inicio,

            @RequestParam
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate fin,

            HttpServletResponse response)
            throws IOException, DocumentException {

        List<Ticket> tickets =
                reporteService.obtenerTickets(
                        inicio,
                        fin
                );

        Map<String, Object> datos =
                reporteService.generarDatos(
                        inicio,
                        fin
                );

        response.setContentType(
                "application/pdf"
        );

        response.setHeader(
                "Content-Disposition",
                "attachment; filename="
                + "reporte-estadistico-tickets.pdf"
        );

        Document documento =
                new Document(PageSize.A4.rotate());

        PdfWriter.getInstance(
                documento,
                response.getOutputStream()
        );

        documento.open();

        Paragraph titulo = new Paragraph(
                "REPORTE ESTADÍSTICO "
                + "DE GESTIÓN DE TICKETS",
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        16
                )
        );

        titulo.setAlignment(
                Element.ALIGN_CENTER
        );

        documento.add(titulo);

        Paragraph periodo = new Paragraph(
                "Periodo: "
                + formatoFecha(inicio)
                + " al "
                + formatoFecha(fin)
        );

        periodo.setAlignment(
                Element.ALIGN_CENTER
        );

        documento.add(periodo);
        documento.add(new Paragraph(" "));

        @SuppressWarnings("unchecked")
        Map<String, Object> resumen =
                (Map<String, Object>)
                        datos.get("resumen");

        PdfPTable tablaResumen =
                new PdfPTable(4);

        tablaResumen.setWidthPercentage(100);

        agregarResumen(
                tablaResumen,
                "Total tickets",
                resumen.get("totalTickets")
        );

        agregarResumen(
                tablaResumen,
                "Abiertos",
                resumen.get("abiertos")
        );

        agregarResumen(
                tablaResumen,
                "En proceso",
                resumen.get("enProceso")
        );

        agregarResumen(
                tablaResumen,
                "Resueltos",
                resumen.get("resueltos")
        );

        agregarResumen(
                tablaResumen,
                "Ingresos",
                moneda(resumen.get("ingresos"))
        );

        agregarResumen(
                tablaResumen,
                "Costos",
                moneda(resumen.get("costos"))
        );

        agregarResumen(
                tablaResumen,
                "Utilidad",
                moneda(resumen.get("utilidad"))
        );

        agregarResumen(
                tablaResumen,
                "Promedio",
                moneda(resumen.get("precioPromedio"))
        );

        documento.add(tablaResumen);
        documento.add(new Paragraph(" "));

        PdfPTable detalle =
                new PdfPTable(8);

        detalle.setWidthPercentage(100);

        String[] columnas = {
                "Código",
                "Título",
                "Estado",
                "Técnico",
                "Servicio",
                "Ingreso",
                "Costo",
                "Utilidad"
        };

        for (String columna : columnas) {

            PdfPCell celda =
                    new PdfPCell(
                            new Paragraph(
                                    columna,
                                    FontFactory.getFont(
                                            FontFactory.HELVETICA_BOLD,
                                            8
                                    )
                            )
                    );

            detalle.addCell(celda);
        }

        for (Ticket ticket : tickets) {

            detalle.addCell(
                    texto(ticket.getCodigo())
            );

            detalle.addCell(
                    texto(ticket.getTitulo())
            );

            detalle.addCell(
                    ticket.getEstado() != null
                            ? ticket.getEstado()
                                    .getNombre()
                            : ""
            );

            detalle.addCell(
                    ticket.getTecnico() != null
                            ? ticket.getTecnico()
                                    .getNombres()
                            : "Sin asignar"
            );

            detalle.addCell(
                    ticket.getServicio() != null
                            ? ticket.getServicio()
                                    .getNombre()
                            : "Sin servicio"
            );

            detalle.addCell(
                    moneda(ticket.getPrecioServicio())
            );

            detalle.addCell(
                    moneda(ticket.getCostoTotal())
            );

            detalle.addCell(
                    moneda(ticket.getUtilidad())
            );
        }

        documento.add(detalle);
        documento.close();
    }

    @GetMapping("/admin/reportes/estadisticas/excel")
    public void descargarExcel(
            @RequestParam
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate inicio,

            @RequestParam
            @DateTimeFormat(
                    iso = DateTimeFormat.ISO.DATE
            )
            LocalDate fin,

            HttpServletResponse response)
            throws IOException {

        List<Ticket> tickets =
                reporteService.obtenerTickets(
                        inicio,
                        fin
                );

        Map<String, Object> datos =
                reporteService.generarDatos(
                        inicio,
                        fin
                );

        response.setContentType(
                "application/vnd.openxmlformats-officedocument"
                + ".spreadsheetml.sheet"
        );

        response.setHeader(
                "Content-Disposition",
                "attachment; filename="
                + "reporte-estadistico-tickets.xlsx"
        );

        try (Workbook workbook =
                     new XSSFWorkbook()) {

            Font fuenteNegrita =
                    workbook.createFont();

            fuenteNegrita.setBold(true);

            CellStyle estiloEncabezado =
                    workbook.createCellStyle();

            estiloEncabezado.setFont(
                    fuenteNegrita
            );

            crearHojaResumen(
                    workbook,
                    datos,
                    estiloEncabezado
            );

            crearHojaDetalle(
                    workbook,
                    tickets,
                    estiloEncabezado
            );

            workbook.write(
                    response.getOutputStream()
            );
        }
    }

    @SuppressWarnings("unchecked")
    private void crearHojaResumen(
            Workbook workbook,
            Map<String, Object> datos,
            CellStyle estilo) {

        Sheet hoja =
                workbook.createSheet("Resumen");

        Map<String, Object> resumen =
                (Map<String, Object>)
                        datos.get("resumen");

        String[][] indicadores = {
                {
                    "Total tickets",
                    String.valueOf(
                            resumen.get("totalTickets")
                    )
                },
                {
                    "Abiertos",
                    String.valueOf(
                            resumen.get("abiertos")
                    )
                },
                {
                    "En proceso",
                    String.valueOf(
                            resumen.get("enProceso")
                    )
                },
                {
                    "Resueltos",
                    String.valueOf(
                            resumen.get("resueltos")
                    )
                },
                {
                    "Ingresos",
                    String.valueOf(
                            resumen.get("ingresos")
                    )
                },
                {
                    "Costos",
                    String.valueOf(
                            resumen.get("costos")
                    )
                },
                {
                    "Utilidad",
                    String.valueOf(
                            resumen.get("utilidad")
                    )
                },
                {
                    "Precio máximo",
                    String.valueOf(
                            resumen.get("precioMaximo")
                    )
                },
                {
                    "Precio mínimo",
                    String.valueOf(
                            resumen.get("precioMinimo")
                    )
                },
                {
                    "Precio promedio",
                    String.valueOf(
                            resumen.get("precioPromedio")
                    )
                },
                {
                    "Eliminados",
                    String.valueOf(
                            resumen.get("eliminados")
                    )
                }
        };

        Row encabezado =
                hoja.createRow(0);

        encabezado.createCell(0)
                .setCellValue("Indicador");

        encabezado.createCell(1)
                .setCellValue("Valor");

        encabezado.getCell(0)
                .setCellStyle(estilo);

        encabezado.getCell(1)
                .setCellStyle(estilo);

        int numeroFila = 1;

        for (String[] indicador : indicadores) {

            Row fila =
                    hoja.createRow(numeroFila++);

            fila.createCell(0)
                    .setCellValue(indicador[0]);

            fila.createCell(1)
                    .setCellValue(indicador[1]);
        }

        hoja.autoSizeColumn(0);
        hoja.autoSizeColumn(1);
    }

    private void crearHojaDetalle(
            Workbook workbook,
            List<Ticket> tickets,
            CellStyle estilo) {

        Sheet hoja =
                workbook.createSheet(
                        "Detalle tickets"
                );

        String[] columnas = {
                "ID",
                "Código",
                "Título",
                "Fecha",
                "Estado",
                "Técnico",
                "Servicio",
                "Horas",
                "Mano de obra",
                "Repuestos",
                "Costo total",
                "Precio",
                "Utilidad"
        };

        Row encabezado =
                hoja.createRow(0);

        for (int i = 0;
             i < columnas.length;
             i++) {

            encabezado.createCell(i)
                    .setCellValue(columnas[i]);

            encabezado.getCell(i)
                    .setCellStyle(estilo);
        }

        int numeroFila = 1;

        for (Ticket ticket : tickets) {

            Row fila =
                    hoja.createRow(numeroFila++);

            fila.createCell(0)
                    .setCellValue(ticket.getId());

            fila.createCell(1)
                    .setCellValue(
                            texto(ticket.getCodigo())
                    );

            fila.createCell(2)
                    .setCellValue(
                            texto(ticket.getTitulo())
                    );

            fila.createCell(3)
                    .setCellValue(
                            ticket.getFechaCreacion() != null
                                    ? ticket.getFechaCreacion()
                                            .toString()
                                    : ""
                    );

            fila.createCell(4)
                    .setCellValue(
                            ticket.getEstado() != null
                                    ? ticket.getEstado()
                                            .getNombre()
                                    : ""
                    );

            fila.createCell(5)
                    .setCellValue(
                            ticket.getTecnico() != null
                                    ? ticket.getTecnico()
                                            .getNombres()
                                    : "Sin asignar"
                    );

            fila.createCell(6)
                    .setCellValue(
                            ticket.getServicio() != null
                                    ? ticket.getServicio()
                                            .getNombre()
                                    : "Sin servicio"
                    );

            fila.createCell(7)
                    .setCellValue(
                            numero(ticket.getHorasTrabajo())
                    );

            fila.createCell(8)
                    .setCellValue(
                            numero(ticket.getCostoManoObra())
                    );

            fila.createCell(9)
                    .setCellValue(
                            numero(ticket.getCostoRepuestos())
                    );

            fila.createCell(10)
                    .setCellValue(
                            numero(ticket.getCostoTotal())
                    );

            fila.createCell(11)
                    .setCellValue(
                            numero(ticket.getPrecioServicio())
                    );

            fila.createCell(12)
                    .setCellValue(
                            numero(ticket.getUtilidad())
                    );
        }

        for (int i = 0;
             i < columnas.length;
             i++) {

            hoja.autoSizeColumn(i);
        }
    }

    private void agregarResumen(
            PdfPTable tabla,
            String nombre,
            Object valor) {

        tabla.addCell(nombre);
        tabla.addCell(
                String.valueOf(valor)
        );
    }

    private String moneda(Object valor) {

        BigDecimal numero;

        if (valor instanceof BigDecimal bigDecimal) {
            numero = bigDecimal;
        } else {
            numero = new BigDecimal(
                    String.valueOf(valor)
            );
        }

        return "S/ "
                + numero.setScale(
                        2,
                        java.math.RoundingMode.HALF_UP
                );
    }

    private double numero(BigDecimal valor) {

        return valor != null
                ? valor.doubleValue()
                : 0;
    }

    private String texto(String valor) {

        return valor != null ? valor : "";
    }

    private String formatoFecha(LocalDate fecha) {

        return fecha.format(
                DateTimeFormatter.ofPattern(
                        "dd/MM/yyyy"
                )
        );
    }
}