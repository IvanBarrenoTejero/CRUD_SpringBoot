package com.amigos.amigosspringboot.controller;


import com.amigos.amigosspringboot.model.Amigo;
import com.amigos.amigosspringboot.repository.AmigoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/test")
public class AmigoControllerTest {

    @Autowired
    private AmigoRepository repo;

    @PostMapping("/insertar")
    public Amigo insertar() {
        Amigo amigo = new Amigo();
        amigo.setNombre("Carlos");
        amigo.setEdad(25);
        return repo.save(amigo);
    }

    @GetMapping("/listar")
    public List<Amigo> listar() {
        return repo.findAll();
    }

    @PutMapping("/actualizar/{id}")
    public Amigo actualizar(@PathVariable String id, @RequestBody Amigo amigo) {
        amigo.setId(id);
        return repo.save(amigo);
    }

    @DeleteMapping("/eliminar/{id}")
    public String eliminar(@PathVariable String id) {
        repo.deleteById(id);
        return "Amigo " + id + " eliminado";
    }
}