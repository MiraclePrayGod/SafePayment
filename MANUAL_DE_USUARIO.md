<style>
@page {
    @bottom-right {
        content: "Página " counter(page);
    }
}
@media print {
    body {
        counter-reset: page;
    }
    .page-number {
        position: fixed;
        bottom: 20px;
        right: 20px;
        font-size: 10pt;
        color: #666;
    }
}
</style>

## Índice
1. [Introducción](#introducción)
2. [Requisitos del Sistema](#requisitos-del-sistema)
3. [Primeros Pasos](#primeros-pasos)
   - [Descarga del APK desde GitHub](#descarga-del-apk-desde-github)
   - [Instalación del APK](#instalación-del-apk)
   - [Primera Apertura](#primera-apertura)
   - [Activación de NFC](#activación-de-nfc)
4. [Pantalla de Bienvenida](#pantalla-de-bienvenida)
5. [Registro de Usuario](#registro-de-usuario)
6. [Inicio de Sesión](#inicio-de-sesión)
7. [Pantalla Principal (Home)](#pantalla-principal-home)
8. [Funcionalidad de Cobrar](#funcionalidad-de-cobrar)
9. [Funcionalidad de Pagar](#funcionalidad-de-pagar)
10. [Modo Autocobro](#modo-autocobro)
11. [Mis Datos](#mis-datos)
12. [Historial de Transacciones](#historial-de-transacciones)
13. [Cerrar Sesión](#cerrar-sesión)
14. [Solución de Problemas](#solución-de-problemas)


## Introducción

SafePayment es una aplicación móvil que permite realizar pagos y cobros de forma segura utilizando tecnología NFC (Near Field Communication). La aplicación está diseñada para facilitar transacciones rápidas entre usuarios mediante el simple acercamiento de sus dispositivos móviles.

### Características Principales
- Pagos y cobros mediante NFC
- Gestión de saldo en tiempo real
- Historial completo de transacciones
- Modo autocobro para múltiples usuarios
- Interfaz intuitiva y moderna

## Requisitos del Sistema

### Requisitos Técnicos
- **Dispositivo Android** con soporte NFC
- **NFC habilitado** en la configuración del dispositivo
- **Conexión a Internet** para sincronizar transacciones
- **Android** versión compatible con la aplicación

## Primeros Pasos

### Descarga del APK desde GitHub

La aplicación SafePayment está disponible para descarga directa desde el repositorio de GitHub.


#### Paso 1: Acceder al enlace de descarga

1. Abre tu navegador web en tu dispositivo Android
2. Accede al siguiente enlace: **https://github.com/MiraclePrayGod/SafePayment/blob/main/app-release.apk**
3. En la página de GitHub, verás el archivo `app-release.apk`

<div align="center">
<img src="app/imagenes/DescargarAPK/pagina-github-apk.jpeg" alt="Página de GitHub con el archivo app-release.apk" width="50%" style="max-width: 350px;">
</div>

*Página de GitHub mostrando el archivo app-release.apk disponible para descarga*

#### Paso 2: Descargar el APK

1. En la página de GitHub, presiona el botón **"Download"** o **"Descargar"** (según el idioma de tu navegador)
   - Puedes acceder a esta opción desde el menú de tres puntos (⋮) en la página del archivo
   - Selecciona la opción **"Download"** del menú desplegable

<div align="center">
<img src="app/imagenes/DescargarAPK/pagina-github-apk.jpeg" alt="Menú de descarga en GitHub" width="50%" style="max-width: 350px;">
</div>

*Página de GitHub mostrando el menú con la opción "Download" para descargar el APK*

2. Aparecerá un diálogo de confirmación preguntando si deseas descargar el archivo
3. Presiona **"Descargar de todos modos"** o **"Download anyway"** para confirmar
4. El archivo APK comenzará a descargarse

<div align="center">
<img src="app/imagenes/DescargarAPK/dialogo-confirmar-descarga.jpeg" alt="Diálogo de confirmación de descarga" width="50%" style="max-width: 300px;">
</div>

*Diálogo de confirmación preguntando si deseas descargar "app-release.apk" (11.45 MB)*

5. Espera a que la descarga se complete
6. Verás una notificación en tu dispositivo indicando que la descarga se completó

<div align="center">
<img src="app/imagenes/DescargarAPK/notificacion-descarga-completa.jpeg" alt="Notificación de descarga completada" width="50%" style="max-width: 300px;">
</div>

*Notificación de Android mostrando "Archivo descargado" con el botón "Abrir"*

### Instalación del APK

#### Paso 1: Habilitar instalación desde fuentes desconocidas

Antes de instalar el APK, necesitas permitir que tu dispositivo instale aplicaciones desde fuentes desconocidas (fuera de Google Play Store).

**Método 1: Desde la configuración del sistema**
1. Abre **Configuración** en tu dispositivo Android
2. Busca y selecciona **"Seguridad"** o **"Privacidad"** (puede variar según la versión de Android)
3. Busca la opción **"Instalar aplicaciones desconocidas"** o **"Fuentes desconocidas"**
4. Selecciona el navegador que usaste para descargar (Chrome, Firefox, etc.)
5. Activa el interruptor **"Otorgar permiso"** para permitir la instalación desde esa fuente

<div align="center">
<img src="app/imagenes/DescargarAPK/b.jpeg" alt="Configuración de instalar aplicaciones desconocidas" width="50%" style="max-width: 300px;">
</div>

*Pantalla de configuración "Instalar aplic. desconocidas" mostrando Chrome con el interruptor "Otorgar permiso" activado*

**Método 2: Desde la notificación de descarga**
1. Cuando termine la descarga, toca la notificación de descarga o presiona el botón **"Abrir"** en la notificación
2. Si aparece un mensaje de Chrome indicando que no tiene permitido instalar apps desconocidas, presiona **"Configuración"**

<div align="center">
<img src="app/imagenes/DescargarAPK/dialogo-chrome-permisos-instalacion.jpeg" alt="Diálogo de Chrome sobre permisos de instalación" width="50%" style="max-width: 300px;">
</div>

*Diálogo de Chrome indicando que necesita permisos para instalar aplicaciones desconocidas*

3. Se abrirá la configuración de Android. Busca la opción **"Otorgar permiso"** para Chrome
4. Activa el interruptor para permitir que Chrome instale aplicaciones

<div align="center">
<img src="app/imagenes/DescargarAPK/configuracion-instalar-aplicaciones-desconocidas.jpeg" alt="Configuración de instalar aplicaciones desconocidas" width="50%" style="max-width: 300px;">
</div>

*Pantalla de configuración "Instalar aplic. desconocidas" con el interruptor de Chrome activado*

5. Regresa a la aplicación y continúa con la instalación

#### Paso 2: Iniciar la instalación

1. Abre el **administrador de archivos** de tu dispositivo
2. Navega a la carpeta **"Descargas"** o **"Downloads"**
3. Busca el archivo **"app-release.apk"**
4. Presiona sobre el archivo para iniciar la instalación

> **IMAGEN REQUERIDA**: Captura de pantalla del administrador de archivos mostrando el archivo app-release.apk

**Alternativa: Desde la notificación**
1. Cuando termine la descarga, toca la notificación
2. Se abrirá automáticamente el instalador

> **IMAGEN REQUERIDA**: Captura de pantalla tocando la notificación de descarga

#### Paso 3: Confirmar la instalación

1. Después de tocar el archivo APK o la notificación, aparecerá un diálogo preguntando si deseas instalar la aplicación
2. Revisa el nombre de la aplicación: **"SafePayment"**
3. Presiona el botón **"Instalar"** para continuar

<div align="center">
<img src="app/imagenes/DescargarAPK/dialogo-confirmar-instalacion-safepayment.jpeg" alt="Diálogo de confirmación de instalación" width="50%" style="max-width: 300px;">
</div>

*Diálogo preguntando "¿Deseas instalar esta app?" con el icono y nombre de SafePayment*

#### Paso 4: Completar la instalación

1. Espera a que se complete el proceso de instalación (puede tomar unos segundos)
2. Cuando termine, aparecerá una notificación indicando que la aplicación se instaló correctamente
3. La notificación mostrará: **"Se instaló la app."** con el nombre SafePayment
4. Tienes dos opciones:
   - Presiona **"Abrir"** para iniciar la aplicación inmediatamente
   - Presiona **"Listo"** si prefieres abrirla después desde el menú de aplicaciones

<div align="center">
<img src="app/imagenes/DescargarAPK/notificacion-app-instalada.jpeg" alt="Notificación de aplicación instalada" width="50%" style="max-width: 300px;">
</div>

*Notificación de Android mostrando "Se instaló la app." con botones "Listo" y "Abrir"*

### Primera Apertura

Después de completar la instalación, puedes abrir la aplicación de dos formas:

**Opción 1: Desde la notificación de instalación (Recomendado)**
1. En la notificación que aparece después de la instalación, presiona el botón **"Abrir"**
2. La aplicación se abrirá inmediatamente

**Opción 2: Desde el menú de aplicaciones**
1. Si presionaste **"Listo"** en la notificación, busca el icono de **SafePayment** en el menú de aplicaciones de tu dispositivo
2. Presiona el icono para abrir la aplicación

**Nota importante:** Al abrir la aplicación por primera vez, si el NFC no está activado en tu dispositivo, aparecerá automáticamente un diálogo pidiéndote que lo actives. Continúa con la siguiente sección para completar la configuración de NFC.

### Activación de NFC

**Importante:** Este paso ocurre automáticamente cuando abres la aplicación por primera vez, siempre que el NFC no esté activado en tu dispositivo.

Al abrir la aplicación por primera vez, si el NFC no está activado, aparecerá un diálogo informativo:

<div align="center">
<img src="app/imagenes/Bloque2/dialogo-activar-nfc.jpeg" alt="Diálogo Activar NFC" width="50%" style="max-width: 300px;">
</div>

*Diálogo "Activar NFC" que aparece automáticamente al iniciar la app por primera vez*

**Pasos para activar NFC:**
1. Cuando aparezca el diálogo, presiona el botón **"Activar NFC"** (botón azul a la derecha)
2. Serás redirigido automáticamente a la configuración de NFC de tu dispositivo Android
3. En la pantalla de configuración "Pagos NFC y sin contacto", verás el estado actual del NFC

<div align="center">
<img src="app/imagenes/Bloque2/configuracion-nfc-desactivado.jpeg" alt="Configuración de NFC desactivado" width="40%" style="max-width: 250px;">
</div>

*Pantalla de configuración mostrando NFC en estado "Desactivado"*

4. Activa el interruptor para cambiar el estado a **"Activado"**

<div align="center">
<img src="app/imagenes/Bloque2/configuracion-nfc-activado.jpeg" alt="Configuración de Android con NFC activado" width="40%" style="max-width: 250px;">
</div>

*Pantalla de configuración mostrando NFC en estado "Activado" con el interruptor activo*

5. Regresa a la aplicación SafePayment (puedes usar el botón "Atrás" o el selector de aplicaciones)

**Una vez activado el NFC:**
- El diálogo no volverá a aparecer en futuras aperturas
- La aplicación estará lista para usar todas sus funcionalidades
- Podrás proceder a registrarte o iniciar sesión

## Pantalla de Bienvenida

Al abrir la aplicación (después de activar NFC si era necesario), verás la pantalla de bienvenida con el logo y nombre de SafePayment.

<div align="center">
<img src="app/imagenes/Bloque3/pantalla-bienvenida.jpeg" alt="Pantalla de Bienvenida de SafePayment" width="50%" style="max-width: 300px;">
</div>

*Pantalla de bienvenida completa mostrando el logo, título y botones de acción*

### Elementos de la Pantalla

La pantalla está dividida en dos tarjetas blancas sobre un fondo gris oscuro:

#### Tarjeta Superior - Sección de Branding
- **Logo/Tarjeta**: Icono de tarjeta de crédito amarilla en la parte superior, con una franja oscura y un chip dorado
- **Título**: "SafePayment" en color azul oscuro y letra grande en negrita
- **Subtítulo**: "Sistema de Pagos NFC" en color gris oscuro, más pequeño

#### Tarjeta Inferior - Sección de Bienvenida y Acciones
- **Saludo**: Texto "Bienvenido" en la parte superior izquierda en negrita
- **Texto instructivo**: "Inicia sesión o crea una cuenta para comenzar" en color gris claro
- **Botón "Ya tengo una cuenta"**: 
  - Botón azul oscuro con texto blanco
  - Para usuarios que ya tienen una cuenta registrada
  - Te lleva al formulario de inicio de sesión
- **Botón "Crear nueva cuenta"**: 
  - Botón blanco con borde azul y texto azul
  - Para nuevos usuarios que quieren registrarse
  - Te lleva al formulario de registro

#### Texto Informativo (Parte inferior)
- **Mensaje**: "Pagos seguros y rápidos con tecnología NFC" en color gris claro y tamaño pequeño

### Opciones Disponibles

1. **"Ya tengo una cuenta"**: 
   - Presiona este botón si ya tienes una cuenta creada
   - Te llevará directamente al formulario de inicio de sesión
   
2. **"Crear nueva cuenta"**: 
   - Presiona este botón si eres un nuevo usuario
   - Te llevará al formulario de registro donde podrás crear tu cuenta

## Registro de Usuario

Si eres un nuevo usuario, presiona "Crear nueva cuenta" en la pantalla de bienvenida.

Se abrirá el formulario de registro donde deberás completar tus datos:

<div align="center">
<img src="app/imagenes/Bloque4/formulario-registro-completo.jpeg" alt="Formulario de Registro completo" width="40%" style="max-width: 250px;">
</div>

*Formulario de registro mostrando todos los campos: Nombre completo, Correo electrónico y PIN de 6 dígitos*

### Campos del Formulario

#### 1. Nombre Completo
- **Campo**: Campo de texto para ingresar tu nombre completo
- **Ubicación**: Primer campo del formulario
- **Requisito**: Debe contener al menos un carácter
- **Ejemplo**: "nombre apellido" o "Juan Pérez"
- **Características**: Campo de texto estándar, acepta letras y espacios

#### 2. Correo Electrónico
- **Campo**: Campo de texto para ingresar tu email
- **Ubicación**: Segundo campo del formulario
- **Requisito**: Debe ser un formato de email válido
- **Ejemplo**: "nombre@gmail.com"
- **Validación**: El sistema verifica que el formato sea correcto (debe contener @ y un dominio válido)

#### 3. PIN de 6 Dígitos
- **Campo**: Campo de texto numérico para ingresar tu PIN
- **Ubicación**: Tercer campo del formulario
- **Requisito**: Exactamente 6 dígitos numéricos
- **Características**:
  - Solo acepta números (0-9)
  - Máximo 6 dígitos
  - El texto aparece oculto (se muestra como puntos: ••••••)
  - Texto centrado y grande para facilitar la visualización
  - Tiene un borde azul cuando está activo/focused
- **Texto de ayuda**: Debajo del campo aparece "El PIN debe tener exactamente 6 dígitos" como recordatorio

### Botón de Registro
- **Ubicación**: Parte inferior del formulario
- **Texto**: "Registrarse" en color blanco sobre fondo azul oscuro
- **Estado inicial**: Deshabilitado (gris) hasta que todos los campos sean válidos
- **Estado activo**: Se habilita (azul) cuando:
  - El nombre no está vacío
  - El email tiene formato válido
  - El PIN tiene exactamente 6 dígitos
- **Proceso**: Al presionar, muestra un indicador de carga mientras se crea la cuenta

### Mensajes del Sistema

#### Registro Exitoso
Cuando el registro se completa correctamente:

1. Aparece un mensaje de notificación (toast) en la parte inferior de la pantalla indicando:
   - **"Registro exitoso. Tu PIN es: [número]"**
   - Este mensaje muestra el PIN que acabas de crear para que puedas recordarlo

<div align="center">
<img src="app/imagenes/Bloque4/registro-exitoso-mensaje.jpeg" alt="Mensaje de registro exitoso" width="40%" style="max-width: 250px;">
</div>

*Mensaje de notificación mostrando "Registro exitoso. Tu PIN es: 134679"*

2. Automáticamente serás redirigido a la pantalla principal (Home) de la aplicación

<div align="center">
<img src="app/imagenes/Bloque4/pantalla-principal-despues-registro.jpeg" alt="Pantalla principal después del registro" width="40%" style="max-width: 250px;">
</div>

*Pantalla principal mostrando el saldo inicial (S/ 100.00) y todas las opciones disponibles*

#### Error de Registro
Si hay algún problema durante el registro:
- Aparece un mensaje de error indicando la causa
- Posibles errores:
  - Email ya registrado
  - Error de conexión a Internet
  - Error del servidor
- Deberás corregir el problema e intentar nuevamente

## Inicio de Sesión

Si ya tienes una cuenta, presiona "Ya tengo una cuenta" en la pantalla de bienvenida.

Se abrirá el formulario de inicio de sesión donde deberás ingresar tus credenciales:

<div align="center">
<img src="app/imagenes/Bloque5/formulario-login-completo.jpeg" alt="Formulario de Inicio de Sesión completo" width="50%" style="max-width: 300px;">
</div>

*Formulario de inicio de sesión mostrando el título "Iniciar Sesión", subtítulo, campo de correo electrónico y campo PIN*

### Campos del Formulario

#### 1. Correo Electrónico
- **Campo**: Campo de texto para ingresar tu email
- **Ubicación**: Primer campo del formulario
- **Etiqueta**: "Correo electrónico"
- **Uso**: Se utiliza para identificar tu cuenta
- **Ejemplo**: "nombre@gmail.com"
- **Características**: 
  - Campo de texto estándar con borde azul cuando está activo
  - Acepta formato de email estándar

#### 2. PIN
- **Campo**: Campo de texto numérico para ingresar tu PIN de 6 dígitos
- **Ubicación**: Segundo campo del formulario
- **Etiqueta**: "PIN"
- **Requisito**: Exactamente 6 dígitos numéricos
- **Características**: 
  - Similar al campo PIN del registro
  - Solo acepta números (0-9)
  - El texto aparece oculto (se muestra como puntos: ••••••)
  - Texto centrado y grande
  - Tiene un borde azul cuando está activo/focused

### Botón de Ingresar
- **Ubicación**: Parte inferior del formulario
- **Texto**: "Ingresar" en color blanco sobre fondo azul oscuro
- **Estado**: Se habilita cuando el PIN tiene 6 dígitos (y el email si es requerido)
- **Proceso**: Al presionar, muestra un indicador de carga mientras se autentica
- **Características**: Botón rectangular con esquinas redondeadas, color azul oscuro

### Mensajes del Sistema

#### Login Exitoso
Cuando las credenciales son correctas:

1. El sistema valida tu correo y PIN
2. Si son correctos, serás redirigido automáticamente a la pantalla principal (Home) de la aplicación

<div align="center">
<img src="app/imagenes/Bloque5/pantalla-principal-despues-login.jpeg" alt="Pantalla principal después del login" width="50%" style="max-width: 300px;">
</div>

*Pantalla principal mostrando el saldo disponible (S/ 100.00) y todas las opciones disponibles después de iniciar sesión*

#### Error de Login
Si hay algún problema durante el inicio de sesión:
- Aparece un mensaje de error indicando la causa
- Posibles errores:
  - PIN incorrecto
  - Usuario no existe
  - Error de conexión a Internet
  - Error del servidor
- Deberás verificar tus credenciales e intentar nuevamente

## Pantalla Principal (Home)

Después de iniciar sesión, accederás a la pantalla principal donde podrás realizar todas las operaciones.

<div align="center">
<img src="app/imagenes/Bloque6/pantalla-principal-home-completa.jpeg" alt="Pantalla Principal de SafePayment" width="50%" style="max-width: 300px;">
</div>

*Pantalla principal completa mostrando todos los elementos: saldo, botones de acción, indicadores y opciones del menú*

### Elementos de la Pantalla

La pantalla principal está organizada en varias secciones que te permiten acceder a todas las funcionalidades de SafePayment:

#### 1. Encabezado
- **Ubicación**: Parte superior de la pantalla
- **Título**: "Bienvenido" en texto grande y negrita
- **Nombre de usuario**: Debajo del título, muestra tu nombre completo registrado (ej: "nombre apellido")
- **Estilo**: Texto en color gris oscuro sobre fondo gris claro

#### 2. Tarjeta de Saldo
- **Ubicación**: Debajo del encabezado, es la tarjeta más destacada
- **Diseño**: Tarjeta blanca con esquinas redondeadas y sombra
- **Información mostrada**:
  - **Etiqueta superior**: "Saldo Disponible" en color gris
  - **Monto principal**: "S/ 100.00" (o el saldo actual) en color verde y tamaño grande y negrita
  - **Línea divisoria**: Línea gris delgada
  - **Texto informativo**: "Listo para realizar transacciones" en color gris claro y tamaño pequeño
- **Actualización**: El saldo se actualiza en tiempo real después de cada transacción

#### 3. Botones de Acción Principales

Estos son los botones principales para realizar transacciones, ubicados justo debajo de la tarjeta de saldo, uno al lado del otro:

##### Botón COBRAR
- **Ubicación**: Botón grande en la parte superior izquierda
- **Texto**: "COBRAR" en color blanco
- **Color**: Azul oscuro cuando está inactivo, verde claro cuando está activo
- **Funcionalidad**: Activa el modo TARJETA (HCE) para recibir pagos de otros usuarios
- **Estados**:
  - **Inactivo**: Muestra "COBRAR" en azul oscuro
  - **Activo**: Muestra "CANCELAR" en verde claro (después de 3 segundos de estar activo)
  - **Procesando**: Muestra un indicador de carga circular blanco
- **Uso**: Presiona este botón cuando quieras recibir un pago de otro usuario

##### Botón PAGAR
- **Ubicación**: Botón grande en la parte superior derecha
- **Texto**: "PAGAR" en color blanco
- **Color**: Azul oscuro cuando está inactivo, azul claro cuando está activo
- **Funcionalidad**: Permite realizar pagos a otros usuarios
- **Estados**:
  - **Inactivo**: Muestra "PAGAR" en azul oscuro
  - **Activo**: Muestra "CANCELAR" en azul claro (después de 3 segundos de estar activo)
  - **Deshabilitado**: Se deshabilita cuando el modo COBRAR está activo
- **Uso**: Presiona este botón cuando quieras realizar un pago a otro usuario

#### 4. Indicador de Modo Actual
- **Ubicación**: Debajo de los botones COBRAR y PAGAR
- **Diseño**: Tarjeta blanca con esquinas redondeadas
- **Funcionalidad**: Muestra el estado actual del NFC y el modo de operación
- **Estados posibles**:
  - **"Inactivo"**: Fondo blanco, texto negro. Muestra "Inactivo" como título y "Listo" como mensaje
  - **"Modo TARJETA (HCE)"**: Fondo verde, texto blanco. Aparece cuando presionas COBRAR
  - **"Modo LECTOR"**: Fondo azul, texto blanco. Aparece cuando presionas PAGAR o activas autocobro
- **Mensaje de estado**: Muestra instrucciones o el estado de la operación actual debajo del título

#### 5. Botones Secundarios

Debajo del indicador de modo, encontrarás tres botones secundarios organizados verticalmente:

##### Mis Datos
- **Ubicación**: Primer botón secundario
- **Estilo**: Tarjeta blanca con borde gris delgado y esquinas redondeadas
- **Texto**: "Mis Datos" en color azul y negrita
- **Funcionalidad**: Al presionarlo, abre la pantalla de saldo y datos del usuario donde puedes ver:
  - Tu saldo actual
  - Tu información de cuenta (nombre y email)
  - Opción para ver el historial de transacciones

##### Ver Historial
- **Ubicación**: Segundo botón secundario
- **Estilo**: Tarjeta blanca con borde gris delgado y esquinas redondeadas
- **Texto**: "Ver Historial" en color azul y negrita
- **Funcionalidad**: Al presionarlo, abre el historial completo de todas tus transacciones (pagos y cobros realizados)

##### Activar/Desactivar Autocobro
- **Ubicación**: Tercer botón secundario
- **Estilo**: Tarjeta con borde, cambia de color cuando está activo
- **Funcionalidad**: Activa o desactiva el modo autocobro para cobrar a múltiples usuarios consecutivamente
- **Estados**:
  - **Inactivo**: Muestra "Activar modo autocobro" en texto azul sobre fondo blanco
  - **Activo**: Muestra "Desactivar autocobro" en texto azul claro sobre fondo azul claro semitransparente

#### 6. Botón Cerrar Sesión
- **Ubicación**: Parte inferior de la pantalla, debajo de todos los demás elementos
- **Estilo**: Texto simple (TextButton) en color rojo
- **Texto**: "Cerrar Sesión"
- **Funcionalidad**: Al presionarlo, cierra tu sesión actual y regresa a la pantalla de bienvenida
- **Nota**: Deberás iniciar sesión nuevamente para usar la aplicación

## Funcionalidad de Cobrar

La función de cobrar te permite recibir pagos de otros usuarios mediante NFC.

### Proceso de Cobro

#### Paso 1: Activar Modo Cobrar
1. En la pantalla principal, presiona el botón **"COBRAR"** (botón azul en la parte superior izquierda)
2. El botón cambiará inmediatamente a color **verde** y después de 3 segundos mostrará **"CANCELAR"** en lugar de "COBRAR"
3. El indicador de modo (tarjeta debajo de los botones) cambiará a color verde y mostrará: **"Modo TARJETA (HCE)"**
4. El estado mostrará: **"Modo TARJETA activo. Listo para ser leído y recibir cobro"**

<div align="center">
<img src="app/imagenes/Bloque7/modo-cobrar-tarjeta-activo.jpeg" alt="Modo COBRAR activo - Modo TARJETA" width="50%" style="max-width: 300px;">
</div>

*Pantalla mostrando el modo COBRAR activo: botón "CANCELAR" en verde, indicador "Modo TARJETA (HCE)" en verde, y mensaje "Listo para ser leído y recibir cobro"*

#### Paso 2: Esperar el Acercamiento
1. El otro usuario debe tener su dispositivo en modo **"PAGAR"** (modo LECTOR)
2. Debe acercar su dispositivo al tuyo
3. Los dispositivos deben estar a una distancia de aproximadamente 1-2 cm

> **IMAGEN REQUERIDA**: Diagrama o foto mostrando dos dispositivos acercándose para realizar el cobro

#### Paso 3: Procesamiento
1. Cuando se detecta la conexión NFC, aparece un indicador de carga
2. El estado cambia a **"Procesando cobro..."**
3. Se valida el saldo del pagador
4. Se realiza la transacción

> **IMAGEN REQUERIDA**: Captura de pantalla durante el procesamiento del cobro (con indicador de carga)

#### Paso 4: Confirmación
1. Si el cobro es exitoso, aparece un mensaje: **"Cobro exitoso: S/ [monto]"** (donde [monto] es el monto ingresado por el usuario)
2. El saldo se actualiza automáticamente
3. El modo se desactiva automáticamente
4. El estado vuelve a **"Cobro completado"**

> **IMAGEN REQUERIDA**: Captura de pantalla del mensaje de cobro exitoso

### Cancelar Cobro
- Presiona el botón **"CANCELAR"** (que aparece después de 3 segundos)
- El modo TARJETA se desactiva
- El estado vuelve a **"Modo TARJETA cancelado"**

> **IMAGEN REQUERIDA**: Captura de pantalla después de cancelar el cobro

### Errores Comunes

#### Saldo Insuficiente del Pagador
- **Mensaje**: "Saldo insuficiente del usuario"
- **Acción**: El cobro se rechaza automáticamente

> **IMAGEN REQUERIDA**: Captura de pantalla del mensaje de error "Saldo insuficiente"

#### Error de Conexión
- **Mensaje**: "No hay conexión a Internet. Verifica tu conexión e intenta nuevamente."
- **Acción**: Verifica tu conexión a Internet y vuelve a intentar

> **IMAGEN REQUERIDA**: Captura de pantalla del mensaje de error de conexión

#### NFC No Activo en el Otro Dispositivo
- **Mensaje**: (No se muestra error, simplemente no se procesa)
- **Acción**: Asegúrate de que el otro dispositivo tenga el modo PAGAR activo

## Funcionalidad de Pagar

La función de pagar te permite realizar pagos a otros usuarios mediante NFC.

### Proceso de Pago

#### Paso 1: Ingresar Monto
1. En la pantalla principal, presiona el botón **"PAGAR"** (botón azul en la parte superior derecha)
2. Se abre un diálogo modal para ingresar el monto que deseas pagar

<div align="center">
<img src="app/imagenes/Bloque8/dialogo-ingresar-monto-pagar.jpeg" alt="Diálogo Ingresar monto a pagar" width="50%" style="max-width: 300px;">
</div>

*Diálogo "Ingresar monto a pagar" mostrando el campo de monto, validación y botones de acción*

#### Paso 2: Completar el Diálogo de Monto

El diálogo contiene los siguientes elementos:

- **Título**: "Ingresar monto a pagar" en color azul oscuro y negrita, centrado en la parte superior
- **Campo de monto**: 
  - Etiqueta: "Monto (S/)" 
  - Campo de texto donde ingresas el monto (ej: "20")
  - Solo acepta números y un punto decimal
  - El teclado numérico aparece automáticamente
- **Validación en tiempo real**:
  - **Monto válido**: Muestra "Monto válido" en color verde debajo del campo
  - **Monto inválido**: Muestra el error correspondiente en rojo (ej: "El monto debe ser mayor a 0" o "Monto máximo: S/ 10,000.00")
- **Información de límite**: 
  - Tarjeta gris con el texto "Monto máximo permitido: S/ 10,000.00"

<div align="center">
<img src="app/imagenes/Bloque8/dialogo-monto-maximo.jpeg" alt="Información de monto máximo" width="50%" style="max-width: 300px;">
</div>

*Información sobre el monto máximo permitido en el diálogo*

- **Botones de acción**:
  - **"Cancelar"**: Botón blanco con borde gris (izquierda) - Cierra el diálogo sin guardar
  - **"Pagar"**: Botón azul oscuro con texto blanco (derecha) - Solo se habilita cuando el monto es válido

#### Paso 3: Confirmar Pago
1. Una vez ingresado un monto válido (mayor a 0 y menor o igual a S/ 10,000.00), el botón **"Pagar"** se habilitará
2. Presiona el botón **"Pagar"** en el diálogo
3. El diálogo se cierra automáticamente
4. El botón PAGAR en la pantalla principal cambia a color azul claro
5. El indicador de modo (tarjeta debajo de los botones) cambia a color azul y muestra: **"Modo LECTOR"**
6. El estado muestra: **"Modo LECTOR activo. Acerca el teléfono para pagar S/ [monto]"** (ej: "S/ 20")

<div align="center">
<img src="app/imagenes/Bloque8/modo-pagar-lector-activo.jpeg" alt="Modo PAGAR activo - Modo LECTOR" width="50%" style="max-width: 300px;">
</div>

*Pantalla mostrando el modo PAGAR activo: botón "CANCELAR" en azul claro, indicador "Modo LECTOR" en azul, y mensaje con el monto a pagar*

#### Paso 4: Acercar al Dispositivo Receptor
1. El otro usuario debe tener su dispositivo en modo **"COBRAR"** (modo TARJETA)
2. Acerca tu dispositivo al suyo
3. Los dispositivos deben estar a una distancia de aproximadamente 1-2 cm

> **IMAGEN REQUERIDA**: Diagrama o foto mostrando el proceso de acercamiento para pagar

#### Paso 5: Procesamiento
1. Cuando se detecta la conexión NFC, aparece un indicador de carga
2. El estado cambia a **"Procesando pago..."**
3. Se valida tu saldo
4. Se realiza la transacción

> **IMAGEN REQUERIDA**: Captura de pantalla durante el procesamiento del pago

#### Paso 6: Confirmación
1. Si el pago es exitoso, aparecerá un mensaje de notificación (toast) en la parte inferior de la pantalla indicando: **"Pago exitoso: S/ [monto]"**
2. Tu saldo se actualiza automáticamente en la tarjeta de saldo
3. El modo LECTOR se desactiva automáticamente
4. El indicador de modo vuelve a mostrar "Inactivo"
5. El estado vuelve a **"Pago completado"** o **"Listo"**

**Nota:** El mensaje de pago exitoso aparece como una notificación temporal en la parte inferior de la pantalla y desaparece automáticamente después de unos segundos.

### Cancelar Pago
Si deseas cancelar el pago antes de acercar el dispositivo:

1. Presiona el botón **"CANCELAR"** (que aparece en el botón PAGAR después de 3 segundos de estar activo)
2. El modo LECTOR se desactiva inmediatamente
3. El monto ingresado se borra
4. El indicador de modo vuelve a mostrar "Inactivo"
5. El estado muestra: **"Pago cancelado"**

<div align="center">
<img src="app/imagenes/Bloque8/pago-cancelado-inactivo.jpeg" alt="Pago cancelado - Modo Inactivo" width="50%" style="max-width: 300px;">
</div>

*Pantalla mostrando el estado "Inactivo" con mensaje "Pago cancelado" después de cancelar el proceso de pago*

### Errores Comunes

#### Saldo Insuficiente
- **Mensaje**: "Saldo insuficiente"
- **Acción**: El pago se rechaza. Necesitas recargar tu saldo.

> **IMAGEN REQUERIDA**: Captura de pantalla del mensaje "Saldo insuficiente"

#### El Dispositivo Receptor No Tiene Modo Cobrar Activo
- **Mensaje**: "El dispositivo receptor debe activar el modo 'Cobrar' para recibir el pago"
- **Acción**: Espera a que el otro usuario active el modo COBRAR

> **IMAGEN REQUERIDA**: Captura de pantalla del mensaje indicando que el receptor debe activar el modo Cobrar

#### Timeout
- **Mensaje**: "El dispositivo receptor debe activar el modo 'Cobrar' para recibir el pago" (después de 9 segundos)
- **Acción**: Asegúrate de que el otro dispositivo tenga el modo COBRAR activo antes de acercar

## Modo Autocobro

El modo autocobro permite cobrar a múltiples usuarios de forma consecutiva sin necesidad de presionar el botón COBRAR cada vez. Es ideal para situaciones donde necesitas cobrar a varios usuarios seguidos (por ejemplo, en un transporte público o evento).

### Activar Modo Autocobro

#### Paso 1: Activar
1. En la pantalla principal, desplázate hacia abajo hasta encontrar el botón **"Activar modo autocobro"**
2. Presiona el botón **"Activar modo autocobro"** (botón blanco con borde gris y texto azul)
3. El botón cambia inmediatamente a **"Desactivar autocobro"** con fondo azul claro semitransparente y texto azul claro
4. El indicador de modo (tarjeta debajo de los botones COBRAR/PAGAR) cambia a color azul y muestra: **"Modo LECTOR"**
5. El estado muestra: **"Modo LECTOR activo. Acerca el teléfono del pasajero para cobrar"**
6. Aparece un mensaje de notificación: "Modo autocobro activado"

<div align="center">
<img src="app/imagenes/Bloque9/modo-autocobro-activado.jpeg" alt="Modo autocobro activado" width="50%" style="max-width: 300px;">
</div>

*Pantalla mostrando el modo autocobro activado: indicador "Modo LECTOR" en azul, botón "Modo autocobro activado" con icono verde, y mensaje de instrucciones*

#### Paso 2: Proceso de Cobro
1. Los usuarios acercan sus dispositivos uno por uno al tuyo
2. Cada dispositivo debe tener el modo **"COBRAR"** (TARJETA) activo en su aplicación
3. El sistema detecta automáticamente cada dispositivo y procesa el cobro
4. Después de cada cobro exitoso, el estado muestra: **"Listo para el siguiente usuario"**
5. El lector permanece activo automáticamente para el siguiente usuario
6. No necesitas presionar ningún botón entre cada cobro

**Nota:** El sistema tiene un cooldown de 3 segundos entre cobros al mismo usuario para evitar cobros duplicados.

### Desactivar Modo Autocobro

Cuando hayas terminado de cobrar a todos los usuarios:

1. Presiona el botón **"Desactivar autocobro"** (botón azul claro con texto azul claro)
2. El botón vuelve a su estado normal: **"Activar modo autocobro"** (fondo blanco, texto azul)
3. El modo LECTOR se desactiva automáticamente
4. El indicador de modo vuelve a mostrar "Inactivo"
5. El estado muestra: **"Modo autocobro desactivado"**
6. Aparece un mensaje de notificación: "Modo autocobro desactivado"

<div align="center">
<img src="app/imagenes/Bloque9/modo-autocobro-desactivar.jpeg" alt="Botón Desactivar autocobro" width="50%" style="max-width: 300px;">
</div>

*Pantalla mostrando el botón "Desactivar autocobro" en estado activo, listo para ser presionado*

### Características del Modo Autocobro

- **Cobro automático**: No necesitas presionar COBRAR para cada usuario. El sistema detecta y procesa automáticamente cada dispositivo que se acerca
- **Cooldown**: Previene cobros duplicados al mismo usuario. Si el mismo usuario acerca su dispositivo dentro de 3 segundos, el sistema lo ignora
- **Manejo de errores**: Los errores se manejan silenciosamente sin interrumpir el flujo. Si un dispositivo no tiene el modo COBRAR activo o hay algún error, simplemente se ignora y el lector sigue activo para el siguiente usuario
- **Monto configurable**: El monto a cobrar es ingresado por el usuario antes de activar el modo autocobro
- **Lector continuo**: El lector NFC permanece activo automáticamente después de cada cobro, listo para el siguiente usuario
- **Notificaciones**: Aparecen mensajes de notificación para cada cobro exitoso mostrando el monto cobrado (ej: "Cobro exitoso: S/ [monto]")

## Mis Datos

La pantalla "Mis Datos" muestra información detallada de tu cuenta, saldo disponible y datos personales.

### Acceder a Mis Datos

1. En la pantalla principal, desplázate hacia abajo hasta encontrar el botón **"Mis Datos"** (botón blanco con borde gris)
2. Presiona el botón **"Mis Datos"**
3. Se abre la pantalla "Mi Saldo" con toda tu información

<div align="center">
<img src="app/imagenes/Bloque10/pantalla-mi-saldo-completa.jpeg" alt="Pantalla Mi Saldo completa" width="50%" style="max-width: 300px;">
</div>

*Pantalla completa "Mi Saldo" mostrando el saldo disponible, información de cuenta y botón para ver historial*

### Elementos de la Pantalla

La pantalla "Mi Saldo" está organizada de la siguiente manera:

#### 1. Título
- **Texto**: "Mi Saldo" en la parte superior
- **Estilo**: Título grande, negrita y color gris oscuro, alineado a la izquierda

#### 2. Tarjeta de Saldo Principal
- **Diseño**: Primera tarjeta blanca con bordes redondeados y sombra sutil
- **Información**:
  - **Etiqueta superior**: "Saldo disponible" en color gris claro, centrado
  - **Monto**: S/ [cantidad] (ej: "S/ 100.00") en color azul oscuro, tamaño grande y negrita, centrado
- **Actualización**: Se actualiza en tiempo real después de cada transacción

#### 3. Tarjeta de Información de Cuenta
- **Diseño**: Segunda tarjeta blanca con bordes redondeados y sombra sutil, ubicada debajo de la tarjeta de saldo
- **Etiqueta superior**: "Información de cuenta" en color gris claro, alineado a la izquierda
- **Información mostrada**:
  - **Nombre**: "Nombre: [tu nombre completo]" en negrita y color gris oscuro
  - **Email**: "Email: [tu correo electrónico]" en color gris oscuro, debajo del nombre

#### 4. Texto de Actualización
- **Ubicación**: Debajo de la tarjeta de información de cuenta
- **Texto**: "Datos actualizados" en color gris claro y tamaño pequeño

#### 5. Botón Ver Historial
- **Ubicación**: Parte inferior de la pantalla
- **Funcionalidad**: Abre el historial completo de transacciones
- **Estilo**: Botón azul oscuro con texto blanco en negrita, bordes redondeados
- **Texto**: "Ver historial de transacciones"

### Estados de la Pantalla

#### Cargando
- Muestra un indicador de carga circular mientras obtiene los datos

> **IMAGEN REQUERIDA**: Captura de pantalla con el indicador de carga

#### Sin Conexión
- Si no hay conexión a Internet, se muestra una pantalla especial indicando que no hay conexión
- La pantalla muestra:
  - **Icono**: Icono de señal de red (barras de señal) en color azul claro
  - **Título**: "Sin conexión a Internet" en negrita y color gris oscuro
  - **Mensaje**: "No tienes conexión a Internet. Por favor, verifica tu conexión y vuelve a intentar."
  - **Botón**: "Reintentar" (botón azul oscuro con texto blanco) para intentar nuevamente

<div align="center">
<img src="app/imagenes/Bloque11/pantalla-sin-conexion-completa.jpeg" alt="Pantalla Sin conexión a Internet" width="50%" style="max-width: 300px;">
</div>

*Pantalla completa mostrando el estado "Sin conexión a Internet" con el botón "Reintentar"*

**Nota:** También puede aparecer como un diálogo modal sobre la pantalla actual:

<div align="center">
<img src="app/imagenes/Bloque11/dialogo-sin-conexion-modal.jpeg" alt="Diálogo Sin conexión a Internet" width="50%" style="max-width: 300px;">
</div>

*Diálogo modal mostrando el mensaje "Sin conexión a Internet" con botón "Reintentar"*

## Historial de Transacciones

El historial muestra todas tus transacciones realizadas (pagos y cobros).

### Acceder al Historial

Puedes acceder al historial desde dos lugares:

1. **Pantalla principal**: Presiona el botón **"Ver Historial"** (botón blanco con borde gris, ubicado debajo de "Mis Datos")
2. **Pantalla "Mi Saldo"**: Presiona el botón **"Ver historial de transacciones"** (botón azul oscuro en la parte inferior)

Ambos botones te llevan a la misma pantalla de historial.

<div align="center">
<img src="app/imagenes/Bloque10/historial-transacciones-completo.jpeg" alt="Historial de Transacciones completo" width="50%" style="max-width: 300px;">
</div>

*Pantalla completa del historial de transacciones mostrando todas las transacciones realizadas*

### Elementos de la Pantalla

#### 1. Título
- **Texto**: "Historial de Transacciones"
- **Estilo**: Título grande y destacado

#### 2. Lista de Transacciones
- **Diseño**: Lista desplazable verticalmente con tarjetas individuales para cada transacción
- **Orden**: Las transacciones más recientes aparecen primero (orden descendente por fecha y hora)
- **Estilo de tarjetas**: Cada transacción está en una tarjeta con fondo gris claro, bordes redondeados y sombra sutil
- **Scroll**: Puedes deslizar hacia arriba y abajo para ver todas tus transacciones

### Información de Cada Transacción

Cada tarjeta de transacción muestra la siguiente información:

#### Información Principal
- **Acción**: 
  - **"Cobraste a [nombre]"** si recibiste un pago (transacción entrante)
  - **"Pagaste a [nombre]"** si realizaste un pago (transacción saliente)
- **Fecha y hora**: Formato "dd/MM/yyyy HH:mm" (ej: "28/11/2025 02:22")
- **Monto**: S/ [cantidad] en color verde y tamaño destacado (ej: "S/ 130.00")

**Ejemplo de transacciones:**
- "Cobraste a Luz Ramos" - 28/11/2025 02:22 - S/ 130.00
- "Pagaste a Luz Ramos" - 28/11/2025 01:46 - S/ 1.00
- "Cobraste a Luz Ramos" - 28/11/2025 01:35 - S/ 23.00

Todas las transacciones se muestran con el monto en color verde, independientemente de si es un cobro o un pago.

### Estados de la Pantalla

#### Cargando
- Muestra un indicador de carga circular (spinner) en el centro de la pantalla mientras obtiene las transacciones desde la base de datos
- El título "Historial de Transacciones" sigue visible durante la carga

#### Sin Transacciones
- Muestra el mensaje: **"No hay transacciones aún"**

> **IMAGEN REQUERIDA**: Captura de pantalla del mensaje "No hay transacciones aún"

#### Sin Conexión
- Si no hay conexión a Internet al intentar cargar el historial, se muestra un mensaje de error
- El mensaje puede aparecer como:
  - **Pantalla completa**: Reemplazando toda la pantalla del historial
  - **Diálogo modal**: Apareciendo como un diálogo sobre la pantalla del historial

Ambas variantes muestran:
- **Icono**: Icono de señal de red (barras de señal) en color azul claro
- **Título**: "Sin conexión a Internet" en negrita y color gris oscuro
- **Mensaje**: "No tienes conexión a Internet. Por favor, verifica tu conexión y vuelve a intentar."
- **Botón**: "Reintentar" (botón azul oscuro con texto blanco) para intentar cargar el historial nuevamente

<div align="center">
<img src="app/imagenes/Bloque11/pantalla-sin-conexion-completa.jpeg" alt="Pantalla Sin conexión a Internet en Historial" width="50%" style="max-width: 300px;">
</div>

*Pantalla completa mostrando el estado "Sin conexión a Internet" al intentar cargar el historial*

<div align="center">
<img src="app/imagenes/Bloque11/dialogo-sin-conexion-modal.jpeg" alt="Diálogo Sin conexión a Internet en Historial" width="50%" style="max-width: 300px;">
</div>

*Diálogo modal mostrando el mensaje "Sin conexión a Internet" sobre la pantalla del historial*

## Cerrar Sesión

Para cerrar tu sesión y salir de la aplicación:

### Proceso

1. En la pantalla principal, desplázate hacia abajo hasta llegar al final de la pantalla
2. Presiona el botón **"Cerrar Sesión"** (texto en color rojo, ubicado en la parte inferior de la pantalla)
3. Se cierra tu sesión automáticamente
4. Se borran los datos locales de la sesión
5. Regresas a la **pantalla de bienvenida** (la misma que viste cuando abriste la aplicación por primera vez)

<div align="center">
<img src="app/imagenes/Bloque3/pantalla-bienvenida.jpeg" alt="Pantalla de Bienvenida después de cerrar sesión" width="50%" style="max-width: 300px;">
</div>

*Pantalla de bienvenida a la que regresas después de cerrar sesión. Desde aquí puedes iniciar sesión nuevamente o crear una nueva cuenta.*

### Nota Importante
- Al cerrar sesión, se desactivan automáticamente todos los modos NFC activos (COBRAR, PAGAR, Autocobro)
- Debes iniciar sesión nuevamente para usar la aplicación
- Tu información y saldo se mantienen seguros en la base de datos, solo se cierra la sesión local

## Solución de Problemas

### Problemas Comunes y Soluciones

#### 1. NFC No Funciona

**Síntomas:**
- No se detecta la conexión entre dispositivos
- Mensajes de error relacionados con NFC

**Soluciones:**
1. Verifica que el NFC esté activado en ambos dispositivos
2. Asegúrate de que los dispositivos estén cerca (1-2 cm)
3. Intenta acercar los dispositivos desde diferentes ángulos
4. Reinicia el NFC en la configuración del dispositivo
5. Reinicia la aplicación

> **IMAGEN REQUERIDA**: Captura de pantalla de la configuración de NFC con instrucciones visuales

#### 2. Error de Conexión a Internet

**Síntomas:**
- Mensaje: "No hay conexión a Internet"
- Las transacciones no se completan

**Soluciones:**
1. Verifica tu conexión WiFi o datos móviles
2. Activa los datos móviles si estás usando WiFi
3. Intenta conectarte a otra red
4. Reinicia la aplicación

> **IMAGEN REQUERIDA**: Captura de pantalla del mensaje de error de conexión

#### 3. Saldo Insuficiente

**Síntomas:**
- Mensaje: "Saldo insuficiente"
- No puedes realizar pagos

**Soluciones:**
1. Verifica tu saldo en la pantalla "Mis Datos"
2. Necesitas recargar tu saldo (contacta al administrador del sistema)
3. Asegúrate de tener suficiente saldo antes de intentar pagar

> **IMAGEN REQUERIDA**: Captura de pantalla del mensaje "Saldo insuficiente"

#### 4. El Otro Dispositivo No Responde

**Síntomas:**
- Al intentar pagar, aparece: "El dispositivo receptor debe activar el modo 'Cobrar'"
- Al intentar cobrar, no se procesa la transacción

**Soluciones:**
1. **Para pagar**: Asegúrate de que el otro usuario tenga el modo COBRAR activo
2. **Para cobrar**: Asegúrate de que el otro usuario tenga el modo PAGAR activo
3. Espera a que el otro dispositivo esté listo antes de acercar
4. Intenta nuevamente después de unos segundos

> **IMAGEN REQUERIDA**: Captura de pantalla del mensaje indicando que el otro dispositivo debe activar el modo

#### 5. La Aplicación se Cierra Inesperadamente

**Síntomas:**
- La aplicación se cierra sin razón aparente
- Pierdes el progreso

**Soluciones:**
1. Cierra completamente la aplicación y ábrela nuevamente
2. Reinicia tu dispositivo
3. Verifica que tengas suficiente espacio de almacenamiento
4. Actualiza la aplicación a la última versión

#### 6. No Puedo Iniciar Sesión

**Síntomas:**
- El PIN no funciona
- Mensaje de error al iniciar sesión

**Soluciones:**
1. Verifica que estés ingresando el PIN correcto (6 dígitos)
2. Asegúrate de que el email sea correcto (si se requiere)
3. Verifica tu conexión a Internet
4. Si olvidaste tu PIN, contacta al soporte

> **IMAGEN REQUERIDA**: Captura de pantalla del formulario de login con anotaciones sobre los campos

#### 7. Las Transacciones No Aparecen en el Historial

**Síntomas:**
- Realizaste una transacción pero no aparece en el historial

**Soluciones:**
1. Verifica tu conexión a Internet
2. Espera unos segundos y actualiza el historial (cierra y abre la pantalla)
3. Reinicia la aplicación
4. Si el problema persiste, contacta al soporte

## Consejos y Mejores Prácticas

### Para Realizar Transacciones Exitosas

1. **Verifica el NFC**: Asegúrate de que el NFC esté activado antes de iniciar
2. **Mantén los dispositivos cerca**: 1-2 cm de distancia es ideal
3. **Espera la confirmación**: No alejes los dispositivos hasta ver el mensaje de confirmación
4. **Verifica el saldo**: Revisa tu saldo antes de realizar pagos grandes
5. **Conexión estable**: Asegúrate de tener buena conexión a Internet

### Seguridad

1. **Protege tu PIN**: No compartas tu PIN con nadie
2. **Cierra sesión**: Cierra sesión si compartes tu dispositivo
3. **Verifica transacciones**: Revisa tu historial regularmente
4. **Reporta problemas**: Si notas transacciones sospechosas, contacta al soporte

## Glosario de Términos

- **NFC (Near Field Communication)**: Tecnología de comunicación inalámbrica de corto alcance
- **HCE (Host Card Emulation)**: Modo que permite que el dispositivo actúe como una tarjeta
- **Modo TARJETA**: Modo donde el dispositivo actúa como tarjeta para recibir pagos
- **Modo LECTOR**: Modo donde el dispositivo lee otros dispositivos para realizar pagos
- **PIN**: Código de 6 dígitos usado para autenticación
- **UID**: Identificador único del usuario
- **Transacción**: Operación de pago o cobro realizada entre dos usuarios

## Contacto y Soporte

Si tienes problemas o preguntas que no se resuelven con este manual:

1. Revisa la sección de **Solución de Problemas**
2. Contacta al equipo de soporte técnico
3. Proporciona detalles sobre el problema:
   - Descripción del problema
   - Pasos para reproducirlo
   - Mensajes de error (si los hay)
   - Capturas de pantalla (si es posible)

## Notas Finales

- Todas las transacciones se registran en tiempo real
- El saldo se actualiza automáticamente después de cada transacción
- Los modos NFC se desactivan automáticamente después de completar una transacción
- La aplicación requiere conexión a Internet para funcionar correctamente
- El monto mínimo de pago es S/ 0.01 y el máximo es S/ 10,000.00

**¡Gracias por usar SafePayment!**

