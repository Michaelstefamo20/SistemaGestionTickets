package pe.gob.csjl.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.gob.csjl.soporte.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}