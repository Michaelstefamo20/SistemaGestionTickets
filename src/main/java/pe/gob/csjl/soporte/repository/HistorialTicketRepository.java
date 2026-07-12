package pe.gob.csjl.soporte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.csjl.soporte.model.HistorialTicket;

@Repository
public interface HistorialTicketRepository
        extends JpaRepository<HistorialTicket, Long> {

    List<HistorialTicket> findByTicketIdOrderByFechaAsc(Long ticketId);
}