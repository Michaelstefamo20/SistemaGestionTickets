package pe.gob.csjl.soporte.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.csjl.soporte.model.Comentario;

@Repository
public interface ComentarioRepository
        extends JpaRepository<Comentario, Long> {

    List<Comentario> findByTicketIdOrderByFechaAsc(Long ticketId);
}