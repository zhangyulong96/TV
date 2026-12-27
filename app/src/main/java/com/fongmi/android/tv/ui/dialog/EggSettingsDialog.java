package com.fongmi.android.tv.ui.dialog;

import android.app.Activity;
import android.text.InputType;
import android.widget.EditText;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.api.config.VodConfig;
import com.fongmi.android.tv.impl.Callback;
import com.fongmi.android.tv.setting.EasterEgg;
import com.fongmi.android.tv.setting.Setting;
import com.fongmi.android.tv.utils.Notify;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class EggSettingsDialog {

    public static void show(Activity activity) {
        EasterEgg.ensureAdultUrl();
        boolean[] checked = {Setting.isShowNormal(), Setting.isShowAdult()};
        String[] items = {activity.getString(R.string.egg_show_normal), activity.getString(R.string.egg_show_adult)};
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.egg_settings)
                .setMultiChoiceItems(items, checked, (dialog, which, isChecked) -> checked[which] = isChecked)
                .setNeutralButton(R.string.egg_adult_config, (dialog, which) -> showUrlDialog(activity))
                .setNegativeButton(R.string.dialog_negative, null)
                .setPositiveButton(R.string.dialog_positive, (dialog, which) -> {
                    if (!checked[0] && !checked[1]) {
                        Notify.show(R.string.egg_at_least_one);
                        return;
                    }
                    Setting.putShowNormal(checked[0]);
                    Setting.putShowAdult(checked[1]);
                    VodConfig.load(VodConfig.get().getConfig(), new Callback() {
                        @Override
                        public void start() {
                            Notify.progress(activity);
                        }

                        @Override
                        public void success() {
                            Notify.dismiss();
                        }

                        @Override
                        public void error(String msg) {
                            Notify.dismiss();
                            Notify.show(msg);
                        }
                    });
                })
                .show();
    }

    private static void showUrlDialog(Activity activity) {
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setText(Setting.getAdultConfig());
        input.setHint(R.string.egg_adult_config);
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.egg_adult_config)
                .setView(input)
                .setNegativeButton(R.string.dialog_negative, null)
                .setPositiveButton(R.string.dialog_positive, (dialog, which) -> Setting.putAdultConfig(input.getText().toString().trim()))
                .show();
    }
}
