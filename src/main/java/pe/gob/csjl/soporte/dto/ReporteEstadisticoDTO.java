package pe.gob.csjl.soporte.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReporteEstadisticoDTO {

    private long totalTickets;

    private long abiertos;

    private long asignados;

    private long enProceso;

    private long resueltos;

    private long cerrados;

    private long eliminados;

    private long totalEquipos;

    private long equiposOperativos;

    private long equiposMantenimiento;

    private long equiposInoperativos;

    private BigDecimal totalIngresos;

    private BigDecimal totalCostos;

    private BigDecimal utilidadTotal;

    private BigDecimal ingresoMaximo;

    private BigDecimal ingresoMinimo;

    private BigDecimal ingresoPromedio;
}