package com.jalgoz.sendaverde.utils;

import android.content.Context;
import android.util.Patterns;

import com.google.android.material.textfield.TextInputEditText;
import com.jalgoz.sendaverde.R;

public class Validators {
    public static String validText(TextInputEditText editText, int maxLenght, int minLenght, boolean isRequired, Context context) {
        String text = editText.getText().toString().trim();

        if (text.isEmpty() && isRequired) {
            return context.getString(R.string.required);
        }

        if (text.matches(".*[0-9].*")) {
            return context.getString(R.string.not_number);
        }

        if (text.matches(".*[@#$_&+()/*\"\':;!?.,~`|={}><]")) {
            return context.getString(R.string.not_especial_character);
        }

        return validLenght(editText, maxLenght, minLenght, context);
    }

    public static String validEmail(TextInputEditText editText, Context context) {
        String emailText = editText.getText().toString().trim();

        if (emailText.isEmpty()) {
            return context.getString(R.string.required);
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(emailText).matches()) {
            return context.getString(R.string.invalid_email);
        }

        return null;
    }

    public static String validPassword(TextInputEditText editText, int maxLenght, int minLenght, Context context) {
        String passwordText = editText.getText().toString().trim();

        if (passwordText.isEmpty()) {
            return context.getString(R.string.required);
        }

        if (!passwordText.matches(".*[A-Z].*")) {
            return context.getString(R.string.one_uppercase);
        }

        if (!passwordText.matches(".*[a-z].*")) {
            return context.getString(R.string.one_lowercase);
        }

        return validLenght(editText, maxLenght, minLenght, context);
    }

    public static String validPhone(TextInputEditText editText, Context context) {
        String text = editText.getText().toString().trim();

        if (!text.isEmpty() && text.length() != 8) {
            return context.getString(R.string.phone_number);
        }

        return null;
    }

    public static String validLenght(TextInputEditText editText, int maxLenght, int minLenght, Context context) {
        String text = editText.getText().toString().trim();

        if (text.length() > maxLenght) {
            String message = context.getString(R.string.max) + " " + maxLenght + " " + context.getString(R.string.character);
            return message;
        }

        if (text.length() < minLenght) {
            String message = context.getString(R.string.min) + " " + minLenght + " " + context.getString(R.string.character);
            return message;
        }

        return null;
    }
}
