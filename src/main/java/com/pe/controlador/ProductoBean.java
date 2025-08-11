package com.pe.controlador;

import com.pe.dao.ProductoDAO;
import com.pe.modelo.Producto;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Named
@SessionScoped
public class ProductoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private ProductoDAO productoDAO;

    private Producto producto;
    private Producto productoAEliminar;
    private List<Producto> listaProductos;
    private List<Producto> listaProductosFiltrada;
    private String buscar;
    private String rangoPrecio;
    private Integer filtroCantidad;

    @PostConstruct
    public void init() {
        producto = new Producto();
        listaProductos = productoDAO.listar();
        listaProductosFiltrada = new ArrayList<>(listaProductos);
    }

    // --------------------
    // Formulario
    // --------------------
    public void limpiarFormulario() {
        this.producto = new Producto();
    }

    // --------------------
    // Guardar / Validar
    // --------------------
    public void guardar() {
        boolean error = false;

        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El nombre es obligatorio"));
            error = true;
        }

        if (producto.getPrecio() <= 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "El precio debe ser mayor que 0"));
            error = true;
        }

        if (producto.getCantidad() <= 0) {
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "La cantidad debe ser mayor que 0"));
            error = true;
        }

        if (error) {
            return; // no guardar si hay errores
        }

        if (producto.getId() == 0) {
            productoDAO.agregar(producto);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Producto agregado correctamente"));
        } else {
            productoDAO.actualizar(producto);
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Producto actualizado correctamente"));
        }

        // refrescar lista y aplicar filtro actual
        listaProductos = productoDAO.listar();
        aplicarFiltro();
        limpiarFormulario();
    }

    // --------------------
    // Eliminar con confirmación
    // --------------------
    public void prepararEliminar(Producto p) {
        this.productoAEliminar = p;
    }

    public void eliminarSeleccionado() {
        if (productoAEliminar != null) {
            productoDAO.eliminar(productoAEliminar.getId());
            listaProductos = productoDAO.listar();
            aplicarFiltro();
            FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Producto eliminado correctamente"));
            productoAEliminar = null;
        }
    }

    // --------------------
    // Editar
    // --------------------
    public void editar(Producto p) {
        this.producto = p;
    }

    // --------------------
    // Búsqueda / Filtros
    // --------------------
    // Llamar a este método cada vez que cambie buscar, rangoPrecio o filtroCantidad
    public void aplicarFiltro() {
        if (listaProductos == null) {
            listaProductosFiltrada = new ArrayList<>();
            return;
        }

        listaProductosFiltrada = listaProductos.stream()
            .filter(p -> {
                // filtro por nombre
                boolean coincideNombre = (buscar == null || buscar.trim().isEmpty()) ||
                        p.getNombre().toLowerCase().contains(buscar.toLowerCase());

                // filtro por rango de precio
                boolean coincidePrecio = true;
                if (rangoPrecio != null && !rangoPrecio.isEmpty()) {
                    double precio = p.getPrecio();
                    switch (rangoPrecio) {
                        case "0-1000000":
                            coincidePrecio = precio >= 0 && precio <= 1_000_000;
                            break;
                        case "1000000-3000000":
                            coincidePrecio = precio > 1_000_000 && precio <= 3_000_000;
                            break;
                        case "5000000+":
                            coincidePrecio = precio >= 5_000_000;
                            break;
                        default:
                            coincidePrecio = true;
                    }
                }

                // filtro por cantidad (si se especifica)
                boolean coincideCantidad = true;
                if (filtroCantidad != null) {
                    coincideCantidad = p.getCantidad() == filtroCantidad;
                }

                return coincideNombre && coincidePrecio && coincideCantidad;
            })
            .collect(Collectors.toList());
    }

    // --------------------
    // Getters / Setters (los setters llaman a aplicarFiltro cuando corresponde)
    // --------------------
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public Producto getProductoAEliminar() { return productoAEliminar; }
    public void setProductoAEliminar(Producto productoAEliminar) { this.productoAEliminar = productoAEliminar; }

    public List<Producto> getListaProductos() { return listaProductos; }
    public void setListaProductos(List<Producto> listaProductos) {
        this.listaProductos = listaProductos;
        aplicarFiltro();
    }

    public List<Producto> getListaProductosFiltrada() { return listaProductosFiltrada; }
    public void setListaProductosFiltrada(List<Producto> listaProductosFiltrada) { this.listaProductosFiltrada = listaProductosFiltrada; }

    public String getBuscar() { return buscar; }
    public void setBuscar(String buscar) {
        this.buscar = buscar;
        aplicarFiltro();
    }

    public String getRangoPrecio() { return rangoPrecio; }
    public void setRangoPrecio(String rangoPrecio) {
        this.rangoPrecio = rangoPrecio;
        aplicarFiltro();
    }

    public Integer getFiltroCantidad() { return filtroCantidad; }
    public void setFiltroCantidad(Integer filtroCantidad) {
        this.filtroCantidad = filtroCantidad;
        aplicarFiltro();
    }
}
