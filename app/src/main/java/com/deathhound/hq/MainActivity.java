package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import java.io.InputStream;

public class MainActivity extends Activity {

    final int bg = Color.rgb(8, 11, 20);
    final int red = Color.rgb(255, 48, 75);
    final int panel = Color.rgb(33, 23, 32);
    final int muted = Color.rgb(180, 175, 185);

    LinearLayout root;
    LinearLayout content;
    String currentPage = "HOME";

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        home();
    }

    int dp(int value) {
        return Math.round(value *
            getResources().getDisplayMetrics().density);
    }

    GradientDrawable background(
        int colour, int border, int radius) {

        GradientDrawable d = new GradientDrawable();
        d.setColor(colour);
        d.setCornerRadius(dp(radius));

        if (border != 0) {
            d.setStroke(dp(1), border);
        }

        return d;
    }

    TextView text(String value, int size, int colour) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(colour);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    TextView heading(String value, int size) {
        TextView t = text(value, size, Color.WHITE);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    void space(LinearLayout parent, int height) {
        View v = new View(this);
        parent.addView(v,
            new LinearLayout.LayoutParams(-1, dp(height)));
    }

    void pageLayout(String title) {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        root.setPadding(dp(12), dp(12), dp(12), dp(8));

        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(
                dp(12) + insets.getSystemWindowInsetLeft(),
                dp(12) + insets.getSystemWindowInsetTop(),
                dp(12) + insets.getSystemWindowInsetRight(),
                dp(8) + insets.getSystemWindowInsetBottom()
            );

            return insets.consumeSystemWindowInsets();
        });

        setContentView(root);
        root.requestApplyInsets();

        TextView brand = heading(
            "\uD83D\uDC3A DEATHHOUND HQ", 24);
        root.addView(brand);

        TextView motto = text(
            "POWERED BY CAFFEINE AND STUBBORNNESS",
            10, red);

        motto.setTypeface(null, Typeface.BOLD);
        root.addView(motto);

        space(root, 12);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(content,
            new ScrollView.LayoutParams(-1, -2));

        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setPadding(
            dp(12), dp(18), dp(12), dp(18));

        banner.setBackground(
            background(panel, red, 14));

        banner.addView(heading(title, 21));

        if (currentPage.equals("HOME")) {
            space(banner, 5);
            banner.addView(text(
                "DeathHound Industries",
                12, muted));
            banner.addView(text(
                "Main Dashboard",
                12, muted));
        }

        content.addView(banner);
        space(content, 12);

        navigation();
    }

    void navigation() {

        space(root, 8);

        View line = new View(this);
        line.setBackgroundColor(red);

        root.addView(line,
            new LinearLayout.LayoutParams(-1, dp(1)));

        space(root, 6);

        String[] labels = {
            "HOME",
            "WORKSHOP",
            "VOICE",
            "MESSAGES",
            "HELP",
            "EASTER EGG"
        };

        String[] icons = {
            "\u2302",
            "\uD83D\uDD27",
            "\uD83C\uDFA4",
            "\u2709",
            "?",
            "\uD83D\uDC3A"
        };

        for (int row = 0; row < 2; row++) {

            LinearLayout bar = new LinearLayout(this);
            bar.setOrientation(LinearLayout.HORIZONTAL);

            for (int col = 0; col < 3; col++) {

                int index = row * 3 + col;
                String destination = labels[index];

                LinearLayout item = new LinearLayout(this);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setGravity(Gravity.CENTER);
                item.setPadding(
                    dp(4), dp(7), dp(4), dp(7));

                boolean active =
                    currentPage.equals(destination);

                item.setBackground(background(
                    active ? Color.rgb(139, 38, 61) : panel,
                    active ? red : 0,
                    9));

                item.addView(text(
                    icons[index], 21, Color.WHITE));

                item.addView(text(
                    destination, 10, Color.WHITE));

                LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(
                        0, -2, 1);

                p.setMargins(
                    dp(3), dp(3), dp(3), dp(3));

                bar.addView(item, p);

                item.setOnClickListener(v -> {
                    if (destination.equals("HOME")) {
                        home();
                    } else {
                        section(destination);
                    }
                });
            }

            root.addView(bar);
        }
    }

    void tile(
        LinearLayout row,
        String icon,
        String name,
        Runnable action) {

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);

        card.setBackground(
            background(panel, red, 13));

        card.setPadding(
            dp(8), dp(14), dp(8), dp(14));

        card.addView(text(icon, 32, red));
        space(card, 7);

        TextView label = heading(name, 15);
        card.addView(label);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                0, dp(112), 1);

        p.setMargins(dp(4), dp(4), dp(4), dp(4));

        row.addView(card, p);
        card.setOnClickListener(v -> action.run());
    }

    void button(String name, Runnable action) {

        TextView b = heading(name, 15);

        b.setPadding(
            dp(12), dp(17), dp(12), dp(17));

        b.setBackground(
            background(panel, red, 12));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(6), 0, dp(6));

        content.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    void home() {

        currentPage = "HOME";
        pageLayout("COMMAND CENTRE");

        String[] apps = {
            "Kitting Assistant",
            "Beach Budget",
            "Patrol Roster",
            "Nurse Jess Alarm",
            "FUBS RP Edition",
            "Self Help Tips"
        };

        String[] icons = {
            "\uD83D\uDCE6",
            "\uD83D\uDCB0",
            "\uD83C\uDF0A",
            "\u23F0",
            "\uD83D\uDD0B",
            "\uD83E\uDDE0"
        };

        for (int r = 0; r < 3; r++) {

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            for (int c = 0; c < 2; c++) {

                int i = r * 2 + c;
                String appName = apps[i];

                tile(row, icons[i], appName,
                    () -> appPage(appName));
            }

            content.addView(row);
        }

        space(content, 8);

        button(
            "\uD83D\uDEE0 WORK TOOLS\nEMPLOYEE BARCODE",
            this::workTools
        );

        space(content, 10);
    }

    Bitmap loadImage(String filename) {

        try (InputStream in =
            getAssets().open(filename)) {

            return BitmapFactory.decodeStream(in);

        } catch (Exception e) {
            return null;
        }
    }

    void appPage(String name) {

        currentPage = name;
        pageLayout(name.toUpperCase());

        space(content, 35);

        content.addView(text(
            "App launch connection coming in " +
            "a future upgrade.",
            18, Color.WHITE));

        space(content, 30);

        button("BACK TO HOME", this::home);
    }

    void workTools() {

        currentPage = "WORK TOOLS";
        pageLayout("WORK TOOLS & QUICK ACCESS");

        content.addView(heading(
            "EMPLOYEE BARCODE", 21));

        Bitmap barcode = loadImage(
            "deathhound_employee_barcode.png");

        if (barcode != null) {

            ImageView picture = new ImageView(this);
            picture.setImageBitmap(barcode);
            picture.setAdjustViewBounds(true);

            picture.setScaleType(
                ImageView.ScaleType.FIT_CENTER);

            picture.setBackgroundColor(Color.WHITE);

            picture.setPadding(
                dp(12), dp(20), dp(12), dp(20));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

            p.setMargins(
                0, dp(20), 0, dp(20));

            content.addView(picture, p);

        } else {

            space(content, 20);

            content.addView(text(
                "Barcode image not found",
                18, red));
        }

        content.addView(text(
            "NEXT3PL EMPLOYEE ACCESS\n" +
            "Scanner verification pending",
            15, muted));

        space(content, 20);

        button("BACK TO HOME", this::home);
    }

    void section(String name) {

        currentPage = name;
        pageLayout("JESS " + name);

        String description;

        switch (name) {

            case "WORKSHOP":
                description =
                    "Our app development workshop.";
                break;

            case "VOICE":
                description =
                    "Voice controls are planned.";
                break;

            case "MESSAGES":
                description =
                    "HQ messages are not connected yet.";
                break;

            case "HELP":
                description =
                    "Help Centre is under development.";
                break;

            case "EASTER EGG":
                description =
                    "SECRET UNLOCKED! \uD83D\uDC3A\n\n" +
                    "We don't know what we're doing, " +
                    "but fuck me, we're doing it loudly!";
                break;

            default:
                description =
                    "Under development.";
        }

        space(content, 35);

        content.addView(text(
            description, 19, Color.WHITE));

        space(content, 30);

        button("BACK TO HOME", this::home);
    }

    @Override
    public void onBackPressed() {

        if (currentPage.equals("HOME")) {
            super.onBackPressed();
        } else {
            home();
        }
    }
}
