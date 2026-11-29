package com.example.smartchef.controladores;

import com.example.smartchef.dtos.request.ListaDesdeRecetaRequestDto;
import com.example.smartchef.dtos.response.ListaCompraResponseDto;
import com.example.smartchef.servicios.ListaCompraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/listas-compra")
@RequiredArgsConstructor
public class ListaCompraController {

    private final ListaCompraService listaCompraService;

    // 10. POST /api/v1/listas-compra/desde-receta?usuarioId=5
    // Cuerpo: { "recetaId": 1, "raciones": 2 }
    @PostMapping("/desde-receta")
    public ListaCompraResponseDto anadirDesdeReceta(@RequestParam Integer usuarioId,
                                                    @Valid @RequestBody ListaDesdeRecetaRequestDto peticion) {
        return listaCompraService.anadirDesdeReceta(usuarioId, peticion);
    }

    // 11. PATCH /api/v1/listas-compra/1/cerrar?usuarioId=5  (solo su dueño)
    @PatchMapping("/{id}/cerrar")
    public ListaCompraResponseDto cerrar(@PathVariable Integer id, @RequestParam Integer usuarioId) {
        return listaCompraService.cerrar(id, usuarioId);
    }
}
