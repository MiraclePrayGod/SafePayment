# ESTRUCTURA DE MODULOS - SafePayment

## MODULOS PROPUESTOS

### 1. `core` - Utilidades y Modelos
**Contenido:**
- Modelos de datos (Usuario, Transaccion)
- Utilidades (CurrentUserHolder, SaldoInsuficienteException)
- Constantes compartidas

**Dependencias:** Ninguna (solo Kotlin stdlib)

---

### 2. `data` - Capa de Datos
**Contenido:**
- FirebaseRepository
- Acceso a Firestore
- Operaciones de base de datos

**Dependencias:**
- `:core` (modelos)
- Firebase Firestore
- Coroutines

---

### 3. `nfc` - Comunicacion NFC
**Contenido:**
- CardEmulationService (HCE)
- Logica NFC compartida
- Constantes NFC

**Dependencias:**
- `:core` (CurrentUserHolder)
- Android NFC APIs

---

### 4. `app` - Modulo Principal
**Contenido:**
- Activities (UI)
- Adapters
- Layouts XML
- Recursos
- AndroidManifest
- Main application

**Dependencias:**
- `:core`
- `:data`
- `:nfc`
- Android Views
- Firebase Auth

---

## ESTRUCTURA DE DIRECTORIOS

```
SafePayment/
├── core/
│   ├── build.gradle.kts
│   └── src/main/java/com/example/safepayment/
│       ├── data/models/
│       │   ├── Usuario.kt
│       │   └── Transaccion.kt
│       └── util/
│           ├── CurrentUserHolder.kt
│           └── SaldoInsuficienteException.kt
│
├── data/
│   ├── build.gradle.kts
│   └── src/main/java/com/example/safepayment/data/
│       └── FirebaseRepository.kt
│
├── nfc/
│   ├── build.gradle.kts
│   └── src/main/java/com/example/safepayment/nfc/
│       └── CardEmulationService.kt
│
└── app/
    ├── build.gradle.kts
    ├── src/main/
    │   ├── AndroidManifest.xml
    │   ├── java/com/example/safepayment/ui/
    │   └── res/
    └── google-services.json
```

---

## VENTAJAS

1. **Separacion de responsabilidades:** Cada modulo tiene un proposito claro
2. **Reutilizacion:** `core` y `data` pueden usarse en otros proyectos
3. **Testing:** Mas facil testear cada modulo independientemente
4. **Mantenimiento:** Codigo mas organizado y facil de mantener
5. **Compilacion:** Compilacion incremental mas rapida

---

## PASOS PARA IMPLEMENTAR

1. Crear estructura de directorios
2. Crear build.gradle.kts para cada modulo
3. Mover codigo a los modulos correspondientes
4. Actualizar settings.gradle.kts
5. Actualizar dependencias en app/build.gradle.kts
6. Sincronizar y compilar

