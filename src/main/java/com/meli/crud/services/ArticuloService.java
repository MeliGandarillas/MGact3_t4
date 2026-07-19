package com.meli.crud.services;

import com.meli.crud.entities.Articulo;
import com.meli.crud.repositories.ArticuloRepository;
import com.meli.crud.repositories.ProveedorRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ArticuloService {

    private final ArticuloRepository articuloRepository;
    private final ProveedorRepository proveedorRepository;

    public ArticuloService(ArticuloRepository articuloRepository, ProveedorRepository proveedorRepository) {
        this.articuloRepository = articuloRepository;
        this.proveedorRepository = proveedorRepository;
    }

    public List<Articulo> obtenerTodos() {
        return articuloRepository.findAll();
    }

    public Articulo obtenerPorId(Long id) {
        return articuloRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el articulo con id " + id));
    }

    public Articulo guardar(Articulo articulo) {
        Long proveedorId = articulo.getProveedor().getId();
        boolean existeProveedor = proveedorRepository.existsById(proveedorId);
        if (!existeProveedor) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe el proveedor con id " + proveedorId);
        }
        return articuloRepository.save(articulo);
    }

    public Articulo actualizar(Long id, Articulo datos) {
        Articulo articulo = obtenerPorId(id);
        articulo.setNombre(datos.getNombre());
        articulo.setPrecio(datos.getPrecio());
        articulo.setStock(datos.getStock());
        articulo.setProveedor(datos.getProveedor());
        return articuloRepository.save(articulo);
    }

    public void eliminar(Long id) {
        Articulo articulo = obtenerPorId(id);
        articuloRepository.delete(articulo);
    }
}