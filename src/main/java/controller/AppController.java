package controller;

import model.PartidaGuardada;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import application.App;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import model.Jugador;

public class AppController {

    @FXML
    private Label welcomeText;

    @FXML
    private TextField txtJugador1;

    @FXML
    private TextField txtJugador2;

    @FXML
    private Label lblJugador2;

    @FXML
    private RadioButton rbHumano;

    @FXML
    private RadioButton rbComputadora;

    private ToggleGroup grupoModoJuego;

    @FXML
    private ImageView imgCirculo;

    @FXML
    private ImageView imgEquis;

    @FXML
    private Label lblSimboloSeleccionado;

    @FXML
    private Button btnIniciar;

    @FXML
    private Label lblCierre;

    private String simboloSeleccionado = "O";

    public void click(MouseEvent mouseEvent) {
        Platform.exit();
        System.exit(0);
    }

    private void preguntarCargarPartida() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cargar partida");
        alert.setHeaderText(null);
        alert.setContentText("¿Deseas cargar una partida almacenada?");
        ButtonType btnSi = new ButtonType("Sí", ButtonBar.ButtonData.YES);
        ButtonType btnNo = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(btnSi, btnNo);

        if (alert.showAndWait().orElse(btnNo) == btnSi) {
            mostrarDialogoPartidas();
        }
    }

    private void mostrarDialogoPartidas() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Partidas almacenadas");
        ListView<String> lista = new ListView<>();
        // Aquí deberías cargar los nombres de las partidas guardadas
        lista.getItems().addAll("Partida 1", "Partida 2"); // Ejemplo

        dialog.getDialogPane().setContent(lista);
        ButtonType btnCargar = new ButtonType("Cargar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnCargar, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnCargar) {
                return lista.getSelectionModel().getSelectedItem();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nombrePartida -> {
            if (nombrePartida != null) {
                // Aquí cargas la partida seleccionada
                cargarPartida(nombrePartida);
            }
        });
    }

    public void enter(MouseEvent mouseEvent) {
        lblCierre.setStyle("-fx-text-fill: red;");
    }

    public void exited(MouseEvent mouseEvent) {
        lblCierre.setStyle("-fx-text-fill: white;");
    }

    @FXML
    void cambiarModoJuego(ActionEvent event) {

        if (rbComputadora.isSelected()) {
            txtJugador2.setVisible(false);
            lblJugador2.setVisible(false);
            txtJugador2.setText("Computadora");

        } else {
            txtJugador2.setVisible(true);
            lblJugador2.setVisible(true);
            txtJugador2.setText("Jugador 2");
        }
    }

    @FXML
    void seleccionarCirculo(MouseEvent event) {
        simboloSeleccionado = "O";
        lblSimboloSeleccionado.setText("Símbolo: O");
        imgCirculo.setStyle("-fx-effect: dropshadow(gaussian, #ffd700, 10, 0, 0, 0);");
        imgEquis.setStyle("");
    }

    @FXML
    void seleccionarEquis(MouseEvent event) {
        simboloSeleccionado = "X";
        lblSimboloSeleccionado.setText("Símbolo: X");
        imgEquis.setStyle("-fx-effect: dropshadow(gaussian, #ffd700, 10, 0, 0, 0);");
        imgCirculo.setStyle("");
    }

    public void iniciar(ActionEvent actionEvent) {
        String nombreJugador1 = txtJugador1.getText().trim();
        String nombreJugador2 = txtJugador2.getText().trim();

        if (nombreJugador1.isEmpty() || nombreJugador2.isEmpty()) {
            mostrarAlerta("Error", "Por favor ingresa los nombres de ambos jugadores.");
            return;
        }

        Jugador jugador1 = new Jugador(nombreJugador1, 0, simboloSeleccionado, false);
        String simboloJugador2 = simboloSeleccionado.equals("X") ? "O" : "X";

        boolean esComputadora = rbComputadora.isSelected();
        Jugador jugador2 = new Jugador(nombreJugador2, 0, simboloJugador2, esComputadora);

        final Node node = (Node) actionEvent.getSource();
        final Stage stage = (Stage) node.getScene().getWindow();
        stage.close();
        cargarPantallaTablero(jugador1, jugador2);
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void cargarPartida(String nombrePartida) {
        PartidaGuardada partida = cargarDesdeArchivo(nombrePartida);

        if (partida == null) {
            mostrarAlerta("Error", "No se pudo cargar la partida seleccionada.");
            return;
        }

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("tablero.fxml"));
        try {
            Scene scene = new Scene(fxmlLoader.load(), 500, 600);
            Stage stage = new Stage();
            stage.setScene(scene);

            stage.centerOnScreen();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setResizable(false);

            controller.tabController tbc = fxmlLoader.getController();
            tbc.cargarEstadoPartida(partida);

            // Cierra la ventana actual
            Stage actual = (Stage) btnIniciar.getScene().getWindow();
            actual.close();

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "Ocurrió un error al cargar la pantalla del tablero.");
        }
    }

    private PartidaGuardada cargarDesdeArchivo(String nombrePartida) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("partidas/" + nombrePartida + ".dat"))) {
            return (PartidaGuardada) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void cargarPantallaTablero(Jugador jugador1, Jugador jugador2) {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("tablero.fxml"));

        try {
            Scene scene = new Scene(fxmlLoader.load(), 500, 600);
            Stage stage = new Stage();
            stage.setScene(scene);

            stage.centerOnScreen();
            stage.initStyle(StageStyle.UNDECORATED);
            stage.setResizable(false);
            controller.tabController tbc = fxmlLoader.getController();
            tbc.inicio(jugador1, jugador2);

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void initialize() {
        grupoModoJuego = new ToggleGroup();
        rbHumano.setToggleGroup(grupoModoJuego);
        rbComputadora.setToggleGroup(grupoModoJuego);
        configurarCamposTexto();
        seleccionarCirculo(null);
        preguntarCargarPartida();
    }

    private void configurarCamposTexto() {
        txtJugador1.focusedProperty().addListener((observableValue, aBoolean, t1) -> {
            if (t1 && txtJugador1.getText().equals("Jugador 1")) {
                txtJugador1.setText("");
            }
        });

        txtJugador2.focusedProperty().addListener((observableValue, aBoolean, t1) -> {
            if (t1 && txtJugador2.getText().equals("Jugador 2")) {
                txtJugador2.setText("");
            }
        });

        txtJugador1.focusedProperty().addListener((observableValue, aBoolean, t1) -> {
            if (!t1 && txtJugador1.getText().isEmpty()) {
                txtJugador1.setText("Jugador 1");
            }
        });

        txtJugador2.focusedProperty().addListener((observableValue, aBoolean, t1) -> {
            if (!t1 && txtJugador2.getText().isEmpty()) {
                txtJugador2.setText("Jugador 2");
            }
        });
    }
}