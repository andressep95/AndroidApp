# Conexión ADB por WiFi — Terminal POS

Guía para conectar un terminal POS Android al entorno de desarrollo via WiFi para desplegar y depurar la app desde Android Studio.

## Requisitos

- Mac con Homebrew instalado
- Terminal POS con Android 11 o superior
- Ambos dispositivos en la misma red WiFi

## Instalación de ADB (solo primera vez)

```bash
brew install android-platform-tools
```

## Configurar el terminal POS (solo primera vez)

1. En el terminal ir a **Ajustes → Opciones de Desarrollador**
2. Activar **Depuración USB** (toggle)
3. Activar **Depuración inalámbrica** (toggle)
4. En el popup "¿Permitir depuración inalámbrica en esta red?" → **Permitir**

> Si no aparece "Opciones de Desarrollador", ir a **Ajustes → Acerca del dispositivo** y tocar **Número de compilación** 7 veces seguidas.

## Vincular dispositivo (solo primera vez por red)

1. Entrar al menú **Depuración inalámbrica** en el terminal
2. Tocar **"Vincular dispositivo con código de vinculación"**
3. El terminal mostrará una IP:puerto temporal y un código de 6 dígitos

En el Mac:

```bash
adb pair <IP>:<puerto_vinculacion>
# Ejemplo: adb pair 192.168.100.194:35935
# Ingresar el código de 6 dígitos cuando lo pida
```

Resultado esperado:
```
Successfully paired to 192.168.100.194:35935 [guid=adb-XXXX...]
```

## Conectar (cada sesión)

En la pantalla principal de **Depuración inalámbrica** del terminal, tomar nota de la IP y puerto de conexión.

```bash
adb connect <IP>:<puerto_conexion>
# Ejemplo: adb connect 192.168.100.194:46807
```

Verificar conexión:

```bash
adb devices
# Debe mostrar el dispositivo como "device"
```

## Desplegar desde Android Studio

1. Asegurarse de que `adb devices` muestra el terminal
2. En Android Studio seleccionar el dispositivo en el dropdown superior (`192.168.X.X:XXXXX`)
3. Presionar **Run** (▶) o `Ctrl+R`

## Reconectar si se pierde la conexión

```bash
adb connect 192.168.100.194:46807
```

> El puerto puede cambiar cada vez que se reactiva la Depuración inalámbrica en el terminal. Si falla, revisar el puerto actual en **Ajustes → Opciones de Desarrollador → Depuración inalámbrica**.

## Comandos útiles

```bash
# Ver dispositivos conectados
adb devices

# Instalar APK manualmente
adb install app/build/outputs/apk/debug/app-debug.apk

# Ver logs en tiempo real
adb logcat

# Filtrar logs por tag
adb logcat -s "MiTag"

# Abrir shell en el dispositivo
adb shell

# Ver modelo del dispositivo
adb shell getprop ro.product.model

# Ver versión de Android
adb shell getprop ro.build.version.release
```
