package com.asif.deutschly;
import android.app.Activity;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    static final int BG=0xFF000000, CARD=0xFF111111, TXT=0xFFFFFFFF, MUT=0xFFCFCFCF, DIM=0xFF8A8A8A;
    LinearLayout root, body;
    String tab="Home";
    SharedPreferences prefs;
    // de|article|plural|bn|chapter
    static final String[] WORDS={
      "Tisch|der|die Tische|টেবিল|A1-K1","Stuhl|der|die Stühle|চেয়ার|A1-K1","Haus|das|die Häuser|বাড়ি|A1-K1",
      "Wasser|das|-|পানি|A1-K1","Buch|das|die Bücher|বই|A1-K1","Schule|die|die Schulen|স্কুল|A1-K1",
      "Stadt|die|die Städte|শহর|A1-K1","Mann|der|die Männer|মানুষ / পুরুষ|A1-K1","Frau|die|die Frauen|মহিলা|A1-K1",
      "Kind|das|die Kinder|শিশু|A1-K1","Tag|der|die Tage|দিন|A1-K1","Nacht|die|die Nächte|রাত|A1-K1",
      "Morgen|der|die Morgen|সকাল|A1-K1","Abend|der|die Abende|সন্ধ্যা|A1-K1","Essen|das|-|খাবার|A1-K1",
      "Brot|das|die Brote|রুটি|A1-K1","Kaffee|der|-|কফি|A1-K1","Tee|der|die Tees|চা|A1-K1",
      "Auto|das|die Autos|গাড়ি|A1-K1","Straße|die|die Straßen|রাস্তা|A1-K1","Tür|die|die Türen|দরজা|A1-K1",
      "Fenster|das|die Fenster|জানালা|A1-K1","Zimmer|das|die Zimmer|ঘর|A1-K1","Bett|das|die Betten|বিছানা|A1-K1",
      "Handy|das|die Handys|মোবাইল|A1-K1","Computer|der|die Computer|কম্পিউটার|A1-K1","Arbeit|die|die Arbeiten|কাজ|A1-K1",
      "Zeit|die|die Zeiten|সময়|A1-K1","Geld|das|-|টাকা|A1-K1","Name|der|die Namen|নাম|A1-K1",
      "Land|das|die Länder|দেশ|A1-K1","Sprache|die|die Sprachen|ভাষা|A1-K1","Freund|der|die Freunde|বন্ধু|A1-K1",
      "Familie|die|die Familien|পরিবার|A1-K1","Mutter|die|die Mütter|মা|A1-K1","Vater|der|die Väter|বাবা|A1-K1",
      "Bruder|der|die Brüder|ভাই|A1-K1","Schwester|die|die Schwestern|বোন|A1-K1","groß|-|-|বড়|A1-K1",
      "klein|-|-|ছোট|A1-K1","gut|-|-|ভালো|A1-K1","neu|-|-|নতুন|A1-K1","alt|-|-|পুরোনো|A1-K1",
      "schön|-|-|সুন্দর|A1-K1","heute|-|-|আজ|A1-K1","morgen|-|-|আগামীকাল|A1-K1","gestern|-|-|গতকাল|A1-K1"
      ,"Autobahn|die|die Autobahnen|মহাসড়ক|A1-K1","Butterbrot|das|die Butterbrote|মাখন-রুটি|A1-K1"
      ,"Flasche|die|die Flaschen|বোতল|A1-K1","Handtuch|das|die Handtücher|তোয়ালে|A1-K1"
      ,"Kindergarten|der|die Kindergärten|শিশুদের স্কুল|A1-K1","Koffer|der|die Koffer|স্যুটকেস|A1-K1"
      ,"Nudel|die|die Nudeln|নুডলস|A1-K1","Würstchen|das|die Würstchen|ছোট সসেজ|A1-K1"
      ,"Wort|das|die Wörter|শব্দ|A1-K1"
    };
    static final String[][] SOURCES={
      {"Daily Primary","Goethe-Institut A1 class",""},
      {"Daily Primary","deutsch mit shakil (online class)",""},
      {"Daily Primary","Bangla A1 playlist","https://www.youtube.com/playlist?list=PLU_TW2JcfpbygoJu6TtMjrqlec__3Ivk8"},
      {"Daily Primary","Easy German A1","https://www.youtube.com/playlist?list=PLk1fjOl39-50kWobutO8NVFzbw9PHtbbg"},
      {"Reference","Learn German in Bengali","https://www.youtube.com/playlist?list=PLoIEni-ygincKEPC3UF8qNCpHQjTbI6HJ"},
      {"Reference","German Course A1 বাংলায়","https://www.youtube.com/playlist?list=PLOlp8eDhMvUnm-kL6ttVH0bzL-MUFh-3Z"},
      {"Reference","DW Learn German","https://learngerman.dw.com/en/overview"},
      {"Reference","Sogda Bangla","https://www.sogda.de/en/learn-german-in-bangla"},
      {"Reference","Goethe A1 model test","https://prepliq.de/en/model-test/goethe-zertifikat-german-a1"},
      {"Verify First","Facebook Learn German group","https://www.facebook.com/groups/1065023467469160/"},
      {"Verify First","Ausbildung Seekers 2027","https://www.facebook.com/groups/555654100430156/"}
    };
    static final String[] HOMEWORK={"Chapter 1 vocabulary","Chapter 2 vocabulary","Chapter 2 vocabulary exam preparation","Goethe class homework","Online class homework"};

    protected void onCreate(Bundle b){ super.onCreate(b);
        prefs=getSharedPreferences("deutschly",MODE_PRIVATE);
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        TextView title=tv("Deutschly",26,TXT,true); title.setPadding(dp(18),dp(18),dp(18),dp(2)); root.addView(title);
        TextView sub=tv("German A1  •  offline",13,DIM,false); sub.setPadding(dp(18),0,dp(18),dp(10)); root.addView(sub);
        ScrollView sv=new ScrollView(this); body=new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14),dp(4),dp(14),dp(14)); sv.addView(body);
        root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout tabs=new LinearLayout(this); tabs.setBackgroundColor(CARD);
        for(String t:new String[]{"Home","Search","Cards","Exam","Homework","Sources"}){ TextView v=tv(t,11,t.equals(tab)?TXT:DIM,t.equals(tab));
            v.setGravity(Gravity.CENTER); v.setSingleLine(true); v.setPadding(0,dp(14),0,dp(14));
            final String tt=t; v.setOnClickListener(new View.OnClickListener(){public void onClick(View x){tab=tt; render(); refreshTabs(tabs);}});
            tabs.addView(v,new LinearLayout.LayoutParams(0,-2,1)); }
        root.addView(tabs); setContentView(root); render();
    }
    void refreshTabs(LinearLayout tabs){ String[] n={"Home","Search","Cards","Exam","Homework","Sources"};
        for(int i=0;i<6;i++){ TextView v=(TextView)tabs.getChildAt(i); v.setTextColor(n[i].equals(tab)?TXT:DIM); } }
    int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density); }
    TextView tv(String s,int sp,int c,boolean bold){ TextView v=new TextView(this); v.setText(s); v.setTextSize(sp);
        v.setTextColor(c); if(bold)v.setTypeface(Typeface.DEFAULT_BOLD); return v; }
    LinearLayout card(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundColor(CARD); l.setPadding(dp(16),dp(14),dp(16),dp(14));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(10); l.setLayoutParams(p); return l; }
    void render(){ body.removeAllViews();
        if(tab.equals("Home")) home(); else if(tab.equals("Search")) search();
        else if(tab.equals("Cards")) cards(); else if(tab.equals("Exam")) exam(); else if(tab.equals("Homework")) homework(); else sources(); }
    void home(){
        LinearLayout c=card(); c.addView(tv("Goethe-Institut A1",17,TXT,true));
        c.addView(tv("Friday & Saturday",14,MUT,false)); c.addView(tv("17:45 – 22:00",20,TXT,true));
        c.addView(tv("Starts 8 January 2027  •  Netzwerk Neu A1",13,DIM,false)); body.addView(c);
        LinearLayout c2=card(); c2.addView(tv("Online class",17,TXT,true));
        c2.addView(tv("deutsch mit shakil",14,MUT,false)); c2.addView(tv("Day & time to be added",13,DIM,false)); body.addView(c2);
        LinearLayout c3=card(); c3.addView(tv("Books & audio",17,TXT,true));
        c3.addView(tv("4 PDF books  •  A1 audio  •  transcript  •  solution",13,MUT,false));
        c3.addView(tv("Compressed copies stay on the phone, offline.",13,DIM,false)); body.addView(c3);
        LinearLayout c4=card(); c4.addView(tv("Phase plan",17,TXT,true));
        c4.addView(tv("1  Schedule, homework, sources, search\n2  Vocabulary & flashcards\n3  Goethe A1 mock exam",14,MUT,false)); body.addView(c4);
    }
    String norm(String s){ s=s.toLowerCase(Locale.ROOT);
        return s.replace("ä","ae").replace("ö","oe").replace("ü","ue").replace("ß","ss"); }
    String norm2(String s){ return norm(s).replace("ae","a").replace("oe","o").replace("ue","u").replace("ss","s"); }
    void search(){
        EditText e=new EditText(this); e.setHint("Search German or Bangla (umlaut optional)");
        e.setTextColor(TXT); e.setHintTextColor(DIM); e.setBackgroundColor(CARD); e.setPadding(dp(14),dp(12),dp(14),dp(12));
        body.addView(e); LinearLayout results=new LinearLayout(this); results.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(10); results.setLayoutParams(p);
        body.addView(results);
        Runnable show=new Runnable(){public void run(){ results.removeAllViews(); String q=e.getText().toString().trim();
            for(String w:WORDS){ String[] f=w.split("\\|");
                if(q.isEmpty()||norm(f[0]).contains(norm(q))||norm2(f[0]).contains(norm2(q))||f[3].contains(q)){
                    LinearLayout c=card(); String head=(f[1].equals("-")?"":f[1]+" ")+f[0];
                    c.addView(tv(head,18,TXT,true));
                    c.addView(tv(f[3]+(f[2].equals("-")?"":"   •   "+f[2])+"   •   "+f[4],14,MUT,false));
                    results.addView(c); } } }};
        e.addTextChangedListener(new TextWatcher(){ public void afterTextChanged(Editable s){show.run();}
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){} });
        show.run();
    }

    int cardIdx=0; boolean cardShow=false;
    void cards(){
        int learned=0, wrong=0;
        for(int i=0;i<WORDS.length;i++){ int b=prefs.getInt("bucket"+i,0); if(b==2)learned++; if(b==1)wrong++; }
        body.addView(tv("Flashcards  •  learned "+learned+"  •  again "+wrong+"  •  total "+WORDS.length,13,DIM,false));
        final String[] f=WORDS[cardIdx].split("\\|");
        LinearLayout c=card(); c.setGravity(Gravity.CENTER);
        TextView big=tv((f[1].equals("-")?"":f[1]+" ")+f[0],30,TXT,true); big.setGravity(Gravity.CENTER); c.addView(big);
        TextView ans=tv(cardShow? f[3]+(f[2].equals("-")?"":"  •  "+f[2]) : "Tap to see meaning",16,MUT,false);
        ans.setGravity(Gravity.CENTER); c.addView(ans);
        c.setOnClickListener(new View.OnClickListener(){public void onClick(View v){cardShow=!cardShow; render();}});
        body.addView(c);
        LinearLayout row=new LinearLayout(this);
        String[] labels={"Again","Learned","Next"};
        for(int i=0;i<3;i++){ final int k=i; Button btn=new Button(this); btn.setText(labels[i]);
            btn.setBackgroundColor(CARD); btn.setTextColor(TXT);
            btn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                if(k==0)prefs.edit().putInt("bucket"+cardIdx,1).apply();
                if(k==1)prefs.edit().putInt("bucket"+cardIdx,2).apply();
                cardIdx=(cardIdx+1)%WORDS.length; cardShow=false; render(); }});
            row.addView(btn,new LinearLayout.LayoutParams(0,-2,1)); }
        body.addView(row);
    }

    int examIdx=0, examScore=0, examDone=0; String examMsg="";
    java.util.List<String[]> examWords(){
        java.util.List<String[]> l=new java.util.ArrayList<String[]>();
        for(String w:WORDS){ String[] f=w.split("\\|"); if(!f[1].equals("-")) l.add(f); }
        return l; }
    void exam(){
        java.util.List<String[]> l=examWords();
        body.addView(tv("Article exam  der / die / das",17,TXT,true));
        body.addView(tv("Score "+examScore+" / "+examDone+"   •   Question "+(examDone+1)+" / "+l.size(),13,DIM,false));
        if(!examMsg.isEmpty()) body.addView(tv(examMsg,14,MUT,false));
        if(examDone>=l.size()){ LinearLayout c=card();
            c.addView(tv("Finished. Score "+examScore+" / "+l.size(),18,TXT,true));
            Button b=new Button(this); b.setText("Start again"); b.setBackgroundColor(CARD); b.setTextColor(TXT);
            b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                examIdx=0; examScore=0; examDone=0; examMsg=""; render(); }});
            c.addView(b); body.addView(c); return; }
        final String[] f=l.get(examIdx%l.size());
        LinearLayout c=card(); TextView big=tv("___ "+f[0],28,TXT,true); big.setGravity(Gravity.CENTER);
        c.addView(big); c.addView(tv(f[3],14,MUT,false)); body.addView(c);
        LinearLayout row=new LinearLayout(this);
        for(String a:new String[]{"der","die","das"}){ final String ans=a;
            Button btn=new Button(this); btn.setText(a); btn.setBackgroundColor(CARD); btn.setTextColor(TXT);
            btn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                examDone++;
                if(ans.equals(f[1])){ examScore++; examMsg="Correct: "+f[1]+" "+f[0]; }
                else examMsg="Wrong. Correct: "+f[1]+" "+f[0]+" ("+f[3]+")";
                examIdx++; render(); }});
            row.addView(btn,new LinearLayout.LayoutParams(0,-2,1)); }
        body.addView(row);
    }
    void homework(){
        for(int i=0;i<HOMEWORK.length;i++){ final int idx=i; LinearLayout c=card();
            CheckBox cb=new CheckBox(this); cb.setText(HOMEWORK[i]); cb.setTextColor(TXT); cb.setTextSize(15);
            cb.setChecked(prefs.getBoolean("hw"+i,false));
            cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener(){public void onCheckedChanged(CompoundButton v,boolean checked){prefs.edit().putBoolean("hw"+idx,checked).apply();}});
            c.addView(cb); body.addView(c); }
        body.addView(tv("Ticks stay saved on this phone.",13,DIM,false));
    }
    void sources(){ String last="";
        for(String[] s:SOURCES){ if(!s[0].equals(last)){ last=s[0];
            TextView h=tv(last,15,TXT,true); h.setPadding(0,dp(8),0,dp(8)); body.addView(h); }
            LinearLayout c=card(); c.addView(tv(s[1],15,TXT,false));
            if(!s[2].isEmpty()){ c.addView(tv("Tap to open",12,DIM,false));
                final String url=s[2]; c.setOnClickListener(new View.OnClickListener(){public void onClick(View v){startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}}); }
            body.addView(c); } }
}
