package pe.gob.csjl.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.gob.csjl.soporte.model.Notificacion;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {
}