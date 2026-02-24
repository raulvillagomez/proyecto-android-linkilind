package com.example.proyectolinkelind.model;

public class Solicitud {
    private String idDocumento; // El ID de la invitación en Firestore
    private Usuario remitente;  // Los datos de la persona que te la envió

    public Solicitud(String idDocumento, Usuario remitente) {
        this.idDocumento = idDocumento;
        this.remitente = remitente;
    }

    public String getIdDocumento() { return idDocumento; }
    public Usuario getRemitente() { return remitente; }
}