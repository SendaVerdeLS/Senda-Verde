package com.jalgoz.sendaverde.utils;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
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

    public static void textChangeListener(TextInputEditText editText, TextInputLayout inputLayout, Context context, int maxLenghtText, int minLenghtText) {
        /*editText.setOnFocusChangeListener((view, focused) -> {
            if (!focused) {
                inputLayout.setHelperText(validText(editText, 50, true));
            }
        });*/

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                inputLayout.setHelperText(validText(editText, maxLenghtText, minLenghtText, true, context));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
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

    public static void emailTextChangeListener (TextInputEditText editText, TextInputLayout inputLayout, Context context) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                inputLayout.setHelperText(validEmail(editText, context));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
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

    public static void passwordTextChangeListener (TextInputEditText editText, TextInputLayout inputLayout, Context context) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                inputLayout.setHelperText(validPassword(editText, Constants.MAX_PASSWORD, Constants.MIN_PASSWORD, context));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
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
