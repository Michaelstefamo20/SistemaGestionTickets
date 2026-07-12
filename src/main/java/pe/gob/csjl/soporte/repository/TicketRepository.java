package pe.gob.csjl.soporte.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.csjl.soporte.model.Ticket;

@Repository
public interface TicketRepository
        extends JpaRepository<Ticket, Long> {

    List<Ticket>
    findByUsuarioCorreoOrderByFechaCreacionDesc(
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

    List<Ticket>
    findByEliminadoFalseAndFechaCreacionBetweenOrderByFechaCreacionAsc(
            LocalDateTime inicio,
            LocalDateTime fin
    );

    List<Ticket>
    findByEliminadoFalseOrderByFechaCreacionDesc();

    List<Ticket>
    findByEliminadoTrueOrderByFechaEliminacionDesc();

    long countByEliminadoTrue();
}