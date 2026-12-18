package com.borjamonteagudo.lorien.servidor.controlador;

import com.borjamonteagudo.lorien.servidor.dto.entrada.CategoriaEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.CategoriaDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.CategoriaGestionDto;
import com.borjamonteagudo.lorien.servidor.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaControlador {

    private final CategoriaService categoriaService;

    public CategoriaControlador(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    /**
     * Método que devuelve una lista de dto en JSON y codigo http 200 OK
     *
     * @return Lista de Categoria DTO en JSON
     */
    @GetMapping
    public ResponseEntity<List<CategoriaDto>> mostrarTodas() {
        return ResponseEntity.ok(categoriaService.listarTodas());
    }

    /**
     * Método que crea una categoria nueva
     *
     * @param datos Nombre,tipo e imagen de la categoria a crear
     * @return Devuelve Status 201 y datos de la categoria creada
     */
    @PostMapping
    public ResponseEntity<CategoriaDto> crearCategoria(@Valid @RequestBody CategoriaEntradaDto datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.crear(datos));
    }

    /**
     * Método que modifica los datos de una categoría
     *
     * @param id    Id de la categoría a modificar
     * @param datos Datos de modificados de la categorá a cambiar
     * @return Datos públicos de la categoría modificada
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaDto> modificarCategoria(@PathVariable Long id, @Valid @RequestBody CategoriaEntradaDto datos) {
        return ResponseEntity.status(HttpStatus.OK).body(categoriaService.modificar(id, datos));
    }

    /**
     * Método que elimina una categoria
     *
     * @param id Id de la categoria a eliminar
     * @return Respuesta 204, No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCategoria(@PathVariable Long id) {
        categoriaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Categorías con su número de eventos
     */
    @GetMapping("/gestion")
    public ResponseEntity<List<CategoriaGestionDto>> listarGestion() {
        return ResponseEntity.ok(categoriaService.listarGestion());
    }
}
