package controller;

import org.json.JSONObject;
import view.ResultadoDialog;
import model.PartidaGuardada;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ButtonType;
import application.App;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.Jugador;
import model.Tablero;


import java.net.URL;
import java.util.ResourceBundle;

public class tabController {


    private Tablero tablero;
    private Jugador jugador1;
    private Jugador jugador2;

    private boolean partidaGuardada = false;
    private boolean partidaCargada = false; // true si se cargó desde archivo/base de datos


    private Button[][] botonesTablero;

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private GridPane gridTablero;

    @FXML
    private Label lblCierre;

    @FXML
    private Label lblnombrejugadordos;

    @FXML
    private Label lblnombrejugadoruno;

    @FXML
    private Label lblpuntajejugadordos;

    @FXML
    private Label lblpuntajejugadoruno;

    @FXML
    private Label lblturno;

    @FXML
    private ImageView imgJugador1;

    @FXML
    private ImageView imgJugador2;

    @FXML
    private Button btnJuegoNuevo;

    @FXML
    private Button btnVolver;

    @FXML
    void click(MouseEvent event) {
        Platform.exit();
        System.exit(0);
    }

    @FXML
    void enter(MouseEvent event) {
        lblCierre.setStyle("-fx-text-fill: red;");
    }

    @FXML
    void exited(MouseEvent event) {
        lblCierre.setStyle("-fx-text-fill: white;");
    }

    @FXML
    void juegoNuevo(javafx.event.ActionEvent event) {
        reiniciarJuego();
    }

    @FXML
    void volver(javafx.event.ActionEvent event) {

        final Node node = (Node) event.getSource();
        final Stage stage = (Stage) node.getScene().getWindow();
        stage.close();

        cargarPantallaPrincipal();
    }

    private void cargarPantallaPrincipal() {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("app.fxml"));
        try {
            Scene scene = new Scene(fxmlLoader.load(), 500, 400);
            Stage stage = new Stage();
            stage.setScene(scene);

            stage.centerOnScreen();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setResizable(false);

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void initialize() {
        botonesTablero = new Button[3][3];


        gridTablero.setHgap(10);
        gridTablero.setVgap(10);
        gridTablero.setAlignment(Pos.CENTER);

        crearBotonesTablero();
    }

    private void crearBotonesTablero() {
        for (int fila = 0; fila < 3; fila++) {
            for (int columna = 0; columna < 3; columna++) {
                Button boton = new Button();
                boton.setFont(Font.font("Arial", FontWeight.BOLD, 40));
                boton.setPrefSize(80, 80);
                boton.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-text-fill: white; -fx-border-color: rgba(255,255,255,0.8); -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);");
                final int f = fila;
                final int c = columna;
                boton.setOnAction(actionEvent -> {
                    if (boton.getText().isEmpty() && !tablero.juegoTerminado()) {
                        hacerMovimiento(f, c, boton);
                    }
                });
                boton.setOnMouseEntered(e -> {
                    if (boton.getText().isEmpty()) {
                        boton.setStyle("-fx-background-color: rgba(255,255,255,0.3); -fx-text-fill: white; -fx-border-color: rgba(255,255,255,1); -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);");
                    }
                });
                boton.setOnMouseExited(e -> {
                    if (boton.getText().isEmpty()) {
                        boton.setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-text-fill: white; -fx-border-color: rgba(255,255,255,0.8); -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);");
                    }
                });
                botonesTablero[fila][columna] = boton;
                gridTablero.add(boton, columna, fila);
            }
        }
    }

    private void hacerMovimiento(int fila, int columna, Button boton) {
        if (tablero.hacerMovimiento(fila, columna)) {

            boton.setText(tablero.getJugadorActual().getSimbolo());

            String simbolo = tablero.getJugadorActual().getSimbolo();
            if (simbolo.equals("X")) {
                boton.setStyle("-fx-background-color: rgba(255,107,107,0.3); -fx-text-fill: #ff6b6b; -fx-border-color: #ff6b6b; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(255,107,107,0.4), 5, 0, 0, 2); -fx-font-weight: bold;");
            } else {
                boton.setStyle("-fx-background-color: rgba(102,126,234,0.3); -fx-text-fill: #667eea; -fx-border-color: #667eea; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(102,126,234,0.4), 5, 0, 0, 2); -fx-font-weight: bold;");
            }
            String ganador = tablero.verificarGanador();
            if (ganador != null) {
                manejarVictoria(ganador);
                return;
            }
            if (tablero.esEmpate()) {
                manejarEmpate();
                return;
            }
            tablero.cambiarTurno();
            actualizarTurno();

            if (tablero.getJugadorActual().isComputadora()) {
                hacerMovimientoComputadora();
            }
        }
    }

    private void hacerMovimientoComputadora() {

        for (int fila = 0; fila < 3; fila++) {
            for (int columna = 0; columna < 3; columna++) {
                if (botonesTablero[fila][columna].getText().isEmpty()) {
                    hacerMovimiento(fila, columna, botonesTablero[fila][columna]);
                    return;
                }
            }
        }
    }

    private void manejarVictoria(String simboloGanador) {
        Jugador ganador = tablero.obtenerJugadorPorSimbolo(simboloGanador);
        ganador.incrementarVictoria();
        actualizarPuntajes();

        ResultadoDialog dialog = new ResultadoDialog();
        ResultadoDialog.Opcion opcion = dialog.mostrar("¡" + ganador.getNombre() + " ha ganado!");

        manejarOpcionDialogo(opcion);
        deshabilitarTablero();
    }

    private void manejarEmpate() {
        ResultadoDialog dialog = new ResultadoDialog();
        ResultadoDialog.Opcion opcion = dialog.mostrar("El juego ha terminado en empate.");

        manejarOpcionDialogo(opcion);
        deshabilitarTablero();
    }

    private void manejarOpcionDialogo(ResultadoDialog.Opcion opcion) {
        switch (opcion) {
            case CONTINUAR:
                reiniciarJuego();
                break;
            case MENU:
                cargarPantallaPrincipal();
                break;
            case SALIR:
                Platform.exit();
                break;
        }
    }
    private void deshabilitarTablero() {
        for (int fila = 0; fila < 3; fila++) {
            for (int columna = 0; columna < 3; columna++) {
                botonesTablero[fila][columna].setDisable(true);
            }
        }
    }

    private void habilitarTablero() {
        for (int fila = 0; fila < 3; fila++) {
            for (int columna = 0; columna < 3; columna++) {
                botonesTablero[fila][columna].setDisable(false);
            }
        }
    }

    private void actualizarTurno() {
        Jugador jugadorActual = tablero.getJugadorActual();
        lblturno.setText("Turno: " + jugadorActual.getNombre());

        try {
            if (jugadorActual == jugador1) {
                imgJugador1.setImage(new Image(getClass().getResourceAsStream("/images/JugadorAuxillar.png")));
                imgJugador2.setImage(new Image(getClass().getResourceAsStream("/images/JugadorCirculo.png")));
            } else {
                imgJugador1.setImage(new Image(getClass().getResourceAsStream("/images/JugadorEquis.png")));
                imgJugador2.setImage(new Image(getClass().getResourceAsStream("/images/JugadorAuxillar.png")));
            }
        } catch (Exception e) {
            System.out.println("Error al cargar imágenes: " + e.getMessage());
        }
    }

    @FXML
    private void guardarPartida() {
        try {
            JSONObject json = new JSONObject();
            json.put("fecha", java.time.LocalDate.now().toString());
            json.put("hora", java.time.LocalTime.now().toString());
            json.put("jugador1", jugador1.getNombre());
            json.put("jugador2", jugador2.getNombre());
            json.put("puntaje1", jugador1.getVictorias());
            json.put("puntaje2", jugador2.getVictorias());
            json.put("tablero", tablero.getTablero());

            // Guardar el JSON en un archivo (ejemplo)
            java.nio.file.Files.write(
                    java.nio.file.Paths.get("partidas/partida.json"),
                    json.toString(4).getBytes()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cargarEstadoPartida(PartidaGuardada partida) {
        this.jugador1 = partida.getJugador1();
        this.jugador2 = partida.getJugador2();
        this.tablero = new Tablero(jugador1, jugador2);
        this.partidaCargada = true;
        this.partidaGuardada = true; // ya está almacenado
        // Restaura el tablero y el turno
        String[][] estado = partida.getTablero();
        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 3; col++) {
                if (!estado[fila][col].isEmpty()) {
                    botonesTablero[fila][col].setText(estado[fila][col]);
                }
            }
        }
        actualizarPuntajes();
        configurarImagenesIniciales();
        actualizarTurno();
    }

    private void actualizarPuntajes() {
        lblpuntajejugadoruno.setText(String.valueOf(jugador1.getWins()));
        lblpuntajejugadordos.setText(String.valueOf(jugador2.getWins()));
    }

    private void reiniciarJuego() {
        for (int fila = 0; fila < 3; fila++) {
            for (int columna = 0; columna < 3; columna++) {
                botonesTablero[fila][columna].setText("");
                botonesTablero[fila][columna].setStyle("-fx-background-color: rgba(255,255,255,0.15); -fx-text-fill: white; -fx-border-color: rgba(255,255,255,0.8); -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 3, 0, 0, 1);");
                botonesTablero[fila][columna].setDisable(false); // <- Asegúrate de habilitar el botón
            }
        }
        tablero.reiniciarJuego();
        habilitarTablero(); // <- Esto también habilita todos los botones
        actualizarTurno();
    }

    void inicio(Jugador jugador1, Jugador jugador2) {
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
        this.tablero = new Tablero(jugador1, jugador2);

        lblnombrejugadoruno.setText(jugador1.getNombre());
        lblnombrejugadordos.setText(jugador2.getNombre());

        actualizarPuntajes();
        configurarImagenesIniciales();
        actualizarTurno();
    }

    private void configurarImagenesIniciales() {
        try {
            if (jugador1.getSimbolo().equals("X")) {
                imgJugador1.setImage(new Image(getClass().getResourceAsStream("/images/JugadorEquis.png")));
                imgJugador2.setImage(new Image(getClass().getResourceAsStream("/images/JugadorCirculo.png")));
            } else {
                imgJugador1.setImage(new Image(getClass().getResourceAsStream("/images/JugadorCirculo.png")));
                imgJugador2.setImage(new Image(getClass().getResourceAsStream("/images/JugadorEquis.png")));
            }
        } catch (Exception e) {
            System.out.println("Error al cargar imágenes iniciales: " + e.getMessage());
        }
    }
}