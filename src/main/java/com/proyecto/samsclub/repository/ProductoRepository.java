package com.proyecto.samsclub.repository;
import com.proyecto.samsclub.entity.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findAllByOrderByIdAsc();
    // El guion bajo indica que buscamos por el id de la categoría relacionada.
    List<Producto> findByCategoria_IdOrderByIdAsc(Long categoriaId);

    // El catálogo tiene cuatro productos: bloquearlo en orden evita sobreventas
    // y mantiene sencillo el control de concurrencia en este prototipo.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p order by p.id")
    List<Producto> bloquearCatalogo();
}
