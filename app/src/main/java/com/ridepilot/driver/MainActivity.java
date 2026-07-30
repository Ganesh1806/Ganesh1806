package com.ridepilot.driver;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

/** A self-contained driver MVP. Mock ride data is intentionally local for demo purposes. */
public class MainActivity extends Activity {
    private final int INK = Color.rgb(15, 23, 42), MUTED = Color.rgb(100, 116, 139), GREEN = Color.rgb(22, 184, 134), BG = Color.rgb(248, 250, 252);
    private LinearLayout root, content;
    private boolean online = false;
    private int screen = 0;
    private String rideState = "REQUEST";

    @Override public void onCreate(Bundle savedInstanceState) { super.onCreate(savedInstanceState); showDashboard(); }

    private TextView text(String value, float size, int color) {
        TextView v = new TextView(this); v.setText(value); v.setTextSize(size); v.setTextColor(color); v.setGravity(Gravity.CENTER_VERTICAL); v.setFontFeatureSettings("kern"); return v;
    }
    private GradientDrawable bg(int color, float radius) { GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d; }
    private Button button(String label, int color, int textColor) {
        Button b = new Button(this); b.setText(label); b.setTextColor(textColor); b.setTextSize(14); b.setAllCaps(false); b.setTypeface(null, 1); b.setGravity(Gravity.CENTER); b.setPadding(12, 0, 12, 0); b.setBackground(bg(color, 28)); return b;
    }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private void margin(View v, int l, int t, int r, int b) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.setMargins(dp(l),dp(t),dp(r),dp(b)); v.setLayoutParams(p); }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }

    private void base(String title) {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        LinearLayout header = row(); header.setPadding(dp(20), dp(16), dp(20), dp(10));
        TextView brand = text("RidePilot", 21, INK); brand.setTypeface(null, 1); header.addView(brand, new LinearLayout.LayoutParams(0, dp(42), 1));
        TextView avatar = text("G", 16, Color.WHITE); avatar.setGravity(Gravity.CENTER); avatar.setTypeface(null, 1); avatar.setBackground(bg(GREEN, 24)); header.addView(avatar, new LinearLayout.LayoutParams(dp(42), dp(42)));
        root.addView(header); content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(20), 0, dp(20), dp(90));
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.addView(content); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout nav = row(); nav.setPadding(dp(10), dp(7), dp(10), dp(7)); nav.setBackgroundColor(Color.WHITE);
        String[] labels = {"⌂  Home", "₹  Earnings", "♙  Profile"}; for (int i=0;i<3;i++){ final int tab=i; TextView n=text(labels[i],12,i==screen?GREEN:MUTED); n.setGravity(Gravity.CENTER); n.setTypeface(null,1); n.setOnClickListener(v->{screen=tab; if(tab==0)showDashboard(); else if(tab==1)showEarnings(); else showProfile();}); nav.addView(n,new LinearLayout.LayoutParams(0,dp(54),1)); }
        root.addView(nav); setContentView(root);
    }

    private void showDashboard() {
        screen=0; base("Home");
        TextView hello=text("Good morning, Ganesh 👋",24,INK); hello.setTypeface(null,1); margin(hello,0,8,0,2); content.addView(hello);
        TextView sub=text("Ready to earn today?",14,MUTED); margin(sub,0,0,0,18); content.addView(sub);
        LinearLayout onlineCard=row(); onlineCard.setPadding(dp(16),dp(12),dp(12),dp(12)); onlineCard.setBackground(bg(online?Color.rgb(231,250,243):Color.WHITE,18));
        LinearLayout copy=new LinearLayout(this);copy.setOrientation(LinearLayout.VERTICAL); TextView state=text(online?"You are online":"You are offline",16,INK);state.setTypeface(null,1); TextView hint=text(online?"Looking for nearby rides":"Go online to receive ride requests",12,MUTED);copy.addView(state);copy.addView(hint);onlineCard.addView(copy,new LinearLayout.LayoutParams(0,dp(52),1));
        Button toggle=button(online?"GO OFFLINE":"GO ONLINE",online?Color.WHITE:GREEN,online?GREEN:Color.WHITE); toggle.setOnClickListener(v->{online=!online;showDashboard();});onlineCard.addView(toggle,new LinearLayout.LayoutParams(dp(116),dp(46))); margin(onlineCard,0,0,0,18);content.addView(onlineCard);
        TextView map=text("       LIVE DEMAND MAP\n\n   •  •       ◉          •\n          •       •\n   ◉                  •\n\n          Downtown · 2.4 km",14,Color.rgb(51,65,85)); map.setGravity(Gravity.CENTER); map.setTypeface(null,1); map.setBackground(bg(Color.rgb(224,242,239),20)); margin(map,0,0,0,18); content.addView(map,new LinearLayout.LayoutParams(-1,dp(170)));
        LinearLayout stats=row(); stats.addView(stat("₹ 1,240","Today’s earnings"),new LinearLayout.LayoutParams(0,dp(92),1)); stats.addView(stat("8","Trips completed"),new LinearLayout.LayoutParams(0,dp(92),1)); margin(stats,0,0,0,20);content.addView(stats);
        TextView title=text("Nearby ride request",18,INK);title.setTypeface(null,1);content.addView(title); margin(title,0,0,0,10);
        if (!online) { TextView empty=text("You’re invisible to riders while offline.\nTurn on availability to receive requests.",14,MUTED);empty.setPadding(dp(16),dp(18),dp(16),dp(18));empty.setBackground(bg(Color.WHITE,16));content.addView(empty); }
        else addRideCard();
    }
    private LinearLayout stat(String big,String small){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(14),dp(10),dp(8),dp(8));l.setBackground(bg(Color.WHITE,16));TextView a=text(big,21,INK);a.setTypeface(null,1);l.addView(a);l.addView(text(small,12,MUTED));return l;}
    private void addRideCard(){
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(16),dp(14),dp(16),dp(14));card.setBackground(bg(Color.WHITE,18));
        LinearLayout top=row(); TextView fare=text("₹ 186",22,INK);fare.setTypeface(null,1);top.addView(fare,new LinearLayout.LayoutParams(0,dp(36),1));TextView pill=text("  3 min away  ",12,GREEN);pill.setGravity(Gravity.CENTER);pill.setBackground(bg(Color.rgb(225,249,241),20));top.addView(pill,new LinearLayout.LayoutParams(dp(100),dp(30)));card.addView(top);
        TextView route=text("●  Indiranagar Metro Station\n│\n●  100 Feet Road, Koramangala",14,Color.rgb(51,65,85));route.setPadding(0,dp(8),0,dp(12));card.addView(route);
        if (rideState.equals("REQUEST")){Button accept=button("ACCEPT RIDE",GREEN,Color.WHITE);accept.setOnClickListener(v->{rideState="ACCEPTED";showDashboard();});card.addView(accept,new LinearLayout.LayoutParams(-1,dp(48)));}
        else { TextView accepted=text(rideState.equals("ACCEPTED")?"Ride accepted · Navigate to pickup":"Trip in progress · 2.1 km remaining",14,GREEN);accepted.setTypeface(null,1);card.addView(accepted);Button action=button(rideState.equals("ACCEPTED")?"START TRIP":"COMPLETE TRIP",GREEN,Color.WHITE);action.setOnClickListener(v->{rideState=rideState.equals("ACCEPTED")?"STARTED":"REQUEST";showDashboard();});card.addView(action,new LinearLayout.LayoutParams(-1,dp(48)));} margin(card,0,0,0,20);content.addView(card);
    }
    private void showEarnings(){screen=1;base("Earnings");TextView h=text("Your earnings",24,INK);h.setTypeface(null,1);margin(h,8,8,0,18);content.addView(h);TextView total=text("₹ 8,460",34,INK);total.setTypeface(null,1);content.addView(total);content.addView(text("This week  ·  +12.5% from last week",13,GREEN));LinearLayout chart=row();chart.setGravity(Gravity.BOTTOM);for(int i=0;i<7;i++){TextView bar=text("▮",30,i==5?GREEN:Color.rgb(184,235,218));bar.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);chart.addView(bar,new LinearLayout.LayoutParams(0,dp(130),1));}margin(chart,0,20,0,20);content.addView(chart);TextView t=text("Recent payouts",18,INK);t.setTypeface(null,1);content.addView(t);for(String s:new String[]{"Today                 ₹ 1,240","Yesterday             ₹ 980","Mon, 27 Jul            ₹ 1,560"}){TextView p=text(s,15,Color.rgb(51,65,85));p.setPadding(dp(14),dp(15),dp(14),dp(15));p.setBackground(bg(Color.WHITE,14));margin(p,0,10,0,0);content.addView(p);}}
    private void showProfile(){screen=2;base("Profile");TextView h=text("Driver profile",24,INK);h.setTypeface(null,1);margin(h,8,18,0,22);content.addView(h);TextView p=text("Ganesha Kumar\n\n★ 4.92 rating     •     1,248 trips\n\nVehicle\nKA 05 MJ 4821  ·  Honda Activa",16,INK);p.setPadding(dp(18),dp(18),dp(18),dp(18));p.setBackground(bg(Color.WHITE,18));content.addView(p);for(String s:new String[]{"☑  Documents & verification","⚙  App settings","?  Help center"}){TextView item=text(s,15,Color.rgb(51,65,85));item.setPadding(dp(16),dp(18),dp(16),dp(18));margin(item,0,12,0,0);item.setBackground(bg(Color.WHITE,14));content.addView(item);}}
}
