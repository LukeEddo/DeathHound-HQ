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
            "line-height:0;isolation:isolate}.art img{display:block;width:100%;height:auto}" +
            ".tap{position:absolute;display:block;border-radius:14px;" +
            "-webkit-tap-highlight-color:rgba(255,48,75,.25)}" +
            ".tap:focus{outline:none}" +
            ".tap:focus-visible{outline:2px solid #fff;outline-offset:-4px}" +
            ".home-active{background:linear-gradient(160deg," +
            "rgba(230,0,28,.75),rgba(120,0,16,.45));" +
            "box-shadow:inset 0 0 12px rgba(255,30,45,.55);" +
            "mix-blend-mode:screen}" +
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
            hotspot("home", "Home", 2f, 86.2f, 14.6f, 10.2f)
                .replace("class='tap'", "class='tap home-active' aria-current='page'") +
            hotspot("workshop", "Jess Workshop", 18.5f, 86.2f, 14.9f, 10.2f) +
            hotspot("voice", "Jess Voice", 34.8f, 86.2f, 14.6f, 10.2f) +
            hotspot("messages", "Jess Messages", 51.3f, 86.2f, 14.9f, 10.2f) +
            hotspot("help", "Jess Help Centre", 67.8f, 86.2f, 14.7f, 10.2f) +
            hotspot("egg", "Jess Easter Egg", 84.1f, 86.2f, 14.2f, 10.2f) +
            messageBadge(86f) +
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
            case "projects": projects(); break;
            case "android-projects": androidProjects(); break;
            case "future-ideas": futureIdeas(); break;
            case "github": openWebsite("https://github.com"); break;
            case "chatgpt": openChatGPT(); break;
            case "industries": industries(); break;
            case "settings": settings(); break;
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
                messages();
                break;
            case "help": selfHelp(); break;
            case "egg": easterEggs(); break;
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
        card("EASTER EGGS", "Git Happens and the Easter egg collection", this::easterEggs);
        footer();
    }

    void applications() {
        closeHomeArtwork();
        currentPage = "APPLICATIONS";
        createRoot();
        content = null;
        homeWeb = new WebView(this);
        homeWeb.setBackgroundColor(Color.BLACK);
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
                if (request.isForMainFrame() && "hq".equals(uri.getScheme())) {
                    view.post(() -> openHomeLink(uri.getHost()));
                }
                return true;
            }
        });
        root.addView(homeWeb, new LinearLayout.LayoutParams(-1, -1));
        homeWeb.loadDataWithBaseURL("file:///android_asset/",
            workshopHtml(), "text/html", "UTF-8", null);
    }

    String workshopHtml() {
        boolean use24Hour = android.text.format.DateFormat.is24HourFormat(this);
        return """
            <!doctype html><html lang="en-AU"><head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <style>
            *{box-sizing:border-box}[hidden]{display:none!important}
            body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;
              background:#000;color:white;font-family:Arial,sans-serif}
            .art{position:relative;width:100%;max-width:600px;line-height:0}
            .canvas-image{display:block;width:100%;height:auto}
            .tap{position:absolute;display:block;border:0;border-radius:14px;background:transparent;
              padding:0;cursor:pointer;-webkit-tap-highlight-color:rgba(255,48,75,.25)}
            .tap:focus-visible,.app-link:focus-visible{outline:2px solid white;outline-offset:-4px}
            .clock{position:absolute;left:0;top:14.4%;height:3%;width:100%;padding:0 3.2%;
              display:flex;justify-content:space-between;align-items:center;background:#080808;
              color:white;font-size:clamp(12px,3.6vw,24px);font-weight:700;font-style:italic;
              line-height:1.1;pointer-events:none;z-index:2;overflow:hidden}
            .clock span{white-space:nowrap}
            .menu-toggle{z-index:6}
            .shade{position:absolute;inset:0;width:100%;height:100%;padding:0;border:0;
              background:rgba(0,0,0,.45);z-index:5;cursor:default}
            .app-menu{position:absolute;left:3%;top:35.6%;width:94%;max-height:49%;
              overflow:auto;padding:6px;border:2px solid #ff283b;border-radius:16px;
              background:linear-gradient(#202024,#050505);box-shadow:0 0 10px #f22;
              z-index:7;line-height:1.35;overscroll-behavior:contain}
            .app-link{display:block;min-height:54px;padding:10px 12px;border-bottom:1px solid #68202a;
              border-radius:9px;color:white;text-decoration:none;-webkit-tap-highlight-color:#8e1020}
            .app-link:last-child{border-bottom:0}
            .app-link strong{display:block;font-size:clamp(14px,3.8vw,20px);font-style:italic}
            .app-link span{display:block;margin-top:3px;font-size:clamp(12px,3.2vw,15px);color:#ddd}
            .app-link:hover,.app-link:focus{background:#4a0711}
            </style></head><body>
            <main class="art">
              <img class="canvas-image" src="__WORKSHOP_IMAGE__" alt="SDJ Workshop">
              <div class="clock"><span id="workshop-date"></span><span id="workshop-time"></span></div>
              <button class="tap menu-toggle" id="apps-toggle" type="button" aria-label="Apps"
                aria-haspopup="menu" aria-expanded="false" aria-controls="apps-menu"
                style="left:2.5%;top:28.3%;width:95%;height:7.2%"></button>
              <a class="tap" href="hq://projects" aria-label="Projects"
                style="left:2.5%;top:36.25%;width:95%;height:7.1%"></a>
              <a class="tap" href="hq://industries" aria-label="DeathHound Industries"
                style="left:2.5%;top:44.2%;width:95%;height:8.1%"></a>
              <a class="tap" href="hq://settings" aria-label="Settings"
                style="left:2.5%;top:53%;width:95%;height:7.1%"></a>
              <nav aria-label="HQ navigation">
                <a class="tap" href="hq://home" aria-label="Home (SDJ)" style="left:2%;top:88.2%;width:14.6%;height:10.1%"></a>
                <a class="tap" href="hq://workshop" aria-label="SDJ Workshop" aria-current="page" style="left:18.5%;top:88.2%;width:14.9%;height:10.1%"></a>
                <a class="tap" href="hq://voice" aria-label="SDJ Voice" style="left:34.8%;top:88.2%;width:14.6%;height:10.1%"></a>
                <a class="tap" href="hq://messages" aria-label="SDJ Messages" style="left:51.3%;top:88.2%;width:14.9%;height:10.1%"></a>
                <a class="tap" href="hq://help" aria-label="SDJ Help Centre" style="left:67.8%;top:88.2%;width:14.7%;height:10.1%"></a>
                <a class="tap" href="hq://egg" aria-label="SDJ Easter Egg" style="left:84.1%;top:88.2%;width:14.2%;height:10.1%"></a>
              </nav>
              __MESSAGE_BADGE__
              <button class="shade" id="apps-shade" type="button" aria-label="Close apps menu" tabindex="-1" hidden></button>
              <section class="app-menu" id="apps-menu" role="menu" aria-label="Apps" hidden>
                <a class="app-link" href="hq://alarm" role="menuitem" tabindex="-1"><strong>NURSE JESS ALARM</strong><span>Wake-up alarm application</span></a>
                <a class="app-link" href="hq://budget" role="menuitem" tabindex="-1"><strong>BEACH BUDGET</strong><span>Personal budget assistant</span></a>
                <a class="app-link" href="hq://kitting" role="menuitem" tabindex="-1"><strong>KITTING ASSISTANT</strong><span>Warehouse kitting tools</span></a>
                <a class="app-link" href="hq://patrol" role="menuitem" tabindex="-1"><strong>PATROL ROSTER</strong><span>Patrol schedules and attendance</span></a>
                <a class="app-link" href="hq://fubs" role="menuitem" tabindex="-1"><strong>FUBS RP EDITION</strong><span>Power and signal monitoring</span></a>
              </section>
            </main>
            <script>
            const toggle=document.getElementById('apps-toggle'),menu=document.getElementById('apps-menu');
            const shade=document.getElementById('apps-shade'),items=[...menu.querySelectorAll('[role="menuitem"]')];
            function closeApps(focus){
              menu.hidden=true;shade.hidden=true;toggle.setAttribute('aria-expanded','false');
              if(focus!==false)toggle.focus();
            }
            function openApps(){menu.hidden=false;shade.hidden=false;toggle.setAttribute('aria-expanded','true');items[0].focus();}
            toggle.onclick=()=>menu.hidden?openApps():closeApps();shade.onclick=()=>closeApps();
            window.closeWorkshopMenu=()=>{if(menu.hidden)return false;closeApps();return true;};
            items.forEach(item=>item.addEventListener('click',()=>closeApps(false)));
            toggle.addEventListener('keydown',event=>{
              if(event.key==='ArrowDown'||event.key==='ArrowUp'){event.preventDefault();event.stopPropagation();openApps();
                if(event.key==='ArrowUp')items[items.length-1].focus();}
            });
            document.addEventListener('keydown',event=>{
              if(menu.hidden)return;
              const index=items.indexOf(document.activeElement);
              if(event.key==='Escape'){event.preventDefault();closeApps();}
              else if(event.key==='Tab')closeApps();
              else if(event.key==='ArrowDown'){event.preventDefault();items[(index+1)%items.length].focus();}
              else if(event.key==='ArrowUp'){event.preventDefault();items[(index+items.length-1)%items.length].focus();}
              else if(event.key==='Home'){event.preventDefault();items[0].focus();}
              else if(event.key==='End'){event.preventDefault();items[items.length-1].focus();}
            });
            function tickWorkshop(){
              const now=new Date();
              document.getElementById('workshop-date').textContent=now.toLocaleDateString('en-AU',
                {weekday:'short',day:'2-digit',month:'short',year:'numeric'});
              document.getElementById('workshop-time').textContent=now.toLocaleTimeString('en-AU',
                {hour:'2-digit',minute:'2-digit',hour12:__HOUR12__});
            }
            tickWorkshop();setInterval(tickWorkshop,1000);
            </script></body></html>
            """.replace("__WORKSHOP_IMAGE__", workshopImage)
               .replace("__MESSAGE_BADGE__", messageBadge(88f))
               .replace("__HOUR12__", String.valueOf(!use24Hour));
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

    SharedPreferences tipPreferences() {
        return getSharedPreferences("self_help_tips", MODE_PRIVATE);
    }

    int dailyTipIndex(String date) {
        SharedPreferences p = tipPreferences();
        int index = Math.max(0, p.getInt("daily_index", 0)) % TIPS.length;
        if (!date.equals(p.getString("daily_date", date))) {
            index = (index + 1) % TIPS.length;
        }
        p.edit().putString("daily_date", date)
            .putInt("daily_index", index).apply();
        return index;
    }

    Set<String> savedTipIds() {
        return new HashSet<>(tipPreferences().getStringSet(
            "saved_ids", new HashSet<String>()));
    }

    void saveTip(Uri uri) {
        String id = uri.getQueryParameter("id");
        boolean valid = false;
        for (String[] tip : TIPS) {
            if (tip[0].equals(id)) valid = true;
        }
        if (!valid) return;
        Set<String> saved = savedTipIds();
        if ("1".equals(uri.getQueryParameter("save"))) saved.add(id);
        else saved.remove(id);
        tipPreferences().edit().putStringSet("saved_ids", saved).apply();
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
                    WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (request.isForMainFrame() && "hq".equals(uri.getScheme())) {
                    view.post(() -> {
                        if ("tip-save".equals(uri.getHost())) saveTip(uri);
                        else openHomeLink(uri.getHost());
                    });
                }
                return true;
            }
        });
        root.addView(homeWeb, new LinearLayout.LayoutParams(-1, -1));
        homeWeb.loadDataWithBaseURL("file:///android_asset/",
            selfHelpHtml(), "text/html", "UTF-8", null);
    }

    String selfHelpHtml() {
        JSONArray cards = new JSONArray();
        for (String[] tip : TIPS) {
            JSONArray row = new JSONArray();
            for (String value : tip) row.put(value);
            cards.put(row);
        }
        JSONArray saved = new JSONArray();
        for (String id : savedTipIds()) saved.put(id);
        int daily = dailyTipIndex(java.time.LocalDate.now().toString());
        return """
            <!doctype html><html lang="en-AU"><head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <style>
            *{box-sizing:border-box} [hidden]{display:none!important}
            body{margin:0;background:#08090c;color:white;font-family:Arial,sans-serif}
            button,a{-webkit-tap-highlight-color:rgba(255,35,50,.25)}
            button{font:inherit;color:inherit;cursor:pointer}
            button:focus-visible,a:focus-visible{outline:2px solid white;outline-offset:3px}
            .screen{max-width:600px;margin:auto;overflow:hidden}
            .brand{position:relative;padding-top:27.7%;overflow:hidden}
            .brand img{position:absolute;top:0;left:0;width:100%;height:auto}
            .banner{margin:8px 12px 16px;padding:14px 8px;text-align:center;
              border:2px solid #ff283a;border-radius:14px;background:linear-gradient(#252528,#050506);
              box-shadow:0 0 10px #f22,inset 0 0 7px #c22;font-size:clamp(22px,6.5vw,38px);
              font-weight:900;font-style:italic;text-shadow:1px 2px 1px #777}
            .bulb{display:inline-block;width:24px;height:28px;vertical-align:middle;
              margin-right:8px;fill:none;stroke:#ff3445;stroke-width:2;filter:drop-shadow(0 0 4px red)}
            .tabs{display:grid;grid-template-columns:repeat(3,1fr);gap:8px;margin:0 14px 18px}
            .tab,.action,.browse{border:2px solid #aaa;border-radius:13px;
              background:linear-gradient(#252527,#080809);font-weight:900;font-style:italic;
              min-height:48px;padding:10px 5px;font-size:clamp(14px,4vw,23px)}
            .tab.active,.primary{background:linear-gradient(#ff192b,#b50012);
              border-color:#fff;box-shadow:0 0 4px #fff,0 0 10px #f22}
            .card{margin:0 13px 18px;padding:20px 15px;border:2px solid #fff;
              border-radius:25px;background:linear-gradient(135deg,#18181a,#060607);
              box-shadow:0 0 4px #fff,0 0 12px #f11,inset 0 0 9px #e11;text-align:center}
            .eyebrow{font-size:clamp(16px,4.6vw,25px);font-weight:900;font-style:italic;margin:0 0 16px}
            .topic{font-size:clamp(36px,14vw,72px);line-height:1.03;font-style:italic;
              margin:0 0 13px;overflow-wrap:break-word}
            .quote,.practice{font-size:clamp(19px,5.4vw,31px);line-height:1.3;font-weight:700;margin:0}
            .try{margin:23px 0 15px;padding:8px 3px;border-top:2px solid #ef273a;
              border-bottom:2px solid #ef273a;font-size:clamp(17px,5vw,28px);font-style:italic;font-weight:900}
            .actions{display:grid;grid-template-columns:1fr 1fr;gap:12px;margin-top:23px}
            .action{border-color:#fff;box-shadow:0 0 7px #f22;min-height:54px}
            .bookmark{height:22px;width:17px;fill:none;stroke:white;stroke-width:2;
              vertical-align:middle;margin-right:5px}
            .browse{display:block;width:calc(100% - 40px);margin:0 20px 15px;
              border-color:white;box-shadow:0 0 8px #f22}
            .list{margin:0 14px 18px}.list h2{text-align:center;font-style:italic;font-size:26px}
            .tip-row{display:block;width:100%;text-align:left;margin:0 0 13px;padding:16px;
              border:2px solid #ee2639;border-radius:16px;background:linear-gradient(#222225,#080809);
              box-shadow:0 0 6px #a11}
            .tip-row strong{display:block;font-size:23px;font-style:italic;margin-bottom:8px}
            .tip-row span{display:block;font-size:17px;line-height:1.4;color:#e4e4e7}
            .empty{border:1px solid #ff3445;border-radius:16px;padding:22px;text-align:center;line-height:1.6}
            .sea{position:relative;padding-top:30%;overflow:hidden;background:#210c10}
            .sea img{position:absolute;top:0;left:0;width:100%;height:auto;
              transform:translateY(-28%);filter:brightness(.7)}
            .sea p{position:absolute;bottom:8%;left:4%;right:4%;margin:0;text-align:center;
              font-size:clamp(13px,3.8vw,20px);font-style:italic;font-weight:700;text-shadow:0 2px 5px black}
            .dock{position:relative;overflow:hidden;padding-top:22%;background:black}
            .dock img{position:absolute;top:0;left:0;width:100%;height:auto;transform:translateY(-85.7%)}
            .dock a{position:absolute;top:4.4%;height:90.3%;border-radius:14px;display:block}
            </style></head><body><main class="screen">
            <header class="brand"><img src="__HOME__" alt="DeathHound Industries HQ"></header>
            <h1 class="banner"><svg class="bulb" viewBox="0 0 24 30" aria-hidden="true">
              <path d="M8 21c0-5-5-6-5-11a9 9 0 0 1 18 0c0 5-5 6-5 11M8 23h8M9 26h6M10 29h4M9 11l3 4 3-4M12 15v6"/>
            </svg>SELF HELP TIPS</h1>
            <nav class="tabs" aria-label="Tip collections">
              <button class="tab active" data-mode="today" type="button">TODAY</button>
              <button class="tab" data-mode="all" type="button">ALL TIPS</button>
              <button class="tab" data-mode="saved" type="button">SAVED</button>
            </nav>
            <section class="card" id="tip-card" aria-labelledby="topic">
              <p class="eyebrow">TODAY'S REMINDER</p>
              <h2 class="topic" id="topic"></h2><p class="quote" id="quote"></p>
              <h3 class="try">TRY THIS TODAY</h3><p class="practice" id="practice"></p>
              <div class="actions">
                <button class="action" id="save" type="button" aria-pressed="false">
                  <svg class="bookmark" viewBox="0 0 18 24" aria-hidden="true"><path d="M2 2h14v20l-7-5-7 5z"/></svg>
                  <span id="save-label">SAVE TIP</span></button>
                <button class="action primary" id="next" type="button">NEXT TIP &#8594;</button>
              </div>
            </section>
            <section class="list" id="list-view" hidden>
              <h2 id="list-title"></h2><div id="tip-list"></div>
            </section>
            <button class="browse" id="browse" type="button">BROWSE ALL 7 TIPS</button>
            <div class="sea"><img src="__HOME__" alt=""><p>Powered by caffeine and stubbornness.</p></div>
            <nav class="dock" aria-label="HQ navigation">
              <img src="__HOME__" alt="">
              <a href="hq://home" aria-label="Home (SDJ)" style="left:2%;width:14.6%"></a>
              <a href="hq://workshop" aria-label="SDJ Workshop" style="left:18.5%;width:14.9%"></a>
              <a href="hq://voice" aria-label="SDJ Voice" style="left:34.8%;width:14.6%"></a>
              <a href="hq://messages" aria-label="SDJ Messages" style="left:51.3%;width:14.9%"></a>
              <a href="hq://help" aria-label="SDJ Help Centre" style="left:67.8%;width:14.7%"></a>
              <a href="hq://egg" aria-label="SDJ Easter Egg" style="left:84.1%;width:14.2%"></a>
              __MESSAGE_BADGE__
            </nav></main>
            <script>
            const tips=__TIPS__,saved=new Set(__SAVED__);
            let current=__INDEX__,mode='today';
            const byId=id=>document.getElementById(id);
            function render(){
              document.querySelectorAll('[data-mode]').forEach(button=>{
                const active=button.dataset.mode===mode;
                button.classList.toggle('active',active);
                button.setAttribute('aria-pressed',String(active));
              });
              byId('tip-card').hidden=mode!=='today';
              byId('list-view').hidden=mode==='today';
              byId('browse').hidden=mode==='all';
              if(mode==='today'){
                const tip=tips[current],isSaved=saved.has(tip[0]);
                byId('topic').textContent=tip[1];byId('quote').textContent=tip[2];
                byId('practice').textContent=tip[3];
                byId('save-label').textContent=isSaved?'SAVED \u2713':'SAVE TIP';
                byId('save').setAttribute('aria-pressed',String(isSaved));
                return;
              }
              byId('list-title').textContent=mode==='saved'?'SAVED TIPS':'ALL TIPS';
              const list=byId('tip-list');list.textContent='';
              tips.forEach((tip,index)=>{
                if(mode==='saved'&&!saved.has(tip[0]))return;
                const button=document.createElement('button');
                button.type='button';button.className='tip-row';
                const title=document.createElement('strong'),summary=document.createElement('span');
                title.textContent=tip[1]+(saved.has(tip[0])?' \u2665':'');summary.textContent=tip[2];
                button.appendChild(title);button.appendChild(summary);
                button.onclick=()=>{current=index;show('today');window.scrollTo(0,0);};
                list.appendChild(button);
              });
              if(!list.children.length){
                const empty=document.createElement('p');empty.className='empty';
                empty.textContent='No saved tips yet. Save a reminder to keep it here.';list.appendChild(empty);
              }
            }
            function show(view){mode=view;render();}
            document.querySelectorAll('[data-mode]').forEach(button=>button.onclick=()=>show(button.dataset.mode));
            byId('save').onclick=()=>{
              const id=tips[current][0],save=!saved.has(id);
              if(save)saved.add(id);else saved.delete(id);
              render();window.location.href='hq://tip-save?id='+encodeURIComponent(id)+'&save='+(save?'1':'0');
            };
            byId('next').onclick=()=>{current=(current+1)%tips.length;render();byId('tip-card').scrollIntoView();};
            byId('browse').onclick=()=>show('all');
            byId('browse').textContent='BROWSE ALL '+tips.length+' TIPS';render();
            </script></body></html>
            """.replace("__HOME__", homeImage)
               .replace("__TIPS__", cards.toString().replace("<", "\\u003c"))
               .replace("__SAVED__", saved.toString())
               .replace("__MESSAGE_BADGE__", messageBadge(0f))
               .replace("__INDEX__", String.valueOf(daily));
    }

    SharedPreferences messagePreferences() {
        return getSharedPreferences("sdj_messages", MODE_PRIVATE);
    }

    JSONArray messageNotes() {
        try {
            return new JSONArray(messagePreferences().getString("notes", "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    int unreadMessageCount() {
        JSONArray notes = messageNotes();
        int unread = 0;
        for (int i = 0; i < notes.length(); i++) {
            JSONObject note = notes.optJSONObject(i);
            if (note != null && !note.optBoolean("read", false)) unread++;
        }
        return unread;
    }

    String messageBadge(float top) {
        int unread = unreadMessageCount();
        if (unread == 0) return "";
        return "<span aria-label='" + unread + " unread notes' style='" +
            "position:absolute;z-index:3;left:63%;top:" + top +
            "%;padding:2px 5px;border:1px solid white;border-radius:99px;" +
            "background:#d40017;color:white;font:bold 12px Arial;" +
            "line-height:1.2;pointer-events:none'>" +
            (unread > 99 ? "99+" : String.valueOf(unread)) + "</span>";
    }

    // This bridge is added only to the local Messages screen.
    // No notes are created until the user presses SAVE NOTE.
    public final class MessageStore {
        @JavascriptInterface
        public boolean save(String json) {
            try {
                if (json == null || json.length() > 2200000) return false;
                JSONArray input = new JSONArray(json);
                if (input.length() > 200) return false;
                JSONArray clean = new JSONArray();
                Set<String> ids = new HashSet<>();
                for (int i = 0; i < input.length(); i++) {
                    JSONObject row = input.getJSONObject(i);
                    String id = row.getString("id");
                    String title = row.getString("title").trim();
                    String body = row.getString("body");
                    long created = row.getLong("created");
                    long updated = row.getLong("updated");
                    if (!id.matches("[A-Za-z0-9-]{1,80}") || !ids.add(id) ||
                            title.isEmpty() || title.length() > 120 ||
                            body.length() > 10000 || created <= 0 || updated <= 0) {
                        return false;
                    }
                    JSONObject note = new JSONObject();
                    note.put("id", id);
                    note.put("title", title);
                    note.put("body", body);
                    note.put("created", created);
                    note.put("updated", updated);
                    note.put("read", row.getBoolean("read"));
                    note.put("saved", row.getBoolean("saved"));
                    clean.put(note);
                }
                return messagePreferences().edit()
                    .putString("notes", clean.toString()).commit();
            } catch (Exception e) {
                return false;
            }
        }
    }

    void messages() {
        closeHomeArtwork();
        currentPage = "MESSAGES";
        createRoot();
        content = null;
        homeWeb = new WebView(this);
        homeWeb.setBackgroundColor(Color.BLACK);
        homeWeb.setHorizontalScrollBarEnabled(false);
        homeWeb.getSettings().setJavaScriptEnabled(true);
        homeWeb.getSettings().setDomStorageEnabled(false);
        homeWeb.getSettings().setAllowFileAccessFromFileURLs(false);
        homeWeb.getSettings().setAllowUniversalAccessFromFileURLs(false);
        homeWeb.getSettings().setBlockNetworkLoads(true);
        homeWeb.getSettings().setTextZoom(100);
        homeWeb.addJavascriptInterface(new MessageStore(), "HQNotes");
        homeWeb.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (request.isForMainFrame() && "hq".equals(uri.getScheme())) {
                    view.post(() -> openHomeLink(uri.getHost()));
                }
                return true;
            }
        });
        root.addView(homeWeb, new LinearLayout.LayoutParams(-1, -1));
        homeWeb.loadDataWithBaseURL("file:///android_asset/",
            messagesHtml(), "text/html", "UTF-8", null);
    }

    String messagesHtml() {
        return """
            <!doctype html><html lang="en-AU"><head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <style>
            *{box-sizing:border-box}[hidden]{display:none!important}
            body{margin:0;background:#000;color:#fff;font-family:Arial,sans-serif;
              min-height:100vh;display:flex;align-items:center;justify-content:center}
            button,a{-webkit-tap-highlight-color:rgba(255,35,50,.25)}
            button{font:inherit;cursor:pointer;color:inherit}
            button:focus-visible,a:focus-visible,input:focus-visible,textarea:focus-visible{
              outline:2px solid white;outline-offset:2px}
            .canvas{position:relative;width:100%;max-width:600px;line-height:0}
            .canvas-image{display:block;width:100%;height:auto}
            .hit{position:absolute;display:block;border:0;background:transparent;
              border-radius:12px;padding:0;text-decoration:none}
            .counter{position:absolute;left:4.5%;top:21.7%;width:40%;height:3.5%;
              display:flex;align-items:center;margin:0;background:#000;
              font-size:clamp(12px,3.5vw,23px);font-weight:700;font-style:italic;line-height:1.1}
            .filter{position:absolute;top:27.15%;height:4.6%;width:31%;
              border:2px solid #ccc;border-radius:clamp(8px,2.2vw,15px);
              background:linear-gradient(#29292c,#050505 65%,#171719);color:#fff;
              box-shadow:inset 0 0 3px #fff;font-size:clamp(14px,4.6vw,28px);
              line-height:1;font-weight:900;font-style:italic;text-shadow:1px 1px #555}
            .filter.active{border-color:#fff;background:linear-gradient(#ff2838,#9f000b 65%,#e60018);
              box-shadow:0 0 5px #fff,0 0 10px #f22,inset 0 0 5px #fff}
            .notes{position:absolute;left:2.5%;top:33%;width:95%;height:32.8%;
              overflow:auto;overscroll-behavior:contain;line-height:1.35;scrollbar-width:thin}
            .message{display:grid;grid-template-columns:14px minmax(0,1fr) 18px;gap:8px;
              width:100%;padding:12px 10px;margin:0 0 10px;text-align:left;
              border:2px solid #ff263b;border-radius:15px;background:linear-gradient(#151519,#000);
              box-shadow:0 0 5px #a11;color:white;min-height:80px}
            .message strong{display:block;font-size:clamp(16px,4.6vw,24px);font-style:italic;
              overflow-wrap:anywhere}
            .message .preview{display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;
              overflow:hidden;font-size:clamp(13px,3.5vw,18px);white-space:pre-line;overflow-wrap:anywhere}
            .message time{display:block;margin-top:6px;font-size:12px;color:#bbb}
            .dot{height:9px;width:9px;background:#f22;border-radius:50%;margin-top:6px;box-shadow:0 0 4px #f22}
            .mark{color:#ff3445;font-size:20px;font-weight:bold;line-height:1.1}
            .arrow{align-self:center;color:#ff263b;font-size:24px;font-weight:bold}
            .badge{position:absolute;left:62.3%;top:88%;z-index:2;min-width:22px;
              padding:3px 5px;border:1px solid white;border-radius:99px;background:#c60015;
              color:white;font:bold 13px Arial;line-height:1.1;text-align:center;pointer-events:none}
            .modal{position:fixed;inset:0;z-index:10;display:flex;align-items:center;
              justify-content:center;padding:14px;background:rgba(0,0,0,.88);line-height:1.4}
            .sheet{width:100%;max-width:560px;max-height:90vh;overflow:auto;padding:18px;
              border:2px solid #ff263b;border-radius:20px;background:linear-gradient(#17171b,#050506);
              box-shadow:0 0 12px #e11}
            .sheet h2{margin:0 0 14px;font-size:24px;font-style:italic;overflow-wrap:anywhere}
            .sheet label{display:block;margin:12px 0;font-weight:700}
            .sheet input,.sheet textarea{display:block;width:100%;margin-top:6px;padding:12px;
              border:1px solid #a8a8ad;border-radius:9px;background:#000;color:white;font:16px Arial}
            .sheet textarea{min-height:150px;resize:vertical;line-height:1.45}
            .controls{display:flex;flex-wrap:wrap;gap:10px;margin-top:16px}
            .control{flex:1 1 40%;min-height:46px;padding:10px 8px;border:1px solid white;
              border-radius:10px;background:linear-gradient(#28282c,#050505);font-size:14px;font-weight:900}
            .primary{background:linear-gradient(#ee2438,#95000e);box-shadow:0 0 5px #f22}
            .body{white-space:pre-wrap;overflow-wrap:anywhere;font-size:17px;line-height:1.5}
            .date{color:#bbb;font-size:13px}.error{color:#ffb6bd;font-size:14px;margin:10px 0}
            .confirm{margin-top:16px;padding-top:12px;border-top:1px solid #ff3445}
            </style></head><body>
            <main class="canvas" id="canvas">
              <img class="canvas-image" src="__MESSAGE_IMAGE__" alt="SDJ Messages">
              <p class="counter" id="counter" aria-live="polite">0 unread • 0 notes</p>
              <button class="hit" id="new-note" aria-label="New note"
                style="left:55.6%;top:21.7%;width:41.5%;height:4.1%"></button>
              <button class="filter active" data-filter="all" aria-pressed="true" style="left:2.5%">ALL</button>
              <button class="filter" data-filter="unread" aria-pressed="false" style="left:35.25%">UNREAD</button>
              <button class="filter" data-filter="saved" aria-pressed="false" style="left:68%">SAVED</button>
              <section class="notes" id="notes" aria-label="Notes" aria-live="polite"></section>
              <nav aria-label="HQ navigation">
                <a class="hit" href="hq://home" aria-label="Home (SDJ)" style="left:2%;top:88.2%;width:14.6%;height:10.1%"></a>
                <a class="hit" href="hq://workshop" aria-label="SDJ Workshop" style="left:18.5%;top:88.2%;width:14.9%;height:10.1%"></a>
                <a class="hit" href="hq://voice" aria-label="SDJ Voice" style="left:34.8%;top:88.2%;width:14.6%;height:10.1%"></a>
                <a class="hit" href="hq://messages" aria-label="SDJ Messages" aria-current="page" style="left:51.3%;top:88.2%;width:14.9%;height:10.1%"></a>
                <a class="hit" href="hq://help" aria-label="SDJ Help Centre" style="left:67.8%;top:88.2%;width:14.7%;height:10.1%"></a>
                <a class="hit" href="hq://egg" aria-label="SDJ Easter Egg" style="left:84.1%;top:88.2%;width:14.2%;height:10.1%"></a>
              </nav>
              <span class="badge" id="badge" hidden></span>
            </main>
            <div class="modal" id="editor" hidden role="dialog" aria-modal="true" aria-labelledby="editor-heading">
              <form class="sheet" id="note-form">
                <h2 id="editor-heading">NEW NOTE</h2>
                <label>Title<input id="note-title" maxlength="120" required autocomplete="off"></label>
                <label>Note<textarea id="note-body" maxlength="10000"></textarea></label>
                <p class="error" id="editor-error" role="alert"></p>
                <div class="controls"><button class="control" type="button" id="cancel-note">CANCEL</button>
                  <button class="control primary" type="submit">SAVE NOTE</button></div>
              </form>
            </div>
            <div class="modal" id="reader" hidden role="dialog" aria-modal="true" aria-labelledby="read-title">
              <section class="sheet">
                <h2 id="read-title"></h2><p class="date" id="read-date"></p>
                <div class="body" id="read-body"></div><p class="error" id="reader-error" role="alert"></p>
                <div class="controls">
                  <button class="control" id="edit-note">EDIT</button><button class="control" id="save-note">SAVE</button>
                  <button class="control" id="mark-note">MARK UNREAD</button><button class="control" id="delete-note">DELETE</button>
                  <button class="control primary" id="close-note">CLOSE</button>
                </div>
                <div class="confirm" id="delete-confirm" hidden>
                  <strong>Delete this note?</strong><div class="controls">
                    <button class="control" id="keep-note">KEEP NOTE</button>
                    <button class="control primary" id="confirm-delete">DELETE NOTE</button>
                  </div>
                </div>
              </section>
            </div>
            <script>
            let notes=__NOTES__,filter='all',activeId=null,editingId=null,lastFocus=null;
            const el=id=>document.getElementById(id);
            function persist(next,errorId){
              try{
                if(!window.HQNotes||!window.HQNotes.save(JSON.stringify(next)))throw new Error('save');
                notes=next;render();return true;
              }catch(error){el(errorId).textContent='Could not save your changes. Please try again.';return false;}
            }
            function render(){
              const unread=notes.filter(note=>!note.read).length;
              el('counter').textContent=unread+' unread • '+notes.length+(notes.length===1?' note':' notes');
              el('badge').hidden=unread===0;el('badge').textContent=unread>99?'99+':String(unread);
              el('badge').setAttribute('aria-label',unread+' unread notes');
              document.querySelectorAll('[data-filter]').forEach(button=>{
                const active=button.dataset.filter===filter;button.classList.toggle('active',active);
                button.setAttribute('aria-pressed',String(active));
              });
              const list=el('notes');list.textContent='';
              notes.forEach(note=>{
                if(filter==='unread'&&note.read||filter==='saved'&&!note.saved)return;
                const button=document.createElement('button');button.type='button';button.className='message';
                button.dataset.noteId=note.id;
                button.setAttribute('aria-label',note.title+(note.read?'':', unread')+(note.saved?', saved':''));
                const status=document.createElement('span');status.setAttribute('aria-hidden','true');
                status.className=note.saved?'mark':note.read?'':'dot';status.textContent=note.saved?'♡':'';
                const copy=document.createElement('span'),title=document.createElement('strong');
                title.textContent=note.title;copy.appendChild(title);
                const preview=document.createElement('span');preview.className='preview';preview.textContent=note.body;
                copy.appendChild(preview);
                const time=document.createElement('time');time.dateTime=new Date(note.updated).toISOString();
                time.textContent=new Date(note.updated).toLocaleDateString('en-AU',{day:'numeric',month:'short',year:'numeric'});
                copy.appendChild(time);
                const arrow=document.createElement('span');arrow.className='arrow';arrow.textContent='»';
                arrow.setAttribute('aria-hidden','true');button.append(status,copy,arrow);
                button.onclick=()=>openNote(note.id);list.appendChild(button);
              });
            }
            function setModal(id,visible){
              el(id).hidden=!visible;
              const modalOpen=!el('editor').hidden||!el('reader').hidden;
              el('canvas').inert=modalOpen;
            }
            function focusBack(){
              const target=lastFocus&&lastFocus.isConnected?lastFocus:el('new-note');target.focus();
            }
            function closeReader(){setModal('reader',false);activeId=null;focusBack();}
            function closeEditor(){setModal('editor',false);editingId=null;focusBack();}
            window.closeMessageOverlay=()=>{
              if(!el('editor').hidden){closeEditor();return true;}
              if(!el('reader').hidden){closeReader();return true;}
              return false;
            };
            function startEditor(note){
              if(el('reader').hidden)lastFocus=document.activeElement;
              setModal('reader',false);activeId=null;editingId=note?note.id:null;
              el('editor-heading').textContent=note?'EDIT NOTE':'NEW NOTE';
              el('note-title').value=note?note.title:'';el('note-body').value=note?note.body:'';
              el('editor-error').textContent='';setModal('editor',true);el('note-title').focus();
            }
            function fillReader(){
              const note=notes.find(item=>item.id===activeId);if(!note)return;
              el('read-title').textContent=note.title;el('read-body').textContent=note.body;
              el('read-date').textContent=new Date(note.updated).toLocaleString('en-AU');
              el('save-note').textContent=note.saved?'UNSAVE':'SAVE';
              el('save-note').setAttribute('aria-pressed',String(note.saved));
              el('mark-note').textContent=note.read?'MARK UNREAD':'MARK READ';
            }
            function openNote(id){
              const note=notes.find(item=>item.id===id);if(!note)return;
              lastFocus=document.activeElement;activeId=id;el('reader-error').textContent='';
              el('delete-confirm').hidden=true;setModal('reader',true);
              if(!note.read)persist(notes.map(item=>item.id===id?{...item,read:true}:item),'reader-error');
              fillReader();el('close-note').focus();
            }
            function updateActive(change){
              if(!notes.some(note=>note.id===activeId))return;
              el('reader-error').textContent='';
              if(persist(notes.map(note=>note.id===activeId?{...note,...change}:note),'reader-error'))fillReader();
            }
            el('new-note').onclick=()=>startEditor(null);el('cancel-note').onclick=closeEditor;
            el('note-form').onsubmit=event=>{
              event.preventDefault();const title=el('note-title').value.trim();
              if(!title){el('editor-error').textContent='Add a title for your note.';el('note-title').focus();return;}
              const now=Date.now(),existing=notes.find(note=>note.id===editingId);
              if(!existing&&notes.length>=200){el('editor-error').textContent='Your inbox is full. Delete a note before adding another.';return;}
              const note={id:existing?existing.id:'note-'+now.toString(36)+'-'+Math.random().toString(36).slice(2,10),
                title,body:el('note-body').value,created:existing?existing.created:now,updated:now,
                read:true,saved:existing?existing.saved:false};
              const next=existing?notes.map(item=>item.id===note.id?note:item):[note,...notes];
              if(persist(next,'editor-error')){filter='all';render();closeEditor();}
            };
            document.querySelectorAll('[data-filter]').forEach(button=>button.onclick=()=>{filter=button.dataset.filter;render();});
            el('close-note').onclick=closeReader;
            el('edit-note').onclick=()=>startEditor(notes.find(note=>note.id===activeId));
            el('save-note').onclick=()=>{const note=notes.find(item=>item.id===activeId);if(note)updateActive({saved:!note.saved});};
            el('mark-note').onclick=()=>{const note=notes.find(item=>item.id===activeId);if(note)updateActive({read:!note.read});};
            el('delete-note').onclick=()=>{el('delete-confirm').hidden=false;el('keep-note').focus();};
            el('keep-note').onclick=()=>{el('delete-confirm').hidden=true;el('delete-note').focus();};
            el('confirm-delete').onclick=()=>{if(persist(notes.filter(note=>note.id!==activeId),'reader-error'))closeReader();};
            document.addEventListener('keydown',event=>{
              if(event.key==='Escape'){if(window.closeMessageOverlay())event.preventDefault();return;}
              if(event.key!=='Tab')return;
              const modal=!el('editor').hidden?el('editor'):!el('reader').hidden?el('reader'):null;if(!modal)return;
              const fields=[...modal.querySelectorAll('button,input,textarea')].filter(field=>field.getClientRects().length);
              const first=fields[0],last=fields[fields.length-1];
              if(event.shiftKey&&document.activeElement===first){last.focus();event.preventDefault();}
              else if(!event.shiftKey&&document.activeElement===last){first.focus();event.preventDefault();}
            });
            render();
            </script></body></html>
            """.replace("__MESSAGE_IMAGE__", messagesImage)
               .replace("__NOTES__", messageNotes().toString().replace("<", "\\u003c"));
    }

    SharedPreferences eggPreferences() {
        return getSharedPreferences("sdj_easter_eggs", MODE_PRIVATE);
    }

    JSONArray eggRecords() {
        SharedPreferences preferences = eggPreferences();
        String stored = preferences.getString("entries", null);
        JSONArray records = new JSONArray();
        if (stored != null) {
            try {
                records = new JSONArray(stored);
            } catch (Exception e) {
                // Keep the original saved text if it cannot be read.
                return new JSONArray();
            }
        }
        if (preferences.getInt("catalogue_version", 0) >= 1) return records;

        // Add the collection once, including on phones with an older HQ build.
        // Saved ideas remain in place; deleted entries stay deleted after this update.
        try {
            long now = System.currentTimeMillis();
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < records.length(); i++) {
                JSONObject record = records.optJSONObject(i);
                if (record == null) continue;
                String id = record.optString("id");
                ids.add(id);
                if ("git-happens".equals(id) &&
                        "planned".equals(record.optString("status"))) {
                    record.put("status", "testing");
                    record.put("updated", now);
                }
            }
            for (String[] egg : EASTER_EGGS) {
                if (ids.contains(egg[0]) || records.length() >= 200) continue;
                JSONObject record = new JSONObject();
                record.put("id", egg[0]);
                record.put("name", egg[1]);
                record.put("app", egg[2]);
                record.put("trigger", egg[3]);
                record.put("effect", egg[4]);
                record.put("status", egg[5]);
                record.put("created", now);
                record.put("updated", now);
                records.put(record);
            }
            preferences.edit().putString("entries", records.toString())
                .putInt("catalogue_version", 1).apply();
        } catch (Exception e) {
            return records;
        }
        return records;
    }

    public final class EggStore {
        @JavascriptInterface
        public boolean save(String json) {
            try {
                if (json == null || json.length() > 1000000) return false;
                JSONArray input = new JSONArray(json);
                if (input.length() > 200) return false;
                JSONArray clean = new JSONArray();
                Set<String> ids = new HashSet<>();
                for (int i = 0; i < input.length(); i++) {
                    JSONObject row = input.getJSONObject(i);
                    String id = row.getString("id");
                    String name = row.getString("name").trim();
                    String app = row.getString("app").trim();
                    String trigger = row.getString("trigger");
                    String effect = row.getString("effect");
                    String status = row.getString("status");
                    long created = row.getLong("created");
                    long updated = row.getLong("updated");
                    if (!id.matches("[A-Za-z0-9-]{1,80}") || !ids.add(id) ||
                            name.isEmpty() || name.length() > 120 ||
                            app.isEmpty() || app.length() > 80 ||
                            trigger.length() > 1000 || effect.length() > 2000 ||
                            created <= 0 || updated <= 0 ||
                            !("planned".equals(status) || "testing".equals(status) ||
                              "working".equals(status))) return false;
                    JSONObject record = new JSONObject();
                    record.put("id", id);
                    record.put("name", name);
                    record.put("app", app);
                    record.put("trigger", trigger);
                    record.put("effect", effect);
                    record.put("status", status);
                    record.put("created", created);
                    record.put("updated", updated);
                    clean.put(record);
                }
                return eggPreferences().edit()
                    .putString("entries", clean.toString()).commit();
            } catch (Exception e) {
                return false;
            }
        }
    }

    void easterEggs() {
        closeHomeArtwork();
        currentPage = "EASTER EGGS";
        createRoot();
        content = null;
        homeWeb = new WebView(this);
        homeWeb.setBackgroundColor(Color.BLACK);
        homeWeb.setHorizontalScrollBarEnabled(false);
        homeWeb.getSettings().setJavaScriptEnabled(true);
        homeWeb.getSettings().setDomStorageEnabled(false);
        homeWeb.getSettings().setAllowFileAccessFromFileURLs(false);
        homeWeb.getSettings().setAllowUniversalAccessFromFileURLs(false);
        homeWeb.getSettings().setBlockNetworkLoads(true);
        homeWeb.getSettings().setTextZoom(100);
        homeWeb.addJavascriptInterface(new EggStore(), "HQEggs");
        homeWeb.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (request.isForMainFrame() && "hq".equals(uri.getScheme())) {
                    view.post(() -> openHomeLink(uri.getHost()));
                }
                return true;
            }
        });
        root.addView(homeWeb, new LinearLayout.LayoutParams(-1, -1));
        homeWeb.loadDataWithBaseURL("file:///android_asset/",
            easterEggsHtml(), "text/html", "UTF-8", null);
    }

    String easterEggsHtml() {
        boolean use24Hour = android.text.format.DateFormat.is24HourFormat(this);
        return """
            <!doctype html><html lang="en-AU"><head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width,initial-scale=1">
            <style>
            *{box-sizing:border-box}[hidden]{display:none!important}
            body{margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;
              background:black;color:white;font-family:Arial,sans-serif}
            button,input,textarea,select{font:inherit}button,a{-webkit-tap-highlight-color:#75101b}
            button{color:inherit;cursor:pointer}
            button:focus-visible,a:focus-visible,input:focus-visible,textarea:focus-visible,select:focus-visible{
              outline:2px solid white;outline-offset:2px}
            .canvas{position:relative;width:100%;max-width:600px;line-height:0}
            .canvas-image{display:block;width:100%;height:auto}
            .tap{position:absolute;display:block;border:0;padding:0;border-radius:12px;background:transparent}
            .clock{position:absolute;left:0;top:14.4%;height:3%;width:100%;padding:0 3.2%;
              display:flex;justify-content:space-between;align-items:center;background:#080808;
              color:white;font-size:clamp(12px,3.6vw,24px);font-weight:bold;font-style:italic;
              line-height:1.1;pointer-events:none;overflow:hidden;z-index:2}
            .clock span{white-space:nowrap}
            .top-control{z-index:6}
            .shade{position:absolute;inset:0;width:100%;height:100%;padding:0;border:0;
              background:rgba(0,0,0,.5);z-index:5}
            .menu{position:absolute;left:3%;top:34.3%;width:62%;max-height:48%;overflow:auto;
              z-index:7;padding:6px;border:2px solid #ff263b;border-radius:14px;
              background:linear-gradient(#202024,#050505);box-shadow:0 0 10px #e22;line-height:1.35}
            .entry{display:block;width:100%;min-height:54px;padding:12px 10px;text-align:left;
              border:0;border-bottom:1px solid #74202b;border-radius:8px;background:transparent}
            .entry:last-child{border-bottom:0}.entry:hover,.entry:focus{background:#4a0711}
            .entry strong{display:block;font-size:clamp(14px,3.8vw,20px);font-style:italic;overflow-wrap:anywhere}
            .entry span{display:block;font-size:12px;color:#ddd;margin-top:4px;overflow-wrap:anywhere}
            .empty{padding:12px;margin:0;font-size:15px;color:#ddd}
            .modal{position:fixed;inset:0;z-index:20;display:flex;align-items:center;justify-content:center;
              padding:14px;background:rgba(0,0,0,.9);line-height:1.4}
            .sheet{width:100%;max-width:560px;max-height:90vh;overflow:auto;padding:18px;
              border:2px solid #ff263b;border-radius:20px;background:linear-gradient(#19191d,#050506);
              box-shadow:0 0 12px #d11}
            .sheet h2{margin:0 0 12px;font-size:24px;font-style:italic;overflow-wrap:anywhere}
            .sheet label{display:block;margin:12px 0;font-size:15px;font-weight:700}
            input,textarea,select{display:block;width:100%;padding:11px;margin-top:6px;
              border:1px solid #aaa;border-radius:9px;background:#000;color:white;font-size:16px;line-height:1.4}
            textarea{resize:vertical;min-height:78px}select{min-height:46px}
            .hint{font-size:14px;color:#ddd}.controls{display:flex;flex-wrap:wrap;gap:10px;margin-top:16px}
            .control{flex:1 1 40%;min-height:46px;padding:10px 8px;border:1px solid white;
              border-radius:10px;background:linear-gradient(#28282c,#050505);font-size:14px;font-weight:900}
            .primary{background:linear-gradient(#ee2438,#95000e);box-shadow:0 0 5px #f22}
            .details{margin:12px 0}.details dt{font-size:14px;color:#ffb3bd;font-weight:bold;margin-top:14px}
            .details dd{margin:4px 0 0;white-space:pre-wrap;overflow-wrap:anywhere;font-size:17px}
            .status{display:inline-block;padding:5px 10px;border:1px solid #ff3445;border-radius:20px;
              background:#33070c;font-weight:bold;font-size:14px}
            .error{color:#ffb6bd;font-size:14px;margin:10px 0}
            .confirm{margin-top:16px;padding-top:12px;border-top:1px solid #ff3445}
            .mug-trigger{left:26%;top:38.6%;width:56%;height:23%}
            .egg-rain{position:fixed;inset:0;z-index:30;overflow:hidden;pointer-events:none}
            .falling-egg{position:absolute;top:-60px;width:var(--size);height:calc(var(--size) * 1.3);
              border:1px solid rgba(255,255,255,.8);border-radius:50% 50% 45% 45% / 60% 60% 40% 40%;
              background:repeating-linear-gradient(0deg,var(--egg-a) 0 7px,#fff 7px 10px,var(--egg-b) 10px 17px);
              box-shadow:inset -4px -3px 5px rgba(0,0,0,.3),0 2px 6px rgba(0,0,0,.4);
              animation:egg-fall var(--duration) var(--delay) linear both}
            @keyframes egg-fall{from{transform:translate(0,-60px) rotate(0deg)}
              to{transform:translate(var(--drift),calc(100vh + 140px)) rotate(var(--spin))}}
            .egg-toast{position:fixed;left:7%;right:7%;top:19%;z-index:31;pointer-events:none;
              padding:12px;border:2px solid #ff3445;border-radius:14px;background:#16040a;
              text-align:center;font-size:19px;font-weight:bold;line-height:1.4;box-shadow:0 0 12px #e22}
            </style></head><body>
            <main class="canvas" id="egg-canvas">
              <img class="canvas-image" src="__EGG_IMAGE__" alt="SDJ Easter Eggs">
              <div class="clock"><span id="egg-date"></span><span id="egg-time"></span></div>
              <button class="tap top-control" id="egg-toggle" aria-label="Current Easter eggs"
                aria-haspopup="menu" aria-controls="egg-menu" aria-expanded="false"
                style="left:2.8%;top:28.6%;width:61.6%;height:5.3%"></button>
              <button class="tap top-control" id="egg-add" aria-label="Add Easter egg"
                style="left:66.3%;top:28.6%;width:30.8%;height:5.3%"></button>
              <button class="tap mug-trigger" id="egg-mug" type="button"
                aria-label="Git Happens coffee mug. Make it rain Easter eggs!"></button>
              <nav aria-label="HQ navigation">
                <a class="tap" href="hq://home" aria-label="Home (SDJ)" style="left:2%;top:90.05%;width:14.6%;height:9.45%"></a>
                <a class="tap" href="hq://workshop" aria-label="SDJ Workshop" style="left:18.5%;top:90.05%;width:14.9%;height:9.45%"></a>
                <a class="tap" href="hq://voice" aria-label="SDJ Voice" style="left:34.8%;top:90.05%;width:14.6%;height:9.45%"></a>
                <a class="tap" href="hq://messages" aria-label="SDJ Messages" style="left:51.3%;top:90.05%;width:14.9%;height:9.45%"></a>
                <a class="tap" href="hq://help" aria-label="SDJ Help Centre" style="left:67.8%;top:90.05%;width:14.7%;height:9.45%"></a>
                <a class="tap" href="hq://egg" aria-label="SDJ Easter Egg" aria-current="page" style="left:84.1%;top:90.05%;width:14.2%;height:9.45%"></a>
              </nav>
              __MESSAGE_BADGE__
              <button class="shade" id="egg-shade" aria-label="Close Easter eggs menu" tabindex="-1" hidden></button>
              <section class="menu" id="egg-menu" role="menu" aria-label="Current Easter eggs" hidden></section>
            </main>
            <div class="egg-rain" id="egg-rain" aria-hidden="true"></div>
            <p class="egg-toast" id="egg-toast" role="status" hidden></p>
            <div class="modal" id="egg-editor" hidden role="dialog" aria-modal="true" aria-labelledby="egg-editor-title">
              <form class="sheet" id="egg-form">
                <h2 id="egg-editor-title">ADD EASTER EGG</h2>
                <p class="hint">Keep the idea and trigger here for a future build.</p>
                <label>Name<input id="entry-name" maxlength="120" required autocomplete="off"></label>
                <label>App<input id="entry-app" maxlength="80" required autocomplete="off"></label>
                <label>Trigger<textarea id="entry-trigger" rows="2" maxlength="1000"></textarea></label>
                <label>What happens<textarea id="entry-effect" rows="3" maxlength="2000"></textarea></label>
                <label>Status<select id="entry-status"><option value="planned">Planned</option>
                  <option value="testing">Ready to test</option><option value="working">Working</option></select></label>
                <p class="error" id="egg-form-error" role="alert"></p>
                <div class="controls"><button class="control" id="egg-cancel" type="button">CANCEL</button>
                  <button class="control primary" type="submit">SAVE EGG</button></div>
              </form>
            </div>
            <div class="modal" id="egg-reader" hidden role="dialog" aria-modal="true" aria-labelledby="egg-read-name">
              <section class="sheet">
                <h2 id="egg-read-name"></h2><span class="status" id="egg-read-status"></span>
                <dl class="details"><dt>App</dt><dd id="egg-read-app"></dd>
                  <dt>Trigger</dt><dd id="egg-read-trigger"></dd><dt>What happens</dt><dd id="egg-read-effect"></dd></dl>
                <p class="error" id="egg-read-error" role="alert"></p>
                <p class="hint" id="egg-run-hint" hidden></p>
                <div class="controls"><button class="control primary" id="egg-run" hidden>TRY IT</button>
                  <button class="control" id="egg-edit">EDIT</button>
                  <button class="control" id="egg-delete">DELETE</button>
                  <button class="control primary" id="egg-close">CLOSE</button></div>
                <div class="confirm" id="egg-delete-confirm" hidden><strong>Delete this Easter egg entry?</strong>
                  <div class="controls"><button class="control" id="egg-keep">KEEP ENTRY</button>
                    <button class="control primary" id="egg-confirm-delete">DELETE ENTRY</button></div></div>
              </section>
            </div>
            <script>
            let eggs=__EGGS__,activeId=null,editingId=null;
            const e=id=>document.getElementById(id),toggle=e('egg-toggle'),menu=e('egg-menu'),shade=e('egg-shade');
            const eggRoutes={'expensive-smash':'kitting','rescue-duck':'patrol','beach-wave':'budget'};
            let rainNoticeTimer=null;
            function clearEggRain(){
              e('egg-rain').textContent='';e('egg-toast').hidden=true;clearTimeout(rainNoticeTimer);
            }
            function showerEggs(){
              clearEggRain();closeEggMenu(false);
              const reduced=window.matchMedia('(prefers-reduced-motion: reduce)').matches;
              const colours=['#ff304b','#ffd700','#00bfff','#ff69b4','#7cfc00','#ba55d3','#ff8c00'];
              for(let i=0;i<(reduced?10:60);i++){
                const egg=document.createElement('span');egg.className='falling-egg';
                egg.style.left=(3+Math.random()*91)+'%';
                egg.style.setProperty('--size',(24+Math.random()*26)+'px');
                egg.style.setProperty('--egg-a',colours[i%colours.length]);
                egg.style.setProperty('--egg-b',colours[(i+2)%colours.length]);
                if(i%3===1){
                  egg.style.background='radial-gradient(circle,#fff 20%,transparent 23%)';
                  egg.style.backgroundSize='12px 12px';
                  egg.style.backgroundColor=colours[i%colours.length];
                }else if(i%3===2){
                  egg.style.background='repeating-linear-gradient(35deg,'+colours[i%colours.length]+' 0 8px,#fff 8px 12px)';
                }
                egg.style.setProperty('--duration',(reduced?1800:2800+Math.random()*1600)+'ms');
                egg.style.setProperty('--delay',(Math.random()*600)+'ms');
                egg.style.setProperty('--drift',((Math.random()-.5)*100)+'px');
                egg.style.setProperty('--spin',(reduced?0:(Math.random()-.5)*1080)+'deg');
                egg.addEventListener('animationend',()=>egg.remove(),{once:true});
                e('egg-rain').appendChild(egg);
              }
              e('egg-toast').textContent='Git happens! Have some Easter eggs.';e('egg-toast').hidden=false;
              rainNoticeTimer=setTimeout(()=>{e('egg-toast').hidden=true;},2600);
            }
            const statusName=value=>({planned:'Planned',testing:'Ready to test',working:'Working'}[value]||'Planned');
            const menuItems=()=>[...menu.querySelectorAll('[role="menuitem"]')];
            function renderEggs(){
              menu.textContent='';
              eggs.forEach(record=>{
                const button=document.createElement('button');button.type='button';button.className='entry';
                button.setAttribute('role','menuitem');button.tabIndex=-1;button.dataset.eggId=record.id;
                const name=document.createElement('strong'),description=document.createElement('span');
                name.textContent=record.name;description.textContent=record.app+' • '+statusName(record.status);
                button.append(name,description);button.onclick=()=>openEgg(record.id);menu.appendChild(button);
              });
              if(!eggs.length){const empty=document.createElement('p');empty.className='empty';empty.textContent='No entries added yet.';menu.appendChild(empty);}
            }
            function persistEggs(next,errorId){
              try{
                if(!window.HQEggs||!window.HQEggs.save(JSON.stringify(next)))throw new Error('save');
                eggs=next;renderEggs();return true;
              }catch(error){e(errorId).textContent='Could not save your changes. Please try again.';return false;}
            }
            function closeEggMenu(focus){menu.hidden=true;shade.hidden=true;toggle.setAttribute('aria-expanded','false');if(focus!==false)toggle.focus();}
            function openEggMenu(){menu.hidden=false;shade.hidden=false;toggle.setAttribute('aria-expanded','true');(menuItems()[0]||toggle).focus();}
            function modal(id,visible){e(id).hidden=!visible;e('egg-canvas').inert=!e('egg-editor').hidden||!e('egg-reader').hidden;}
            function closeEggReader(){modal('egg-reader',false);activeId=null;toggle.focus();}
            function closeEggEditor(){modal('egg-editor',false);editingId=null;e('egg-add').focus();}
            function openEgg(id){
              const record=eggs.find(item=>item.id===id);if(!record)return;
              closeEggMenu(false);activeId=id;e('egg-read-name').textContent=record.name;
              e('egg-read-app').textContent=record.app;e('egg-read-status').textContent=statusName(record.status);
              e('egg-read-trigger').textContent=record.trigger||'Not set yet.';
              e('egg-read-effect').textContent=record.effect||'Not set yet.';
              e('egg-read-error').textContent='';e('egg-delete-confirm').hidden=true;
              const mug=record.id==='git-happens',route=eggRoutes[record.id];
              e('egg-run').hidden=!mug&&!route;e('egg-run').textContent=mug?'MAKE IT RAIN':'OPEN APP';
              e('egg-run-hint').hidden=!mug&&!route;
              e('egg-run-hint').textContent=mug?'You can also touch the coffee mug on this screen.':
                'Open the app, then use its hidden trigger. The status here tracks your testing.';
              modal('egg-reader',true);e('egg-close').focus();
            }
            function editEgg(record){
              closeEggMenu(false);modal('egg-reader',false);activeId=null;editingId=record?record.id:null;
              e('egg-editor-title').textContent=record?'EDIT EASTER EGG':'ADD EASTER EGG';
              e('entry-name').value=record?record.name:'';e('entry-app').value=record?record.app:'DeathHound HQ';
              e('entry-trigger').value=record?record.trigger:'';e('entry-effect').value=record?record.effect:'';
              e('entry-status').value=record?record.status:'planned';e('egg-form-error').textContent='';
              modal('egg-editor',true);e('entry-name').focus();
            }
            window.closeEggOverlay=()=>{
              if(!e('egg-reader').hidden&&!e('egg-delete-confirm').hidden){e('egg-delete-confirm').hidden=true;e('egg-delete').focus();return true;}
              if(!e('egg-editor').hidden){closeEggEditor();return true;}
              if(!e('egg-reader').hidden){closeEggReader();return true;}
              if(!menu.hidden){closeEggMenu();return true;}
              if(e('egg-rain').children.length){clearEggRain();return true;}
              return false;
            };
            toggle.onclick=()=>menu.hidden?openEggMenu():closeEggMenu();shade.onclick=()=>closeEggMenu();
            e('egg-mug').onclick=showerEggs;
            e('egg-run').onclick=()=>{
              const id=activeId;
              if(id==='git-happens'){closeEggReader();showerEggs();}
              else if(eggRoutes[id])window.location.href='hq://'+eggRoutes[id];
            };
            e('egg-add').onclick=()=>editEgg(null);e('egg-cancel').onclick=closeEggEditor;
            e('egg-close').onclick=closeEggReader;e('egg-edit').onclick=()=>editEgg(eggs.find(item=>item.id===activeId));
            e('egg-delete').onclick=()=>{e('egg-delete-confirm').hidden=false;e('egg-keep').focus();};
            e('egg-keep').onclick=()=>{e('egg-delete-confirm').hidden=true;e('egg-delete').focus();};
            e('egg-confirm-delete').onclick=()=>{if(persistEggs(eggs.filter(item=>item.id!==activeId),'egg-read-error'))closeEggReader();};
            e('egg-form').onsubmit=event=>{
              event.preventDefault();const name=e('entry-name').value.trim(),app=e('entry-app').value.trim();
              if(!name||!app){e('egg-form-error').textContent='Add a name and app for this Easter egg.';(!name?e('entry-name'):e('entry-app')).focus();return;}
              const existing=eggs.find(item=>item.id===editingId),now=Date.now();
              if(!existing&&eggs.length>=200){e('egg-form-error').textContent='The list is full. Delete an entry before adding another.';return;}
              const record={id:existing?existing.id:'egg-'+now.toString(36)+'-'+Math.random().toString(36).slice(2,10),
                name,app,trigger:e('entry-trigger').value,effect:e('entry-effect').value,status:e('entry-status').value,
                created:existing?existing.created:now,updated:now};
              const next=existing?eggs.map(item=>item.id===record.id?record:item):[...eggs,record];
              if(persistEggs(next,'egg-form-error')){closeEggEditor();openEgg(record.id);}
            };
            toggle.addEventListener('keydown',event=>{
              if(event.key==='ArrowDown'||event.key==='ArrowUp'){event.preventDefault();event.stopPropagation();openEggMenu();
                const items=menuItems();if(event.key==='ArrowUp'&&items.length)items[items.length-1].focus();}
            });
            document.addEventListener('keydown',event=>{
              if(event.key==='Escape'){if(window.closeEggOverlay())event.preventDefault();return;}
              const overlay=!e('egg-editor').hidden?e('egg-editor'):!e('egg-reader').hidden?e('egg-reader'):null;
              if(overlay){
                if(event.key==='Tab'){
                  const fields=[...overlay.querySelectorAll('button,input,textarea,select')].filter(field=>field.getClientRects().length);
                  const first=fields[0],last=fields[fields.length-1];
                  if(event.shiftKey&&document.activeElement===first){last.focus();event.preventDefault();}
                  else if(!event.shiftKey&&document.activeElement===last){first.focus();event.preventDefault();}
                }
                return;
              }
              if(menu.hidden)return;
              const items=menuItems(),index=items.indexOf(document.activeElement);
              if(event.key==='Tab'){closeEggMenu();return;}if(!items.length)return;
              if(event.key==='ArrowDown'){event.preventDefault();items[(index+1)%items.length].focus();}
              else if(event.key==='ArrowUp'){event.preventDefault();items[(index+items.length-1)%items.length].focus();}
              else if(event.key==='Home'){event.preventDefault();items[0].focus();}
              else if(event.key==='End'){event.preventDefault();items[items.length-1].focus();}
            });
            function tickEggs(){const now=new Date();
              e('egg-date').textContent=now.toLocaleDateString('en-AU',{weekday:'short',day:'2-digit',month:'short',year:'numeric'});
              e('egg-time').textContent=now.toLocaleTimeString('en-AU',{hour:'2-digit',minute:'2-digit',hour12:__HOUR12__});}
            renderEggs();tickEggs();setInterval(tickEggs,1000);
            </script></body></html>
            """.replace("__EGG_IMAGE__", eggsImage)
               .replace("__MESSAGE_BADGE__", messageBadge(90f))
               .replace("__HOUR12__", String.valueOf(!use24Hour))
               .replace("__EGGS__", eggRecords().toString().replace("<", "\\u003c"));
    }

    void openChatGPT() {
        try {
            Intent launch = new Intent(Intent.ACTION_MAIN);
            launch.addCategory(Intent.CATEGORY_LAUNCHER);
            launch.setPackage("com.openai.chatgpt");
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
        } catch (Exception e) {
            openWebsite("https://chatgpt.com/");
        }
    }

    void projects() {
        currentPage = "PROJECTS";
        Bitmap artwork = loadImage("sdj_projects_screen.png");
        if (artwork == null) {
            pageLayout("PROJECTS");
            card("ANDROID DEVELOPMENT", "Builds and application projects", this::androidProjects);
            card("FUTURE IDEAS", "Concepts and new inventions", this::futureIdeas);
            card("GITHUB", "Open the development website", () -> openWebsite("https://github.com"));
            card("CHATGPT - SDJ", "Your Coding Pizza Partner", this::openChatGPT);
            button("BACK TO HOME", this::home);
            footer();
            return;
        }
        artwork.recycle();
        closeHomeArtwork();
        createRoot();
        content = null;
        homeWeb = new WebView(this);
        homeWeb.setBackgroundColor(Color.BLACK);
        homeWeb.getSettings().setBlockNetworkLoads(true);
        homeWeb.setHorizontalScrollBarEnabled(false);
        homeWeb.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (request.isForMainFrame() && "hq".equals(uri.getScheme())) {
                    view.post(() -> openHomeLink(uri.getHost()));
                }
                return true;
            }
        });
        root.addView(homeWeb, new LinearLayout.LayoutParams(-1, -1));
        String html = "<!doctype html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'>" +
            "<style>body{margin:0;background:black;min-height:100vh;display:flex;align-items:center;justify-content:center}.art{position:relative;width:100%;max-width:600px}.art img{display:block;width:100%;height:auto}.tap{position:absolute;display:block;border-radius:15px;-webkit-tap-highlight-color:rgba(255,48,75,.3)}.tap:focus-visible{outline:2px solid white}</style></head><body><main class='art'>" +
            "<img src='sdj_projects_screen.png' alt='DHI Projects'>" +
            hotspot("android-projects", "Android Development", 3f, 13f, 94f, 11.5f) +
            hotspot("future-ideas", "Future Ideas", 3f, 25.7f, 94f, 11f) +
            hotspot("github", "GitHub", 3f, 37.8f, 94f, 10.5f) +
            hotspot("chatgpt", "ChatGPT - SDJ, Your Coding Pizza Partner", 3f, 49.5f, 94f, 15.6f) +
            hotspot("home", "Back to Home", 3f, 66.4f, 94f, 10.3f) +
            "</main></body></html>";
        homeWeb.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null);
    }

    void androidProjects() {
        info("ANDROID DEVELOPMENT", "DeathHound Android projects");
    }

    
    SharedPreferences futurePreferences() {
        return getSharedPreferences(
            "sdj_future_projects", MODE_PRIVATE);
    }

    JSONArray futureRecords() {
        String saved = futurePreferences()
            .getString("projects", null);

        if (saved != null) {
            try {
                return new JSONArray(saved);
            } catch (Exception e) {
                return new JSONArray();
            }
        }

        JSONArray records = new JSONArray();

        try {
            JSONObject idea = new JSONObject();
            idea.put("name", "Recycled Plastic Honey");
            idea.put("plan",
                "A humorous DHI concept inspired by " +
                "misreading the Made with Recycled " +
                "Plastic packaging label.");
            idea.put("status", "Brainstorming");
            records.put(idea);

            futurePreferences().edit()
                .putString("projects", records.toString())
                .apply();
        } catch (Exception e) {
            // Keep the screen available.
        }

        return records;
    }

    boolean saveFutureRecords(JSONArray records) {
        return futurePreferences().edit()
            .putString("projects", records.toString())
            .commit();
    }

    
    void futureIdeas() {
        closeHomeArtwork();
        currentPage = "FUTURE IDEAS";
        createRoot();
        root.setBackgroundColor(Color.BLACK);
        content = null;

        JSONArray records = futureRecords();

        // Add the remaining approved projects once.
        if (!futurePreferences().getBoolean(
                "approved_projects_added", false)) {
            try {
                String[][] defaults = {
                    {
                        "Kitting Assistant (NEXT3PL)",
                        "Warehouse kitting app for kit tracking, KPIs, consumables, restocks, damage logging and production reporting.",
                        "In Development"
                    },
                    {
                        "Surf Life Saving Tools",
                        "A suite of apps for Shoalhaven Heads SLSC. Equipment register, patrol roster, IRB checklists, drone tracking and patrol management.",
                        "Planned"
                    },
                    {
                        "Beach Budget Assistant",
                        "Personal finance app for managing bills, accounts, savings and daily allowance, with bank transaction import and a coastal theme.",
                        "In Development"
                    }
                };

                for (String[] item : defaults) {
                    boolean exists = false;

                    for (int i = 0; i < records.length(); i++) {
                        JSONObject old = records.optJSONObject(i);

                        if (old != null &&
                            item[0].equalsIgnoreCase(
                                old.optString("name"))) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        JSONObject project = new JSONObject();
                        project.put("name", item[0]);
                        project.put("plan", item[1]);
                        project.put("status", item[2]);
                        records.put(project);
                    }
                }

                if (saveFutureRecords(records)) {
                    futurePreferences().edit()
                        .putBoolean(
                            "approved_projects_added", true)
                        .apply();
                }

            } catch (Exception e) {
                records = futureRecords();
            }
        }

        homeWeb = new WebView(this);
        homeWeb.setBackgroundColor(Color.BLACK);
        homeWeb.setHorizontalScrollBarEnabled(false);
        homeWeb.getSettings().setJavaScriptEnabled(true);
        homeWeb.getSettings().setDomStorageEnabled(false);
        homeWeb.getSettings().setBlockNetworkLoads(true);
        homeWeb.getSettings().setTextZoom(100);
        homeWeb.getSettings()
            .setAllowFileAccessFromFileURLs(false);
        homeWeb.getSettings()
            .setAllowUniversalAccessFromFileURLs(false);

        homeWeb.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request) {

                Uri uri = request.getUrl();

                if (request.isForMainFrame() &&
                    "hq".equals(uri.getScheme())) {

                    String route = uri.getHost();

                    view.post(() -> {
                        if ("future-add".equals(route)) {
                            futureProjectEditor(-1);

                        } else if ("future-edit".equals(route)) {
                            try {
                                int index = Integer.parseInt(
                                    uri.getQueryParameter("index"));

                                futureProjectOptions(index);

                            } catch (Exception e) {
                                info("PROJECT ERROR",
                                    "Unable to open project.");
                            }

                        } else {
                            openHomeLink(route);
                        }
                    });
                }

                return true;
            }
        });

        root.addView(homeWeb,
            new LinearLayout.LayoutParams(-1, -1));

        boolean use24Hour =
            android.text.format.DateFormat
                .is24HourFormat(this);

        String html = """
            <!doctype html>
            <html lang="en-AU">
            <head>
            <meta charset="utf-8">
            <meta name="viewport"
              content="width=device-width,initial-scale=1">

            <style>
            * {
                box-sizing:border-box;
            }

            body {
                margin:0;
                min-height:100vh;
                display:flex;
                align-items:center;
                justify-content:center;
                background:#000;
                color:white;
                font-family:Arial,sans-serif;
            }

            .art {
                position:relative;
                width:100%;
                max-width:min(600px,75vh);
                line-height:0;
            }

            .artwork {
                display:block;
                width:100%;
                height:auto;
            }

            .clock {
                position:absolute;
                left:27%;
                top:11.9%;
                width:47%;
                height:3.5%;
                background:#050505;
                display:flex;
                align-items:center;
                justify-content:center;
                gap:3%;
                color:white;
                font-family:Arial,sans-serif;
                font-weight:bold;
                font-size:clamp(10px,3.4vw,20px);
                line-height:1;
                white-space:nowrap;
                z-index:3;
            }

            .projects {
                position:absolute;
                left:1.8%;
                top:26.7%;
                width:96.4%;
                height:47.5%;
                padding:3px 4px;
                background:#09090b;
                overflow-y:auto;
                overflow-x:hidden;
                overscroll-behavior:contain;
                line-height:1.25;
                scrollbar-width:thin;
                scrollbar-color:#d60019 #111;
            }

            .project {
                position:relative;
                display:grid;
                grid-template-columns:18% minmax(0,1fr);
                gap:9px;
                width:100%;
                min-height:100px;
                margin:0 0 8px;
                padding:7px;
                text-align:left;
                color:white;
                border:2px solid #ff3045;
                border-radius:13px;
                background:
                    repeating-linear-gradient(
                        125deg,
                        transparent 0px,
                        transparent 5px,
                        rgba(255,255,255,.018) 6px,
                        transparent 8px
                    ),
                    linear-gradient(
                        145deg,#252529,#080809 65%,#18181b
                    );
                box-shadow:
                    0 0 5px #ff152d,
                    inset 0 0 5px #ad0013;
                font-family:Arial,sans-serif;
                cursor:pointer;
            }

            .project:active {
                background:#400910;
            }

            .project-icon {
                align-self:start;
                width:100%;
                aspect-ratio:1.2;
                border-radius:9px;
                border:1px solid #555;
                background-color:#080808;
                background-image:
                    url('sdj_future_ideas_screen.png');
                background-repeat:no-repeat;
                background-size:600% 970%;
            }

            .honey {
                background-position:4.5% 30.9%;
            }

            .kitting {
                background-position:4.5% 44.1%;
            }

            .surf {
                background-position:4.5% 57.4%;
            }

            .budget {
                background-position:4.5% 70.5%;
            }

            .generic {
                background-image:none;
                display:flex;
                align-items:center;
                justify-content:center;
                color:#ff3045;
                font-size:30px;
            }

            .project-copy {
                min-width:0;
            }

            .project-title {
                display:block;
                font-size:clamp(14px,4vw,23px);
                font-weight:900;
                margin:0 0 4px;
                overflow-wrap:anywhere;
                text-shadow:0 2px 2px black;
            }

            .project-plan {
                display:block;
                font-size:clamp(11px,3.2vw,18px);
                line-height:1.3;
                color:#eee;
                white-space:pre-wrap;
                overflow-wrap:anywhere;
            }

            .status {
                display:inline-block;
                margin-top:7px;
                padding:4px 8px;
                border:1.5px solid currentColor;
                border-radius:7px;
                background:#050505;
                font-size:clamp(10px,2.7vw,15px);
                font-weight:bold;
                box-shadow:0 0 4px currentColor;
            }

            .brainstorming {
                color:#ffce35;
            }

            .planned {
                color:#69bfff;
            }

            .development {
                color:#78ff64;
            }

            .completed {
                color:#c4a0ff;
            }

            .empty {
                padding:20px 12px;
                color:#ccc;
                font-size:15px;
                text-align:center;
            }

            .tap {
                position:absolute;
                display:block;
                border-radius:14px;
                -webkit-tap-highlight-color:
                    rgba(255,48,75,.3);
            }

            .tap:focus-visible,
            .project:focus-visible {
                outline:2px solid white;
            }
            </style>
            </head>

            <body>

            <main class="art">

                <img class="artwork"
                  src="sdj_future_ideas_screen.png"
                  alt="DeathHound Industries Future Ideas">

                <div class="clock">
                    <span id="date"></span>
                    <span id="time"></span>
                </div>

                <section class="projects"
                  id="projects"
                  aria-label="Future project plans">
                </section>

                <a class="tap"
                  href="hq://future-add"
                  aria-label="Add project"
                  style="
                    left:5.5%;
                    top:75.5%;
                    width:40%;
                    height:6.8%">
                </a>

                <a class="tap"
                  href="hq://projects"
                  aria-label="Back to projects"
                  style="
                    left:55%;
                    top:75.5%;
                    width:40%;
                    height:6.8%">
                </a>

            </main>

            <script>

            const projects = __PROJECTS__;

            const list =
                document.getElementById('projects');

            function projectIcon(name) {
                const n = name.toLowerCase();

                if(n.includes('honey')) return 'honey';
                if(n.includes('kitting')) return 'kitting';
                if(n.includes('surf') ||
                   n.includes('lifesaving')) return 'surf';
                if(n.includes('budget')) return 'budget';

                return 'generic';
            }

            function statusClass(status) {
                switch(status) {
                    case 'Planned':
                        return 'planned';

                    case 'In Development':
                        return 'development';

                    case 'Completed':
                        return 'completed';

                    default:
                        return 'brainstorming';
                }
            }

            function renderProjects() {

                list.textContent = '';

                if(!projects.length) {
                    const empty =
                        document.createElement('p');

                    empty.className = 'empty';
                    empty.textContent =
                        'No projects yet. Tap ADD PROJECT.';

                    list.appendChild(empty);
                    return;
                }

                projects.forEach((record,index) => {

                    const button =
                        document.createElement('button');

                    button.type = 'button';
                    button.className = 'project';

                    const icon =
                        document.createElement('span');

                    const iconType =
                        projectIcon(record.name || '');

                    icon.className =
                        'project-icon ' + iconType;

                    if(iconType === 'generic') {
                        icon.textContent = '⚙';
                    }

                    const copy =
                        document.createElement('span');

                    copy.className = 'project-copy';

                    const title =
                        document.createElement('strong');

                    title.className = 'project-title';
                    title.textContent = record.name;

                    const plan =
                        document.createElement('span');

                    plan.className = 'project-plan';
                    plan.textContent = record.plan;

                    const status =
                        document.createElement('span');

                    const value =
                        record.status || 'Brainstorming';

                    status.className =
                        'status ' + statusClass(value);

                    status.textContent =
                        value.toUpperCase();

                    copy.append(title,plan,status);
                    button.append(icon,copy);

                    button.onclick = () => {
                        window.location.href =
                            'hq://future-edit?index=' +
                            index;
                    };

                    list.appendChild(button);
                });
            }

            function tick() {

                const now = new Date();

                document.getElementById('date')
                    .textContent =
                    now.toLocaleDateString('en-AU',{
                        weekday:'short',
                        day:'2-digit',
                        month:'short',
                        year:'numeric'
                    });

                document.getElementById('time')
                    .textContent =
                    now.toLocaleTimeString('en-AU',{
                        hour:'2-digit',
                        minute:'2-digit',
                        hour12:__HOUR12__
                    });
            }

            renderProjects();
            tick();
            setInterval(tick,1000);

            </script>
            </body>
            </html>
            """
            .replace("__PROJECTS__",
                records.toString()
                    .replace("<", "\\u003c"))
            .replace("__HOUR12__",
                String.valueOf(!use24Hour));

        homeWeb.loadDataWithBaseURL(
            "file:///android_asset/",
            html,
            "text/html",
            "UTF-8",
            null);
    }

        closeHomeArtwork();
        currentPage = "FUTURE IDEAS";
        createRoot();
        root.setBackgroundColor(Color.BLACK);
        content = null;

        Bitmap artwork =
            loadImage("sdj_future_ideas_screen.png");

        if (artwork != null) {
            int cropHeight = Math.max(1,
                Math.round(artwork.getHeight() * 0.265f));

            Bitmap header = Bitmap.createBitmap(
                artwork, 0, 0,
                artwork.getWidth(), cropHeight);

            ImageView picture = new ImageView(this);
            picture.setImageBitmap(header);
            picture.setAdjustViewBounds(true);
            picture.setScaleType(
                ImageView.ScaleType.FIT_CENTER);

            root.addView(picture,
                new LinearLayout.LayoutParams(-1, -2));
        } else {
            root.addView(
                heading("DEATHHOUND INDUSTRIES HQ", 22));
            root.addView(heading("FUTURE IDEAS", 25));
        }

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("EEE dd MMM yyyy  h:mm a");
        clock.setFormat24Hour("EEE dd MMM yyyy  HH:mm");
        clock.setTextColor(white);
        clock.setTextSize(15);
        clock.setGravity(Gravity.CENTER);
        clock.setPadding(dp(4), dp(8), dp(4), dp(8));
        root.addView(clock);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        root.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(10), dp(6), dp(10), dp(10));
        scroll.addView(list);

        JSONArray records = futureRecords();

        if (records.length() == 0) {
            list.addView(text(
                "No future projects yet.\n" +
                "Tap ADD PROJECT to start.",
                16, grey));
        }

        for (int i = 0; i < records.length(); i++) {
            JSONObject record = records.optJSONObject(i);
            if (record == null) continue;

            final int index = i;

            String name = record.optString("name");
            String plan = record.optString("plan");
            String status = record.optString(
                "status", "Brainstorming");

            LinearLayout project = new LinearLayout(this);
            project.setOrientation(LinearLayout.VERTICAL);
            project.setPadding(
                dp(14), dp(12), dp(14), dp(12));

            project.setBackground(background(
                Color.rgb(18, 18, 22), red, 16));

            LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
            params.setMargins(0, dp(6), 0, dp(6));
            list.addView(project, params);

            TextView nameView = heading(name, 20);
            nameView.setGravity(Gravity.START);
            project.addView(nameView);

            TextView planView = text(plan, 15, white);
            planView.setGravity(Gravity.START);
            project.addView(planView);

            int statusColour;

            switch (status) {
                case "Planned":
                    statusColour = Color.rgb(60, 170, 255);
                    break;
                case "In Development":
                    statusColour = Color.rgb(70, 255, 100);
                    break;
                case "Completed":
                    statusColour = Color.rgb(70, 255, 100);
                    break;
                default:
                    statusColour = Color.rgb(255, 210, 40);
            }

            TextView statusView = text(
                status.toUpperCase(java.util.Locale.ROOT),
                13, statusColour);

            statusView.setTypeface(null, Typeface.BOLD);
            statusView.setBackground(background(
                Color.BLACK, statusColour, 10));

            project.addView(statusView);

            project.setClickable(true);
            project.setFocusable(true);
            project.setOnClickListener(
                v -> futureProjectOptions(index));
        }

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setPadding(dp(8), dp(8), dp(8), dp(8));
        root.addView(controls);

        TextView add = heading("+ ADD PROJECT", 15);
        add.setBackground(background(
            Color.rgb(150, 0, 20), red, 12));

        LinearLayout.LayoutParams addParams =
            new LinearLayout.LayoutParams(0, dp(56), 1f);
        addParams.setMargins(0, 0, dp(4), 0);
        controls.addView(add, addParams);
        add.setOnClickListener(v -> futureProjectEditor(-1));

        TextView back = heading("BACK TO PROJECTS", 14);
        back.setBackground(background(panel, red, 12));

        LinearLayout.LayoutParams backParams =
            new LinearLayout.LayoutParams(0, dp(56), 1f);
        backParams.setMargins(dp(4), 0, 0, 0);
        controls.addView(back, backParams);
        back.setOnClickListener(v -> projects());

        if (artwork != null) {
            int start = Math.round(
                artwork.getHeight() * 0.83f);

            Bitmap beach = Bitmap.createBitmap(
                artwork, 0, start,
                artwork.getWidth(),
                artwork.getHeight() - start);

            ImageView beachView = new ImageView(this);
            beachView.setImageBitmap(beach);
            beachView.setAdjustViewBounds(true);
            beachView.setScaleType(
                ImageView.ScaleType.FIT_CENTER);

            root.addView(beachView,
                new LinearLayout.LayoutParams(-1, -2));
        } else {
            root.addView(text(
                "Powered by caffeine and stubbornness.",
                13, grey));
        }
    }

    void futureProjectOptions(int index) {
        JSONArray records = futureRecords();
        JSONObject record = records.optJSONObject(index);

        if (record == null) return;

        new android.app.AlertDialog.Builder(this)
            .setTitle(record.optString("name"))
            .setItems(new String[]{
                "Edit project",
                "Delete project"
            }, (dialog, which) -> {
                if (which == 0) {
                    futureProjectEditor(index);
                } else {
                    new android.app.AlertDialog.Builder(this)
                        .setTitle("DELETE PROJECT?")
                        .setMessage(
                            "Remove this project from Future Ideas?")
                        .setNegativeButton("CANCEL", null)
                        .setPositiveButton("DELETE", (d, w) -> {
                            JSONArray updated = futureRecords();
                            updated.remove(index);

                            if (saveFutureRecords(updated)) {
                                futureIdeas();
                            } else {
                                info("SAVE ERROR",
                                    "Unable to delete project.");
                            }
                        })
                        .show();
                }
            })
            .setNegativeButton("CLOSE", null)
            .show();
    }

    void futureProjectEditor(int index) {
        JSONArray records = futureRecords();

        JSONObject existing = index >= 0
            ? records.optJSONObject(index) : null;

        if (index >= 0 && existing == null) return;

        String[] statuses = {
            "Brainstorming",
            "Planned",
            "In Development",
            "Completed"
        };

        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(12), dp(20), dp(12));
        form.setBackgroundColor(bg);

        form.addView(heading("PROJECT NAME", 15));

        EditText name = new EditText(this);
        name.setTextColor(white);
        name.setHintTextColor(grey);
        name.setHint("Enter project name");
        name.setSingleLine(true);
        name.setPadding(dp(12), dp(10), dp(12), dp(10));
        name.setBackground(background(
            Color.BLACK, red, 10));
        name.setFilters(new android.text.InputFilter[]{
            new android.text.InputFilter.LengthFilter(120)
        });

        form.addView(name);

        space(form, 12);
        form.addView(heading("PROJECT PLAN", 15));

        EditText plan = new EditText(this);
        plan.setTextColor(white);
        plan.setHintTextColor(grey);
        plan.setHint("Describe the project...");
        plan.setInputType(
            android.text.InputType.TYPE_CLASS_TEXT |
            android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE |
            android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        plan.setGravity(Gravity.TOP | Gravity.START);
        plan.setMinLines(4);
        plan.setMaxLines(8);
        plan.setPadding(dp(12), dp(12), dp(12), dp(12));
        plan.setBackground(background(
            Color.BLACK, red, 10));
        plan.setFilters(new android.text.InputFilter[]{
            new android.text.InputFilter.LengthFilter(10000)
        });

        form.addView(plan);

        space(form, 12);
        form.addView(heading("DEVELOPMENT STATUS", 15));

        RadioGroup statusGroup = new RadioGroup(this);
        statusGroup.setOrientation(RadioGroup.VERTICAL);

        int selected = 0;

        for (int i = 0; i < statuses.length; i++) {
            RadioButton option = new RadioButton(this);
            option.setId(i + 100);
            option.setText(statuses[i]);
            option.setTextColor(white);
            option.setButtonTintList(
                android.content.res.ColorStateList.valueOf(red));

            statusGroup.addView(option);

            if (existing != null &&
                statuses[i].equals(
                    existing.optString("status"))) {
                selected = i;
            }
        }

        statusGroup.check(selected + 100);
        form.addView(statusGroup);

        if (existing != null) {
            name.setText(existing.optString("name"));
            plan.setText(existing.optString("plan"));
        }

        ScrollView formScroll = new ScrollView(this);
        formScroll.addView(form);

        android.app.AlertDialog dialog =
            new android.app.AlertDialog.Builder(
                this,
                android.R.style.Theme_Material_Dialog_Alert)
                .setTitle(index < 0
                    ? "ADD FUTURE PROJECT"
                    : "EDIT FUTURE PROJECT")
                .setView(formScroll)
                .setNegativeButton("CANCEL", null)
                .setPositiveButton("SAVE PROJECT", null)
                .create();

        dialog.show();

        dialog.getButton(
            android.app.AlertDialog.BUTTON_POSITIVE)
            .setTextColor(red);

        dialog.getButton(
            android.app.AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v -> {

                String projectName =
                    name.getText().toString().trim();

                String projectPlan =
                    plan.getText().toString().trim();

                if (projectName.isEmpty()) {
                    name.setError("Enter a project name");
                    name.requestFocus();
                    return;
                }

                if (projectPlan.isEmpty()) {
                    plan.setError("Enter a project plan");
                    plan.requestFocus();
                    return;
                }

                int statusIndex =
                    statusGroup.getCheckedRadioButtonId() - 100;

                if (statusIndex < 0 ||
                    statusIndex >= statuses.length) {
                    statusIndex = 0;
                }

                try {
                    JSONObject record = new JSONObject();
                    record.put("name", projectName);
                    record.put("plan", projectPlan);
                    record.put("status", statuses[statusIndex]);

                    if (index < 0) {
                        records.put(record);
                    } else {
                        records.put(index, record);
                    }

                    if (saveFutureRecords(records)) {
                        dialog.dismiss();
                        futureIdeas();
                    } else {
                        info("SAVE ERROR",
                            "Unable to save project.");
                    }
                } catch (Exception e) {
                    info("SAVE ERROR",
                        "Unable to save project.");
                }
            });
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
        closeHomeArtwork();
        currentPage = "INDUSTRIES";
        createRoot();
        root.setBackgroundColor(Color.BLACK);
        content = null;
        Bitmap artwork = loadImage("dhi_in_a_nutshell.png");
        if (artwork == null) {
            pageLayout("DEATHHOUND INDUSTRIES");
            content.addView(heading("WE DON'T KNOW WHAT WE'RE DOING, BUT FUCK ME, WE'RE DOING IT LOUDLY.", 18));
            content.addView(text("Powered by caffeine and stubbornness.", 16, red));
            content.addView(heading("Professional functionality. Questionable humour. Excessive caffeine.", 18));
            button("BACK TO HOME", this::home);
            return;
        }
        artwork.recycle();
        homeWeb = new WebView(this);
        homeWeb.setBackgroundColor(Color.BLACK);
        homeWeb.setHorizontalScrollBarEnabled(false);
        homeWeb.getSettings().setJavaScriptEnabled(true);
        homeWeb.getSettings().setBlockNetworkLoads(true);
        homeWeb.getSettings().setTextZoom(100);
        homeWeb.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (request.isForMainFrame() && "hq".equals(uri.getScheme())) {
                    view.post(() -> openHomeLink(uri.getHost()));
                }
                return true;
            }
        });
        root.addView(homeWeb, new LinearLayout.LayoutParams(-1, -1));
        String html = """
            <!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
            <style>
            *{box-sizing:border-box}body{margin:0;background:black;min-height:100vh;display:flex;align-items:center;justify-content:center}
            .art{position:relative;width:100%;max-width:600px;max-width:min(600px,51.63vh)}
            .art img{display:block;width:100%;height:auto}
            .clock{position:absolute;left:10%;top:13.7%;width:80%;height:4.1%;background:black;color:white;display:flex;align-items:center;justify-content:center;gap:3vw;font:bold clamp(10px,4vw,22px) Arial;white-space:nowrap}
            .tap{position:absolute;display:block;border-radius:20px;-webkit-tap-highlight-color:rgba(255,48,75,.3)}
            </style></head><body><main class="art">
            <img src="dhi_in_a_nutshell.png" alt="DeathHound Industries">
            <div class="clock"><span id="date"></span><span id="time"></span></div>
            <a class="tap" href="hq://home" aria-label="Back to home" style="left:9%;top:85.5%;width:82%;height:8.5%"></a>
            </main><script>
            function tick(){const now=new Date();document.getElementById('date').textContent=now.toLocaleDateString('en-AU',{weekday:'short',day:'2-digit',month:'short',year:'numeric'});document.getElementById('time').textContent=now.toLocaleTimeString('en-AU',{hour:'2-digit',minute:'2-digit',hour12:__HOUR12__});}tick();setInterval(tick,1000);
            </script></body></html>
            """.replace("__HOUR12__", String.valueOf(!android.text.format.DateFormat.is24HourFormat(this)));
        homeWeb.loadDataWithBaseURL("file:///android_asset/", html, "text/html", "UTF-8", null);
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
        if ("EASTER EGGS".equals(currentPage) && homeWeb != null) {
            homeWeb.evaluateJavascript(
                "window.closeEggOverlay ? window.closeEggOverlay() : false",
                result -> { if (!"true".equals(result)) home(); });
        } else if ("APPLICATIONS".equals(currentPage) && homeWeb != null) {
            homeWeb.evaluateJavascript(
                "window.closeWorkshopMenu ? window.closeWorkshopMenu() : false",
                result -> { if (!"true".equals(result)) home(); });
        } else if ("MESSAGES".equals(currentPage) && homeWeb != null) {
            homeWeb.evaluateJavascript(
                "window.closeMessageOverlay ? window.closeMessageOverlay() : false",
                result -> { if (!"true".equals(result)) home(); });
        } else if ("HOME".equals(currentPage)) {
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
