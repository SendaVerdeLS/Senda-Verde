package com.jalgoz.sendaverde.utils;

import android.content.Context;
import android.content.res.Resources;

import com.jalgoz.sendaverde.R;

public class Constants {
    // Nivel Admins
    public static final int ADMIN = 1;
    public static final int SUPER_ADMIN = 2;

    // Las referencias a las Bases de Datos de Firebase
    public static final String DATABASE_ADMIN = "ADMINISTRADORES";
    public static final String STORAGE_ADMIN = "Administradores_imagenes/imagen_";

    // Si se hace algún cambio en las llaves de la base de datos admin, cambiar igual acá
    public static final String ADMIN_NAME = "nombre";
    public static final String ADMIN_LAST_NAME = "apellido";
    public static final String ADMIN_PASSWORD = "contrasenia";
    public static final String ADMIN_DATE_CREATION = "fechaCreacion";
    public static final String ADMIN_EMAIL = "email";
    public static final String ADMIN_PHONE = "celular";
    public static final String ADMIN_PHOTO = "foto";
    public static final String ADMIN_ROLE = "rol";
    public static final String ADMIN_UID = "uid";
    public static final String ADMIN_LEVEL = "nivel";

    // Las referencias a las Bases de Datos de Firebase
    public static final String DATABASE_SPECIE = "ESPECIES";
    public static final String STORAGE_SPECIE = "Especies_imagenes/imagen_";

    // Variables para controlar el máximo o mínimo de un texto
    public static final int MAX_AGE = 99;
    public static final int ZERO = 0;
}
