package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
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

public class MainActivity extends Activity {

    final int bg = Color.rgb(8, 11, 20);
    final int red = Color.rgb(255, 48, 75);
    final int panel = Color.rgb(33, 23, 32);
    final int white = Color.WHITE;
    final int grey = Color.LTGRAY;

    final String homeImage = "deathhound_hq_home.png";
    final String barcodeImage =
        "deathhound_employee_barcode.png";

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
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);

            try {
                startActivity(launch);
                return;
            } catch (ActivityNotFoundException e) {
                // Try another verified build of this app, if available.
            } catch (SecurityException e) {
                info(name, "Android blocked this shortcut. " +
                    "Try opening the app from your phone's app drawer.");
                return;
            }
        }

        info(name, "This app could not be opened. " +
            "Check that it is installed on this phone.");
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
            () -> info("DEATHHOUND HQ", "DeathHound Industries\nAndroid Edition"));
        button("BACK TO HOME", this::home);
        footer();
    }

    void helpCentre() {
        currentPage = "HELP";
        pageLayout("JESS HELP CENTRE");
        card("EMPLOYEE BARCODE", "Open your scanner barcode", this::workTools);
        card("WORKSHOP", "Applications and projects", this::applications);
        card("SETTINGS", "About DeathHound HQ", this::settings);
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
                "Scanner verification successful", 15, grey));
        } else {
            content.addView(text("Barcode image not found", 18, red));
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
