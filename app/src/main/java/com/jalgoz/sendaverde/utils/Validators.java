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

    public static void textChangeListener(TextInputEditText editText, TextInputLayout inputLayout, Context context, int maxLenghtText,
                                          int minLenghtText, boolean isRequired) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                inputLayout.setHelperText(validText(editText, maxLenghtText, minLenghtText, isRequired, context));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    public static String validTextCustom(TextInputEditText editText, int maxLenght, int minLenght, boolean isRequired, Context context,
                                         boolean haveNumber, boolean haveSpecialC) {
        String text = editText.getText().toString().trim();

        if (text.isEmpty() && isRequired) {
            return context.getString(R.string.required);
        }

        if (text.matches(".*[0-9].*") && !haveNumber) {
            return context.getString(R.string.not_number);
        }

        if (text.matches(".*[@#$_&+()/*\"\':;!?~`|={}><]") && !haveSpecialC) {
            return context.getString(R.string.not_especial_character);
        }

        return validLenght(editText, maxLenght, minLenght, context);
    }

    public static void textChangeListener2(TextInputEditText editText, TextInputLayout inputLayout, Context context, int maxLenghtText,
                                           int minLenghtText, boolean isRequired,
                                           boolean haveNumber, boolean haveSpecialC) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                inputLayout.setHelperText(validTextCustom(editText, maxLenghtText, minLenghtText, isRequired, context, haveNumber, haveSpecialC));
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
                inputLayout.setHelperText(validPassword(editText, context.getResources().getInteger(R.integer.max_password),
                        context.getResources().getInteger(R.integer.min_password), context));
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

    public static void phoneTextChangeListener(TextInputEditText editText, TextInputLayout inputLayout,Context context) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                inputLayout.setHelperText(validPhone(editText, context));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    public static String validNumber(TextInputEditText editText, Context context, int max, int min, boolean isRequired) {
        String text = editText.getText().toString().trim();

        if (!text.isEmpty()) {
            int value = Integer.parseInt(editText.getText().toString().trim());

            if (value < min)
                return context.getString(R.string.value_min) + " " + min;

            if (value > max)
                return context.getString(R.string.value_max) + " " + max;
        }

        if (text.isEmpty() && isRequired) {
            return context.getString(R.string.required);
        }

        return null;
    }

    public static void numberTextChangeListener(TextInputLayout inputLayout, TextInputEditText editText, Context context,
                                                int max, int min, boolean isRequired) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                inputLayout.setHelperText(validNumber(editText, context, max, min, isRequired));
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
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
