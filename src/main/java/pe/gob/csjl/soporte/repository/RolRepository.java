package pe.gob.csjl.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.gob.csjl.soporte.model.Rol;

public interface RolRepository extends JpaRepository<Rol, Long> {

    Rol findByNombre(String nombre);

}