package com.sala.computacion.model;

public enum Bloque {
    BLOQUE_1("Bloque 1", "08:05", "08:50", 1),
    BLOQUE_2("Bloque 2", "08:50", "09:35", 2),
    BLOQUE_3("Bloque 3", "09:55", "10:40", 3),
    BLOQUE_4("Bloque 4", "10:40", "11:25", 4),
    BLOQUE_5("Bloque 5", "11:40", "12:25", 5),
    BLOQUE_6("Bloque 6", "12:25", "13:10", 6),
    BLOQUE_7("Bloque 7", "14:10", "14:50", 7),
    BLOQUE_8("Bloque 8", "14:50", "15:35", 8);

    private final String nombre;
    private final String horaInicio;
    private final String horaFin;
    private final int numero;

    Bloque(String nombre, String horaInicio, String horaFin, int numero) {
        this.nombre = nombre;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.numero = numero;
    }

    public String getNombre() { return nombre; }
    public String getHoraInicio() { return horaInicio; }
    public String getHoraFin() { return horaFin; }
    public int getNumero() { return numero; }

    public String getDescripcion() {
        return nombre + " (" + horaInicio + " - " + horaFin + ")";
    }
}
