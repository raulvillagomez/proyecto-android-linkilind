package com.example.proyectolinkelind.model;

public class Mensaje {
    private String emisorId;
    private String receptorId;
    private String mensaje;
    private long timestamp;

    public Mensaje() {} // Necesario para Firebase

    public Mensaje(String emisorId, String receptorId, String mensaje, long timestamp) {
        this.emisorId = emisorId;
        this.receptorId = receptorId;
        this.mensaje = mensaje;
        this.timestamp = timestamp;
    }

    public String getEmisorId() { return emisorId; }
    public String getReceptorId() { return receptorId; }
    public String getMensaje() { return mensaje; }
    public long getTimestamp() { return timestamp; }
}