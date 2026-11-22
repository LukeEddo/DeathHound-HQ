package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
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

    GradientDrawable background(int colour,
            int border, int radius) {

        GradientDrawable d = new GradientDrawable();
        d.setColor(colour);
        d.setCornerRadius(dp(radius));

        if (border != 0) {
            d.setStroke(dp(1), border);
        }

        return d;
    }

    Bitmap loadImage(String filename) {
        try (InputStream in =
                getAssets().open(filename)) {

            return BitmapFactory.decodeStream(in);

        } catch (Exception e) {
            return null;
        }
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
        parent.addView(new View(this),
            new LinearLayout.LayoutParams(-1, dp(height)));
    }

    void createRoot() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);

        root.setOnApplyWindowInsetsListener((v, insets) -> {

            v.setPadding(
                insets.getSystemWindowInsetLeft(),
                insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(),
                insets.getSystemWindowInsetBottom()
            );

            return insets.consumeSystemWindowInsets();
        });

        setContentView(root);
        root.requestApplyInsets();
    }

    void home() {

        currentPage = "HOME";
        createRoot();

        Bitmap original =
            loadImage("command_centre_v2.png");

        if (original == null) {
            fallbackHome();
            return;
        }

        int cropHeight =
            Math.round(original.getHeight() * 0.905f * 0.975f);

        Bitmap artwork = Bitmap.createBitmap(
            original, 0, 0,
            original.getWidth(), cropHeight
        );

        FrameLayout area = new FrameLayout(this);

        root.addView(area,
            new LinearLayout.LayoutParams(-1, 0, 1));

        navigation();

        area.post(() -> {

            float scale = Math.min(
                (float) area.getWidth() / artwork.getWidth(),
                (float) area.getHeight() / artwork.getHeight()
            );

            int w = Math.round(artwork.getWidth() * scale);
            int h = Math.round(artwork.getHeight() * scale);

            if (w <= 0 || h <= 0) return;

            FrameLayout screen = new FrameLayout(this);

            FrameLayout.LayoutParams sp =
                new FrameLayout.LayoutParams(w, h);

            sp.gravity = Gravity.CENTER;
            area.addView(screen, sp);

            ImageView image = new ImageView(this);
            image.setImageBitmap(artwork);
            image.setScaleType(ImageView.ScaleType.FIT_XY);

            screen.addView(image,
                new FrameLayout.LayoutParams(-1, -1));

            addClock(screen, w, h);

            hotspot(screen, w, h,
                .02f, .306f, .49f, .430f,
                "Kitting Assistant",
                () -> appPage("Kitting Assistant"));

            hotspot(screen, w, h,
                .51f, .306f, .98f, .430f,
                "Beach Budget",
                () -> appPage("Beach Budget"));

            hotspot(screen, w, h,
                .02f, .440f, .49f, .550f,
                "Patrol Roster",
                () -> appPage("Patrol Roster"));

            hotspot(screen, w, h,
                .51f, .440f, .98f, .550f,
                "Nurse Jess Alarm",
                () -> appPage("Nurse Jess Alarm"));

            hotspot(screen, w, h,
                .02f, .565f, .49f, .682f,
                "FUBS RP Edition",
                () -> appPage("FUBS RP Edition"));

            hotspot(screen, w, h,
                .51f, .565f, .98f, .682f,
                "Self Help Tips",
                () -> appPage("Self Help Tips"));

            hotspot(screen, w, h,
                .02f, .697f, .98f, .801f,
                "Employee Barcode",
                this::workTools);
        });
    }

    void hotspot(FrameLayout screen,
            int w, int h,
            float left, float top,
            float right, float bottom,
            String label, Runnable action) {

        View hit = new View(this);

        hit.setBackgroundColor(Color.TRANSPARENT);
        hit.setContentDescription(label);
        hit.setClickable(true);
        hit.setFocusable(true);

        FrameLayout.LayoutParams p =
            new FrameLayout.LayoutParams(
                Math.round((right - left) * w),
                Math.round((bottom - top) * h)
            );

        p.leftMargin = Math.round(left * w);
        p.topMargin = Math.round(top * h);

        screen.addView(hit, p);
        hit.setOnClickListener(v -> action.run());
    }

    void addClock(FrameLayout screen, int w, int h) {

        LinearLayout clockBar = new LinearLayout(this);
        clockBar.setOrientation(LinearLayout.HORIZONTAL);
        clockBar.setGravity(Gravity.CENTER_VERTICAL);
        clockBar.setBackgroundColor(Color.rgb(12, 5, 8));

        int padding = Math.round(w * .03f);
        clockBar.setPadding(padding, 0, padding, 0);

        FrameLayout.LayoutParams p =
            new FrameLayout.LayoutParams(
                w, Math.round(h * .033f)
            );

        p.topMargin = Math.round(h * .181f);

        TextClock date = new TextClock(this);
        date.setFormat12Hour("EEE, dd MMM yyyy");
        date.setFormat24Hour("EEE, dd MMM yyyy");
        date.setTextColor(Color.WHITE);
        date.setTypeface(null, Typeface.BOLD);
        date.setGravity(Gravity.CENTER_VERTICAL);

        date.setTextSize(
            android.util.TypedValue.COMPLEX_UNIT_PX,
            w * .032f
        );

        clockBar.addView(date,
            new LinearLayout.LayoutParams(0, -1, 1));

        TextClock time = new TextClock(this);
        time.setFormat12Hour("HH:mm");
        time.setFormat24Hour("HH:mm");
        time.setTextColor(Color.WHITE);
        time.setTypeface(null, Typeface.BOLD);
        time.setGravity(Gravity.CENTER_VERTICAL);

        time.setTextSize(
            android.util.TypedValue.COMPLEX_UNIT_PX,
            w * .039f
        );

        clockBar.addView(time,
            new LinearLayout.LayoutParams(-2, -1));

        screen.addView(clockBar, p);
    }

    void pageLayout(String title) {

    void navigation() {

        Bitmap original =
            loadImage("command_centre_v2.png");

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackgroundColor(Color.BLACK);
        bar.setPadding(dp(2), dp(2), dp(2), dp(2));

        String[] names = {
            "HOME",
            "WORKSHOP",
            "VOICE",
            "MESSAGES",
            "HELP",
            "EASTER EGG"
        };

        float[] left = {
            .012f, .302f, .438f,
            .571f, .705f, .842f
        };

        float[] right = {
            .169f, .435f, .568f,
            .702f, .839f, .988f
        };

        for (int i = 0; i < names.length; i++) {

            String destination = names[i];

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                    0, dp(76), 1);

            p.setMargins(dp(1), 0, dp(1), 0);

            View item;

            if (original != null) {

                int x = Math.round(
                    original.getWidth() * left[i]);

                int y = Math.round(
                    original.getHeight() * .905f);

                int w = Math.round(
                    original.getWidth() * right[i]) - x;

                int h = original.getHeight() - y;

                Bitmap graphic = Bitmap.createBitmap(
                    original, x, y, w, h);

                ImageView image = new ImageView(this);
                image.setImageBitmap(graphic);

                image.setScaleType(
                    ImageView.ScaleType.FIT_XY);

                item = image;

            } else {

                TextView label =
                    heading(destination, 10);

                label.setBackground(
                    background(panel, red, 8));

                item = label;
            }

            item.setContentDescription(destination);

            item.setOnClickListener(v -> {

                if (destination.equals("HOME")) {
                    home();
                } else {
                    section(destination);
                }
            });

            bar.addView(item, p);
        }

        root.addView(bar);
    }



    void pageLayout(String title) {

        createRoot();

        root.addView(heading("DEATHHOUND HQ", 24));

        root.addView(text(
            "POWERED BY CAFFEINE AND STUBBORNNESS",
            10, red));

        space(root, 12);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(
            dp(12), dp(8), dp(12), dp(8));

        scroll.addView(content);

        TextView titleView = heading(title, 21);

        titleView.setPadding(
            dp(8), dp(18), dp(8), dp(18));

        titleView.setBackground(
            background(panel, red, 12));

        content.addView(titleView);
        space(content, 15);

        navigation();
    }

    void button(String name, Runnable action) {

        TextView b = heading(name, 15);

        b.setPadding(
            dp(12), dp(18), dp(12), dp(18));

        b.setBackground(
            background(panel, red, 12));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(6), 0, dp(6));

        content.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    void fallbackHome() {

        currentPage = "HOME";
        pageLayout("COMMAND CENTRE");

        content.addView(text(
            "Command Centre artwork not found",
            16, red));

        String[] apps = {
            "Kitting Assistant",
            "Beach Budget",
            "Patrol Roster",
            "Nurse Jess Alarm",
            "FUBS RP Edition",
            "Self Help Tips"
        };

        for (String name : apps) {
            button(name, () -> appPage(name));
        }

        button("EMPLOYEE BARCODE", this::workTools);
    }

    void appPage(String name) {

        currentPage = name;
        pageLayout(name.toUpperCase(Locale.ROOT));

        space(content, 35);

        content.addView(text(
            "App launch connection coming in a future upgrade.",
            18, Color.WHITE));

        space(content, 30);

        button("BACK TO HOME", this::home);
    }

    void workTools() {

        currentPage = "WORK TOOLS";
        pageLayout("WORK TOOLS & QUICK ACCESS");

        content.addView(heading("EMPLOYEE BARCODE", 21));

        Bitmap barcode =
            loadImage("deathhound_employee_barcode.png");

        if (barcode != null) {

            ImageView picture = new ImageView(this);

            picture.setImageBitmap(barcode);
            picture.setAdjustViewBounds(true);
            picture.setScaleType(ImageView.ScaleType.FIT_CENTER);
            picture.setBackgroundColor(Color.WHITE);

            picture.setPadding(
                dp(12), dp(20), dp(12), dp(20));

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

            p.setMargins(0, dp(20), 0, dp(20));

            content.addView(picture, p);

        } else {

            space(content, 20);

            content.addView(text(
                "Barcode image not found",
                18, red));
        }

        content.addView(text(
            "NEXT3PL EMPLOYEE ACCESS\nScanner verification pending",
            15, Color.LTGRAY));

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
                description = "Under development.";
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
