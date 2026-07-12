package pe.gob.csjl.soporte.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "tecnico_id")
    private Usuario tecnico;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "prioridad_id")
    private Prioridad prioridad;

    @ManyToOne
    @JoinColumn(name = "estado_id")
    private EstadoTicket estado;

    @ManyToOne
    @JoinColumn(name = "equipo_id")
    private Equipo equipo;

    // ==========================
    // INFORMACIÓN FINANCIERA
    // ==========================

    @Builder.Default
    @Column(
            name = "horas_trabajo",
            precision = 8,
            scale = 2,
            nullable = false
    )
    private BigDecimal horasTrabajo = BigDecimal.ZERO;

    @Builder.Default
    @Column(
            name = "costo_mano_obra",
            precision = 10,
            scale = 2,
            nullable = false
    )
    private BigDecimal costoManoObra = BigDecimal.ZERO;

    @Builder.Default
    @Column(
            name = "costo_repuestos",
            precision = 10,
            scale = 2,
            nullable = false
    )
    private BigDecimal costoRepuestos = BigDecimal.ZERO;

    @Builder.Default
    @Column(
            name = "precio_servicio",
            precision = 10,
            scale = 2,
            nullable = false
    )
    private BigDecimal precioServicio = BigDecimal.ZERO;

    // ==========================
    // ELIMINACIÓN LÓGICA
    // ==========================

    @Builder.Default
    @Column(nullable = false)
    private Boolean eliminado = false;

    @Column(name = "fecha_eliminacion")
    private LocalDateTime fechaEliminacion;

    @PrePersist
    public void antesDeGuardar() {

        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }

        if (horasTrabajo == null) {
            horasTrabajo = BigDecimal.ZERO;
        }

        if (costoManoObra == null) {
            costoManoObra = BigDecimal.ZERO;
        }

        if (costoRepuestos == null) {
            costoRepuestos = BigDecimal.ZERO;
        }

        if (precioServicio == null) {
            precioServicio = BigDecimal.ZERO;
        }

        if (eliminado == null) {
            eliminado = false;
        }
    }

    @Transient
    public BigDecimal getCostoTotal() {

        BigDecimal manoObra = costoManoObra != null
                ? costoManoObra
                : BigDecimal.ZERO;

        BigDecimal repuestos = costoRepuestos != null
                ? costoRepuestos
                : BigDecimal.ZERO;

        return manoObra.add(repuestos);
    }

    @Transient
    public BigDecimal getUtilidad() {

        BigDecimal precio = precioServicio != null
                ? precioServicio
                : BigDecimal.ZERO;

        return precio.subtract(getCostoTotal());
    }
}