package com.amigos.amigosjavafx;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class AmigosController {

    @FXML TextField nombre;
    @FXML TextField edad;
    @FXML TextField email;
    @FXML TextField telefonos;
    @FXML TextField aficiones;

    @FXML TextField idActualizar;
    @FXML TextField nombreActualizar;
    @FXML TextField edadActualizar;
    @FXML TextField emailActualizar;
    @FXML TextField telefonosActualizar;
    @FXML TextField aficionesActualizar;

    @FXML TextField idEliminar;
    @FXML Label mensaje;

    @FXML TableView<Amigo> tablaAmigos;
    @FXML TableColumn<Amigo, String> colId;
    @FXML TableColumn<Amigo, String> colNombre;
    @FXML TableColumn<Amigo, String> colEdad;
    @FXML TableColumn<Amigo, String> colEmail;
    @FXML TableColumn<Amigo, String> colTelefonos;
    @FXML TableColumn<Amigo, String> colAficiones;

    String URL = "http://localhost:8181/api/amigos";
    HttpClient client = HttpClient.newHttpClient();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().id));
        colNombre.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().nombre));
        colEdad.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().edad));
        colEmail.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().email));
        colTelefonos.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().telefonos));
        colAficiones.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().aficiones));

        for (TableColumn<Amigo, String> col : List.of(colEmail, colTelefonos, colAficiones)) {
            col.setCellFactory(tc -> {
                TableCell<Amigo, String> cell = new TableCell<>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty || item == null ? null : item);
                    }
                };
                cell.setWrapText(true);
                return cell;
            });
        }

        tablaAmigos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Amigo item, boolean empty) {
                super.updateItem(item, empty);
                if (!empty) setMinHeight(60);
            }
        });
    }

    @FXML
    public void insertar() {
        // Validar campos obligatorios
        if (nombre.getText().isBlank()) {
            mostrarError("El nombre es obligatorio");
            return;
        }
        if (edad.getText().isBlank()) {
            mostrarError("La edad es obligatoria");
            return;
        }
        if (!esNumero(edad.getText())) {
            mostrarError("La edad debe ser un número");
            return;
        }
        if (Integer.parseInt(edad.getText()) < 0 || Integer.parseInt(edad.getText()) > 150) {
            mostrarError("La edad debe estar entre 0 y 150");
            return;
        }

        try {
            String json = construirJson(
                    nombre.getText(), edad.getText(),
                    email.getText(), telefonos.getText(), aficiones.getText()
            );
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL + "/insertar"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 201) {
                mostrarExito("Amigo guardado correctamente");
                nombre.clear(); edad.clear(); email.clear();
                telefonos.clear(); aficiones.clear();
                listar();
            } else {
                mostrarError("Error al guardar. Código: " + response.statusCode());
            }

        } catch (Exception e) {
            mostrarError("No se pudo conectar con el servidor");
        }
    }

    @FXML
    public void listar() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL + "/listar"))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                List<Amigo> amigos = parsearAmigos(response.body());
                tablaAmigos.setItems(FXCollections.observableArrayList(amigos));
                if (amigos.isEmpty()) {
                    mostrarInfo("No hay amigos en la base de datos");
                } else {
                    mostrarExito("Se cargaron " + amigos.size() + " amigos");
                }
            } else {
                mostrarError("Error al cargar la lista. Código: " + response.statusCode());
            }

        } catch (Exception e) {
            mostrarError("No se pudo conectar con el servidor");
        }
    }

    @FXML
    public void actualizar() {
        if (idActualizar.getText().isBlank()) {
            mostrarError("El ID es obligatorio para actualizar");
            return;
        }
        if (nombreActualizar.getText().isBlank()) {
            mostrarError("El nombre es obligatorio");
            return;
        }
        if (edadActualizar.getText().isBlank()) {
            mostrarError("La edad es obligatoria");
            return;
        }
        if (!esNumero(edadActualizar.getText())) {
            mostrarError("La edad debe ser un número");
            return;
        }
        if (Integer.parseInt(edadActualizar.getText()) < 0 || Integer.parseInt(edadActualizar.getText()) > 150) {
            mostrarError("La edad debe estar entre 0 y 150");
            return;
        }

        try {
            String json = construirJson(
                    nombreActualizar.getText(), edadActualizar.getText(),
                    emailActualizar.getText(), telefonosActualizar.getText(), aficionesActualizar.getText()
            );
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL + "/actualizar/" + idActualizar.getText()))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                mostrarExito("Amigo actualizado correctamente");
                idActualizar.clear(); nombreActualizar.clear(); edadActualizar.clear();
                emailActualizar.clear(); telefonosActualizar.clear(); aficionesActualizar.clear();
                listar();
            } else if (response.statusCode() == 404) {
                mostrarError("No se encontró ningún amigo con ese ID");
            } else {
                mostrarError("Error al actualizar. Código: " + response.statusCode());
            }

        } catch (Exception e) {
            mostrarError("No se pudo conectar con el servidor");
        }
    }

    @FXML
    public void eliminar() {
        if (idEliminar.getText().isBlank()) {
            mostrarError("El ID es obligatorio para eliminar");
            return;
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL + "/eliminar/" + idEliminar.getText()))
                    .DELETE()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                mostrarExito("Amigo eliminado correctamente");
                idEliminar.clear();
                listar();
            } else if (response.statusCode() == 404) {
                mostrarError("No se encontró ningún amigo con ese ID");
            } else {
                mostrarError("Error al eliminar. Código: " + response.statusCode());
            }

        } catch (Exception e) {
            mostrarError("No se pudo conectar con el servidor");
        }
    }

    // Muestra mensaje en rojo
    private void mostrarError(String texto) {
        mensaje.setStyle("-fx-text-fill: #e53e3e; -fx-font-size: 12px;");
        mensaje.setText(texto);
    }

    // Muestra mensaje en verde
    private void mostrarExito(String texto) {
        mensaje.setStyle("-fx-text-fill: #38a169; -fx-font-size: 12px;");
        mensaje.setText(texto);
    }

    // Muestra mensaje en gris
    private void mostrarInfo(String texto) {
        mensaje.setStyle("-fx-text-fill: #718096; -fx-font-size: 12px;");
        mensaje.setText(texto);
    }

    // Comprueba si un texto es número entero
    private boolean esNumero(String texto) {
        try {
            Integer.parseInt(texto);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String construirJson(String nombre, String edad, String email,
                                 String telefonos, String aficiones) {
        String telJson = Arrays.stream(telefonos.split(","))
                .map(t -> "\"" + t.trim() + "\"")
                .collect(Collectors.joining(",", "[", "]"));

        String afJson = Arrays.stream(aficiones.split(","))
                .map(a -> "{\"nombre\":\"" + a.trim() + "\",\"nivel\":\"Normal\"}")
                .collect(Collectors.joining(",", "[", "]"));

        return "{" +
                "\"nombre\":\"" + nombre + "\"," +
                "\"edad\":" + edad + "," +
                "\"email\":\"" + email + "\"," +
                "\"telefonos\":" + telJson + "," +
                "\"aficiones\":" + afJson +
                "}";
    }

    private List<Amigo> parsearAmigos(String json) {
        List<Amigo> lista = new ArrayList<>();
        json = json.trim();
        if (json.equals("[]")) return lista;
        if (json.startsWith("[")) json = json.substring(1);
        if (json.endsWith("]")) json = json.substring(0, json.length() - 1);

        for (String objeto : json.split("\\},\\{")) {
            objeto = objeto.replace("{", "").replace("}", "");
            String id = "", nombre = "", edad = "", email = "", tels = "", afics = "";
            for (String campo : objeto.split(",(?=\")")) {
                String[] partes = campo.split(":", 2);
                if (partes.length < 2) continue;
                String clave = partes[0].replace("\"", "").trim();
                String valor = partes[1].replace("\"", "").trim();
                switch (clave) {
                    case "id" -> id = valor;
                    case "nombre" -> nombre = valor;
                    case "edad" -> edad = valor;
                    case "email" -> email = valor;
                    case "telefonos" -> tels = valor.replace("[", "").replace("]", "");
                    case "aficiones" -> afics = valor.replace("[", "").replace("]", "");
                }
            }
            lista.add(new Amigo(id, nombre, edad, email, tels, afics));
        }
        return lista;
    }

    public static class Amigo {
        public String id, nombre, edad, email, telefonos, aficiones;

        public Amigo(String id, String nombre, String edad,
                     String email, String telefonos, String aficiones) {
            this.id = id;
            this.nombre = nombre;
            this.edad = edad;
            this.email = email;
            this.telefonos = telefonos;
            this.aficiones = aficiones;
        }
    }
}