---
name: LockerControl
description: Panel neobrutalista para operar alquileres y cobros de casilleros.
colors:
  accent: "#c4e1ea"
  accent-soft: "#e6f1f5"
  focus: "#24627a"
  bg: "#edf2f4"
  surface: "#ffffff"
  surface-muted: "#e5ecef"
  text: "#1b252c"
  muted: "#4c5b64"
  divider: "#c8d5db"
  chart-dark: "#364f63"
  chart-medium: "#4b8698"
  chart-light: "#c99455"
  primary: "#15566d"
  primary-hover: "#104659"
  graphite: "#21303a"
  graphite-hover: "#344956"
  on-dark: "#ffffff"
  on-dark-muted: "#dce8ed"
  sidebar-line: "#576a76"
  success-bg: "#e1f1eb"
  success-text: "#285745"
  warning-bg: "#f7ead6"
  warning-text: "#694617"
  danger-bg: "#f5e2e3"
  danger-text: "#782e36"
typography:
  headline:
    fontFamily: 'system-ui, -apple-system, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif'
    fontSize: "2.5rem"
    fontWeight: 850
    lineHeight: 1.2
    letterSpacing: "-0.025em"
  title:
    fontFamily: 'system-ui, -apple-system, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif'
    fontSize: "1.3125rem"
    fontWeight: 780
    lineHeight: 1.3
    letterSpacing: "-0.015em"
  body:
    fontFamily: 'system-ui, -apple-system, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif'
    fontSize: "1rem"
    lineHeight: 1.6
  metric:
    fontSize: "1.55rem"
    fontWeight: 820
    letterSpacing: "-0.025em"
  label:
    fontSize: "0.82rem"
    fontWeight: 600
    letterSpacing: "0.03em"
rounded:
  control: "6px"
  bar: "2px"
spacing:
  quarter: "0.25rem"
  half: "0.5rem"
  three-quarters: "0.75rem"
  unit: "1rem"
  panel: "1.5rem"
  workspace: "2.5rem"
components:
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-dark}"
    rounded: "{rounded.control}"
    padding: "0.375rem 0.75rem"
  button-primary-hover:
    backgroundColor: "{colors.primary-hover}"
  button-secondary:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.text}"
    rounded: "{rounded.control}"
    padding: "0.375rem 0.75rem"
  button-secondary-hover:
    backgroundColor: "{colors.surface-muted}"
  button-outline-primary:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.text}"
    rounded: "{rounded.control}"
    padding: "0.375rem 0.75rem"
  button-outline-primary-hover:
    backgroundColor: "{colors.accent-soft}"
  button-danger:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.danger-text}"
    rounded: "{rounded.control}"
    padding: "0.375rem 0.75rem"
  button-danger-hover:
    backgroundColor: "{colors.danger-bg}"
  input:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.text}"
    rounded: "{rounded.control}"
    padding: "0.375rem 0.75rem"
  nav-active:
    backgroundColor: "{colors.accent}"
    textColor: "{colors.text}"
    rounded: "{rounded.control}"
    padding: "0.62rem 0.8rem"
  badge-available:
    backgroundColor: "{colors.success-bg}"
    textColor: "{colors.success-text}"
    rounded: "{rounded.control}"
    padding: "0.35em 0.65em"
  panel:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.text}"
    rounded: "{rounded.control}"
    padding: "{spacing.panel}"
  metric-cell:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.text}"
    padding: "1rem 1.2rem"
  metric-cell-highlight:
    backgroundColor: "{colors.accent-soft}"
  control-brand:
    backgroundColor: "{colors.accent}"
    textColor: "{colors.text}"
    rounded: "{rounded.control}"
    width: "2rem"
    height: "2rem"
---

# LockerControl

## Overview

**Creative North Star** · **Panel operativo neobrutalista**

LockerControl usa fondos gris plomo claros, líneas de tinta y tipografía de alto peso para ordenar controles, saldos y listados. El encabezado identifica la sección. Las acciones de registro aparecen junto al listado que modifican.

La navegación usa gris plomo oscuro con texto blanco. Los paneles, el acceso y los diálogos usan superficies claras y bordes firmes. Los listados mantienen una densidad que permite comparar registros, y cada estado o importe se puede leer directamente.

**Key Characteristics**

- Azul petróleo, gris plomo y blanco.
- Bordes definidos y sombras sólidas desplazadas.
- Listados compactos con estados escritos e importes tabulares.
- Navegación lateral persistente en escritorio y desplegable en móvil.

## Colors

### Primary

- **Azul petróleo** identifica las acciones principales. El menú usa gris plomo oscuro. Ambas superficies llevan texto blanco.
- **Azul claro** distingue la opción activa del menú, junto con su borde y el atributo `aria-current`.
- El foco usa un contorno azul petróleo en superficies claras y blanco sobre la navegación.

### Semantic

- Los estados y avisos incluyen texto visible. El verde acompaña confirmaciones, el ámbar señala advertencias y el rojo distingue errores.
- Las gráficas usan plomo azulado, azul suave y ocre. Cada serie tiene una etiqueta y un valor visibles.

### Neutral

- El gris perla cubre el área de trabajo. El blanco se reserva para el encabezado, los paneles y los formularios. El gris suave separa los encabezados de tabla del resto de las filas.

## Typography

- La familia del sistema cubre toda la interfaz y mantiene disponibles las fuentes con la aplicación fuera de línea.
- El encabezado principal pesa 850 y mide 2.5 rem. Bajo 576 px se reduce a 2 rem. Los títulos de sección y el cuerpo mantienen las proporciones indicadas en los tokens.
- Las métricas usan cifras tabulares y peso 820. Las etiquetas de la franja de métricas y los encabezados de columna usan mayúsculas y espaciado entre letras.
- Los importes muestran dos decimales y se identifican como BOB mediante la etiqueta del valor o el encabezado de la columna. Las tablas alinean los importes a la derecha para compararlos.

## Layout

- Desde 992 px, el menú lateral de 15 rem se puede contraer con un botón en el encabezado. El pie del menú muestra el usuario junto al cierre de sesión. El ancho máximo del área de trabajo es 1320 px.
- El encabezado persistente muestra el título, el contexto y el control de navegación. Bajo 992 px, el botón de menú abre el panel lateral superpuesto. Las acciones de registro se ubican en las barras de herramientas de las tablas. Los filtros comparten altura y pasan a dos filas cuando el ancho disponible lo requiere.
- Desde 768 px, las métricas se alinean en una fila. En pantallas estrechas, las dos primeras métricas de pagos y deudas comparten una fila y la tercera ocupa todo el ancho. Inicio presenta cuatro tarjetas de métricas, una comparación de importes en columnas y un anillo con la distribución de casilleros. Los importes y recuentos tienen etiquetas visibles.
- En móviles, los controles compactos y los enlaces del menú alcanzan 44 px de alto. Se reduce el espacio interno de las tablas bajo 576 px y se permite su desplazamiento horizontal cuando el contenido lo requiere.
- El formulario de acceso se centra y ocupa hasta 27 rem de ancho.

## Elevation & Depth

Los paneles, las franjas de métricas y los diálogos usan la sombra sólida de tinta de 4 px. Los botones, la marca y el enlace activo del menú usan la de 2 px. Las dos sombras se desplazan en diagonal hacia abajo y a la derecha.

Al pulsar un botón habilitado, el control avanza 2 px en cada eje y se suprime la sombra. Los cambios de fondo y de pulsación duran 150 ms, con movimiento reducido según la preferencia del usuario. El foco se reconoce por un contorno azul petróleo de 2 px con 3 px de separación.

## Shapes

Los paneles, diálogos, botones, campos y estados comparten esquinas de 6 px. El borde de tinta de 2 px define los controles y los límites principales. Las etiquetas de estado usan un borde de 1 px del mismo color que su texto. Los separadores de la franja de métricas son líneas finas y las barras de datos tienen esquinas de 2 px.

## Components

### Acciones

El botón principal usa relleno azul petróleo y texto blanco. Los secundarios parten de blanco y su fondo cambia con el puntero. Las acciones de riesgo incluyen texto explícito y usan rojo suave al recibir el puntero. Los botones deshabilitados usan fondo gris plomo y una superficie plana.

### Campos y validación

El campo se distingue por su borde de tinta y la etiqueta permanece visible al escribir. El foco aplica un borde azul petróleo y un fondo azul claro. En el acceso, los dos campos se agrupan en un mismo marco con un separador y se destaca la fila activa. Los errores del formulario aparecen junto al campo correspondiente o como aviso visible del formulario.

### Paneles, diálogos y métricas

Los paneles agrupan datos y acciones de una misma tarea. Los diálogos comparten su contorno y sombra, con cabecera azul claro y pie de color gris perla. La franja de métricas coloca el valor entre una etiqueta breve y su contexto. Las gráficas de progreso acompañan cifras y etiquetas disponibles en texto.

### Navegación

El enlace correspondiente a la ruta actual combina azul claro, borde de tinta, peso tipográfico y `aria-current="page"`. En pantallas estrechas se abre un panel lateral desde el botón de menú. El enlace de salto permite acceder directamente al contenido principal con el teclado.

### Tablas y estados

Los encabezados identifican los campos y las unidades. Las etiquetas escriben el estado completo. Cada listado distingue una colección vacía de una búsqueda sin coincidencias.

## Do's and Don'ts

### Do

- Sirve Bootstrap, JavaScript y estilos desde la aplicación. Usa las fuentes del sistema y los SVG en línea del proyecto.
- Mantén visibles las etiquetas, los mensajes de validación, los estados textuales y el foco de teclado.
- Revisa las vistas en escritorio y móvil con datos sintéticos y conserva capturas en las evidencias del proyecto.

### Don't

- Evita expresar un estado, una alerta o un saldo exclusivamente con color.
- Evita cifras de muestra en el panel en ejecución. Vincula sus métricas con los registros de la aplicación.
- Evita introducir CDN o recursos remotos necesarios para operar la interfaz.
