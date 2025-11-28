# CODIGO FUENTE - SaldoInsuficienteException.kt

## Importacion de modulos necesarios

```kotlin
// No requiere importaciones especiales, solo extiende Exception
```

## Clase de excepcion personalizada

```kotlin
class SaldoInsuficienteException : Exception("Saldo insuficiente")
```

Esta excepcion se lanza cuando un usuario intenta realizar una transaccion pero no tiene suficiente saldo para completarla. Se usa en las funciones procesarPago() y procesarCobro() para indicar que la transaccion debe ser rechazada por falta de fondos.

