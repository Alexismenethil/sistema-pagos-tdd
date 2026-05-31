# Sistema de Pagos con TDD

Proyecto académico desarrollado para el Laboratorio N.° 06 del curso IS-489: Pruebas y Aseguramiento de Calidad de Software.

## Caso implementado

Sistema de procesamiento de pagos desarrollado aplicando el ciclo TDD:

- Rojo: creación de pruebas que inicialmente fallan.
- Verde: implementación mínima para aprobar las pruebas.
- Refactorización: mejora del código conservando el comportamiento validado.

## Funcionalidades evaluadas

- Cálculo del total aplicando un impuesto simulado de 18 %.
- Validación de monto mínimo de pago.
- Validación de límite diario de operaciones.
- Procesamiento de reembolsos.
- Simulación de dependencia externa mediante Mockito.
- Reporte de cobertura generado con JaCoCo.

## Tecnologías utilizadas

- Java 17
- Maven
- JUnit 5
- Mockito
- JaCoCo
- Git y GitHub

## Ejecutar las pruebas

    mvn clean test

## Abrir el reporte de cobertura en macOS

    open target/site/jacoco/index.html
