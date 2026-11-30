package es.decroly.biblioteca.dto.Categoria;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

/**
 * DTO (Data Transfer Object) para la creación y modificación de categorías.
 * Contiene los datos necesarios para crear o actualizar una categoría en el sistema.
 */
//-----ANOTACIONES LOMBOK----
//@Getter //OBTENER DATOS
//@Setter //MODIFICAR DATOS
//@NoArgsConstructor //CONSTRUCTOR SIN PARÁMETROS
//@AllArgsConstructor//CONSTRUCTOR CON PARÁMETROS
@Schema(description = "Datos para crear o modificar una categoría")
public record CategoriaPeticionDto(
     Long id,
    /** Nombre de la categoría */
//    @Schema(description = "Nombre de la categoría (obligatorio, máximo 50 caracteres, no se puede repetir)",
//            example = "Teatro")
     String nombre,
    /** Descripción de la categoría */
//    @Schema(description = "Descripción de la categoría", example = "Categoría de obras de teatro")
     String descripcion

//        Long id,
//        String nombre,
//        String descripcion

//    @NotBlank(message = "El nombre es obligatorio")
//    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
//    @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
//            message = "El nombre solo puede contener letras, espacios, apóstrofes y guiones")
//    String nombre,
//
//    @NotBlank(message = "El apellido es obligatorio")
//    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
//    @Pattern(regexp = "^[\\p{L}\\p{M}][\\p{L}\\p{M} '-]*$",
//            message = "El apellido solo puede contener letras, espacios, apóstrofes y guiones")
//    String apellido,
//
//    @NotBlank(message = "El email es obligatorio")
//    @Email(message = "El email no tiene un formato válido")
//    @Size(max = 150, message = "El email no puede superar los 150 caracteres")
//    String email,
//
//    @NotBlank(message = "La URL de la imagen es obligatoria")
//    @URL(protocol = "https", message = "La imagen debe ser una URL válida que utilice HTTPS")
//    @Size(max = 500, message = "La URL de la imagen no puede superar los 500 caracteres")
//    String imagen
){}
