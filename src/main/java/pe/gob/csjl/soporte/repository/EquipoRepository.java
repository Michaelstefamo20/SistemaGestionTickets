package pe.gob.csjl.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.gob.csjl.soporte.model.Equipo;

@Repository
public interface EquipoRepository
        extends JpaRepository<Equipo, Long> {

    long countByEstado(String estado);
}