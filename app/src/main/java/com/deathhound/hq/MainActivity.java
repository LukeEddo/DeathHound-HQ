package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.InputStream;
import java.util.Locale;

public class MainActivity extends Activity {

    final int bg = Color.rgb(8, 11, 20);
    final int red = Color.rgb(255, 48, 75);
    final int panel = Color.rgb(33, 23, 32);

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

    int dp(int n) {
        return Math.round(n *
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
        t.setPadding(dp(10), dp(10), dp(10), dp(10));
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
            new LinearLayout.LayoutParams(1, dp(height)));
    }

    Bitmap loadImage(String filename) {
        try (InputStream in =
                getAssets().open(filename)) {
            return BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            return null;
        }
    }

    void pageLayout(String title) {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);

        setContentView(root);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, -1));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
            dp(18), dp(22), dp(18), dp(35));

        scroll.addView(content);

        TextView brand = heading(
            "DEATHHOUND INDUSTRIES", 24);
        brand.setTextColor(red);
        content.addView(brand);

        TextView subtitle = heading(
            "HQ COMMAND CENTER", 15);
        content.addView(subtitle);

        space(content, 8);

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("EEE dd MMM yyyy  h:mm a");
        clock.setFormat24Hour("EEE dd MMM yyyy  HH:mm");
        clock.setTextColor(Color.LTGRAY);
        clock.setTextSize(14);
        clock.setGravity(Gravity.CENTER);
        content.addView(clock);

        space(content, 16);

        ImageView logo = new ImageView(this);
        Bitmap wolf = loadImage("deathhound_hq.png");

        if (wolf != null) {
            logo.setImageBitmap(wolf);
            logo.setScaleType(
                ImageView.ScaleType.FIT_CENTER);
            content.addView(logo,
                new LinearLayout.LayoutParams(
                    -1, dp(160)));
        }

        TextView titleView = heading(title, 20);
        titleView.setTextColor(red);
        content.addView(titleView);

        space(content, 14);
    }

    void button(String label, Runnable action) {

        TextView b = heading(label, 17);
        b.setBackground(background(panel, red, 12));
        b.setPadding(
            dp(12), dp(19), dp(12), dp(19));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(6), 0, dp(6));

        content.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    void info(String message) {
        new android.app.AlertDialog.Builder(this)
            .setTitle("DEATHHOUND HQ")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show();
    }

    void footer() {
        space(content, 25);

        TextView f = text(
            "Powered by caffeine and stubbornness.",
            13, Color.LTGRAY);
        content.addView(f);
    }

    void home() {

        currentPage = "HOME";
        pageLayout("COMMAND CENTER");

        content.addView(text(
            "Welcome to DeathHound HQ",
            18, Color.WHITE));

        space(content, 15);

        button("WORK TOOLS", this::workTools);
        button("APPLICATIONS", this::applications);
        button("PROJECTS", this::projects);
        button("SURF LIFESAVING", this::surf);
        button("DEATHHOUND INDUSTRIES", this::industries);
        button("SETTINGS", this::settings);

        footer();
    }

    void applications() {

        currentPage = "APPLICATIONS";
        pageLayout("APPLICATIONS");

        button("NURSE JESS ALARM", () ->
            appInfo("Nurse Jess Alarm"));

        button("BEACH BUDGET", () ->
            appInfo("Beach Budget Assistant"));

        button("KITTING ASSISTANT", () ->
            appInfo("Kitting Assistant"));

        button("PATROL ROSTER", () ->
            appInfo("Patrol Roster"));

        button("FUBS RP EDITION", () ->
            appInfo("FUBS RP Edition"));

        button("BACK TO HOME", this::home);
        footer();
    }

    void appInfo(String name) {
        info(name +
            "\n\nApplication shortcut is not yet linked.");
    }

    void projects() {

        currentPage = "PROJECTS";
        pageLayout("PROJECTS");

        button("ANDROID DEVELOPMENT", () ->
            info("DeathHound Android projects"));

        button("FUTURE IDEAS", () ->
            info("DeathHound Industries future ideas"));

        button("GITHUB", () ->
            openWebsite("https://github.com"));

        button("BACK TO HOME", this::home);
        footer();
    }

    void surf() {

        currentPage = "SURF";
        pageLayout("SURF LIFESAVING");

        button("PATROL ROSTER", () ->
            appInfo("Patrol Roster"));

        button("EQUIPMENT CHECKLIST", () ->
            info("Equipment checklist module"));

        button("BACK TO HOME", this::home);
        footer();
    }

    void industries() {

        currentPage = "INDUSTRIES";
        pageLayout("DEATHHOUND INDUSTRIES");

        content.addView(heading(
            "WE DON'T KNOW WHAT WE'RE DOING,\n" +
            "BUT FUCK ME, WE'RE DOING IT LOUDLY.",
            18));

        space(content, 20);

        content.addView(text(
            "Powered by caffeine and stubbornness.",
            16, red));

        button("BACK TO HOME", this::home);
        footer();
    }

    void settings() {

        currentPage = "SETTINGS";
        pageLayout("SETTINGS");

        content.addView(text(
            "DeathHound HQ\nAndroid Edition",
            17, Color.WHITE));

        button("BACK TO HOME", this::home);
        footer();
    }

    void openWebsite(String url) {
        try {
            android.content.Intent intent =
                new android.content.Intent(
                    android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            info("Unable to open website.");
        }
    }

    void workTools() {

        currentPage = "WORK TOOLS";
        pageLayout("WORK TOOLS & QUICK ACCESS");

        content.addView(
            heading("EMPLOYEE BARCODE", 21));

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
            content.addView(text(
                "Barcode image not found",
                18, red));
        }

        content.addView(text(
            "NEXT3PL EMPLOYEE ACCESS\n" +
            "Scanner verification pending",
            15, Color.LTGRAY));

        space(content, 18);

        LinearLayout accessRow =
            new LinearLayout(this);
        accessRow.setOrientation(
            LinearLayout.HORIZONTAL);
        accessRow.setGravity(Gravity.CENTER);

        String[] sites = {
            "MINTO", "INGLEBURN"
        };

        for (String site : sites) {

            TextView card = heading(site, 14);
            card.setPadding(
                dp(8), dp(15), dp(8), dp(15));
            card.setBackground(
                background(panel, red, 10));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                    0, -2, 1);
            p.setMargins(
                dp(4), 0, dp(4), 0);

            accessRow.addView(card, p);

            card.setOnClickListener(v -> {

                String type = site.equals("MINTO")
                    ? "MIFARE Classic 1K"
                    : "MIFARE DESFire EV3";

                new android.app.AlertDialog.Builder(this)
                    .setTitle(site + " ACCESS CARD")
                    .setMessage(
                        "Card type: " + type +
                        "\n\nMobile door access requires " +
                        "authorised credentials from " +
                        "the workplace access system.")
                    .setPositiveButton("OK", null)
                    .show();
            });
        }

        content.addView(accessRow);

        space(content, 24);

        button("BACK TO HOME", this::home);
        footer();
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
