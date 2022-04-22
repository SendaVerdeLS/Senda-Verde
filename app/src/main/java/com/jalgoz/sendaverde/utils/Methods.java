package com.jalgoz.sendaverde.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Methods {

    // Obtener fecha actual
    public static String currentDate () {
        Date date = new Date(); // Obtenemos la fecha actual
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd 'de' MMMM 'del' yyyy"); // Le damos el formato a la fecha
        String stringDate = simpleDateFormat.format(date); // Convertimos a string la fecha

        return  stringDate;
    }
}
