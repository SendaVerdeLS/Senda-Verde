package com.jalgoz.sendaverde.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.webkit.MimeTypeMap;
import android.widget.Toast;

import com.jalgoz.sendaverde.MainActivity;
import com.jalgoz.sendaverde.R;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Methods {
    // Obtener fecha actual
    public static String currentDate () {
        Date date = new Date(); // Obtenemos la fecha actual
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd 'de' MMMM 'del' yyyy"); // Le damos el formato a la fecha
        String stringDate = simpleDateFormat.format(date); // Convertimos a string la fecha

        return stringDate;
    }

    public static String getExtensionFile (Uri uri, Context context) {
        ContentResolver contentResolver = context.getContentResolver();
        MimeTypeMap mimeTypeMap = MimeTypeMap.getSingleton();

        // Obtemos el extension el archivo de tipo uri
        return mimeTypeMap.getExtensionFromMimeType(context.getContentResolver().getType(uri));
    }
}
