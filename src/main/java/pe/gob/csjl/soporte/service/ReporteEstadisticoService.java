package pe.gob.csjl.soporte.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import pe.gob.csjl.soporte.dto.ReporteEstadisticoDTO;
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

    public ReporteEstadisticoDTO generarResumen(
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        LocalDateTime inicio =
                fechaInicio.atStartOfDay();

        LocalDateTime fin =
                fechaFin.atTime(23, 59, 59);

        ReporteEstadisticoDTO dto =
                new ReporteEstadisticoDTO();

        List<Ticket> tickets =
                ticketRepository.buscarPorFechas(
                        inicio,
                        fin
                );

        dto.setTotalTickets(tickets.size());

        dto.setAbiertos(
                contarEstado(tickets, "ABIERTO")
        );

        dto.setAsignados(
                contarEstado(tickets, "ASIGNADO")
        );

        dto.setEnProceso(
                contarEstado(tickets, "EN_PROCESO")
        );

        dto.setResueltos(
                contarEstado(tickets, "RESUELTO")
        );

        dto.setCerrados(
                contarEstado(tickets, "CERRADO")
        );

        dto.setEliminados(
                ticketRepository.countByEliminadoTrue()
        );

        dto.setTotalEquipos(
                equipoRepository.count()
        );

        dto.setEquiposOperativos(
                equipoRepository.countByEstado(
                        "OPERATIVO"
                )
        );

        dto.setEquiposMantenimiento(
                equipoRepository.countByEstado(
                        "MANTENIMIENTO"
                )
        );

        dto.setEquiposInoperativos(
                equipoRepository.countByEstado(
                        "INOPERATIVO"
                )
        );

        BigDecimal ingresos =
                valorSeguro(
                        ticketRepository.totalIngresos(
                                inicio,
                                fin
                        )
                );

        BigDecimal costos =
                valorSeguro(
                        ticketRepository.totalCostos(
                                inicio,
                                fin
                        )
                );

        dto.setTotalIngresos(ingresos);
        dto.setTotalCostos(costos);
        dto.setUtilidadTotal(
                ingresos.subtract(costos)
        );

        dto.setIngresoMaximo(
                valorSeguro(
                        ticketRepository.ingresoMaximo(
                                inicio,
                                fin
                        )
                )
        );

        dto.setIngresoMinimo(
                valorSeguro(
                        ticketRepository.ingresoMinimo(
                                inicio,
                                fin
                        )
                )
        );

        Double promedio =
                ticketRepository.ingresoPromedio(
                        inicio,
                        fin
                );

        dto.setIngresoPromedio(
                BigDecimal.valueOf(
                        promedio != null
                                ? promedio
                                : 0
                ).setScale(
                        2,
                        RoundingMode.HALF_UP
                )
        );

        return dto;
    }

    public List<Ticket> obtenerTickets(
            LocalDate fechaInicio,
            LocalDate fechaFin) {

        return ticketRepository.buscarPorFechas(
                fechaInicio.atStartOfDay(),
                fechaFin.atTime(23, 59, 59)
        );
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

    private BigDecimal valorSeguro(
            BigDecimal valor) {

        return valor != null
                ? valor
                : BigDecimal.ZERO;
    }
}