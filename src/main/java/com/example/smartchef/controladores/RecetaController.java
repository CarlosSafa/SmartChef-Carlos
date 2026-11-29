package com.example.smartchef.controladores;

import com.example.smartchef.dtos.request.BusquedaIngredientesRequestDto;
import com.example.smartchef.dtos.request.RecetaCreacionDto;
import com.example.smartchef.dtos.request.RecetaModificacionDto;
import com.example.smartchef.dtos.response.RecetaDetalleResponseDto;
import com.example.smartchef.modelos.Dificultad;
import com.example.smartchef.repositorios.RecetaCoincidenciaView;
import com.example.smartchef.repositorios.RecetaTarjetaView;
import com.example.smartchef.servicios.RecetaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/recetas")
@RequiredArgsConstructor
public class RecetaController {

    private final RecetaService recetaService;

    // 1. GET /api/v1/recetas?nombre=tort&dificultad=FACIL&tiempoMax=30&page=0&size=10  (público)
    // Si no mandan un filtro, se usa un valor que deja pasar todo: nombre "" (todas lo contienen),
    // las 3 dificultades y un tiempo máximo muy alto.
    // RN-03: ?usuarioId=5 aplica las preferencias de su perfil; ?preferencias=VEGETARIANO pide otras;
    // ?preferencias= (vacío) busca sin preferencias
    @GetMapping
    public Page<RecetaTarjetaView> listar(@RequestParam(defaultValue = "") String nombre,
                                          @RequestParam(defaultValue = "FACIL,MEDIA,DIFICIL") List<Dificultad> dificultad,
                                          @RequestParam(defaultValue = "10000") Integer tiempoMax,
                                          @RequestParam(required = false) List<String> preferencias,
                                          @RequestParam(required = false) Integer usuarioId,
                                          @PageableDefault(size = 10) Pageable pageable) {
        return recetaService.listar(nombre, dificultad, tiempoMax, preferencias, usuarioId, pageable);
    }

    // 2. GET /api/v1/recetas/3  (público)
    @GetMapping("/{id}")
    public RecetaDetalleResponseDto buscar(@PathVariable Integer id) {
        return recetaService.buscarPorId(id);
    }

    // 3. POST /api/v1/recetas?usuarioId=2  (CHEF; usuarioId es el autor, provisional hasta el login de la Fase 4)
    @PostMapping
    public ResponseEntity<RecetaDetalleResponseDto> crear(@RequestParam Integer usuarioId,
                                                          @Valid @RequestBody RecetaCreacionDto peticion) {
        RecetaDetalleResponseDto creada = recetaService.crear(usuarioId, peticion);

        URI ubicacion = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creada.id())
                .toUri();

        return ResponseEntity.created(ubicacion).body(creada);
    }

    // 4. PUT /api/v1/recetas/3?usuarioId=2  (el autor o un ADMIN; usuarioId provisional hasta el login)
    @PutMapping("/{id}")
    public RecetaDetalleResponseDto modificar(@PathVariable Integer id,
                                              @RequestParam Integer usuarioId,
                                              @Valid @RequestBody RecetaModificacionDto peticion) {
        return recetaService.modificar(id, usuarioId, peticion);
    }

    // 5. DELETE /api/v1/recetas/3?usuarioId=2  (el autor o un ADMIN) → 204 sin cuerpo
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirar(@PathVariable Integer id, @RequestParam Integer usuarioId) {
        recetaService.retirar(id, usuarioId);
    }

    // 7. POST /api/v1/recetas/buscar-por-ingredientes?usuarioId=5  (USUARIO)
    // Cuerpo: { "ingredientes": [1, 2, 3] }, o { "ingredientes": [] } para buscar con mi despensa
    @PostMapping("/buscar-por-ingredientes")
    public List<RecetaCoincidenciaView> buscarPorIngredientes(@RequestParam Integer usuarioId,
                                                              @RequestBody BusquedaIngredientesRequestDto peticion) {
        return recetaService.buscarPorIngredientes(usuarioId, peticion.ingredientes());
    }
}
