package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import java.io.InputStream;

public class MainActivity extends Activity {

    final int bg = Color.rgb(6, 9, 18);
    final int red = Color.rgb(255, 35, 55);
    LinearLayout root;
    int currentPage = -1;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        home();
    }

    void fullScreen(boolean enabled) {
        if (enabled) {
            getWindow().getDecorView()
                .setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                );
        } else {
            getWindow().getDecorView()
                .setSystemUiVisibility(0);
        }
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        t.setPadding(16, 18, 16, 18);
        return t;
    }

    void pageLayout(String title) {
        fullScreen(false);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 24, 18, 32);

        scroll.addView(root);
        setContentView(scroll);

        TextView heading = text(title, 23);
        heading.setTextColor(red);
        heading.setTypeface(null, Typeface.BOLD);
        root.addView(heading);
    }

    void button(String title, Runnable action) {
        TextView b = text(title, 18);

        GradientDrawable d = new GradientDrawable();
        d.setColor(Color.rgb(24, 15, 25));
        d.setCornerRadius(18);
        d.setStroke(3, red);
        b.setBackground(d);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 8, 0, 8);

        root.addView(b, p);
        b.setOnClickListener(v -> action.run());
    }

    Bitmap loadImage(String filename) {
        try (InputStream in =
                 getAssets().open(filename)) {
            return BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            return null;
        }
    }

    void home() {
        currentPage = -1;
        pageLayout("DEATHHOUND INDUSTRIES HQ");

        Bitmap image = loadImage(
            "dhhq_sdj_home_red.jpg"
        );

        if (image != null) {
            ImageView picture = new ImageView(this);
            picture.setImageBitmap(image);
            picture.setAdjustViewBounds(true);
            root.addView(picture);
        }

        button("COMMAND CENTRE",
            this::commandCentre);
        button("WORKSHOP", () -> section(1));
        button("VOICE", () -> section(2));
        button("MESSAGES", () -> section(3));
        button("HELP CENTRE", () -> section(4));
        button("EASTER EGG", () -> section(5));
    }

    void commandCentre() {
        currentPage = 0;
        fullScreen(true);

        Bitmap image = loadImage(
            "command_centre_v2.png"
        );

        if (image == null) {
            pageLayout("COMMAND CENTRE");
            root.addView(text(
                "Artwork not found: command_centre_v2.png",
                18
            ));
            button("HOME", this::home);
            return;
        }

        ImageView graphic = new ImageView(this);
        graphic.setImageBitmap(image);

        // Fill the whole screen.
        graphic.setScaleType(
            ImageView.ScaleType.FIT_XY
        );

        graphic.setOnTouchListener(
            new View.OnTouchListener() {
                @Override
                public boolean onTouch(
                    View v, MotionEvent event) {

                    if (event.getAction() !=
                        MotionEvent.ACTION_UP) {
                        return true;
                    }

                    float x = event.getX() /
                        graphic.getWidth();

                    float y = event.getY() /
                        graphic.getHeight();

                    handleTouch(x, y);
                    return true;
                }
            }
        );

        setContentView(graphic);
    }

    void handleTouch(float x, float y) {

        // Six graphical app buttons
        if (y >= 0.265f && y < 0.37f) {
            if (x < 0.5f)
                appPage("Kitting Assistant");
            else
                appPage("Beach Budget");
            return;
        }

        if (y >= 0.38f && y < 0.477f) {
            if (x < 0.5f)
                appPage("Patrol Roster");
            else
                appPage("Nurse Jess Alarm");
            return;
        }

        if (y >= 0.487f && y < 0.585f) {
            if (x < 0.5f)
                appPage("FUBS RP Edition");
            else
                appPage("Self Help Tips");
            return;
        }

        // Work Tools / employee barcode
        if (y >= 0.60f && y < 0.69f) {
            workTools();
            return;
        }

        // Seven graphical bottom buttons
        if (y >= 0.87f && y <= 0.975f) {
            if (x < 0.17f) {
                home();
            } else if (x < 0.30f) {
                commandCentre();
            } else if (x < 0.43f) {
                section(1);
            } else if (x < 0.57f) {
                section(2);
            } else if (x < 0.70f) {
                section(3);
            } else if (x < 0.83f) {
                section(4);
            } else {
                section(5);
            }
        }
    }

    void appPage(String name) {
        currentPage = 7;
        pageLayout(name);

        root.addView(text(
            "App launch connection coming in " +
            "a future upgrade.", 18
        ));

        button("BACK TO COMMAND CENTRE",
            this::commandCentre);
        button("HOME", this::home);
    }

    
void workTools() {
    currentPage = 8;
    pageLayout("WORK TOOLS & QUICK ACCESS");

    root.addView(text("EMPLOYEE BARCODE", 24));

    Bitmap barcode = loadImage(
        "deathhound_employee_barcode.png"
    );

    if (barcode != null) {
        ImageView picture = new ImageView(this);
        picture.setImageBitmap(barcode);
        picture.setAdjustViewBounds(true);
        picture.setScaleType(
            ImageView.ScaleType.FIT_CENTER
        );
        picture.setBackgroundColor(Color.WHITE);
        picture.setPadding(12, 20, 12, 20);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 20, 0, 20);
        root.addView(picture, p);
    } else {
        root.addView(text(
            "Barcode image not found", 18
        ));
    }

    root.addView(text(
        "NEXT3PL EMPLOYEE ACCESS\n" +
        "Scanner verification pending",
        16
    ));

    button("BACK TO COMMAND CENTRE",
        this::commandCentre);
    button("HOME", this::home);
}

        currentPage = 8;
        pageLayout("WORK TOOLS & QUICK ACCESS");

        root.addView(text(
            "EMPLOYEE BARCODE", 24
        ));

        root.addView(text(
            "Barcode pending verification.\n\n" +
            "We'll test it against the workplace " +
            "scanner before enabling it.",
            18
        ));

        button("BACK TO COMMAND CENTRE",
            this::commandCentre);
        button("HOME", this::home);
    }

    void section(int number) {
        currentPage = number;

        String[] names = {
            "",
            "JESS WORKSHOP",
            "JESS VOICE",
            "JESS MESSAGES",
            "JESS HELP CENTRE",
            "JESS EASTER EGG"
        };

        pageLayout(names[number]);

        String[] descriptions = {
            "",
            "Our app development workshop.",
            "Voice controls are planned.",
            "HQ messages are not connected yet.",
            "Help Centre is under development.",
            "SECRET UNLOCKED! \uD83D\uDC3A\n" +
            "We don't know what we're doing, " +
            "but fuck me, we're doing it loudly!"
        };

        root.addView(text(
            descriptions[number], 19
        ));

        button("BACK TO COMMAND CENTRE",
            this::commandCentre);
        button("HOME", this::home);
    }

    @Override
    public void onBackPressed() {
        if (currentPage == -1) {
            super.onBackPressed();
        } else if (currentPage == 0) {
            home();
        } else {
            commandCentre();
        }
    }
}
