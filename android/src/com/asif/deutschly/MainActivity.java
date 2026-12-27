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
    static String[] WORDS=new String[0];
    void loadWords(){ try{ java.io.InputStream in=getAssets().open("words.json");
        byte[] buf=new byte[in.available()]; in.read(buf); in.close();
        org.json.JSONArray a=new org.json.JSONArray(new String(buf,"UTF-8"));
        WORDS=new String[a.length()];
        for(int i=0;i<a.length();i++){ org.json.JSONObject o=a.getJSONObject(i);
            WORDS[i]=o.getString("id")+"|"+o.getString("de")+"|"+o.getString("article")+"|"+o.getString("plural")+"|"+o.getString("bn")+"|"+o.getString("chapter"); }
        }catch(Exception e){ WORDS=new String[0]; } }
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

    static final int SELF_CODE=3;
    void checkUpdate(){ new Thread(new Runnable(){public void run(){ try{
        java.net.URL u=new java.net.URL("https://raw.githubusercontent.com/atnyt/Deutschly/main/version.json");
        java.io.InputStream in=u.openStream(); java.io.ByteArrayOutputStream bo=new java.io.ByteArrayOutputStream();
        byte[] buf=new byte[4096]; int n; while((n=in.read(buf))>0) bo.write(buf,0,n); in.close();
        org.json.JSONObject o=new org.json.JSONObject(bo.toString("UTF-8"));
        final int code=o.getInt("code"); final String name=o.optString("name","");
        if(code>SELF_CODE){ runOnUiThread(new Runnable(){public void run(){
            new android.app.AlertDialog.Builder(MainActivity.this).setTitle("Update available")
            .setMessage("Deutschly "+name+" is ready.")
            .setPositiveButton("Update",new DialogInterface.OnClickListener(){public void onClick(DialogInterface d,int w){ downloadUpdate(); }})
            .setNegativeButton("Later",null).show(); }}); }
        }catch(Exception e){} }}).start(); }
    void downloadUpdate(){ new Thread(new Runnable(){public void run(){ try{
        java.net.URL u=new java.net.URL("https://raw.githubusercontent.com/atnyt/Deutschly/main/releases/deutschly.apk.b64");
        java.io.InputStream in=u.openStream(); java.io.ByteArrayOutputStream bo=new java.io.ByteArrayOutputStream();
        byte[] buf=new byte[8192]; int n; while((n=in.read(buf))>0) bo.write(buf,0,n); in.close();
        byte[] apk=android.util.Base64.decode(bo.toString("UTF-8"),android.util.Base64.DEFAULT);
        java.io.File f=new java.io.File(getCacheDir(),"deutschly-update.apk");
        java.io.FileOutputStream fo=new java.io.FileOutputStream(f); fo.write(apk); fo.close();
        final Uri uri=Uri.parse("content://com.asif.deutschly.files/deutschly-update.apk");
        runOnUiThread(new Runnable(){public void run(){ Intent i=new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri,"application/vnd.android.package-archive");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i); }});
        }catch(Exception e){} }}).start(); }
    protected void onCreate(Bundle b){ super.onCreate(b);
        loadWords(); prefs=getSharedPreferences("deutschly",MODE_PRIVATE);
        if(!prefs.getBoolean("migrated_id",false)){ SharedPreferences.Editor ed=prefs.edit();
            for(int i=0;i<WORDS.length;i++){ int bv=prefs.getInt("bucket"+i,0);
                if(bv!=0) ed.putInt("bucket_"+WORDS[i].split("\\|")[0],bv); }
            ed.putBoolean("migrated_id",true); ed.apply(); }
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        TextView title=tv("Deutschly",30,TXT,true); title.setPadding(dp(18),dp(18),dp(18),dp(2)); root.addView(title);
        TextView sub=tv("German A1  •  offline",13,DIM,false); sub.setPadding(dp(18),0,dp(18),dp(10)); root.addView(sub);
        ScrollView sv=new ScrollView(this); body=new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(14),dp(4),dp(14),dp(14)); sv.addView(body);
        root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout tabs=new LinearLayout(this); tabs.setBackgroundColor(CARD);
        for(String t:new String[]{"Home","Search","Cards","Exam","Homework","Sources"}){ TextView v=tv(t,11,t.equals(tab)?TXT:DIM,t.equals(tab));
            v.setGravity(Gravity.CENTER); v.setSingleLine(true); v.setPadding(0,dp(14),0,dp(14));
            final String tt=t; v.setOnClickListener(new View.OnClickListener(){public void onClick(View x){tab=tt; render(); refreshTabs(tabs);}});
            tabs.addView(v,new LinearLayout.LayoutParams(0,-2,1)); }
        root.addView(tabs); setContentView(root); render(); checkUpdate();
    }
    void refreshTabs(LinearLayout tabs){ String[] n={"Home","Search","Cards","Exam","Homework","Sources"};
        for(int i=0;i<6;i++){ TextView v=(TextView)tabs.getChildAt(i); v.setTextColor(n[i].equals(tab)?TXT:DIM); } }
    int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density); }
    TextView tv(String s,int sp,int c,boolean bold){ TextView v=new TextView(this); v.setText(s); v.setTextSize(sp);
        v.setTextColor(c); if(bold)v.setTypeface(Typeface.DEFAULT_BOLD); return v; }
    android.graphics.drawable.GradientDrawable rounded(int fill,int stroke,int radius){
        android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();
        g.setColor(fill); g.setCornerRadius(dp(radius)); g.setStroke(dp(1),stroke); return g; }
    LinearLayout card(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(rounded(0xFF101010,0xFF2A2A2A,18)); l.setPadding(dp(18),dp(16),dp(18),dp(16));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=dp(12); l.setLayoutParams(p); return l; }
    void render(){ body.removeAllViews();
        if(tab.equals("Home")) home(); else if(tab.equals("Search")) search();
        else if(tab.equals("Cards")) cards(); else if(tab.equals("Exam")) exam(); else if(tab.equals("Homework")) homework(); else sources(); }
    void home(){
        LinearLayout c=card(); c.addView(tv("Goethe-Institut A1",17,TXT,true));
        c.addView(tv("Friday & Saturday",14,MUT,false)); c.addView(tv("17:45 – 22:00",20,TXT,true));
        c.addView(tv("Starts 8 January 2027  •  Netzwerk Neu A1",13,DIM,false)); body.addView(c);
        LinearLayout c2=card(); c2.addView(tv("Online class",17,TXT,true));
        c2.addView(tv("deutsch mit shakil",14,MUT,false)); c2.addView(tv("Recorded class  •  any time  •  within 3 months",13,DIM,false)); body.addView(c2);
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
        e.setTextColor(TXT); e.setHintTextColor(DIM); e.setBackground(rounded(0xFF101010,0xFF2A2A2A,14)); e.setPadding(dp(14),dp(12),dp(14),dp(12));
        body.addView(e); LinearLayout results=new LinearLayout(this); results.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(10); results.setLayoutParams(p);
        body.addView(results);
        Runnable show=new Runnable(){public void run(){ results.removeAllViews(); String q=e.getText().toString().trim();
            for(String w:WORDS){ String[] f=w.split("\\|");
                if(q.isEmpty()||norm(f[1]).contains(norm(q))||norm2(f[1]).contains(norm2(q))||f[4].contains(q)){
                    LinearLayout c=card(); String head=(f[2].equals("-")?"":f[2]+" ")+f[1];
                    c.addView(tv(head,18,TXT,true));
                    c.addView(tv(f[4]+(f[3].equals("-")?"":"   •   "+f[3])+"   •   "+f[5],14,MUT,false));
                    results.addView(c); } } }};
        e.addTextChangedListener(new TextWatcher(){ public void afterTextChanged(Editable s){show.run();}
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){} });
        show.run();
    }

    int cardIdx=0; boolean cardShow=false;
    void cards(){
        int learned=0, wrong=0;
        for(int i=0;i<WORDS.length;i++){ int b=prefs.getInt("bucket_"+WORDS[i].split("\\|")[0],0); if(b==2)learned++; if(b==1)wrong++; }
        body.addView(tv("Flashcards  •  learned "+learned+"  •  again "+wrong+"  •  total "+WORDS.length,13,DIM,false));
        final String[] f=WORDS[cardIdx].split("\\|");
        LinearLayout c=card(); c.setGravity(Gravity.CENTER);
        TextView big=tv((f[2].equals("-")?"":f[2]+" ")+f[1],30,TXT,true); big.setGravity(Gravity.CENTER); c.addView(big);
        TextView ans=tv(cardShow? f[4]+(f[3].equals("-")?"":"  •  "+f[3]) : "Tap to see meaning",16,MUT,false);
        ans.setGravity(Gravity.CENTER); c.addView(ans);
        c.setOnClickListener(new View.OnClickListener(){public void onClick(View v){cardShow=!cardShow; render();}});
        body.addView(c);
        LinearLayout row=new LinearLayout(this);
        String[] labels={"Again","Learned","Next"};
        for(int i=0;i<3;i++){ final int k=i; Button btn=new Button(this); btn.setText(labels[i]);
            btn.setBackground(rounded(0xFF1A1A1A,0xFF333333,14)); btn.setTextColor(TXT);
            btn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                if(k==0)prefs.edit().putInt("bucket_"+WORDS[cardIdx].split("\\|")[0],1).apply();
                if(k==1)prefs.edit().putInt("bucket_"+WORDS[cardIdx].split("\\|")[0],2).apply();
                cardIdx=(cardIdx+1)%WORDS.length; cardShow=false; render(); }});
            row.addView(btn,new LinearLayout.LayoutParams(0,-2,1)); }
        body.addView(row);
    }

    int examIdx=0, examScore=0, examDone=0; String examMsg="";
    java.util.List<String[]> examWords(){
        java.util.List<String[]> l=new java.util.ArrayList<String[]>();
        for(String w:WORDS){ String[] f=w.split("\\|"); if(!f[2].equals("-")) l.add(f); }
        return l; }
    void exam(){
        java.util.List<String[]> l=examWords();
        body.addView(tv("Article exam  der / die / das",17,TXT,true));
        body.addView(tv("Score "+examScore+" / "+examDone+"   •   Question "+(examDone+1)+" / "+l.size(),13,DIM,false));
        if(!examMsg.isEmpty()) body.addView(tv(examMsg,14,MUT,false));
        if(examDone>=l.size()){ LinearLayout c=card();
            c.addView(tv("Finished. Score "+examScore+" / "+l.size(),18,TXT,true));
            Button b=new Button(this); b.setText("Start again"); b.setBackground(rounded(0xFF1A1A1A,0xFF333333,14)); b.setTextColor(TXT);
            b.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                examIdx=0; examScore=0; examDone=0; examMsg=""; render(); }});
            c.addView(b); body.addView(c); return; }
        final String[] f=l.get(examIdx%l.size());
        LinearLayout c=card(); TextView big=tv("___ "+f[1],28,TXT,true); big.setGravity(Gravity.CENTER);
        c.addView(big); c.addView(tv(f[4],14,MUT,false)); body.addView(c);
        LinearLayout row=new LinearLayout(this);
        for(String a:new String[]{"der","die","das"}){ final String ans=a;
            Button btn=new Button(this); btn.setText(a); btn.setBackground(rounded(0xFF1A1A1A,0xFF333333,14)); btn.setTextColor(TXT);
            btn.setOnClickListener(new View.OnClickListener(){public void onClick(View v){
                examDone++;
                if(ans.equals(f[2])){ examScore++; examMsg="Correct: "+f[2]+" "+f[1]; }
                else examMsg="Wrong. Correct: "+f[2]+" "+f[1]+" ("+f[4]+")";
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
