package com.example.utechat.core.common;

import android.content.Context;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.core.os.LocaleListCompat;

import com.example.utechat.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Localized resources for services and repositories that hold an application context. */
public final class AppLanguage {
    private AppLanguage() { }

    public static String tag(Context context) {
        android.os.LocaleList locales = ContextCompat.getContextForLanguage(context).getResources().getConfiguration().getLocales();
        for (int index = 0; index < locales.size(); index++) {
            String language = locales.get(index).getLanguage();
            if ("en".equals(language) || "vi".equals(language)) return language;
        }
        return "vi";
    }

    public static String text(Context context, @StringRes int resource, Object... args) {
        Context localized = ContextCompat.getContextForLanguage(context);
        return args.length == 0 ? localized.getString(resource) : localized.getString(resource, args);
    }

    public static void showPicker(Context context) {
        CharSequence[] choices = {context.getText(R.string.app_language_vietnamese), context.getText(R.string.app_language_english)};
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.app_language)
                .setSingleChoiceItems(choices, "en".equals(tag(context)) ? 1 : 0, (dialog, choice) -> {
                    dialog.dismiss();
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(choice == 1 ? "en" : "vi"));
                })
                .setNegativeButton(R.string.friends_cancel_button, null)
                .show();
    }
}
