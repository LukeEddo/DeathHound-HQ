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
