# Guía Rápida: Cómo Colocar Imágenes en el Manual

## Ubicación de las Imágenes

Todas las imágenes deben estar en: **`app/imagenes/`**

## Sintaxis de Markdown para Imágenes

```markdown
![Texto alternativo](ruta/a/imagen.png)
```

## Ejemplos de Conversión

### Ejemplo 1: Configuración NFC

**ANTES:**
```markdown
> 📸 **IMAGEN REQUERIDA**: Captura de pantalla mostrando la configuración de NFC en Android
```

**DESPUÉS:**
```markdown
![Configuración de NFC en Android](app/imagenes/configuracion-nfc.png)
*Configuración de NFC en Android (Configuración > Conexiones > NFC)*
```

### Ejemplo 2: Pantalla de Bienvenida

**ANTES:**
```markdown
> 📸 **IMAGEN REQUERIDA**: Captura de pantalla completa de la pantalla de bienvenida (WelcomeActivity)
```

**DESPUÉS:**
```markdown
![Pantalla de Bienvenida de SafePayment](app/imagenes/pantalla-bienvenida.png)
*Pantalla de bienvenida mostrando el logo y botones de login/registro*
```

### Ejemplo 3: Formulario de Registro

**ANTES:**
```markdown
> 📸 **IMAGEN REQUERIDA**: Captura de pantalla del formulario de registro completo
```

**DESPUÉS:**
```markdown
![Formulario de Registro](app/imagenes/formulario-registro.png)
*Formulario de registro con campos: Nombre, Email y PIN*
```

### Ejemplo 4: Botón en Estado Activo

**ANTES:**
```markdown
> 📸 **IMAGEN REQUERIDA**: Captura de pantalla del botón COBRAR en estado activo (verde)
```

**DESPUÉS:**
```markdown
![Botón COBRAR activo](app/imagenes/boton-cobrar-activo.png)
*Botón COBRAR en estado activo (color verde) con texto "CANCELAR"*
```

## Convenciones de Nombres de Archivos

Usa nombres descriptivos en **minúsculas** y con **guiones**:

✅ **Buenos nombres:**
- `configuracion-nfc.png`
- `pantalla-bienvenida.png`
- `formulario-registro.png`
- `boton-cobrar-activo.png`
- `dialogo-monto-pago.png`
- `historial-transacciones.png`

❌ **Nombres a evitar:**
- `IMG_1234.PNG` (mayúsculas)
- `pantalla bienvenida.png` (espacios)
- `pantallaBienvenida.png` (camelCase)
- `screenshot.png` (no descriptivo)

## Formato Completo Recomendado

Para cada imagen, usa este formato:

```markdown
![Descripción corta de la imagen](app/imagenes/nombre-archivo.png)
*Descripción más detallada o contexto adicional*
```

**Ejemplo completo:**
```markdown
![Pantalla Principal de SafePayment](app/imagenes/pantalla-principal-home.png)
*Pantalla principal mostrando el saldo, botones de acción y opciones del menú*
```

## Lista de Todas las Imágenes Necesarias

Aquí tienes una lista de todas las imágenes que necesitas crear (basado en los marcadores del manual):

### Instalación
1. `github-apk-descarga.png` - Página de GitHub con el APK
2. `boton-descarga-github.png` - Botón de descarga en GitHub
3. `notificacion-descarga.png` - Notificación de descarga
4. `configuracion-seguridad.png` - Configuración > Seguridad
5. `instalar-aplicaciones-desconocidas.png` - Opción "Instalar aplicaciones desconocidas"
6. `activar-interruptor-instalacion.png` - Activando el interruptor
7. `notificacion-descarga-completa.png` - Notificación de descarga completa
8. `play-protect-instalar.png` - Mensaje de Play Protect
9. `administrador-archivos-apk.png` - Administrador de archivos con el APK
10. `tocar-notificacion-descarga.png` - Tocando la notificación
11. `permisos-instalacion.png` - Pantalla de permisos de instalación
12. `boton-instalar.png` - Botón "Instalar"
13. `aplicacion-instalada.png` - Mensaje "Aplicación instalada"
14. `icono-app-menu.png` - Icono en el menú de aplicaciones

### NFC y Configuración
15. `configuracion-nfc.png` - Configuración de NFC
16. `dialogo-activar-nfc.png` - Diálogo "Activar NFC"

### Pantallas Principales
17. `pantalla-bienvenida.png` - Pantalla de bienvenida completa
18. `botones-bienvenida.png` - Botones principales destacados
19. `formulario-registro.png` - Formulario de registro
20. `campo-nombre.png` - Campo nombre con ejemplo
21. `campo-email.png` - Campo email con ejemplo
22. `campo-pin.png` - Campo PIN (6 dígitos)
23. `boton-registrarse.png` - Botón registrarse (habilitado/deshabilitado)
24. `formulario-login.png` - Formulario de login
25. `boton-ingresar-carga.png` - Botón ingresar con indicador de carga
26. `error-autenticacion.png` - Mensaje de error de autenticación
27. `pantalla-principal-home.png` - Pantalla principal completa
28. `encabezado-nombre-usuario.png` - Encabezado con nombre
29. `tarjeta-saldo.png` - Tarjeta de saldo

### Botones y Acciones
30. `boton-cobrar-inactivo.png` - Botón COBRAR inactivo
31. `boton-cobrar-activo.png` - Botón COBRAR activo (verde)
32. `boton-pagar-inactivo.png` - Botón PAGAR inactivo
33. `boton-pagar-activo.png` - Botón PAGAR activo
34. `indicador-modo-inactivo.png` - Indicador modo inactivo
35. `indicador-modo-tarjeta.png` - Indicador modo TARJETA (verde)
36. `indicador-modo-lector.png` - Indicador modo LECTOR (azul)
37. `boton-mis-datos.png` - Botón "Mis Datos"
38. `boton-ver-historial.png` - Botón "Ver Historial"
39. `boton-autocobro-inactivo.png` - Botón autocobro inactivo
40. `boton-autocobro-activo.png` - Botón autocobro activo
41. `boton-cerrar-sesion.png` - Botón "Cerrar Sesión"

### Funcionalidades
42. `dialogo-monto-pago.png` - Diálogo ingresar monto
43. `campo-monto-valido.png` - Campo monto con valor válido
44. `error-monto-invalido.png` - Error de monto inválido
45. `procesando-cobro.png` - Procesando cobro (indicador carga)
46. `cobro-exitoso.png` - Mensaje cobro exitoso
47. `cancelar-cobro.png` - Después de cancelar cobro
48. `error-saldo-insuficiente.png` - Error saldo insuficiente
49. `error-conexion.png` - Error de conexión
50. `procesando-pago.png` - Procesando pago
51. `pago-exitoso.png` - Mensaje pago exitoso
52. `cancelar-pago.png` - Después de cancelar pago
53. `modo-autocobro-activo.png` - Modo autocobro activado
54. `procesando-multiples-cobros.png` - Procesando múltiples cobros

### Saldo e Historial
55. `pantalla-saldo.png` - Pantalla de saldo completa
56. `tarjeta-saldo-principal.png` - Tarjeta de saldo principal
57. `informacion-cuenta.png` - Información de cuenta
58. `indicador-carga-saldo.png` - Indicador de carga
59. `sin-conexion.png` - Pantalla sin conexión
60. `historial-transacciones.png` - Historial completo
61. `lista-transacciones.png` - Lista con múltiples transacciones
62. `tarjeta-transaccion.png` - Tarjeta de transacción individual
63. `indicador-carga-historial.png` - Indicador de carga en historial
64. `sin-transacciones.png` - Mensaje "No hay transacciones aún"
65. `sin-conexion-historial.png` - Sin conexión en historial

### Solución de Problemas
66. `configuracion-nfc-instrucciones.png` - Configuración NFC con instrucciones

## Pasos para Agregar las Imágenes

1. **Toma las capturas de pantalla** de tu dispositivo Android
2. **Guarda las imágenes** en `app/imagenes/` con nombres descriptivos
3. **Busca en el manual** los marcadores `📸 **IMAGEN REQUERIDA**`
4. **Reemplaza cada marcador** con la sintaxis de markdown:
   ```markdown
   ![Descripción](app/imagenes/nombre-archivo.png)
   ```
5. **Opcional:** Agrega una descripción adicional debajo con `*texto en cursiva*`

## Verificación

Después de agregar las imágenes, verifica que:
- ✅ Todas las rutas apuntan a `app/imagenes/`
- ✅ Los nombres de archivo coinciden exactamente (mayúsculas/minúsculas)
- ✅ Los formatos de archivo son `.png`, `.jpg`, `.jpeg` o `.gif`
- ✅ Las imágenes existen en la carpeta antes de referenciarlas

## Tips

- **Usa nombres descriptivos:** `pantalla-bienvenida.png` es mejor que `img1.png`
- **Mantén consistencia:** Usa el mismo estilo de nombres (minúsculas, guiones)
- **Optimiza las imágenes:** Comprime las imágenes para que el manual no sea muy pesado
- **Verifica en GitHub:** Si subes el manual a GitHub, las imágenes también deben estar en el repositorio

