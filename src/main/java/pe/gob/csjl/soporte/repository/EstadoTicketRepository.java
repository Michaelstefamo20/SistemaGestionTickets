package pe.gob.csjl.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.csjl.soporte.model.EstadoTicket;

@Repository
public interface EstadoTicketRepository
        extends JpaRepository<EstadoTicket, Long> {

    EstadoTicket findByNombre(String nombre);
}