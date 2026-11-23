package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.*;
import java.io.InputStream;

public class MainActivity extends Activity {

    final int bg = Color.rgb(8, 11, 20);
    final int red = Color.rgb(255, 48, 75);
    final int panel = Color.rgb(33, 23, 32);
    final int white = Color.WHITE;
    final int grey = Color.LTGRAY;

    LinearLayout root;
    LinearLayout content;
    String currentPage = "HOME";

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().setSoftInputMode(
            WindowManager.LayoutParams
                .SOFT_INPUT_ADJUST_RESIZE);

        home();
    }

    int dp(int n) {
        return Math.round(n *
            getResources()
                .getDisplayMetrics().density);
    }

    GradientDrawable background(
            int colour, int border, int radius) {

        GradientDrawable d = new GradientDrawable();
        d.setColor(colour);
        d.setCornerRadius(dp(radius));

        if (border != 0) {
            d.setStroke(dp(2), border);
        }

        return d;
    }

    TextView text(
            String value, int size, int colour) {

        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(colour);
        t.setGravity(Gravity.CENTER);
        t.setPadding(
            dp(10), dp(10), dp(10), dp(10));
        return t;
    }

    TextView heading(String value, int size) {
        TextView t = text(value, size, white);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    void space(LinearLayout parent, int height) {
        View v = new View(this);
        parent.addView(v,
            new LinearLayout.LayoutParams(
                1, dp(height)));
    }

    Bitmap loadImage(String filename) {
        try (InputStream in =
                getAssets().open(filename)) {
            return BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            return null;
        }
    }

    void addImage(String filename, int height) {
        Bitmap image = loadImage(filename);

        if (image == null) return;

        ImageView picture = new ImageView(this);
        picture.setImageBitmap(image);
        picture.setScaleType(
            ImageView.ScaleType.FIT_CENTER);
        picture.setAdjustViewBounds(true);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                -1, dp(height));

        content.addView(picture, p);
    }

    void pageLayout(String title) {

        root = new LinearLayout(this);
        root.setOrientation(
            LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);

        setContentView(root);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);

        root.addView(scroll,
            new LinearLayout.LayoutParams(
                -1, -1));

        content = new LinearLayout(this);
        content.setOrientation(
            LinearLayout.VERTICAL);
        content.setPadding(
            dp(16), dp(18), dp(16), dp(32));

        scroll.addView(content);

        TextView brand = heading(
            "DEATHHOUND INDUSTRIES", 23);
        brand.setTextColor(red);
        content.addView(brand);

        TextView subtitle = heading(
            "HQ COMMAND CENTER", 15);
        content.addView(subtitle);

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour(
            "EEE dd MMM yyyy  h:mm a");
        clock.setFormat24Hour(
            "EEE dd MMM yyyy  HH:mm");
        clock.setTextColor(grey);
        clock.setTextSize(14);
        clock.setGravity(Gravity.CENTER);
        clock.setPadding(
            dp(4), dp(8), dp(4), dp(8));

        content.addView(clock);

        space(content, 10);

        addImage("deathhound_hq.png", 150);

        TextView pageTitle = heading(title, 20);
        pageTitle.setTextColor(red);
        content.addView(pageTitle);

        space(content, 14);
    }

    void card(
            String title,
            String description,
            Runnable action) {

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(
            LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(
            dp(14), dp(14), dp(14), dp(14));

        box.setBackground(
            background(panel, red, 18));
        box.setElevation(dp(5));

        TextView name = heading(title, 18);
        box.addView(name);

        if (description != null &&
                !description.isEmpty()) {

            TextView desc = text(
                description, 13, grey);
            box.addView(desc);
        }

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                -1, -2);

        p.setMargins(
            dp(2), dp(7), dp(2), dp(7));

        content.addView(box, p);

        box.setClickable(true);
        box.setFocusable(true);

        box.setOnClickListener(v -> {
            if (action != null) {
                action.run();
            }
        });
    }

    void button(String label, Runnable action) {
        card(label, "", action);
    }

    void footer() {
        space(content, 22);

        TextView f = text(
            "Powered by caffeine and stubbornness.",
            13, grey);
        content.addView(f);
    }

    void info(String title, String message) {
        new android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show();
    }

    void openWebsite(String url) {
        try {
            Intent i = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url));
            startActivity(i);
        } catch (Exception e) {
            info("LINK ERROR",
                "Unable to open the website.");
        }
    }

    void home() {

        currentPage = "HOME";
        pageLayout("COMMAND CENTER");

        card("WORK TOOLS",
            "Employee barcode and workplace access",
            this::workTools);

        card("APPLICATIONS",
            "DeathHound Android applications",
            this::applications);

        card("PROJECTS",
            "Development and future ideas",
            this::projects);

        card("SURF LIFESAVING",
            "Patrol and equipment tools",
            this::surf);

        card("DEATHHOUND INDUSTRIES",
            "The home of caffeine and stubbornness",
            this::industries);

        card("SETTINGS",
            "HQ information and configuration",
            this::settings);

        footer();
    }

    void applications() {

        currentPage = "APPLICATIONS";
        pageLayout("APPLICATIONS");

        card("NURSE JESS ALARM",
            "Wake-up alarm application",
            () -> appInfo("Nurse Jess Alarm"));

        card("BEACH BUDGET",
            "Personal budget assistant",
            () -> appInfo("Beach Budget Assistant"));

        card("KITTING ASSISTANT",
            "Warehouse kitting tools",
            () -> appInfo("Kitting Assistant"));

        card("PATROL ROSTER",
            "Surf lifesaving patrol management",
            () -> appInfo("Patrol Roster"));

        card("FUBS RP EDITION",
            "Power and signal monitoring",
            () -> appInfo("FUBS RP Edition"));

        button("BACK TO HOME", this::home);
        footer();
    }

    void appInfo(String name) {
        info(name,
            "Application shortcut is not yet linked.");
    }

    void projects() {

        currentPage = "PROJECTS";
        pageLayout("PROJECTS");

        card("ANDROID DEVELOPMENT",
            "Builds and application projects",
            () -> info(
                "ANDROID DEVELOPMENT",
                "DeathHound Android projects"));

        card("FUTURE IDEAS",
            "Concepts and new inventions",
            () -> info(
                "FUTURE IDEAS",
                "DeathHound Industries idea collection"));

        card("GITHUB",
            "Open the development website",
            () -> openWebsite(
                "https://github.com"));

        button("BACK TO HOME", this::home);
        footer();
    }

    void surf() {

        currentPage = "SURF";
        pageLayout("SURF LIFESAVING");

        card("PATROL ROSTER",
            "Patrol schedules and attendance",
            () -> appInfo("Patrol Roster"));

        card("EQUIPMENT CHECKLIST",
            "Patrol equipment management",
            () -> info(
                "EQUIPMENT",
                "Equipment checklist module"));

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

        card("ABOUT DEATHHOUND HQ",
            "Android command centre",
            () -> info(
                "DEATHHOUND HQ",
                "DeathHound Industries\nAndroid Edition"));

        button("BACK TO HOME", this::home);
        footer();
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
            picture.setBackgroundColor(white);
            picture.setPadding(
                dp(12), dp(20),
                dp(12), dp(20));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                    -1, -2);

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
            "Scanner verification successful",
            15, grey));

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

            TextView access = heading(site, 14);
            access.setPadding(
                dp(8), dp(17),
                dp(8), dp(17));

            access.setBackground(
                background(panel, red, 12));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                    0, -2, 1);

            p.setMargins(
                dp(4), 0, dp(4), 0);

            accessRow.addView(access, p);

            access.setOnClickListener(v -> {

                String type =
                    site.equals("MINTO")
                    ? "MIFARE Classic 1K"
                    : "MIFARE DESFire EV3";

                info(
                    site + " ACCESS CARD",
                    "Card type: " + type +
                    "\n\nMobile door access requires " +
                    "authorised credentials from " +
                    "the workplace access system.");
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
