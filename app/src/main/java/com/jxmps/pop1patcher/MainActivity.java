package com.jxmps.pop1patcher;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {

    static final String PKG = "com.BigBoxVR.PopulationONE";
    static final String GAME_ACTIVITY = "com.unity3d.player.UnityPlayerActivity";
    static final String MOD_ASSET = "pop1mod.so";
    static final String BRAND = "Jxmps Menu";
    static final String DISCORD = "discord.gg/jxmp";
    static final int BG       = 0xFF0A0A14;
    static final int CARD     = 0xFF12121F;
    static final int ACCENT   = 0xFF00D4FF;
    static final int ACCENT2  = 0xFF00FFE0;
    static final int TEXT     = 0xFFF0F4FF;
    static final int TEXTDIM  = 0xFF607088;
    static final int GREEN    = 0xFF00E676;
    static final int ORANGE   = 0xFFFF9100;
    static final int RED      = 0xFFFF5252;

    Handler handler = new Handler(Looper.getMainLooper());
    ExecutorService exec = Executors.newSingleThreadExecutor();
    TextView statusLine, detailLine, brand;
    Button installBtn, restoreBtn, launchBtn;
    View statusDot;
    boolean busy = false;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        buildUi();
        refresh();
    }
    @Override protected void onResume() { super.onResume(); if (!busy) refresh(); }
    @Override protected void onDestroy() {
        super.onDestroy();
        exec.shutdownNow();
    }

    int dp(float v) { return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics())); }

    GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    GradientDrawable stroke(int fill, int strokeColor, float radius, int width) {
        GradientDrawable d = round(fill, radius);
        d.setStroke(dp(width), strokeColor);
        return d;
    }

    void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(32), dp(48), dp(32), dp(32));

        // ── brand ──
        brand = text(BRAND, ACCENT, 32, true);
        col.addView(brand);
        TextView sub = text("Population 1 Patcher  •  " + DISCORD, TEXTDIM, 13, false);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-2, -2);
        subLp.bottomMargin = dp(28);
        col.addView(sub, subLp);

        TextView note = text("Needs root (Magisk). Allow the root prompt the first time.\nRe-run after every Population 1 update.", TEXTDIM, 12, false);
        LinearLayout.LayoutParams noteLp = new LinearLayout.LayoutParams(-2, -2);
        noteLp.bottomMargin = dp(20);
        col.addView(note, noteLp);

        // ── status card ──
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(stroke(CARD, 0xFF1A1A2E, 16, 1));
        card.setPadding(dp(20), dp(16), dp(20), dp(16));

        LinearLayout statusRow = new LinearLayout(this);
        statusRow.setOrientation(LinearLayout.HORIZONTAL);
        statusRow.setGravity(0x10); // center_vertical

        statusDot = new View(this);
        statusDot.setBackground(round(TEXTDIM, 6));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(12), dp(12));
        dotLp.rightMargin = dp(10);
        statusRow.addView(statusDot, dotLp);

        statusLine = text("Checking...", TEXT, 16, true);
        statusRow.addView(statusLine);
        card.addView(statusRow);

        detailLine = text("", TEXTDIM, 12, false);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2);
        dlp.topMargin = dp(6);
        card.addView(detailLine, dlp);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
        cardLp.bottomMargin = dp(24);
        col.addView(card, cardLp);

        // ── buttons ──
        installBtn = button("Install Mod", ACCENT, v -> runAction("install"));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(-1, dp(52));
        btnLp.bottomMargin = dp(12);
        col.addView(installBtn, btnLp);

        restoreBtn = button("Restore Stock Game", 0xFF2A2A3E, v -> runAction("restore"));
        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(-1, dp(52));
        rLp.bottomMargin = dp(12);
        col.addView(restoreBtn, rLp);

        launchBtn = button("Launch Population 1", 0xFF1E3A28, v -> launchGame());
        col.addView(launchBtn, new LinearLayout.LayoutParams(-1, dp(52)));

        // ── footer ──
        TextView foot = text(DISCORD, ACCENT, 11, false);
        LinearLayout.LayoutParams fLp = new LinearLayout.LayoutParams(-2, -2);
        fLp.topMargin = dp(24);
        fLp.gravity = 0x01; // center_horizontal
        col.addView(foot, fLp);

        root.addView(col, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
    }

    TextView text(String s, int color, float sp, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextColor(color);
        tv.setTextSize(sp);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    Button button(String label, int bg, View.OnClickListener cl) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(bg == ACCENT ? 0xFF000000 : TEXT);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(round(bg, 12));
        b.setStateListAnimator(null);
        b.setOnClickListener(cl);
        return b;
    }

    // ── root shell ──
    static class Result {
        Map<String,String> props = new HashMap<>();
        boolean ok;
        String error;
        Result(Map<String,String> p, boolean ok, String err) { this.props = p; this.ok = ok; this.error = err; }
    }

    Result root(String... cmd) {
        try {
            ProcessBuilder pb = new ProcessBuilder("su", "-c", String.join(" ", cmd));
            pb.redirectErrorStream(true);
            Process p = pb.start();
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8));
            Map<String,String> props = new HashMap<>();
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.equals("OK")) return new Result(props, true, null);
                if (line.startsWith("ERR ")) return new Result(props, false, line.substring(4));
                int eq = line.indexOf('=');
                if (eq > 0) props.put(line.substring(0, eq), line.substring(eq + 1));
            }
            if (!p.waitFor(15, TimeUnit.SECONDS)) p.destroyForcibly();
            return new Result(props, false, "script did not finish cleanly");
        } catch (Exception e) {
            return new Result(new HashMap<>(), false, e.getMessage());
        }
    }

    // ── extract mod .so from assets ──
    String extract() {
        try {
            File f = new File(getFilesDir(), MOD_ASSET);
            InputStream in = getAssets().open(MOD_ASSET);
            FileOutputStream out = new FileOutputStream(f);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            out.close(); in.close();
            f.setReadable(true, false);
            return f.getAbsolutePath();
        } catch (IOException e) {
            return null;
        }
    }

    // ── actions ──
    void setStatus(String text, int dotColor, String detail) {
        handler.post(() -> {
            statusLine.setText(text);
            statusDot.setBackground(round(dotColor, 6));
            detailLine.setText(detail != null ? detail : "");
        });
    }

    void setButtons(boolean inst, boolean rest, boolean launch, String instLabel) {
        handler.post(() -> {
            installBtn.setEnabled(inst);
            installBtn.setAlpha(inst ? 1f : 0.4f);
            if (instLabel != null) installBtn.setText(instLabel);
            restoreBtn.setEnabled(rest);
            restoreBtn.setAlpha(rest ? 1f : 0.4f);
            launchBtn.setEnabled(launch);
            launchBtn.setAlpha(launch ? 1f : 0.4f);
        });
    }

    void refresh() {
        exec.submit(() -> {
            String asset = extract();
            Result r = root("sh", getScript(), "status", asset != null ? asset : "");

            if (r.error != null && (r.error.contains("su") || r.error.contains("root") || r.error.contains("denied"))) {
                setStatus("No root access", RED, "Root (su) not found - this patcher needs a rooted Quest.");
                setButtons(false, false, false, "Install Mod");
                return;
            }

            String game = r.props.getOrDefault("game", "missing");
            if ("missing".equals(game)) {
                setStatus("Population 1 not installed", ORANGE, "Install Population 1 first, then come back.");
                setButtons(false, false, false, "Install Mod");
                return;
            }

            String ver = r.props.getOrDefault("version", "?");
            String modded = r.props.getOrDefault("modded", "no");
            String backup = r.props.getOrDefault("backup", "no");
            String current = r.props.getOrDefault("current", "");
            String libdir = r.props.getOrDefault("libdir", "");

            if ("missing".equals(libdir)) {
                setStatus("Population 1 " + ver, ORANGE, "Population 1 has no extracted native libraries.");
                setButtons(false, false, true, "Install Mod");
                return;
            }

            if ("yes".equals(modded)) {
                if ("yes".equals(current)) {
                    setStatus("Mod installed", GREEN, "Population 1 " + ver + " - latest mod build");
                    setButtons(false, true, true, "Install Mod");
                } else if ("no".equals(current)) {
                    setStatus("Older mod installed", ORANGE, "Population 1 " + ver + " - an update is available");
                    setButtons(true, true, true, "Update Mod");
                } else {
                    setStatus("Mod installed", GREEN, "Population 1 " + ver);
                    setButtons(true, true, true, "Reinstall Mod");
                }
            } else {
                setStatus("Stock game", TEXTDIM, "Population 1 " + ver + " - mod not installed");
                setButtons(true, false, true, "Install Mod");
            }
        });
    }

    void refreshKeepError(String fallback) {
        exec.submit(() -> {
            try { Thread.sleep(300); } catch (InterruptedException ignored) {}
            handler.post(() -> {
                try { refresh(); } catch (Exception e) {
                    setStatus("Error", RED, fallback);
                }
            });
        });
    }

    String getScript() {
        try {
            File f = new File(getFilesDir(), "patch.sh");
            if (!f.exists()) {
                InputStream in = getAssets().open("patch.sh");
                FileOutputStream out = new FileOutputStream(f);
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                out.close(); in.close();
                f.setReadable(true, false);
            }
            return f.getAbsolutePath();
        } catch (IOException e) {
            return "";
        }
    }

    void runAction(String action) {
        if (busy) return;
        busy = true;
        String msg = "install".equals(action) ? "Installing mod..." : "Restoring stock game...";
        setStatus(msg, ACCENT, "Population 1 will be closed if it is running.");
        setButtons(false, false, false, null);

        exec.submit(() -> {
            String asset = extract();
            Result r;
            if ("install".equals(action)) {
                r = root("sh", getScript(), "install", asset != null ? asset : "");
            } else {
                r = root("sh", getScript(), "restore");
            }

            handler.post(() -> {
                busy = false;
                if (r.ok) {
                    setStatus("install".equals(action) ? "Mod installed" : "Stock game", GREEN, "");
                    refreshKeepError(r.error);
                } else {
                    setStatus("install".equals(action) ? "Install failed" : "Restore failed", RED, r.error);
                    refreshKeepError(r.error);
                }
            });
        });
    }

    void launchGame() {
        try {
            Intent i = getPackageManager().getLaunchIntentForPackage(PKG);
            if (i != null) { startActivity(i); return; }
            i = new Intent("android.intent.action.MAIN");
            i.setComponent(new ComponentName(PKG, GAME_ACTIVITY));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            setStatus("Couldn't launch Population 1", RED, e.getMessage());
        }
    }
}
