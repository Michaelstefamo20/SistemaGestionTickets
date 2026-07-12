package pe.gob.csjl.soporte.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Service;

import pe.gob.csjl.soporte.model.Equipo;
import pe.gob.csjl.soporte.model.Ticket;
import pe.gob.csjl.soporte.repository.EquipoRepository;
import pe.gob.csjl.soporte.repository.TicketRepository;

@Service
public class ReporteEstadisticoService {

    private final TicketRepository ticketRepository;
    private final EquipoRepository equipoRepository;

    public ReporteEstadisticoService(
            TicketRepository ticketRepository,
            EquipoRepository equipoRepository) {

        this.ticketRepository = ticketRepository;
        this.equipoRepository = equipoRepository;
    }

    public Map<String, Object> generarDatos(
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        validarFechas(fechaInicio, fechaFin);

        List<Ticket> tickets = obtenerTickets(
                fechaInicio,
                fechaFin
        );

        Map<String, Object> resultado =
                new LinkedHashMap<>();

        resultado.put(
                "fechaInicio",
                fechaInicio.toString()
        );

        resultado.put(
                "fechaFin",
                fechaFin.toString()
        );

        resultado.put(
                "resumen",
                generarResumen(tickets)
        );

        resultado.put(
                "ticketsPorFecha",
                generarTicketsPorFecha(tickets)
        );

        resultado.put(
                "ticketsPorEstado",
                generarTicketsPorEstado(tickets)
        );

        resultado.put(
                "productividadTecnicos",
                generarProductividadTecnicos(tickets)
        );

        resultado.put(
                "reporteFinanciero",
                generarReporteFinanciero(tickets)
        );

        resultado.put(
                "serviciosSolicitados",
                generarServiciosSolicitados(tickets)
        );

        resultado.put(
                "inventarioEquipos",
                generarInventarioEquipos()
        );

        resultado.put(
                "detalleTickets",
                generarDetalleTickets(tickets)
        );

        return resultado;
    }

    public List<Ticket> obtenerTickets(
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        LocalDateTime inicio =
                fechaInicio.atStartOfDay();

        LocalDateTime fin =
                fechaFin.atTime(23, 59, 59);

        return ticketRepository
                .findByEliminadoFalseAndFechaCreacionBetweenOrderByFechaCreacionAsc(
                        inicio,
                        fin
                );
    }

    private Map<String, Object> generarResumen(
            List<Ticket> tickets) {

        Map<String, Object> resumen =
                new LinkedHashMap<>();

        BigDecimal ingresos = tickets.stream()
                .map(this::precio)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        BigDecimal costos = tickets.stream()
                .map(Ticket::getCostoTotal)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        BigDecimal utilidad =
                ingresos.subtract(costos);

        long abiertos =
                contarEstado(tickets, "ABIERTO");

        long proceso =
                contarEstado(tickets, "EN_PROCESO");

        long resueltos =
                contarEstado(tickets, "RESUELTO")
                + contarEstado(tickets, "CERRADO");

        BigDecimal maximo = tickets.stream()
                .map(this::precio)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal minimo = tickets.stream()
                .map(this::precio)
                .filter(valor ->
                        valor.compareTo(
                                BigDecimal.ZERO
                        ) > 0
                )
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal promedio = tickets.isEmpty()
                ? BigDecimal.ZERO
                : ingresos.divide(
                        BigDecimal.valueOf(
                                tickets.size()
                        ),
                        2,
                        RoundingMode.HALF_UP
                );

        resumen.put("totalTickets", tickets.size());
        resumen.put("abiertos", abiertos);
        resumen.put("enProceso", proceso);
        resumen.put("resueltos", resueltos);
        resumen.put("ingresos", ingresos);
        resumen.put("costos", costos);
        resumen.put("utilidad", utilidad);
        resumen.put("precioMaximo", maximo);
        resumen.put("precioMinimo", minimo);
        resumen.put("precioPromedio", promedio);

        resumen.put(
                "eliminados",
                ticketRepository.countByEliminadoTrue()
        );

        return resumen;
    }

    private Map<String, Object> generarTicketsPorFecha(
            List<Ticket> tickets) {

        Map<YearMonth, Long> cantidades =
                new TreeMap<>();

        for (Ticket ticket : tickets) {

            if (ticket.getFechaCreacion() == null) {
                continue;
            }

            YearMonth mes =
                    YearMonth.from(
                            ticket.getFechaCreacion()
                    );

            cantidades.merge(
                    mes,
                    1L,
                    Long::sum
            );
        }

        List<String> etiquetas =
                new ArrayList<>();

        List<Long> valores =
                new ArrayList<>();

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern(
                        "MM/yyyy"
                );

        cantidades.forEach((mes, cantidad) -> {

            etiquetas.add(
                    mes.format(formato)
            );

            valores.add(cantidad);
        });

        return graficoSimple(
                etiquetas,
                valores
        );
    }

    private Map<String, Object> generarTicketsPorEstado(
            List<Ticket> tickets) {

        Map<String, Long> cantidades =
                new LinkedHashMap<>();

        cantidades.put("ABIERTO", 0L);
        cantidades.put("ASIGNADO", 0L);
        cantidades.put("EN_PROCESO", 0L);
        cantidades.put("RESUELTO", 0L);
        cantidades.put("CERRADO", 0L);

        for (Ticket ticket : tickets) {

            if (ticket.getEstado() == null) {
                continue;
            }

            String estado =
                    ticket.getEstado().getNombre();

            cantidades.merge(
                    estado,
                    1L,
                    Long::sum
            );
        }

        return graficoSimple(
                new ArrayList<>(
                        cantidades.keySet()
                ),
                new ArrayList<>(
                        cantidades.values()
                )
        );
    }

    private Map<String, Object>
            generarProductividadTecnicos(
                    List<Ticket> tickets) {

        Map<String, TecnicoAcumulado> acumulados =
                new LinkedHashMap<>();

        for (Ticket ticket : tickets) {

            if (ticket.getTecnico() == null) {
                continue;
            }

            String nombre =
                    ticket.getTecnico().getNombres()
                    + " "
                    + ticket.getTecnico().getApellidos();

            TecnicoAcumulado acumulado =
                    acumulados.computeIfAbsent(
                            nombre,
                            clave ->
                                    new TecnicoAcumulado()
                    );

            acumulado.asignados++;

            if (esFinalizado(ticket)) {
                acumulado.resueltos++;
            }

            acumulado.ingresos =
                    acumulado.ingresos.add(
                            precio(ticket)
                    );

            acumulado.utilidad =
                    acumulado.utilidad.add(
                            ticket.getUtilidad()
                    );
        }

        List<String> etiquetas =
                new ArrayList<>();

        List<Long> asignados =
                new ArrayList<>();

        List<Long> resueltos =
                new ArrayList<>();

        acumulados.forEach((nombre, datos) -> {

            etiquetas.add(nombre);
            asignados.add(datos.asignados);
            resueltos.add(datos.resueltos);
        });

        Map<String, Object> resultado =
                new LinkedHashMap<>();

        resultado.put("etiquetas", etiquetas);
        resultado.put("asignados", asignados);
        resultado.put("resueltos", resueltos);

        return resultado;
    }

    private Map<String, Object>
            generarReporteFinanciero(
                    List<Ticket> tickets) {

        Map<YearMonth, BigDecimal> ingresos =
                new TreeMap<>();

        Map<YearMonth, BigDecimal> costos =
                new TreeMap<>();

        for (Ticket ticket : tickets) {

            if (ticket.getFechaCreacion() == null) {
                continue;
            }

            YearMonth mes =
                    YearMonth.from(
                            ticket.getFechaCreacion()
                    );

            ingresos.merge(
                    mes,
                    precio(ticket),
                    BigDecimal::add
            );

            costos.merge(
                    mes,
                    ticket.getCostoTotal(),
                    BigDecimal::add
            );
        }

        List<String> etiquetas =
                new ArrayList<>();

        List<BigDecimal> listaIngresos =
                new ArrayList<>();

        List<BigDecimal> listaCostos =
                new ArrayList<>();

        List<BigDecimal> listaUtilidades =
                new ArrayList<>();

        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern(
                        "MM/yyyy"
                );

        ingresos.keySet().forEach(mes -> {

            BigDecimal ingreso =
                    ingresos.getOrDefault(
                            mes,
                            BigDecimal.ZERO
                    );

            BigDecimal costo =
                    costos.getOrDefault(
                            mes,
                            BigDecimal.ZERO
                    );

            etiquetas.add(
                    mes.format(formato)
            );

            listaIngresos.add(ingreso);
            listaCostos.add(costo);

            listaUtilidades.add(
                    ingreso.subtract(costo)
            );
        });

        Map<String, Object> resultado =
                new LinkedHashMap<>();

        resultado.put("etiquetas", etiquetas);
        resultado.put("ingresos", listaIngresos);
        resultado.put("costos", listaCostos);
        resultado.put("utilidades", listaUtilidades);

        return resultado;
    }

    private Map<String, Object>
            generarServiciosSolicitados(
                    List<Ticket> tickets) {

        Map<String, Long> cantidades =
                new LinkedHashMap<>();

        for (Ticket ticket : tickets) {

            String servicio =
                    ticket.getServicio() != null
                            ? ticket.getServicio()
                                    .getNombre()
                            : "Sin servicio";

            cantidades.merge(
                    servicio,
                    1L,
                    Long::sum
            );
        }

        return graficoSimple(
                new ArrayList<>(
                        cantidades.keySet()
                ),
                new ArrayList<>(
                        cantidades.values()
                )
        );
    }

    private Map<String, Object>
            generarInventarioEquipos() {

        Map<String, Long> cantidades =
                new LinkedHashMap<>();

        cantidades.put("OPERATIVO", 0L);
        cantidades.put("MANTENIMIENTO", 0L);
        cantidades.put("INOPERATIVO", 0L);

        for (Equipo equipo :
                equipoRepository.findAll()) {

            String estado =
                    equipo.getEstado() != null
                            ? equipo.getEstado()
                                    .toUpperCase()
                            : "SIN ESTADO";

            cantidades.merge(
                    estado,
                    1L,
                    Long::sum
            );
        }

        return graficoSimple(
                new ArrayList<>(
                        cantidades.keySet()
                ),
                new ArrayList<>(
                        cantidades.values()
                )
        );
    }

    private List<Map<String, Object>>
            generarDetalleTickets(
                    List<Ticket> tickets) {

        List<Map<String, Object>> filas =
                new ArrayList<>();

        for (Ticket ticket : tickets) {

            Map<String, Object> fila =
                    new LinkedHashMap<>();

            fila.put("id", ticket.getId());

            fila.put(
                    "codigo",
                    texto(ticket.getCodigo())
            );

            fila.put(
                    "titulo",
                    texto(ticket.getTitulo())
            );

            fila.put(
                    "fecha",
                    ticket.getFechaCreacion() != null
                            ? ticket.getFechaCreacion()
                                    .format(
                                            DateTimeFormatter.ofPattern(
                                                    "dd/MM/yyyy HH:mm"
                                            )
                                    )
                            : ""
            );

            fila.put(
                    "estado",
                    ticket.getEstado() != null
                            ? ticket.getEstado()
                                    .getNombre()
                            : ""
            );

            fila.put(
                    "tecnico",
                    ticket.getTecnico() != null
                            ? ticket.getTecnico()
                                    .getNombres()
                            : "Sin asignar"
            );

            fila.put(
                    "servicio",
                    ticket.getServicio() != null
                            ? ticket.getServicio()
                                    .getNombre()
                            : "Sin servicio"
            );

            fila.put(
                    "ingreso",
                    precio(ticket)
            );

            fila.put(
                    "costo",
                    ticket.getCostoTotal()
            );

            fila.put(
                    "utilidad",
                    ticket.getUtilidad()
            );

            filas.add(fila);
        }

        return filas;
    }

    private Map<String, Object> graficoSimple(
            List<?> etiquetas,
            List<?> valores) {

        Map<String, Object> grafico =
                new LinkedHashMap<>();

        grafico.put("etiquetas", etiquetas);
        grafico.put("valores", valores);

        return grafico;
    }

    private long contarEstado(
            List<Ticket> tickets,
            String estadoBuscado) {

        return tickets.stream()
                .filter(ticket ->
                        ticket.getEstado() != null
                )
                .filter(ticket ->
                        estadoBuscado.equalsIgnoreCase(
                                ticket.getEstado()
                                        .getNombre()
                        )
                )
                .count();
    }

    private boolean esFinalizado(Ticket ticket) {

        if (ticket.getEstado() == null) {
            return false;
        }

        String estado =
                ticket.getEstado().getNombre();

        return "RESUELTO".equalsIgnoreCase(estado)
                || "CERRADO".equalsIgnoreCase(estado);
    }

    private BigDecimal precio(Ticket ticket) {

        return ticket.getPrecioServicio() != null
                ? ticket.getPrecioServicio()
                : BigDecimal.ZERO;
    }

    private String texto(String valor) {

        return valor != null ? valor : "";
    }

    private void validarFechas(
            LocalDate inicio,
            LocalDate fin) {

        if (inicio == null || fin == null) {
            throw new IllegalArgumentException(
                    "Debe indicar las fechas."
            );
        }

        if (inicio.isAfter(fin)) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser mayor "
                    + "que la fecha final."
            );
        }
    }

    private static class TecnicoAcumulado {

        private long asignados;
        private long resueltos;

        private BigDecimal ingresos =
                BigDecimal.ZERO;

        private BigDecimal utilidad =
                BigDecimal.ZERO;
    }
}