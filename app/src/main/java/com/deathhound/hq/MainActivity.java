package com.deathhound.hq;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.webkit.WebView;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;

public class MainActivity extends Activity {
  LinearLayout root;
  int blue=Color.rgb(37,180,255), bg=Color.rgb(6,9,18);
  String[] sections={"COMMAND CENTRE","WORKSHOP","VOICE","MESSAGES","HELP CENTRE","EASTER EGG"};
  @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);home();}
  TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextColor(color);t.setTextSize(size);t.setGravity(Gravity.CENTER);t.setPadding(12,12,12,12);return t;}
  void init(String title){
    ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(bg);
    root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(18,18,18,24);sc.addView(root);setContentView(sc);
    TextView heading=text(title,23,blue);heading.setTypeface(null,Typeface.BOLD);root.addView(heading);
  }
  void button(String label,Runnable action){
    TextView b=text(label,18,Color.WHITE);b.setTypeface(null,Typeface.BOLD);
    GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.rgb(17,29,48),Color.rgb(12,17,28)});
    d.setCornerRadius(20);d.setStroke(2,blue);b.setBackground(d);
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,8,0,8);root.addView(b,p);
    b.setOnClickListener(v->action.run());
  }
  void home(){
    init("DEATHHOUND INDUSTRIES HQ");
    TextView sub=text("SUPER DUPER JESS  •  COMMAND ONLINE",12,Color.LTGRAY);root.addView(sub);
    WebView image=new WebView(this);image.setBackgroundColor(bg);image.getSettings().setJavaScriptEnabled(false);
    image.loadDataWithBaseURL("file:///android_asset/","<html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head><body style='margin:0;background:#060912'><img src='sdj_blue_pulse.gif' style='width:100%;height:auto;display:block'></body></html>","text/html","UTF-8",null);
    root.addView(image,new LinearLayout.LayoutParams(-1,(int)(getResources().getDisplayMetrics().widthPixels*0.90)));
    for(int i=0;i<sections.length;i++){final int idx=i;button(sections[i],()->page(idx));}
    root.addView(text("Powered by caffeine and stubbornness. ☕🐺",13,Color.LTGRAY));
  }
  void page(int i){
    init(sections[i]);button("‹ BACK TO HQ",this::home);
    String[] desc={
      "Your HQ dashboard. More status controls will be added in upcoming builds.",
      "Our app projects live here: Kitting Assistant, Beach Budget, Nurse Jess Alarm and Patrol Roster. App-launch links will be connected once package names are confirmed.",
      "Voice controls are planned. No microphone or voice service is active in this version.",
      "Your HQ message centre is planned. No messages are being sent or received yet.",
      "Help Centre is a future reference area. For emergencies in Australia call 000.",
      "SECRET UNLOCKED! 🐺\nWe don't know what we're doing, but fuck me, we're doing it loudly!"
    };
    root.addView(text(desc[i],19,Color.WHITE));
    if(i==1){for(String app:new String[]{"Kitting Assistant","Beach Budget","Nurse Jess Alarm","Patrol Roster"}){
       button(app+"  •  Coming soon",()->Toast.makeText(this,"App connection coming in a future build",Toast.LENGTH_SHORT).show());
    }}
  }
  @Override public void onBackPressed(){home();}
}

