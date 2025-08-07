package com.budgetwise.campusexpensemanager.utils;

import android.content.Context;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Utility class for common UI operations across the application.
 * Provides centralized UI helper methods to reduce code duplication.
 */
public final class UIUtils {
    
    // Prevent instantiation
    private UIUtils() {}
    
    /**
     * Safely sets text on a TextView
     */
    public static void setTextViewText(@Nullable TextView textView, @NonNull String text) {
        if (textView != null) {
            textView.setText(text);
        }
    }
    
    /**
     * Safely sets text on a TextView with format
     */
    public static void setTextViewText(@Nullable TextView textView, @NonNull String format, Object... args) {
        if (textView != null) {
            textView.setText(String.format(format, args));
        }
    }
    
    /**
     * Safely sets visibility on a View
     */
    public static void setViewVisibility(@Nullable View view, int visibility) {
        if (view != null) {
            view.setVisibility(visibility);
        }
    }
    
    /**
     * Safely shows a View
     */
    public static void showView(@Nullable View view) {
        setViewVisibility(view, View.VISIBLE);
    }
    
    /**
     * Safely hides a View
     */
    public static void hideView(@Nullable View view) {
        setViewVisibility(view, View.GONE);
    }
    
    /**
     * Safely enables/disables a View
     */
    public static void setViewEnabled(@Nullable View view, boolean enabled) {
        if (view != null) {
            view.setEnabled(enabled);
        }
    }
    
    /**
     * Safely gets text from TextInputEditText
     */
    public static String getTextInputText(@Nullable TextInputEditText textInput) {
        if (textInput != null && textInput.getText() != null) {
            return textInput.getText().toString().trim();
        }
        return AppConstants.DEFAULT_STRING;
    }
    
    /**
     * Safely sets text on TextInputEditText
     */
    public static void setTextInputText(@Nullable TextInputEditText textInput, @NonNull String text) {
        if (textInput != null) {
            textInput.setText(text);
        }
    }
    
    /**
     * Safely sets error on TextInputLayout
     */
    public static void setTextInputError(@Nullable TextInputLayout textInputLayout, @Nullable String error) {
        if (textInputLayout != null) {
            textInputLayout.setError(error);
        }
    }
    
    /**
     * Safely clears error on TextInputLayout
     */
    public static void clearTextInputError(@Nullable TextInputLayout textInputLayout) {
        setTextInputError(textInputLayout, null);
    }
    
    /**
     * Safely enables/disables a MaterialButton
     */
    public static void setButtonEnabled(@Nullable MaterialButton button, boolean enabled) {
        if (button != null) {
            button.setEnabled(enabled);
        }
    }
    
    /**
     * Safely sets text on MaterialButton
     */
    public static void setButtonText(@Nullable MaterialButton button, @NonNull String text) {
        if (button != null) {
            button.setText(text);
        }
    }
    
    /**
     * Shows a short toast message
     */
    public static void showShortToast(@NonNull Context context, @NonNull String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Shows a long toast message
     */
    public static void showLongToast(@NonNull Context context, @NonNull String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }
    
    /**
     * Shows a toast message with custom duration
     */
    public static void showToast(@NonNull Context context, @NonNull String message, int duration) {
        Toast.makeText(context, message, duration).show();
    }
    
    /**
     * Shows a success toast message
     */
    public static void showSuccessToast(@NonNull Context context, @NonNull String message) {
        showShortToast(context, message);
    }
    
    /**
     * Shows an error toast message
     */
    public static void showErrorToast(@NonNull Context context, @NonNull String message) {
        showLongToast(context, message);
    }
    
    /**
     * Shows a warning toast message
     */
    public static void showWarningToast(@NonNull Context context, @NonNull String message) {
        showLongToast(context, message);
    }
    
    /**
     * Shows a confirmation dialog
     */
    public static void showConfirmationDialog(@NonNull Context context, 
                                            @NonNull String title, 
                                            @NonNull String message,
                                            @NonNull String positiveText,
                                            @NonNull String negativeText,
                                            @NonNull Runnable onPositiveClick,
                                            @Nullable Runnable onNegativeClick) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(positiveText, (dialog, which) -> onPositiveClick.run())
                .setNegativeButton(negativeText, (dialog, which) -> {
                    if (onNegativeClick != null) {
                        onNegativeClick.run();
                    }
                })
                .setCancelable(false)
                .show();
    }
    
    /**
     * Shows a simple confirmation dialog with default texts
     */
    public static void showConfirmationDialog(@NonNull Context context,
                                            @NonNull String title,
                                            @NonNull String message,
                                            @NonNull Runnable onConfirm) {
        showConfirmationDialog(context, title, message, "OK", "Cancel", onConfirm, null);
    }
    
    /**
     * Shows a delete confirmation dialog
     */
    public static void showDeleteConfirmationDialog(@NonNull Context context,
                                                  @NonNull String itemName,
                                                  @NonNull Runnable onDelete) {
        showConfirmationDialog(
                context,
                "Delete Confirmation",
                "Are you sure you want to delete this " + itemName + "?",
                "Delete",
                "Cancel",
                onDelete,
                null
        );
    }
    
    /**
     * Shows an error dialog
     */
    public static void showErrorDialog(@NonNull Context context,
                                     @NonNull String title,
                                     @NonNull String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .setCancelable(false)
                .show();
    }
    
    /**
     * Shows a simple error dialog
     */
    public static void showErrorDialog(@NonNull Context context, @NonNull String message) {
        showErrorDialog(context, "Error", message);
    }
    
    /**
     * Shows an info dialog
     */
    public static void showInfoDialog(@NonNull Context context,
                                    @NonNull String title,
                                    @NonNull String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .setCancelable(true)
                .show();
    }
    
    /**
     * Shows a simple info dialog
     */
    public static void showInfoDialog(@NonNull Context context, @NonNull String message) {
        showInfoDialog(context, "Information", message);
    }
    
    /**
     * Formats currency amount
     */
    public static String formatCurrency(double amount) {
        return String.format(AppConstants.CURRENCY_FORMAT, amount);
    }
    
    /**
     * Formats percentage
     */
    public static String formatPercentage(double percentage) {
        return String.format(AppConstants.PERCENTAGE_FORMAT, percentage);
    }
    
    /**
     * Formats decimal number
     */
    public static String formatDecimal(double number) {
        return String.format(AppConstants.DECIMAL_FORMAT, number);
    }
    
    /**
     * Formats integer
     */
    public static String formatInteger(int number) {
        return String.format(AppConstants.INTEGER_FORMAT, number);
    }
    
    /**
     * Parses currency string to double
     */
    public static double parseCurrency(String currencyString) {
        if (currencyString == null || currencyString.isEmpty()) {
            return AppConstants.DEFAULT_AMOUNT;
        }
        
        try {
            // Remove currency symbols and commas
            String cleanString = currencyString.replace("$", "").replace(",", "");
            
            // Handle loading text
            if (cleanString.equals(AppConstants.LOADING_TEXT)) {
                return AppConstants.DEFAULT_AMOUNT;
            }
            
            return Double.parseDouble(cleanString);
        } catch (NumberFormatException e) {
            return AppConstants.DEFAULT_AMOUNT;
        }
    }
    
    /**
     * Validates and formats currency input
     */
    public static String validateAndFormatCurrency(String input) {
        if (input == null || input.isEmpty()) {
            return AppConstants.DEFAULT_CURRENCY;
        }
        
        try {
            double amount = parseCurrency(input);
            if (ValidationUtils.isValidAmount(amount)) {
                return formatCurrency(amount);
            } else {
                return AppConstants.DEFAULT_CURRENCY;
            }
        } catch (Exception e) {
            return AppConstants.DEFAULT_CURRENCY;
        }
    }
    
    /**
     * Checks if a string is empty or null
     */
    public static boolean isEmpty(@Nullable String text) {
        return text == null || text.trim().isEmpty();
    }
    
    /**
     * Checks if a string is not empty
     */
    public static boolean isNotEmpty(@Nullable String text) {
        return !isEmpty(text);
    }
    
    /**
     * Safely converts string to double
     */
    public static double parseDouble(@Nullable String text, double defaultValue) {
        if (isEmpty(text)) {
            return defaultValue;
        }
        
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Safely converts string to int
     */
    public static int parseInt(@Nullable String text, int defaultValue) {
        if (isEmpty(text)) {
            return defaultValue;
        }
        
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Safely converts string to long
     */
    public static long parseLong(@Nullable String text, long defaultValue) {
        if (isEmpty(text)) {
            return defaultValue;
        }
        
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
} 