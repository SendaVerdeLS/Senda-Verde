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

    public static final String SPECIE_ID = "idEspecie";
    public static final String SPECIE_CODE_QR = "codigoQR";
    public static final String SPECIE_NAME = "nombre";
    public static final String SPECIE = "especie";
    public static final String SPECIE_NAME_SCI = "nombreCientifico";
    public static final String SPECIE_SIZE = "tamanio";
    public static final String SPECIE_FEEDING = "comida";
    public static final String SPECIE_GESTATION_PERIOD = "periodoGestacion";
    public static final String SPECIE_THREAT = "amezana";
    public static final String SPECIE_STATE_CONSERVATION = "estadoConservacion";
    public static final String SPECIE_HISTORY = "historia";
    public static final String SPECIE_FUN_FACTS = "datosCuriosos";
    public static final String SPECIE_CREATION_DATE = "fechaCreacion";
    public static final String SPECIE_SEX = "sexo";
    public static final String SPECIE_ORDER = "ordenAlimenticio";
    public static final String SPECIE_LOCATION = "ubicacion";
    public static final String SPECIE_IMAGE = "imagen";
    public static final String SPECIE_AGE = "edad";
    public static final String SPECIE_VIEWS = "vistas";
    public static final String SPECIE_LIFE_EXPECTANCY = "expectativaVida";
    public static final String SPECIE_ENABLED = "habilitado";
    public static final String SPECIE_TYPE_DATA = "tipoDato";
    public static final String SPECIE_DATA = "specie_data";

    // Variables para controlar el máximo o mínimo de un texto
    public static final int MAX_AGE = 99;
    public static final int ZERO = 0;
    public static final int NULL = -1;
    public static final int ONE_COLUMN = 1;
    public static final int TWO_COLUMNS = 2;
    public static final String EMPTY = "Vacio";
}
