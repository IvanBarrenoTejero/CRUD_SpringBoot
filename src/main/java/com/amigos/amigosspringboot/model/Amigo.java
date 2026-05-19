package com.amigos.amigosspringboot.model;

import com.amigos.amigosspringboot.model.Aficion;
import jakarta.validation.constraints.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document(collection = "amigos")
public class Amigo {

    @Id
    private String id;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @Min(value = 0, message = "La edad no puede ser negativa")
    @Max(value = 150, message = "La edad no puede ser mayor de 150")
    private int edad;

    private String email;
    private List<String> telefonos;
    private List<Aficion> aficiones;

    public Amigo() {}

    public Amigo(String nombre, int edad, String email, List<String> telefonos, List<Aficion> aficiones) {
        this.nombre = nombre;
        this.edad = edad;
        this.email = email;
        this.telefonos = telefonos;
        this.aficiones = aficiones;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<String> getTelefonos() { return telefonos; }
    public void setTelefonos(List<String> telefonos) { this.telefonos = telefonos; }
    public List<Aficion> getAficiones() { return aficiones; }
    public void setAficiones(List<Aficion> aficiones) { this.aficiones = aficiones; }
}