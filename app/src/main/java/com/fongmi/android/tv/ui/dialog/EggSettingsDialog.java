package com.fongmi.android.tv.ui.dialog;

import android.app.Activity;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.api.config.VodConfig;
import com.fongmi.android.tv.impl.Callback;
import com.fongmi.android.tv.setting.EasterEgg;
import com.fongmi.android.tv.setting.Setting;
import com.fongmi.android.tv.utils.Notify;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EggSettingsDialog {

    public static void show(Activity activity) {
        List<EasterEgg.Source> sources = EasterEgg.getSources();
        if (sources.isEmpty()) {
            Notify.show(R.string.egg_no_source);
            return;
        }
        Set<String> hidden = Setting.getHiddenSources();
        String[] items = new String[sources.size()];
        boolean[] checked = new boolean[sources.size()];
        for (int i = 0; i < sources.size(); i++) {
            items[i] = sources.get(i).name;
            checked[i] = !hidden.contains(sources.get(i).key);
        }
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.egg_settings)
                .setMultiChoiceItems(items, checked, (dialog, which, isChecked) -> checked[which] = isChecked)
                .setNegativeButton(R.string.dialog_negative, null)
                .setPositiveButton(R.string.dialog_positive, (dialog, which) -> {
                    boolean any = false;
                    for (boolean value : checked) any |= value;
                    if (!any) {
                        Notify.show(R.string.egg_at_least_one);
                        return;
                    }
                    Set<String> next = new HashSet<>();
                    for (int i = 0; i < checked.length; i++) {
                        if (!checked[i]) next.add(sources.get(i).key);
                    }
                    Setting.putHiddenSources(next);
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
}
