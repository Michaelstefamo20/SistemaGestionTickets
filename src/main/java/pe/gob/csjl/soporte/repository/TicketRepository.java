package pe.gob.csjl.soporte.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import pe.gob.csjl.soporte.model.Ticket;

@Repository
public interface TicketRepository
        extends JpaRepository<Ticket, Long> {

    // ==========================
    // PORTAL DEL USUARIO
    // ==========================

    List<Ticket>
    findByUsuarioCorreoAndEliminadoFalseOrderByFechaCreacionDesc(
            String correo
    );

    Optional<Ticket> findByIdAndUsuarioCorreoAndEliminadoFalse(
            Long id,
            String correo
    );

    long countByUsuarioCorreoAndEliminadoFalse(
            String correo
    );

    long countByUsuarioCorreoAndEstadoNombreAndEliminadoFalse(
            String correo,
            String estado
    );

    /*
     * Mantén estos métodos temporalmente si tus controladores
     * antiguos todavía los utilizan.
     */
    List<Ticket> findByUsuarioCorreoOrderByFechaCreacionDesc(
            String correo
    );

    Optional<Ticket> findByIdAndUsuarioCorreo(
            Long id,
            String correo
    );

    long countByUsuarioCorreo(
            String correo
    );

    long countByUsuarioCorreoAndEstadoNombre(
            String correo,
            String estado
    );

    // ==========================
    // ADMINISTRACIÓN
    // ==========================

    List<Ticket> findByEliminadoFalseOrderByFechaCreacionDesc();

    List<Ticket> findByEliminadoTrueOrderByFechaEliminacionDesc();

    long countByEliminadoFalse();

    long countByEliminadoTrue();

    long countByEliminadoFalseAndEstadoNombre(
            String estado
    );

    // ==========================
    // REPORTES POR FECHAS
    // ==========================

    @Query("""
        SELECT t
        FROM Ticket t
        WHERE t.eliminado = false
          AND t.fechaCreacion >= :inicio
          AND t.fechaCreacion <= :fin
        ORDER BY t.fechaCreacion DESC
    """)
    List<Ticket> buscarPorFechas(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COALESCE(SUM(t.precioServicio), 0)
        FROM Ticket t
        WHERE t.eliminado = false
          AND t.fechaCreacion >= :inicio
          AND t.fechaCreacion <= :fin
    """)
    BigDecimal totalIngresos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COALESCE(
            SUM(t.costoManoObra + t.costoRepuestos),
            0
        )
        FROM Ticket t
        WHERE t.eliminado = false
          AND t.fechaCreacion >= :inicio
          AND t.fechaCreacion <= :fin
    """)
    BigDecimal totalCostos(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COALESCE(MAX(t.precioServicio), 0)
        FROM Ticket t
        WHERE t.eliminado = false
          AND t.fechaCreacion >= :inicio
          AND t.fechaCreacion <= :fin
    """)
    BigDecimal ingresoMaximo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COALESCE(MIN(t.precioServicio), 0)
        FROM Ticket t
        WHERE t.eliminado = false
          AND t.precioServicio > 0
          AND t.fechaCreacion >= :inicio
          AND t.fechaCreacion <= :fin
    """)
    BigDecimal ingresoMinimo(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );

    @Query("""
        SELECT COALESCE(AVG(t.precioServicio), 0)
        FROM Ticket t
        WHERE t.eliminado = false
          AND t.fechaCreacion >= :inicio
          AND t.fechaCreacion <= :fin
    """)
    Double ingresoPromedio(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );
}