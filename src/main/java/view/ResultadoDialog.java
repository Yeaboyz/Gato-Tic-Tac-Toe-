package view;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ResultadoDialog {
    public enum Opcion { CONTINUAR, MENU, SALIR }
    private Opcion opcionSeleccionada = Opcion.CONTINUAR;

    public Opcion mostrar(String mensaje) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Resultado");

        Label label = new Label(mensaje);
        Button btnContinuar = new Button("Continuar");
        Button btnMenu = new Button("Menú Principal");
        Button btnSalir = new Button("Salir");

        btnContinuar.setOnAction(e -> {
            opcionSeleccionada = Opcion.CONTINUAR;
            dialog.close();
        });
        btnMenu.setOnAction(e -> {
            opcionSeleccionada = Opcion.MENU;
            dialog.close();
        });
        btnSalir.setOnAction(e -> {
            opcionSeleccionada = Opcion.SALIR;
            dialog.close();
        });

        VBox vbox = new VBox(15, label, btnContinuar, btnMenu, btnSalir);
        vbox.setAlignment(Pos.CENTER);
        dialog.setScene(new Scene(vbox, 320, 180));
        dialog.showAndWait();

        return opcionSeleccionada;
    }
}
