package com.fongmi.android.tv.setting;

import android.net.Uri;
import android.text.TextUtils;
import android.view.KeyEvent;

import com.fongmi.android.tv.api.config.VodConfig;
import com.fongmi.android.tv.bean.Site;

import java.util.ArrayDeque;
import java.util.Deque;

public class EasterEgg {

    private static final int[] KONAMI = {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT
    };
    private static final int KEY_WINDOW = 4000;
    private static final int TAP_COUNT = 7;
    private static final int TAP_WINDOW = 2000;

    private static final Deque<KeyTap> keys = new ArrayDeque<>();
    private static final Deque<Long> taps = new ArrayDeque<>();

    private record KeyTap(int code, long time) {
    }

    public static boolean onKey(KeyEvent event) {
        if (event.getAction() != KeyEvent.ACTION_DOWN || event.isLongPress()) return false;
        long now = System.currentTimeMillis();
        synchronized (keys) {
            while (!keys.isEmpty() && now - keys.peekFirst().time() > KEY_WINDOW) keys.pollFirst();
            keys.addLast(new KeyTap(event.getKeyCode(), now));
            while (keys.size() > KONAMI.length) keys.pollFirst();
            if (keys.size() != KONAMI.length) return false;
            int index = 0;
            for (KeyTap item : keys) if (item.code() != KONAMI[index++]) return false;
            keys.clear();
        }
        Setting.putEggUnlocked(true);
        ensureAdultUrl();
        return true;
    }

    public static boolean onTap() {
        long now = System.currentTimeMillis();
        synchronized (taps) {
            while (!taps.isEmpty() && now - taps.peekFirst() > TAP_WINDOW) taps.pollFirst();
            taps.addLast(now);
            if (taps.size() < TAP_COUNT) return false;
            taps.clear();
        }
        Setting.putEggUnlocked(true);
        ensureAdultUrl();
        return true;
    }

    public static String resolveAdultUrl() {
        String custom = Setting.getAdultConfig();
        if (!TextUtils.isEmpty(custom)) return custom;
        for (Site site : VodConfig.get().getSites()) {
            String api = site.getApi();
            if (TextUtils.isEmpty(api)) continue;
            Uri uri = Uri.parse(api);
            if (uri.getScheme() == null || uri.getHost() == null) continue;
            String base = uri.getScheme() + "://" + uri.getHost() + (uri.getPort() > 0 ? ":" + uri.getPort() : "");
            String dev = uri.getQueryParameter("dev");
            return base + "/api/config/adult" + (TextUtils.isEmpty(dev) ? "" : "?dev=" + dev);
        }
        return "";
    }

    public static void ensureAdultUrl() {
        if (TextUtils.isEmpty(Setting.getAdultConfig())) {
            String url = resolveAdultUrl();
            if (!TextUtils.isEmpty(url)) Setting.putAdultConfig(url);
        }
    }
}
