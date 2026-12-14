# 🏷️ anotations

Anotaciones personalizadas de validación para la API. Se usan con **Jakarta Validation** para validar campos y objetos de forma declarativa.

| Anotación | Tipo de validación | Target |
|---|---|---|
| `@AnioActual` | Valida que un año no sea superior al año actual | Campo, parámetro, componente de record |
| `@FechaDevolucionPrevista` | Valida que la fecha de devolución prevista coincide con la fecha de préstamo + días de préstamo | Tipo (clase/record) |

## 📅 @AnioActual

Valida que un año (`Integer`) no sea superior al año actual. Si el valor es `null`, la validación pasa.

```java
@AnioActual
private Integer anioPublicacion;
```

| Propiedad | Valor por defecto |
|---|---|
| `message` | "El año no puede ser superior al año actual" |

**Implementación:** `AnioActualValidator` comprueba `anio <= LocalDate.now().getYear()`.

## 📆 @FechaDevolucionPrevista

Valida que la fecha de devolución prevista de una petición sea correcta: debe ser igual a la fecha de préstamo más los días de préstamo configurados en `application.properties`.

```java
@FechaDevolucionPrevista
public record PeticionDto(
    LocalDate fechaPrestamo,
    LocalDate fechaDevolucionPrevista,
    // ...
) { }
```

| Propiedad | Valor por defecto |
|---|---|
| `message` | "Fecha de devolución prevista incorrecta" |

**Implementación:** `FechaDevolucionPrevistaValidator`:
- Lee `biblioteca.dias-prestamo` de `application.properties` con `@Value`.
- Calcula `fechaEsperada = fechaPrestamo + diasPrestamo`.
- Valida que `fechaDevolucionPrevista == fechaEsperada`.
- Si algún campo es `null`, la validación pasa.

## 🏷️ Anotaciones Jakarta Validation usadas

```java
// @Documented         -> La anotación aparece en el Javadoc
// @Constraint         -> Marca la anotación como una restricción de validación
// @Target             -> Dónde se puede aplicar (FIELD, PARAMETER, TYPE, etc.)
// @Retention          -> Cuándo está disponible (RUNTIME para)
// @ConstraintValidator-> Clase que implementa la lógica de validación
```

📄 Documentación completa en el [README principal](../../../../../../../README.md)

