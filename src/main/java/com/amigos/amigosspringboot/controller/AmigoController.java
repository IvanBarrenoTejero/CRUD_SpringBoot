package com.amigos.amigosspringboot.controller;

import com.amigos.amigosspringboot.model.Amigo;
import com.amigos.amigosspringboot.repository.AmigoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/amigos")
public class AmigoController {

    @Autowired
    private AmigoRepository repo;

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("api", "AMIGOS APP",
                "estado", "activa",
                "autor", "Equipo DAM2");
    }

    @PostMapping("/insertar")
    public ResponseEntity<?> insertar(@RequestBody Amigo amigo) {
        if (amigo.getNombre() == null || amigo.getNombre().isBlank())
            return ResponseEntity.badRequest().body("El nombre es obligatorio");
        if (amigo.getEdad() < 0 || amigo.getEdad() > 150)
            return ResponseEntity.badRequest().body("La edad debe estar entre 0 y 150");
        return ResponseEntity.ok(repo.save(amigo));
    }

    @GetMapping("/listar")
    public ResponseEntity<?> listar() {
        List<Amigo> amigos = repo.findAll();
        if (amigos.isEmpty())
            return ResponseEntity.ok("No hay amigos en la base de datos");
        return ResponseEntity.ok(amigos);
    }

    @PutMapping("/actualizar/{id}")
    public ResponseEntity<?> actualizar(@PathVariable String id, @RequestBody Amigo amigo) {
        if (!repo.existsById(id))
            return ResponseEntity.status(404).body("No se encontró el amigo con id: " + id);
        if (amigo.getNombre() == null || amigo.getNombre().isBlank())
            return ResponseEntity.badRequest().body("El nombre es obligatorio");
        if (amigo.getEdad() < 0 || amigo.getEdad() > 150)
            return ResponseEntity.badRequest().body("La edad debe estar entre 0 y 150");
        amigo.setId(id);
        return ResponseEntity.ok(repo.save(amigo));
    }

    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> eliminar(@PathVariable String id) {
        if (!repo.existsById(id))
            return ResponseEntity.status(404).body("No se encontró el amigo con id: " + id);
        repo.deleteById(id);
        return ResponseEntity.ok("Amigo " + id + " eliminado");
    }
}