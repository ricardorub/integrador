# Definición de Pruebas de Software (Software Testing)

Este documento contiene la conceptualización y definición de pruebas de software, cumpliendo con los objetivos del curso integrador (Avance del 60% demostrando el uso de pruebas de software).

---

## 1. Conceptos de Testing en el Desarrollo de Software

El **Testing de Software** es el proceso de evaluar y verificar que un producto o aplicación de software hace lo que se supone que debe hacer. Los beneficios del testing incluyen la prevención de errores, la reducción de los costos de desarrollo y la mejora del rendimiento y la calidad.

### Tipos de Pruebas
1. **Pruebas Unitarias (Unit Testing):**
   * **Definición:** Validan de forma aislada que un módulo individual de código (generalmente una función o método) funciona correctamente.
   * **Herramientas en Java:** JUnit 5, Mockito (para simular/maquetar dependencias externas como bases de datos).
   * **Aislamiento:** Se debe usar "mocks" para aislar la lógica del componente bajo prueba de sus dependencias externas.

2. **Pruebas de Integración (Integration Testing):**
   * **Definición:** Verifican que dos o más módulos o servicios interactúan correctamente entre sí (por ejemplo, el backend con la base de datos o APIs externas).
   * **Herramientas en Java:** Spring Boot Test (usando `@SpringBootTest` con bases de datos en memoria como H2, o bases de datos de prueba).

3. **Pruebas de Aceptación (UAT):**
   * **Definición:** Pruebas de caja negra realizadas desde la perspectiva del usuario final para garantizar que el sistema cumple con los requisitos del negocio.

---

## 2. Implementación de Pruebas en este Proyecto

Para el avance del **60%**, se ha integrado un conjunto de pruebas automatizadas demostrando el uso práctico de pruebas unitarias sobre los servicios principales del sistema.

### Caso de Estudio: Pruebas en `UsuarioService`
Hemos implementado pruebas unitarias para validar las funcionalidades clave del registro de usuarios en el sistema utilizando **JUnit 5** y **Mockito**:
- **Clase de Prueba:** [UsuarioServiceTest](file:///c:/Users/Lenovo/Desktop/RICHI2026/CICLO%20MARZO/Integrador/integrador/src/test/java/com/example/peloteros/service/UsuarioServiceTest.java)
- **Casos de prueba validados:**
  1. El registro exitoso de un usuario nuevo, verificando que la contraseña se encripte correctamente mediante `PasswordEncoder` y que se asigne el rol por defecto (`ROLE_USER`).
  2. La obtención de un usuario por su correo electrónico.
  3. Comportamientos alternativos (ej. buscar un usuario inexistente).

---

## 3. Cómo Ejecutar las Pruebas

Para ejecutar las pruebas unitarias y verificar el estado del proyecto, ejecute el siguiente comando en su terminal:

```bash
```
./mvnw test
