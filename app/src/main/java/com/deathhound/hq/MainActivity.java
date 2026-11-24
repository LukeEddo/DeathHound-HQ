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
import android.widget.*;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONArray;

public class MainActivity extends Activity {

    final int bg = Color.rgb(8, 11, 20);
    final int red = Color.rgb(255, 48, 75);
    final int panel = Color.rgb(33, 23, 32);
    final int white = Color.WHITE;
    final int grey = Color.LTGRAY;

    final String homeImage = "deathhound_hq_home.png";
    final String barcodeImage =
        "deathhound_employee_barcode.png";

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
            public boolean shouldOverrideUrlLoading(
                    WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (request.isForMainFrame() &&
                        "hq".equals(uri.getScheme())) {
                    String route = uri.getHost();
                    view.post(() -> openHomeLink(route));
                }
                return true;
            }
        });
        root.addView(homeWeb,
            new LinearLayout.LayoutParams(-1, -1));

        boolean use24Hour =
            android.text.format.DateFormat.is24HourFormat(this);

        String html =
            "<!doctype html><html><head>" +
            "<meta name='viewport' content='width=device-width," +
            "initial-scale=1'>" +
            "<style>html{background:#080b14}body{margin:0;" +
            "min-height:100vh;display:flex;align-items:center;" +
            "background:#080b14}.art{position:relative;width:100%;" +
            "line-height:0}.art img{display:block;width:100%;height:auto}" +
            ".tap{position:absolute;display:block;border-radius:14px;" +
            "-webkit-tap-highlight-color:rgba(255,48,75,.25)}" +
            ".tap:focus{outline:none}" +
            ".tap:focus-visible{outline:2px solid #fff;outline-offset:-4px}" +
            ".clock{position:absolute;left:0;top:14.4%;width:100%;" +
            "height:3%;box-sizing:border-box;padding:0 4%;" +
            "display:flex;justify-content:space-between;align-items:center;" +
            "background:#080808;color:white;font:bold 3.1vw sans-serif;" +
            "line-height:1.1;overflow:hidden;pointer-events:none;z-index:2}" +
            ".clock span{white-space:nowrap}" +
            "</style></head><body><main class='art'>" +
            "<img src='" + homeImage +
            "' alt='DeathHound HQ Command Centre'>" +
            "<div class='clock'><span id='date'></span>" +
            "<span id='time'></span></div>" +
            hotspot("kitting", "Kitting Assistant", 3f, 51.5f, 46f, 7.6f) +
            hotspot("budget", "Beach Budget", 51f, 51.5f, 46f, 7.6f) +
            hotspot("patrol", "Patrol Roster", 3f, 59.8f, 46f, 7.1f) +
            hotspot("alarm", "Nurse Jess Alarm", 51f, 59.8f, 46f, 7.1f) +
            hotspot("fubs", "FUBS RP Edition", 3f, 67.7f, 46f, 7.3f) +
            hotspot("tips", "Self Help Tips", 51f, 67.7f, 46f, 7.3f) +
            hotspot("worktools", "Employee barcode", 3f, 75.8f, 94f, 7.9f) +
            hotspot("home", "Home", 2f, 86.2f, 14.6f, 10.2f) +
            hotspot("workshop", "Jess Workshop", 18.5f, 86.2f, 14.9f, 10.2f) +
            hotspot("voice", "Jess Voice", 34.8f, 86.2f, 14.6f, 10.2f) +
            hotspot("messages", "Jess Messages", 51.3f, 86.2f, 14.9f, 10.2f) +
            hotspot("help", "Jess Help Centre", 67.8f, 86.2f, 14.7f, 10.2f) +
            hotspot("egg", "Jess Easter Egg", 84.1f, 86.2f, 14.2f, 10.2f) +
            "</main><script>function tick(){var now=new Date();" +
            "document.getElementById('date').textContent=" +
            "now.toLocaleDateString('en-AU',{weekday:'short'," +
            "day:'2-digit',month:'short',year:'numeric'});" +
            "document.getElementById('time').textContent=" +
            "now.toLocaleTimeString('en-AU',{hour:'2-digit'," +
            "minute:'2-digit',hour12:" + (!use24Hour) + "});}" +
            "tick();setInterval(tick,1000);</script></body></html>";

        homeWeb.loadDataWithBaseURL(
            "file:///android_asset/", html, "text/html", "UTF-8", null);
    }

    void openHomeLink(String route) {
        if (route == null) return;
        switch (route) {
            case "home": home(); break;
            case "worktools": workTools(); break;
            case "workshop": applications(); break;
            case "kitting": appInfo("Kitting Assistant"); break;
            case "budget": appInfo("Beach Budget Assistant"); break;
            case "patrol": appInfo("Patrol Roster"); break;
            case "alarm": appInfo("Nurse Jess Alarm"); break;
            case "fubs": appInfo("FUBS RP Edition"); break;
            case "tips": appInfo("Self Help Tips"); break;
            case "voice":
                info("JESS VOICE", "Voice tools are not yet linked.");
                break;
            case "messages":
                info("JESS MESSAGES", "Messages are not yet connected.");
                break;
            case "help": helpCentre(); break;
            case "egg": industries(); break;
        }
    }

    void fallbackHome() {
        pageLayout("COMMAND CENTRE");
        content.addView(text(
            "Home artwork could not be loaded: " + homeImage, 15, grey));
        card("WORK TOOLS", "Employee barcode", this::workTools);
        card("APPLICATIONS", "DeathHound Android applications", this::applications);
        card("PROJECTS", "Development and future ideas", this::projects);
        card("SURF LIFESAVING", "Patrol and equipment tools", this::surf);
        card("DEATHHOUND INDUSTRIES", "Caffeine and stubbornness", this::industries);
        card("SETTINGS", "HQ information and configuration", this::settings);
        footer();
    }

    void applications() {
        currentPage = "APPLICATIONS";
        pageLayout("JESS WORKSHOP");
        card("NURSE JESS ALARM", "Wake-up alarm application",
            () -> appInfo("Nurse Jess Alarm"));
        card("BEACH BUDGET", "Personal budget assistant",
            () -> appInfo("Beach Budget Assistant"));
        card("KITTING ASSISTANT", "Warehouse kitting tools",
            () -> appInfo("Kitting Assistant"));
        card("PATROL ROSTER", "Surf lifesaving patrol management",
            () -> appInfo("Patrol Roster"));
        card("FUBS RP EDITION", "Power and signal monitoring",
            () -> appInfo("FUBS RP Edition"));
        card("SELF HELP TIPS", "Self-help reminder cards",
            () -> appInfo("Self Help Tips"));
        card("PROJECTS", "Development and future ideas", this::projects);
        card("SURF LIFESAVING", "Patrol and equipment tools", this::surf);
        card("DEATHHOUND INDUSTRIES", "Caffeine and stubbornness", this::industries);
        card("SETTINGS", "HQ information and configuration", this::settings);
        button("BACK TO HOME", this::home);
        footer();
    }

    void appInfo(String name) {
        if ("Self Help Tips".equals(name)) {
            selfHelp();
            return;
        }

        String[][] targets;

        switch (name) {
            case "Nurse Jess Alarm":
                targets = new String[][] {{
                    "com.deathhound.nursejessalarm",
                    "com.deathhound.nursejessalarm.MainActivity"
                }};
                break;

            case "Beach Budget Assistant":
                targets = new String[][] {{
                    "com.beachbudget.assistant",
                    "com.beachbudget.assistant.MainActivity"
                }};
                break;

            case "Patrol Roster":
                targets = new String[][] {
                    {
                        "com.deathhound.patrol",
                        "com.deathhound.patrol.MainActivity"
                    },
                    {
                        "au.dhi.patrol",
                        "au.dhi.patrol.MainActivity"
                    }
                };
                break;

            case "FUBS RP Edition":
                targets = new String[][] {{
                    "au.com.deathhound.widget",
                    "au.com.deathhound.widget.MainActivity"
                }};
                break;

            case "Kitting Assistant":
                targets = new String[][] {
                    {
                        "au.com.deathhound.qantaskitting.logintest",
                        "au.com.deathhound.qantaskitting.MainActivity"
                    },
                    {
                        "au.com.deathhound.qantaskitting",
                        "au.com.deathhound.qantaskitting.MainActivity"
                    }
                };
                break;

            default:
                info(name, "Application shortcut is not yet linked.");
                return;
        }

        for (String[] target : targets) {
            Intent launch = Intent.makeMainActivity(
                new ComponentName(target[0], target[1]));

            launch.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);

            try {
                startActivity(launch);
                return;
            } catch (ActivityNotFoundException e) {
                // Try another verified build, if available.
            } catch (SecurityException e) {
                info(name,
                    "Android blocked this shortcut. " +
                    "Try opening the app from your phone's app drawer.");
                return;
            }
        }

        info(name,
            "This app could not be opened. " +
            "Check that it is installed on this phone.");
    }

    SharedPreferences tipPreferences() {
        return getSharedPreferences(
            "self_help_tips", MODE_PRIVATE);
    }

    int dailyTipIndex(String date) {
        SharedPreferences p = tipPreferences();
        int index =
            Math.max(0, p.getInt("daily_index", 0)) % TIPS.length;

        if (!date.equals(p.getString("daily_date", date))) {
            index = (index + 1) % TIPS.length;
        }

        p.edit()
            .putString("daily_date", date)
            .putInt("daily_index", index)
            .apply();

        return index;
    }

    Set<String> savedTipIds() {
        return new HashSet<>(
            tipPreferences().getStringSet(
                "saved_ids", new HashSet<String>()));
    }

    void saveTip(Uri uri) {
        String id = uri.getQueryParameter("id");
        boolean valid = false;

        for (String[] tip : TIPS) {
            if (tip[0].equals(id)) {
                valid = true;
            }
        }

        if (!valid) return;

        Set<String> saved = savedTipIds();

        if ("1".equals(uri.getQueryParameter("save"))) {
            saved.add(id);
        } else {
            saved.remove(id);
        }

        tipPreferences().edit()
            .putStringSet("saved_ids", saved)
            .apply();
    }

    void selfHelp() {
        closeHomeArtwork();
        currentPage = "SELF HELP";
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
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request) {

                Uri uri = request.getUrl();

                if (request.isForMainFrame() &&
                        "hq".equals(uri.getScheme())) {

                    view.post(() -> {
                        if ("tip-save".equals(uri.getHost())) {
                            saveTip(uri);
                        } else {
                            openHomeLink(uri.getHost());
                        }
                    });
                }

                return true;
            }
        });

        root.addView(
            homeWeb,
            new LinearLayout.LayoutParams(-1, -1));

        homeWeb.loadDataWithBaseURL(
            "file:///android_asset/",
            selfHelpHtml(),
            "text/html",
            "UTF-8",
            null);
    }

    String selfHelpHtml() {
        JSONArray cards = new JSONArray();

        for (String[] tip : TIPS) {
            JSONArray row = new JSONArray();

            for (String value : tip) {
                row.put(value);
            }

            cards.put(row);
        }

        JSONArray saved = new JSONArray();

        for (String id : savedTipIds()) {
            saved.put(id);
        }

        int daily =
            dailyTipIndex(java.time.LocalDate.now().toString());

        return """
            <!doctype html>
            <html lang="en-AU">
            <head>
            <meta charset="utf-8">
            <meta name="viewport"
                  content="width=device-width,initial-scale=1">

            <style>
            *{box-sizing:border-box}
            [hidden]{display:none!important}

            body{
              margin:0;
              background:#08090c;
              color:white;
              font-family:Arial,sans-serif;
            }

            button,a{
              -webkit-tap-highlight-color:rgba(255,35,50,.25);
            }

            button{
              font:inherit;
              color:inherit;
              cursor:pointer;
            }

            button:focus-visible,a:focus-visible{
              outline:2px solid white;
              outline-offset:3px;
            }

            .screen{
              max-width:600px;
              margin:auto;
              overflow:hidden;
            }

            .brand{
              position:relative;
              padding-top:27.7%;
              overflow:hidden;
            }

            .brand img{
              position:absolute;
              top:0;
              left:0;
              width:100%;
              height:auto;
            }

            .banner{
              margin:8px 12px 16px;
              padding:14px 8px;
              text-align:center;
              border:2px solid #ff283a;
              border-radius:14px;
              background:linear-gradient(#252528,#050506);
              box-shadow:0 0 10px #f22,inset 0 0 7px #c22;
              font-size:clamp(22px,6.5vw,38px);
              font-weight:900;
              font-style:italic;
              text-shadow:1px 2px 1px #777;
            }

            .bulb{
              display:inline-block;
              width:24px;
              height:28px;
              vertical-align:middle;
              margin-right:8px;
              fill:none;
              stroke:#ff3445;
              stroke-width:2;
              filter:drop-shadow(0 0 4px red);
            }

            .tabs{
              display:grid;
              grid-template-columns:repeat(3,1fr);
              gap:8px;
              margin:0 14px 18px;
            }

            .tab,.action,.browse{
              border:2px solid #aaa;
              border-radius:13px;
              background:linear-gradient(#252527,#080809);
              font-weight:900;
              font-style:italic;
              min-height:48px;
              padding:10px 5px;
              font-size:clamp(14px,4vw,23px);
            }

            .tab.active,.primary{
              background:linear-gradient(#ff192b,#b50012);
              border-color:#fff;
              box-shadow:0 0 4px #fff,0 0 10px #f22;
            }

            .card{
              margin:0 13px 18px;
              padding:20px 15px;
              border:2px solid #fff;
              border-radius:25px;
              background:linear-gradient(135deg,#18181a,#060607);
              box-shadow:0 0 4px #fff,0 0 12px #f11,
                         inset 0 0 9px #e11;
              text-align:center;
            }

            .eyebrow{
              font-size:clamp(16px,4.6vw,25px);
              font-weight:900;
              font-style:italic;
              margin:0 0 16px;
            }

            .topic{
              font-size:clamp(36px,14vw,72px);
              line-height:1.03;
              font-style:italic;
              margin:0 0 13px;
              overflow-wrap:break-word;
            }

            .quote,.practice{
              font-size:clamp(19px,5.4vw,31px);
              line-height:1.3;
              font-weight:700;
              margin:0;
            }

            .try{
              margin:23px 0 15px;
              padding:8px 3px;
              border-top:2px solid #ef273a;
              border-bottom:2px solid #ef273a;
              font-size:clamp(17px,5vw,28px);
              font-style:italic;
              font-weight:900;
            }

            .actions{
              display:grid;
              grid-template-columns:1fr 1fr;
              gap:12px;
              margin-top:23px;
            }

            .action{
              border-color:#fff;
              box-shadow:0 0 7px #f22;
              min-height:54px;
            }

            .bookmark{
              height:22px;
              width:17px;
              fill:none;
              stroke:white;
              stroke-width:2;
              vertical-align:middle;
              margin-right:5px;
            }

            .browse{
              display:block;
              width:calc(100% - 40px);
              margin:0 20px 15px;
              border-color:white;
              box-shadow:0 0 8px #f22;
            }

            .list{
              margin:0 14px 18px;
            }

            .list h2{
              text-align:center;
              font-style:italic;
              font-size:26px;
            }

            .tip-row{
              display:block;
              width:100%;
              text-align:left;
              margin:0 0 13px;
              padding:16px;
              border:2px solid #ee2639;
              border-radius:16px;
              background:linear-gradient(#222225,#080809);
              box-shadow:0 0 6px #a11;
            }

            .tip-row strong{
              display:block;
              font-size:23px;
              font-style:italic;
              margin-bottom:8px;
            }

            .tip-row span{
              display:block;
              font-size:17px;
              line-height:1.4;
              color:#e4e4e7;
            }

            .empty{
              border:1px solid #ff3445;
              border-radius:16px;
              padding:22px;
              text-align:center;
              line-height:1.6;
            }

            .sea{
              position:relative;
              padding-top:30%;
              overflow:hidden;
              background:#210c10;
            }

            .sea img{
              position:absolute;
              top:0;
              left:0;
              width:100%;
              height:auto;
              transform:translateY(-28%);
              filter:brightness(.7);
            }

            .sea p{
              position:absolute;
              bottom:8%;
              left:4%;
              right:4%;
              margin:0;
              text-align:center;
              font-size:clamp(13px,3.8vw,20px);
              font-style:italic;
              font-weight:700;
              text-shadow:0 2px 5px black;
            }

            .dock{
              position:relative;
              overflow:hidden;
              padding-top:22%;
              background:black;
            }

            .dock img{
              position:absolute;
              top:0;
              left:0;
              width:100%;
              height:auto;
              transform:translateY(-85.7%);
            }

            .dock a{
              position:absolute;
              top:4.4%;
              height:90.3%;
              border-radius:14px;
              display:block;
            }
            </style>
            </head>

            <body>
            <main class="screen">

            <header class="brand">
              <img src="__HOME__"
                   alt="DeathHound Industries HQ">
            </header>

            <h1 class="banner">
              <svg class="bulb"
                   viewBox="0 0 24 30"
                   aria-hidden="true">
                <path d="M8 21c0-5-5-6-5-11a9 9 0 0 1 18 0c0 5-5 6-5 11M8 23h8M9 26h6M10 29h4M9 11l3 4 3-4M12 15v6"/>
              </svg>
              SELF HELP TIPS
            </h1>

            <nav class="tabs" aria-label="Tip collections">
              <button class="tab active"
                      data-mode="today"
                      type="button">TODAY</button>
              <button class="tab"
                      data-mode="all"
                      type="button">ALL TIPS</button>
              <button class="tab"
                      data-mode="saved"
                      type="button">SAVED</button>
            </nav>

            <section class="card"
                     id="tip-card"
                     aria-labelledby="topic">

              <p class="eyebrow">TODAY'S REMINDER</p>
              <h2 class="topic" id="topic"></h2>
              <p class="quote" id="quote"></p>

              <h3 class="try">TRY THIS TODAY</h3>
              <p class="practice" id="practice"></p>

              <div class="actions">
                <button class="action"
                        id="save"
                        type="button"
                        aria-pressed="false">
                  <svg class="bookmark"
                       viewBox="0 0 18 24"
                       aria-hidden="true">
                    <path d="M2 2h14v20l-7-5-7 5z"/>
                  </svg>
                  <span id="save-label">SAVE TIP</span>
                </button>

                <button class="action primary"
                        id="next"
                        type="button">NEXT TIP &#8594;</button>
              </div>
            </section>

            <section class="list" id="list-view" hidden>
              <h2 id="list-title"></h2>
              <div id="tip-list"></div>
            </section>

            <button class="browse"
                    id="browse"
                    type="button">BROWSE ALL 7 TIPS</button>

            <div class="sea">
              <img src="__HOME__" alt="">
              <p>Powered by caffeine and stubbornness.</p>
            </div>

            <nav class="dock" aria-label="HQ navigation">
              <img src="__HOME__" alt="">

              <a href="hq://home"
                 aria-label="Home (SDJ)"
                 style="left:2%;width:14.6%"></a>

              <a href="hq://workshop"
                 aria-label="SDJ Workshop"
                 style="left:18.5%;width:14.9%"></a>

              <a href="hq://voice"
                 aria-label="SDJ Voice"
                 style="left:34.8%;width:14.6%"></a>

              <a href="hq://messages"
                 aria-label="SDJ Messages"
                 style="left:51.3%;width:14.9%"></a>

              <a href="hq://help"
                 aria-label="SDJ Help Centre"
                 style="left:67.8%;width:14.7%"></a>

              <a href="hq://egg"
                 aria-label="SDJ Easter Egg"
                 style="left:84.1%;width:14.2%"></a>
            </nav>

            </main>

            <script>
            const tips = __TIPS__;
            const saved = new Set(__SAVED__);
            let current = __INDEX__;
            let mode = 'today';

            const byId = id => document.getElementById(id);

            function render() {
              document.querySelectorAll('[data-mode]')
                .forEach(button => {
                  const active = button.dataset.mode === mode;
                  button.classList.toggle('active', active);
                  button.setAttribute(
                    'aria-pressed', String(active));
                });

              byId('tip-card').hidden = mode !== 'today';
              byId('list-view').hidden = mode === 'today';
              byId('browse').hidden = mode === 'all';

              if (mode === 'today') {
                const tip = tips[current];
                const isSaved = saved.has(tip[0]);

                byId('topic').textContent = tip[1];
                byId('quote').textContent = tip[2];
                byId('practice').textContent = tip[3];

                byId('save-label').textContent =
                  isSaved ? 'SAVED \u2713' : 'SAVE TIP';

                byId('save').setAttribute(
                  'aria-pressed', String(isSaved));

                return;
              }

              byId('list-title').textContent =
                mode === 'saved' ? 'SAVED TIPS' : 'ALL TIPS';

              const list = byId('tip-list');
              list.textContent = '';

              tips.forEach((tip, index) => {
                if (mode === 'saved' &&
                    !saved.has(tip[0])) {
                  return;
                }

                const button =
                  document.createElement('button');

                button.type = 'button';
                button.className = 'tip-row';

                const title =
                  document.createElement('strong');

                const summary =
                  document.createElement('span');

                title.textContent =
                  tip[1] + (saved.has(tip[0]) ? ' \u2665' : '');

                summary.textContent = tip[2];

                button.appendChild(title);
                button.appendChild(summary);

                button.onclick = () => {
                  current = index;
                  show('today');
                  window.scrollTo(0, 0);
                };

                list.appendChild(button);
              });

              if (!list.children.length) {
                const empty = document.createElement('p');
                empty.className = 'empty';
                empty.textContent =
                  'No saved tips yet. Save a reminder to keep it here.';
                list.appendChild(empty);
              }
            }

            function show(view) {
              mode = view;
              render();
            }

            document.querySelectorAll('[data-mode]')
              .forEach(button => {
                button.onclick = () =>
                  show(button.dataset.mode);
              });

            byId('save').onclick = () => {
              const id = tips[current][0];
              const save = !saved.has(id);

              if (save) {
                saved.add(id);
              } else {
                saved.delete(id);
              }

              render();

              window.location.href =
                'hq://tip-save?id=' +
                encodeURIComponent(id) +
                '&save=' + (save ? '1' : '0');
            };

            byId('next').onclick = () => {
              current = (current + 1) % tips.length;
              render();
              byId('tip-card').scrollIntoView();
            };

            byId('browse').onclick = () => show('all');

            byId('browse').textContent =
              'BROWSE ALL ' + tips.length + ' TIPS';

            render();
            </script>
            </body>
            </html>
            """.replace("__HOME__", homeImage)
               .replace("__TIPS__", cards.toString().replace("<", "\\u003c"))
               .replace("__SAVED__", saved.toString())
               .replace("__INDEX__", String.valueOf(daily));
    }

    void projects() {
        currentPage = "PROJECTS";
        pageLayout("PROJECTS");
        card("ANDROID DEVELOPMENT", "Builds and application projects",
            () -> info("ANDROID DEVELOPMENT", "DeathHound Android projects"));
        card("FUTURE IDEAS", "Concepts and new inventions",
            () -> info("FUTURE IDEAS", "DeathHound Industries idea collection"));
        card("GITHUB", "Open the development website",
            () -> openWebsite("https://github.com"));
        button("BACK TO HOME", this::home);
        footer();
    }

    void surf() {
        currentPage = "SURF";
        pageLayout("SURF LIFESAVING");
        card("PATROL ROSTER", "Patrol schedules and attendance",
            () -> appInfo("Patrol Roster"));
        card("EQUIPMENT CHECKLIST", "Patrol equipment management",
            () -> info("EQUIPMENT", "Equipment checklist module"));
        button("BACK TO HOME", this::home);
        footer();
    }

    void industries() {
        currentPage = "INDUSTRIES";
        pageLayout("DEATHHOUND INDUSTRIES");
        content.addView(heading(
            "WE DON'T KNOW WHAT WE'RE DOING,\n" +
            "BUT FUCK ME, WE'RE DOING IT LOUDLY.", 18));
        space(content, 20);
        content.addView(text(
            "Powered by caffeine and stubbornness.", 16, red));
        button("BACK TO HOME", this::home);
        footer();
    }

    void settings() {
        currentPage = "SETTINGS";
        pageLayout("SETTINGS");
        card("ABOUT DEATHHOUND HQ", "Android command centre",
            () -> info("DEATHHOUND HQ",
                "DeathHound Industries\nAndroid Edition"));
        button("BACK TO HOME", this::home);
        footer();
    }

    void helpCentre() {
        currentPage = "HELP";
        pageLayout("JESS HELP CENTRE");
        card("EMPLOYEE BARCODE",
            "Open your scanner barcode", this::workTools);
        card("WORKSHOP",
            "Applications and projects", this::applications);
        card("SETTINGS",
            "About DeathHound HQ", this::settings);
        button("BACK TO HOME", this::home);
        footer();
    }

    void workTools() {
        currentPage = "WORK TOOLS";
        pageLayout("WORK TOOLS & QUICK ACCESS");
        content.addView(heading("EMPLOYEE BARCODE", 21));

        Bitmap barcode = loadImage(barcodeImage);

        if (barcode != null) {
            ImageView picture = new ImageView(this);
            picture.setImageBitmap(barcode);
            picture.setAdjustViewBounds(true);
            picture.setScaleType(ImageView.ScaleType.FIT_CENTER);
            picture.setBackgroundColor(white);
            picture.setPadding(dp(12), dp(20), dp(12), dp(20));
            picture.setContentDescription("NEXT3PL employee barcode");

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

            p.setMargins(0, dp(20), 0, dp(20));
            content.addView(picture, p);

            content.addView(text(
                "NEXT3PL EMPLOYEE ACCESS\n" +
                "Scanner verification successful",
                15,
                grey));
        } else {
            content.addView(text(
                "Barcode image not found", 18, red));
        }

        space(content, 24);
        button("BACK TO HOME", this::home);
        footer();
    }

    @Override
    public void onBackPressed() {
        if ("HOME".equals(currentPage)) {
            super.onBackPressed();
        } else {
            home();
        }
    }

    @Override
    protected void onDestroy() {
        closeHomeArtwork();
        super.onDestroy();
    }
}
