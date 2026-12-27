package com.fongmi.android.tv.setting;

import android.text.TextUtils;
import android.view.KeyEvent;

import com.github.catvod.utils.Json;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    private static volatile List<Source> sources = Collections.emptyList();

    private record KeyTap(int code, long time) {
    }

    public static class Source {
        public final String key;
        public final String name;

        public Source(String key, String name) {
            this.key = key;
            this.name = name;
        }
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
        return true;
    }

    public static String sourceKey(JsonObject site) {
        String key = Json.safeString(site, "key").trim();
        if (!TextUtils.isEmpty(key)) return key;
        String api = Json.safeString(site, "api").trim();
        if (!TextUtils.isEmpty(api)) return api;
        return Json.safeString(site, "name").trim();
    }

    public static void rememberSources(JsonArray sites) {
        List<Source> next = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (JsonElement element : sites) {
            if (!element.isJsonObject()) continue;
            JsonObject site = element.getAsJsonObject();
            String key = sourceKey(site);
            if (TextUtils.isEmpty(key) || !seen.add(key)) continue;
            String name = Json.safeString(site, "name").trim();
            next.add(new Source(key, TextUtils.isEmpty(name) ? key : name));
        }
        sources = Collections.unmodifiableList(next);
    }

    public static List<Source> getSources() {
        return sources;
    }
}
