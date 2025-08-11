package com.pe.dao;

import com.pe.modelo.Producto;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class ProductoDAO {

    @PersistenceContext(unitName = "InventarioPU")
    private EntityManager em;

    // Listar todos los productos
    public List<Producto> listar() {
        return em.createQuery("SELECT p FROM Producto p", Producto.class).getResultList();
    }

    // Agregar nuevo producto
    public void agregar(Producto producto) {
        em.persist(producto);
    }

    // Buscar producto por nombre
    public List<Producto> buscarPorNombre(String nombre) {
        return em.createQuery(
                "SELECT p FROM Producto p WHERE LOWER(p.nombre) LIKE LOWER(:nombre)", Producto.class)
                .setParameter("nombre", "%" + nombre + "%")
                .getResultList();
    }

    // Actualizar producto
    public void actualizar(Producto producto) {
        em.merge(producto);
    }

    // Eliminar producto por ID
    public void eliminar(int id) {
        Producto p = em.find(Producto.class, id);
        if (p != null) {
            em.remove(p);
        }
    }
}
