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

        if (parent != null) {
            parent.removeView(homeWeb);
        }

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
       
