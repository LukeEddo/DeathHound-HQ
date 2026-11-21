package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.webkit.WebView;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout root;
    int blue = Color.rgb(37,180,255);
    int red = Color.rgb(255,35,55);
    int bg = Color.rgb(6,9,18);
    int accent = blue;
    int currentPage = -1;

    String[] sections = {
        "COMMAND CENTRE", "WORKSHOP", "VOICE",
        "MESSAGES", "HELP CENTRE", "EASTER EGG"
    };

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        home();
    }

    TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        t.setGravity(Gravity.CENTER);
        t.setPadding(12,12,12,12);
        return t;
    }

    void init(String title, boolean useRed) {
        accent = useRed ? red : blue;

        ScrollView sc = new ScrollView(this);
        sc.setFillViewport(true);
        sc.setBackgroundColor(bg);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18,18,18,24);

        sc.addView(root);
        setContentView(sc);

        TextView heading = text(title,23,accent);
        heading.setTypeface(null,Typeface.BOLD);
        root.addView(heading);
    }

    void button(String label, Runnable action) {
        TextView b = text(label,18,Color.WHITE);
        b.setTypeface(null,Typeface.BOLD);

        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{
                Color.rgb(24,15,25),
                Color.rgb(12,17,28)
            }
        );

        d.setCornerRadius(20);
        d.setStroke(3,accent);
        b.setBackground(d);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,-2);

        p.setMargins(0,8,0,8);
        root.addView(b,p);

        b.setOnClickListener(v -> action.run());
    }

    void home() {
        currentPage = -1;
        init("DEATHHOUND INDUSTRIES HQ",false);

        root.addView(text(
            "SUPER DUPER JESS  •  COMMAND ONLINE",
            12,Color.LTGRAY
        ));

        WebView image = new WebView(this);
        image.setBackgroundColor(bg);
        image.getSettings().setJavaScriptEnabled(false);

        image.loadDataWithBaseURL(
            "file:///android_asset/",
            "<html><head><meta name='viewport' " +
            "content='width=device-width,initial-scale=1'>" +
            "</head><body style='margin:0;background:#060912'>" +
            "<img src='sdj_blue_pulse.gif' " +
            "style='width:100%;height:auto;display:block'>" +
            "</body></html>",
            "text/html","UTF-8",null
        );

        root.addView(
            image,
            new LinearLayout.LayoutParams(
                -1,
                (int)(getResources()
                    .getDisplayMetrics().widthPixels * 0.90)
            )
        );

        for(int i=0;i<sections.length;i++) {
            final int idx=i;
            button(sections[i],()->page(idx));
        }

        root.addView(text(
            "Powered by caffeine and stubbornness. ☕🐺",
            13,Color.LTGRAY
        ));
    }

    void page(int i) {
        if(i==0) {
            commandCentre();
            return;
        }

        currentPage=i;
        init(sections[i],false);
        button("⌂ HOME — SUPER DUPER JESS",this::home);

        String[] desc = {
            "",
            "Our app projects live here: Kitting Assistant, " +
            "Beach Budget, Nurse Jess Alarm and Patrol Roster. " +
            "App-launch links will be connected once package " +
            "names are confirmed.",
            "Voice controls are planned. No microphone or " +
            "voice service is active in this version.",
            "Your HQ message centre is planned. " +
            "No messages are being sent or received yet.",
            "Help Centre is a future reference area. " +
            "For emergencies in Australia call 000.",
            "SECRET UNLOCKED! 🐺\n" +
            "We don't know what we're doing, but fuck me, " +
            "we're doing it loudly!"
        };

        root.addView(text(desc[i],19,Color.WHITE));

        if(i==1) {
            for(String app:new String[]{
                "Kitting Assistant",
                "Beach Budget",
                "Nurse Jess Alarm",
                "Patrol Roster"
            }) {
                button(app+"  •  Coming soon",()->{
                    Toast.makeText(
                        this,
                        "App connection coming in a future build",
                        Toast.LENGTH_SHORT
                    ).show();
                });
            }
        }

        navigation();
    }

    void commandCentre() {
        currentPage=0;
        init("🐺 DEATHHOUND INDUSTRIES HQ",true);

        root.addView(text(
            "POWERED BY CAFFEINE AND STUBBORNNESS",
            12,Color.LTGRAY
        ));

        // NEW: Command Centre graphical artwork
        ImageView graphic = new ImageView(this);
        graphic.setAdjustViewBounds(true);
        graphic.setScaleType(ImageView.ScaleType.FIT_CENTER);

        try {
            android.graphics.Bitmap bmp =
                android.graphics.BitmapFactory.decodeStream(
                    getAssets().open("command_center_red.png")
                );
            graphic.setImageBitmap(bmp);
        } catch (Exception e) {
            graphic.setImageResource(
                android.R.drawable.ic_dialog_alert
            );
        }

        root.addView(
            graphic,
            new LinearLayout.LayoutParams(-1,-2)
        );

        // Functional navigation below the artwork
        button("📦 KITTING ASSISTANT",()->page(1));
        button("🌊 BEACH BUDGET",()->page(1));
        button("🛟 PATROL ROSTER",()->page(1));
        button("🚑 NURSE JESS ALARM",()->page(1));
        button("📶 FUBS RP EDITION",()->page(1));
        button("💡 SELF HELP TIPS",()->page(1));

        TextView work=text(
            "NEXT3PL — EMPLOYEE ACCESS",
            22,red
        );
        work.setTypeface(null,Typeface.BOLD);
        root.addView(work);

        button("▥ OPEN WORK SIGN-IN",this::workSignIn);

        navigation();
    }

    void workSignIn() {
        currentPage=6;
        init("NEXT3PL — WORK SIGN-IN",true);

        root.addView(text(
            "EMPLOYEE ACCESS",
            24,Color.WHITE
        ));

        root.addView(text(
            "Luke Edenden",
            20,Color.WHITE
        ));

        root.addView(text(
            "BARCODE PENDING VERIFICATION",
            18,red
        ));

        root.addView(text(
            "The original card must be decoded and " +
            "verified before a scannable barcode is enabled.",
            15,Color.LTGRAY
        ));

        button("⌂ HOME",this::home);
        button("‹ COMMAND CENTRE",this::commandCentre);
    }

    void navigation() {
        root.addView(text(
            "━━━━━━━━━━━━━━━━━━",
            15,red
        ));

        button("⌂ HOME — ANDROID SDJ",this::home);
        button("▦ JESS COMMAND CENTRE",this::commandCentre);
        button("⚒ JESS WORKSHOP",()->page(1));
        button("🎙 JESS VOICE",()->page(2));
        button("✉ JESS MESSAGES",()->page(3));
        button("✚ JESS HELP CENTRE",()->page(4));
        button("🎲 JESS EASTER EGG",()->page(5));
    }

    @Override
    public void onBackPressed() {
        if(currentPage==6) {
            commandCentre();
        } else {
            home();
        }
    }
}
