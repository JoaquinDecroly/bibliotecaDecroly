package es.decroly.biblioteca.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
@Getter //OBTENER DATOS
@Setter //MODIFICAR DATOS
@NoArgsConstructor //CONSTRUCTOR SIN PARÁMETROS
@AllArgsConstructor//CONSTRUCTOR CON PARÁMETROS
public class Peticion {

    Long id;
    Libro libro;
    String nombreSocio;
    LocalDate fechaPrestamo;
    LocalDate fechaDevolucionPrevista;
    LocalDate fechaDevolucion;
}
