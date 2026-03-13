package model;

import java.io.Serializable;

public class PartidaGuardada implements Serializable {
    private Jugador jugador1;
    private Jugador jugador2;
    private String[][] tablero;
    private int movimientos;
    private String simboloTurno;

    public PartidaGuardada(Jugador jugador1, Jugador jugador2, String[][] tablero, int movimientos, String simboloTurno) {
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
        this.tablero = tablero;
        this.movimientos = movimientos;
        this.simboloTurno = simboloTurno;
    }

    public Jugador getJugador1() { return jugador1; }
    public Jugador getJugador2() { return jugador2; }
    public String[][] getTablero() { return tablero; }
    public int getMovimientos() { return movimientos; }
    public String getSimboloTurno() { return simboloTurno; }
}