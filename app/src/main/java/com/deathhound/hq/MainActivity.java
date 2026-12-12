package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.widget.*;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {

    final int bg = Color.rgb(8, 11, 20);
    final int red = Color.rgb(255, 48, 75);
    final int panel = Color.rgb(33, 23, 32);
    final int white = Color.WHITE;
    final int grey = Color.LTGRAY;

    final String homeImage = "deathhound_hq_home.png";
    final String messagesImage = "sdj_message_window.png";
    final String workshopImage = "sdj_workshop_window.png";
    final String eggsImage = "sdj_easter_eggs_screen.png";
    final String barcodeImage =
        "deathhound_employee_barcode.png";

    static final String[][] EASTER_EGGS = {
        {"git-happens", "Git Happens", "DeathHound HQ",
            "Touch the coffee mug on this screen.",
            "A shower of colourful Easter eggs falls from the top of the screen.",
            "testing"},
        {"expensive-smash", "Yep, that sounded expensive.", "Kitting Assistant",
            "Use the hidden trigger inside Kitting Assistant.",
            "A glass smash sound and the message: Yep, that sounded expensive.",
            "planned"},
        {"rescue-duck", "RESCUE DUCK!", "Patrol Roster",
            "Tap the seagull on the driftwood hut in Patrol Roster.",
            "The rescue duck makes an appearance in the IRB.",
            "planned"},
        {"beach-wave", "Beach Wave", "Beach Budget Assistant",
            "Use the hidden trigger inside Beach Budget Assistant.",
            "A subtle wave rolls across the screen.",
            "planned"}
    };

    static final String[][] TIPS = {
        {"patience", "Patience",
            "Give yourself the patience you give others.",
            "Take a breath. Choose one small next step."},
        {"courage", "Courage",
            "You can take a useful step even when you feel unsure.",
            "Pick one thing you have been putting off. Take the first small step."},
        {"ask-first", "Ask first",
            "Understand the real problem before rushing to fix it.",
            "Ask one open question. Listen before offering a solution."},
        {"honesty", "Honest conversations",
            "You can be honest about a difficult feeling without telling everyone.",
            "Choose someone you trust. Share only what you feel ready to share."},
        {"learning", "Keep learning",
            "You do not have to have every answer. Keep growing.",
            "Ask one question, learn one thing, or try one small improvement."},
        {"show-up", "Showing up",
            "You do not need perfect words to be there for someone.",
            "Offer a quiet check-in. Listen and ask what would help."},
        {"trust", "Trust",
            "Trust grows through the small things you do consistently.",
            "Keep one small promise today, including a promise to yourself."}
    };

    LinearLayout root;
    LinearLayout content;
    WebView homeWeb;
    Bitmap homeBitmap;
    Bitmap headerBitmap;
    String currentPage = "HOME";

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().setSoftInputMode(
          WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        home();
    }

    int dp(int n) {
        return Math.round(n *
            getResources().getDisplayMetrics().density);
    }

    Bitmap loadImage(String filename) {
        try (InputStream in = getAssets().open(filename)) {
            return BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            return null;
        }
    }

    void closeHomeArtwork() {
        if (homeWeb == null) return;
        ViewGroup parent = (ViewGroup) homeWeb.getParent();
        if (parent != null) parent.removeView(homeWeb);
        homeWeb.stopLoading();
        homeWeb.destroy();
        homeWeb = null;
    }

    void createRoot() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(
                insets.getSystemWindowInsetLeft(),
                insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(),
                insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(root);
        root.requestApplyInsets();
    }

    GradientDrawable background(
            int colour, int border, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(colour);
        d.setCornerRadius(dp(radius));
        if (border != 0) d.setStroke(dp(2), border);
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
        TextView t = text(value, size, white);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    void space(LinearLayout parent, int height) {
        parent.addView(new View(this),
            new LinearLayout.LayoutParams(1, dp(height)));
    }

    void addHeader() {
        if (homeBitmap == null) homeBitmap = loadImage(homeImage);
        if (homeBitmap == null) {
            TextView brand = heading("DEATHHOUND INDUSTRIES HQ", 23);
            brand.setTextColor(red);
            content.addView(brand);
            return;
        }
        if (headerBitmap == null) {
            headerBitmap = Bitmap.createBitmap(
                homeBitmap, 0, 0, homeBitmap.getWidth(),
                Math.max(1, Math.round(homeBitmap.getHeight() * 0.143f)));
        }
        ImageView picture = new ImageView(this);
        picture.setImageBitmap(headerBitmap);
        picture.setAdjustViewBounds(true);
        picture.setScaleType(ImageView.ScaleType.FIT_CENTER);
        picture.setContentDescription("DeathHound Industries HQ");
        content.addView(picture,
            new LinearLayout.LayoutParams(-1, -2));
    }

    void pageLayout(String title) {
        closeHomeArtwork();
        createRoot();
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root.addView(scroll,
           new LinearLayout.LayoutParams(-1, -1));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(18), dp(16), dp(32));
        scroll.addView(content);
        addHeader();

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("EEE dd MMM yyyy  h:mm a");
        clock.setFormat24Hour("EEE dd MMM yyyy  HH:mm");
        clock.setTextColor(grey);
        clock.setTextSize(14);
        clock.setGravity(Gravity.CENTER);
        clock.setPadding(dp(4), dp(8), dp(4), dp(8));
        content.addView(clock);

        TextView pageTitle = heading(title, 20);
        pageTitle.setTextColor(red);
        content.addView(pageTitle);
        space(content, 14);
    }

    void card(String title, String description, Runnable action) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(14), dp(14), dp(14), dp(14));
        box.setBackground(background(panel, red, 18));
        box.setElevation(dp(5));
        box.addView(heading(title, 18));
        if (description != null && !description.isEmpty()) {
            box.addView(text(description, 13, grey));
        }
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(dp(2), dp(7), dp(2), dp(7));
        content.addView(box, p);
        box.setClickable(true);
        box.setFocusable(true);
        box.setOnClickListener(v -> {
            if (action != null) action.run();
        });
    }

    void button(String label, Runnable action) {
        card(label, "", action);
    }

    void footer() {
        space(content, 22);
        content.addView(text(
            "Powered by caffeine and stubbornness.", 13, grey));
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
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            info("LINK ERROR", "Unable to open the website.");
        }
    }

    String hotspot(String route, String label,
            float left, float top, float width, float height) {
        return "<a class='tap' href='hq://" + route +
            "' aria-label='" + label + "' style='left:" + left +
            "%;top:" + top + "%;width:" + width +
            "%;height:" + height + "%'></a>";
    }

    void home() {
        closeHomeArtwork();
        currentPage = "HOME";
        if (homeBitmap == null) homeBitmap = loadImage(homeImage);
        if (homeBitmap == null) {
            fallbackHome();
            return;
        }
        createRoot();
        content = null;
        homeWeb = new WebView(this);
        homeWeb.setBackgroundColor(bg);
        homeWeb.setHorizontalScrollBarEnabled(false);
        homeWeb.getSettings().setJavaScriptEnabled(true);
        homeWeb.getSettings().setDomStorageEnabled(false);
        homeWeb.getSettings().setAllowFileAccessFromFileURLs(false);
        homeWeb.getSettings().setAllowUniversalAccessFromFileURLs(false);
        homeWeb.getSettings().setBlockNetworkLoads(true);
        homeWeb.getSettings().setTextZoom(100);
        homeWeb.setWebViewClient(new WebViewClient() {
            @Override          
