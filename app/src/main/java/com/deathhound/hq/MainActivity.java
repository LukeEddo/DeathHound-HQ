package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import java.io.InputStream;

public class MainActivity extends Activity {

    LinearLayout root;

    final int blue = Color.rgb(37,180,255);
    final int red = Color.rgb(255,35,55);
    final int bg = Color.rgb(6,9,18);

    int accent = red;
    int currentPage = -1;

    String[] sections = {
        "COMMAND CENTRE",
        "WORKSHOP",
        "VOICE",
        "MESSAGES",
        "HELP CENTRE",
        "EASTER EGG"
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

        if(title != null && !title.isEmpty()) {
            TextView heading = text(title,23,accent);
            heading.setTypeface(null,Typeface.BOLD);
            root.addView(heading);
        }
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

    Bitmap loadBitmap(String filename) {
        try (InputStream stream =
                 getAssets().open(filename)) {
            return BitmapFactory.decodeStream(stream);
        } catch(Exception e) {
            return null;
        }
    }

    void artwork(String filename) {
        ImageView image = new ImageView(this);
        image.setAdjustViewBounds(true);
        image.setScaleType(
            ImageView.ScaleType.FIT_CENTER
        );

        Bitmap bmp = loadBitmap(filename);

        if(bmp != null) {
            image.setImageBitmap(bmp);
        } else {
            image.setImageResource(
                android.R.drawable.ic_dialog_alert
            );
        }

        root.addView(image,
            new LinearLayout.LayoutParams(-1,-2));
    }

    void home() {
        currentPage = -1;
        init("",true);

        artwork("dhhq_sdj_home_red.jpg");

        // Keep the home menu working.
        for(int i=0;i<sections.length;i++) {
            final int index = i;
            button(sections[i],()->page(index));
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

        button("⌂ HOME",this::home);
        button("‹ COMMAND CENTRE",
            this::commandCentre);

        String[] desc = {
            "",
            "Our app projects live here. " +
            "Individual app-launch links are " +
            "not connected yet.",
            "Voice controls are planned. " +
            "No microphone service is active.",
            "The HQ message centre is planned. " +
            "Messages are not connected yet.",
            "Help Centre is under development. " +
            "For emergencies in Australia call 000.",
            "SECRET UNLOCKED! 🐺\n" +
            "We don't know what we're doing, " +
            "but fuck me, we're doing it loudly!"
        };

        root.addView(text(
            desc[i],19,Color.WHITE
        ));

        if(i==1) {
            for(String app:new String[]{
                "Kitting Assistant",
                "Beach Budget",
                "Nurse Jess Alarm",
                "Patrol Roster",
                "FUBS RP Edition",
                "Self Help Tips"
            }) {
                button(app+" • Coming soon",()->{
                    Toast.makeText(this,
                        "App connection coming soon",
                        Toast.LENGTH_SHORT).show();
                });
            }
        }

        navigation();
    }

    void openApp(String name) {
        currentPage=7;
        init(name,true);

        root.addView(text(
            "App launch connection coming soon.",
            18,Color.WHITE
        ));

        button("‹ COMMAND CENTRE",
            this::commandCentre);
        button("⌂ HOME",this::home);
    }

    void commandCentre() {
        currentPage=0;
        init("",true);

        Bitmap bmp = loadBitmap(
            "command_center_red.png"
        );

        if(bmp==null) {
            root.addView(text(
                "Command Centre artwork missing",
                20,red
            ));
            button("⌂ HOME",this::home);
            return;
        }

        ImageView graphic = new ImageView(this);
        graphic.setImageBitmap(bmp);
        graphic.setAdjustViewBounds(true);
        graphic.setScaleType(
            ImageView.ScaleType.FIT_CENTER
        );

        // Coordinates are percentages of the
        // actual artwork, not screen pixels.
        graphic.setOnTouchListener(
            new View.OnTouchListener() {
                @Override
                public boolean onTouch(
                    View v, MotionEvent event) {

                    if(event.getAction() !=
                        MotionEvent.ACTION_UP) {
                        return true;
                    }

                    float viewW = graphic.getWidth();
                    float viewH = graphic.getHeight();

                    float imageW = bmp.getWidth();
                    float imageH = bmp.getHeight();

                    float scale = Math.min(
                        viewW/imageW,
                        viewH/imageH
                    );

                    if(scale<=0) return true;

                    float drawnW=imageW*scale;
                    float drawnH=imageH*scale;

                    float offsetX=(viewW-drawnW)/2f;
                    float offsetY=(viewH-drawnH)/2f;

                    float x=(event.getX()-offsetX)
                        /drawnW;

                    float y=(event.getY()-offsetY)
                        /drawnH;

                    if(x<0 || x>1 || y<0 || y>1) {
                        return true;
                    }

                    handleCommandTouch(x,y);
                    return true;
                }
            }
        );

        root.addView(graphic,
            new LinearLayout.LayoutParams(-1,-2));
    }

    void handleCommandTouch(float x,float y) {

        // Work Tools & Quick Access
        if(x>=0.42f && x<=0.99f &&
           y>=0.80f && y<0.91f) {
            workTools();
            return;
        }

        // Six app tiles on the left
        if(x>=0.02f && x<=0.41f) {

            if(y>=0.21f && y<0.31f) {
                openApp("Kitting Assistant");
                return;
            }
            if(y>=0.31f && y<0.41f) {
                openApp("Beach Budget");
                return;
            }
            if(y>=0.41f && y<0.51f) {
                openApp("Patrol Roster");
                return;
            }
            if(y>=0.51f && y<0.61f) {
                openApp("Nurse Jess Alarm");
                return;
            }
            if(y>=0.61f && y<0.70f) {
                openApp("FUBS RP Edition");
                return;
            }
            if(y>=0.70f && y<0.80f) {
                openApp("Self Help Tips");
                return;
            }
        }

        // NEXT3PL employee access panel
        if(x>=0.42f && x<=0.99f &&
           y>=0.21f && y<=0.80f) {
            workSignIn();
            return;
        }

        // Bottom graphical navigation
        if(y>=0.91f && y<=1.0f) {

            if(x<0.18f) {
                home();
            } else if(x<0.32f) {
                commandCentre();
            } else if(x<0.46f) {
                page(1);
            } else if(x<0.59f) {
                page(2);
            } else if(x<0.73f) {
                page(3);
            } else if(x<0.86f) {
                page(4);
            } else {
                page(5);
            }
        }
    }

    void workTools() {
        currentPage=8;
        init("WORK TOOLS & QUICK ACCESS",true);

        root.addView(text(
            "🐺 DEATHHOUND PERSONAL TOOLBOX",
            22,Color.WHITE
        ));

        root.addView(text(
            "Future Upgrade\n" +
            "We'll decide what goes here later!",
            18,Color.LTGRAY
        ));

        button("‹ COMMAND CENTRE",
            this::commandCentre);
        button("⌂ HOME",this::home);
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
            "The original card must be decoded " +
            "and verified before a scannable " +
            "barcode is enabled.",
            15,Color.LTGRAY
        ));

        button("⌂ HOME",this::home);
        button("‹ COMMAND CENTRE",
            this::commandCentre);
    }

    void navigation() {
        button("⌂ HOME",this::home);
        button("▦ COMMAND CENTRE",
            this::commandCentre);
        button("⚒ WORKSHOP",()->page(1));
        button("🎙 VOICE",()->page(2));
        button("✉ MESSAGES",()->page(3));
        button("✚ HELP CENTRE",()->page(4));
        button("🎲 EASTER EGG",()->page(5));
    }

    @Override
    public void onBackPressed() {
        if(currentPage==6 || currentPage==7 || currentPage==8) {
            commandCentre();
        } else {
            home();
        }
    }
}
