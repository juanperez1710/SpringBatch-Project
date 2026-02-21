package com.semana2.springbatchrfc;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class RfcProcessor implements ItemProcessor<Personaje, Personaje>{

    @Override
    public Personaje process(Personaje personaje) {
        String nombre= personaje.getNombre().toUpperCase();
        String apellido= personaje.getApellido().toUpperCase();
        String lugar=personaje.getLugarNacimiento().toUpperCase();
        String[] fechaParts=personaje.getFechaNacimiento().split("-");

        StringBuilder rfc= new StringBuilder();
        String rfcNombre = (nombre.length() >= 2) ? nombre.substring(0, 2) : nombre + "X";

        rfc.append(rfcNombre);
        rfc.append(apellido.charAt(0));
        rfc.append(lugar.charAt(0));
        rfc.append(fechaParts[0].substring(2));
        rfc.append(fechaParts[1]);
        rfc.append(fechaParts[2]);
        rfc.append(generateAleatorios(3));

        personaje.setRfc(rfc.toString());
        return personaje;
    }
    private String generateAleatorios(int lenght){
        String chars= "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random= new Random();
        StringBuilder sb=new StringBuilder();
        for (int i=0; i < lenght; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();

    }
}
