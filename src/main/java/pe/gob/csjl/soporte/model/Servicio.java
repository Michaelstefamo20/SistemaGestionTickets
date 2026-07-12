package pe.gob.csjl.soporte.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "servicios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            nullable = false,
            unique = true,
            length = 20
    )
    private String codigo;

    @Column(
            nullable = false,
            length = 150
    )
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Builder.Default
    @Column(
            name = "precio_base",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal precioBase = BigDecimal.ZERO;

    @Builder.Default
    @Column(
            name = "horas_estimadas",
            nullable = false,
            precision = 8,
            scale = 2
    )
    private BigDecimal horasEstimadas = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist
    public void antesDeGuardar() {

        if (precioBase == null) {
            precioBase = BigDecimal.ZERO;
        }

        if (horasEstimadas == null) {
            horasEstimadas = BigDecimal.ZERO;
        }

        if (activo == null) {
            activo = true;
        }

        if (fechaRegistro == null) {
            fechaRegistro = LocalDateTime.now();
        }
    }
}