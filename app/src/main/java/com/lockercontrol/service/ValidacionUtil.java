package com.lockercontrol.service;

import java.time.LocalDate;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.util.StringUtils;

/**
 * Reglas de validacion y sanitizacion para exigir datos reales de ciudadanos en Bolivia y evitar basura en BD.
 */
public final class ValidacionUtil {

    // RU (7-10 digitos), CI boliviano (6-8 digitos con opcion de extension -LP/-CB/etc.) o codigo EST-/RU-
    public static final String REGEX_CODIGO_ESTUDIANTE =
            "^(?:(?:EST|RU|est|ru)-[A-Za-z0-9-]{1,25}|[1-9][0-9]{5,9}(?:-(?:LP|CB|SC|OR|PT|TJ|CH|BE|PD|lp|cb|sc|or|pt|tj|ch|be|pd|[0-9][A-Za-z]))?)$";

    // Al menos nombre y apellido con letras validas en espanol (sin numeros ni simbolos)
    public static final String REGEX_NOMBRE =
            "^(?=.{5,120}$)[\\p{L}]{2,}(?:[.'-][\\p{L}]+)*(?:\\s+(?:[\\p{L}]{1,3}\\s+)*[\\p{L}]{2,}(?:[.'-][\\p{L}]+)*)+$";

    public static final String REGEX_CORREO =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";

    // Telefono de Bolivia: celular (6/7 + 7 digitos) o fijo (2/3/4 + 6 o 7 digitos), con o sin +591
    public static final String REGEX_TELEFONO =
            "^(?:\\+?591[\\s-]?)?(?:[67][0-9]{7}|[234][0-9]{6,7})$";

    public static final String REGEX_CODIGO_CASILLERO =
            "^(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9_-]{3,20}$";

    public static final String REGEX_UBICACION =
            "^(?=.*\\p{L}{2,})[\\p{L}\\p{N}\\s.,#-]{3,100}$";

    public static final String REGEX_OBSERVACION =
            "^(?=.*[\\p{L}\\p{N}]{2,})[\\p{L}\\p{N}\\s.,;:()/#-]{2,200}$";

    public static final String REGEX_USERNAME =
            "^(?=.*[A-Za-z])[A-Za-z0-9._-]{3,60}$";

    public static final String REGEX_PASSWORD_SEGURA =
            "^(?=.*[A-Za-z])(?=.*[0-9])\\S{6,100}$";

    private static final Pattern P_CODIGO_EST = Pattern.compile(REGEX_CODIGO_ESTUDIANTE);
    private static final Pattern P_NOMBRE = Pattern.compile(REGEX_NOMBRE);
    private static final Pattern P_CORREO = Pattern.compile(REGEX_CORREO);
    private static final Pattern P_TELEFONO_LIMPIO = Pattern.compile(REGEX_TELEFONO);
    private static final Pattern P_CODIGO_CAS = Pattern.compile(REGEX_CODIGO_CASILLERO);
    private static final Pattern P_UBICACION = Pattern.compile(REGEX_UBICACION);
    private static final Pattern P_OBSERVACION = Pattern.compile(REGEX_OBSERVACION);
    private static final Pattern P_USERNAME = Pattern.compile(REGEX_USERNAME);
    private static final Pattern P_REPETICION = Pattern.compile("(.)\\1{3,}", Pattern.CASE_INSENSITIVE);
    private static final Set<String> DOMINIOS_DESCARTABLES = Set.of("test.com", "example.com", "mailinator.com", "yopmail.com");

    private ValidacionUtil() {
    }

    public static String normalizarEspacios(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.trim().replaceAll("\\s+", " ");
    }

    public static String validarCodigoEstudiante(String raw) {
        String valor = raw == null ? "" : raw.trim().toUpperCase();
        if (!StringUtils.hasText(valor)) {
            throw new ReglaNegocioException("El código del estudiante es obligatorio.");
        }
        if (!P_CODIGO_EST.matcher(valor).matches() || tieneDigitosRepetidos(valor)) {
            throw new ReglaNegocioException(
                    "Ingrese un RU (6–10 dígitos), CI boliviano (ej. 8452310-LP) o código EST- válido.");
        }
        return valor;
    }

    public static String validarNombre(String raw, String campo) {
        String valor = normalizarEspacios(raw);
        if (!StringUtils.hasText(valor)) {
            throw new ReglaNegocioException("El " + campo + " es obligatorio.");
        }
        if (!P_NOMBRE.matcher(valor).matches() || P_REPETICION.matcher(valor).find()) {
            throw new ReglaNegocioException(
                    "Ingrese nombre y apellido reales (solo letras, mínimo 2 palabras, sin caracteres repetidos).");
        }
        return valor;
    }

    public static String validarCorreoOpcional(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String valor = raw.trim().toLowerCase();
        if (valor.length() > 120 || valor.contains("..") || !P_CORREO.matcher(valor).matches()) {
            throw new ReglaNegocioException("Ingrese un correo electrónico real válido (ej. nombre@dominio.edu.bo).");
        }
        String dominio = valor.substring(valor.indexOf('@') + 1);
        if (DOMINIOS_DESCARTABLES.contains(dominio)) {
            throw new ReglaNegocioException("El dominio de correo '" + dominio + "' no está permitido.");
        }
        return valor;
    }

    public static String validarTelefonoOpcional(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String compacto = raw.trim().replaceAll("[\\s-]+", "");
        if (!P_TELEFONO_LIMPIO.matcher(compacto).matches()) {
            throw new ReglaNegocioException(
                    "Ingrese un teléfono válido de Bolivia: celular (6 o 7 + 7 dígitos) o fijo (2, 3 o 4), opcional +591.");
        }
        String sinPrefijo = compacto.startsWith("+591")
                ? compacto.substring(4)
                : compacto.startsWith("591") && compacto.length() >= 10 ? compacto.substring(3) : compacto;
        if (tieneDigitosRepetidos(sinPrefijo)) {
            throw new ReglaNegocioException("El número telefónico no puede consistir en un mismo dígito repetido.");
        }
        return compacto.startsWith("+591") ? "+591 " + sinPrefijo : sinPrefijo;
    }

    public static String validarCodigoCasillero(String raw) {
        String valor = raw == null ? "" : raw.trim().toUpperCase();
        if (!StringUtils.hasText(valor)) {
            throw new ReglaNegocioException("El código del casillero es obligatorio.");
        }
        if (!P_CODIGO_CAS.matcher(valor).matches()) {
            throw new ReglaNegocioException(
                    "El código del casillero debe combinar letras y números (3 a 20 caracteres, ej. CAS-A01).");
        }
        return valor;
    }

    public static String validarUbicacion(String raw) {
        String valor = normalizarEspacios(raw);
        if (!StringUtils.hasText(valor)) {
            throw new ReglaNegocioException("La ubicación del casillero es obligatoria.");
        }
        if (!P_UBICACION.matcher(valor).matches() || P_REPETICION.matcher(valor).find()) {
            throw new ReglaNegocioException(
                    "La ubicación debe describir un lugar real (ej. Bloque A - Piso 1).");
        }
        return valor;
    }

    public static String validarObservacionOpcional(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String valor = normalizarEspacios(raw);
        if (valor.length() > 200) {
            throw new ReglaNegocioException("La observación no puede superar 200 caracteres.");
        }
        if (!P_OBSERVACION.matcher(valor).matches() || P_REPETICION.matcher(valor).find()) {
            throw new ReglaNegocioException("La observación debe contener texto descriptivo válido.");
        }
        return valor;
    }

    public static void validarRangoFechasAlquiler(LocalDate inicio, LocalDate fin) {
        if (inicio == null || fin == null) {
            throw new ReglaNegocioException("Las fechas de inicio y fin son obligatorias.");
        }
        if (inicio.getYear() < 2020 || fin.getYear() > 2050) {
            throw new ReglaNegocioException("Las fechas del alquiler deben estar entre los años 2020 y 2050.");
        }
        if (fin.isBefore(inicio)) {
            throw new ReglaNegocioException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }
    }

    public static String validarUsername(String raw) {
        String valor = raw == null ? "" : raw.trim().toLowerCase();
        if (!StringUtils.hasText(valor)) {
            throw new ReglaNegocioException("El nombre de usuario es obligatorio.");
        }
        if (!P_USERNAME.matcher(valor).matches() || P_REPETICION.matcher(valor).find()) {
            throw new ReglaNegocioException(
                    "El usuario debe tener 3 a 60 caracteres con letras, números, punto o guiones.");
        }
        return valor;
    }

    public static String validarPassword(String raw) {
        if (!StringUtils.hasText(raw) || !raw.equals(raw.trim())) {
            throw new ReglaNegocioException("La contraseña no debe estar vacía ni tener espacios al inicio o final.");
        }
        if (!Pattern.matches(REGEX_PASSWORD_SEGURA, raw)) {
            throw new ReglaNegocioException(
                    "La contraseña debe tener 6 a 100 caracteres, sin espacios, e incluir letras y números.");
        }
        return raw;
    }

    private static boolean tieneDigitosRepetidos(String valor) {
        String digitos = valor.replaceAll("[^0-9]", "");
        if (digitos.length() < 6) {
            return false;
        }
        char primero = digitos.charAt(0);
        for (int i = 1; i < digitos.length(); i++) {
            if (digitos.charAt(i) != primero) {
                return false;
            }
        }
        return true;
    }
}
