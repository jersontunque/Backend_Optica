package pe.edu.cibertec.proyecto.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.proyecto.model.Pedido;

import java.util.List;
import java.util.Optional;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    Optional<Pedido> findByNumeroPedido(String numeroPedido);

    boolean existsByNumeroPedido(String numeroPedido);

    @Query("SELECT p FROM Pedido p WHERE p.idUsuario = :idUsuario ORDER BY p.fechaPedido DESC")
    Page<Pedido> findByUsuario(@Param("idUsuario") Integer idUsuario, Pageable pageable);

    @Query("SELECT p FROM Pedido p WHERE p.idUsuario = :idUsuario AND p.estadoPedido = :estado ORDER BY p.fechaPedido DESC")
    List<Pedido> findByUsuarioAndEstado(
            @Param("idUsuario") Integer idUsuario,
            @Param("estado") Pedido.EstadoPedido estado
    );

    @Query("SELECT COUNT(p) FROM Pedido p WHERE p.idUsuario = :idUsuario")
    Long contarPedidosPorUsuario(@Param("idUsuario") Integer idUsuario);
}