package com.cpumonitor.app;
import android.app.*;
import android.app.usage.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
 int BG=0xff101319,CARD=0xff202631,BLUE=0xff80adff,WHITE=0xfff3f5fa,MUTED=0xffaeb9ca; TextView metrics; ProgressBar ramBar; int interval=3000; ArrayList<Float> history=new ArrayList<>(); android.view.View graph;
 LinearLayout root,list; TextView count,summary; EditText search; Button access; ScrollView scroll;
 Handler h=new Handler(Looper.getMainLooper()); ArrayList<UsageStats> items=new ArrayList<>();
 HashMap<String,String> labels=new HashMap<>(); boolean sortTime=true; String fingerprint="";
 Runnable tick=new Runnable(){public void run(){refresh();h.postDelayed(this,interval);}};
 int d(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(radius));return g;}
 TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 void pad(View v,int n){v.setPadding(d(n),d(n),d(n),d(n));}
 void add(LinearLayout l,View v,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=d(top);l.addView(v,p);}
 Button button(String s,int color){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextColor(color);b.setTextSize(13);b.setBackground(bg(0xff303b4e,14));b.setMinHeight(d(44));b.setMinimumHeight(d(44));return b;}
 public void onCreate(Bundle b){super.onCreate(b); int theme=getPreferences(0).getInt("theme",0);interval=getPreferences(0).getInt("interval",3000);if(theme==1){BG=0xff000000;CARD=0xff151515;}if(theme==2){BG=0xffedf2fa;CARD=0xffffffff;WHITE=0xff172236;MUTED=0xff46566c;BLUE=0xff245db8;}
 root=column();root.setBackgroundColor(BG);setContentView(root);
 root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(d(16)+i.getSystemWindowInsetLeft(),d(12)+i.getSystemWindowInsetTop(),d(16)+i.getSystemWindowInsetRight(),d(8)+i.getSystemWindowInsetBottom());return i.consumeSystemWindowInsets();});root.requestApplyInsets();
 getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
 LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.addView(text("Device Monitor",25,WHITE,true),new LinearLayout.LayoutParams(0,-2,1));Button settings=button("⚙",BLUE);header.addView(settings,new LinearLayout.LayoutParams(d(48),d(44)));settings.setOnClickListener(v->settings());add(root,header,0);
 LinearLayout hero=column();hero.setBackground(bg(CARD,24));pad(hero,16);add(root,hero,14);
 add(hero,text("Активність програм",14,MUTED,false),0);count=text("—",32,WHITE,true);add(hero,count,4);
 summary=text("Активність програм • не навантаження CPU",12,MUTED,false);add(hero,summary,4); metrics=text("",13,WHITE,false);add(hero,metrics,8);ramBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);ramBar.setMax(100);ramBar.setProgressTintList(android.content.res.ColorStateList.valueOf(BLUE));add(hero,ramBar,4);graph=new View(this){protected void onDraw(android.graphics.Canvas c){super.onDraw(c);android.graphics.Paint p=new android.graphics.Paint(3);p.setColor(BLUE);p.setStrokeWidth(d(2));for(int i=1;i<history.size();i++){float step=getWidth()/59f;c.drawLine((i-1)*step,getHeight()*(1-history.get(i-1)/100),i*step,getHeight()*(1-history.get(i)/100),p);}}};hero.addView(graph,new LinearLayout.LayoutParams(-1,d(35)));add(hero,text("Історія RAM • поточний сеанс",11,MUTED,false),2);
 access=button("Надати доступ до статистики",BLUE);access.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));add(root,access,8);
 search=new EditText(this);search.setSingleLine(true);search.setTextSize(15);search.setTextColor(WHITE);search.setHintTextColor(MUTED);search.setHint("Пошук програм");search.setBackground(bg(CARD,16));pad(search,12);add(root,search,10);
 search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int before,int c){render();}public void afterTextChanged(Editable e){}});
 Button sort=button("Сортування: час використання",BLUE);sort.setOnClickListener(v->{sortTime=!sortTime;sort.setText(sortTime?"Сортування: час використання":"Сортування: остання активність");render();});add(root,sort,8);
 scroll=new ScrollView(this);scroll.setClipToPadding(false);list=column();scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 }
 protected void onResume(){super.onResume();h.removeCallbacks(tick);h.post(tick);}
 protected void onPause(){h.removeCallbacks(tick);super.onPause();}
 String name(String p){if(labels.containsKey(p))return labels.get(p);String n=p;try{n=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(p,0)).toString();}catch(Exception e){}labels.put(p,n);return n;}
 String duration(long ms){long s=ms/1000;return s/60+" хв "+s%60+" с";}
 void settings(){String[] choices={"Темна тема","AMOLED","Світла тема","Оновлення 1 с","Оновлення 3 с","Оновлення 10 с"};new AlertDialog.Builder(this).setTitle("Налаштування").setItems(choices,(a,i)->{if(i<3){getPreferences(0).edit().putInt("theme",i).apply();recreate();}else{interval=new int[]{1000,3000,10000}[i-3];getPreferences(0).edit().putInt("interval",interval).apply();h.removeCallbacks(tick);h.post(tick);}}).show();}
 void deviceMetrics(){ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);float used=100f*(mi.totalMem-mi.availMem)/Math.max(1L,mi.totalMem);ramBar.setProgress((int)used);history.add(used);if(history.size()>60)history.remove(0);graph.invalidate();Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));int level=b==null?-1:b.getIntExtra("level",-1);int scale=b==null?-1:b.getIntExtra("scale",-1);int temp=b==null?Integer.MIN_VALUE:b.getIntExtra("temperature",Integer.MIN_VALUE);int volt=b==null?-1:b.getIntExtra("voltage",-1);StatFs disk=new StatFs(getFilesDir().getAbsolutePath());double gb=1073741824.0;metrics.setText(String.format(Locale.getDefault(),"RAM (оцінка): %.1f / %.1f ГіБ (%.0f%%)\\nНакопичувач: %.1f ГіБ вільно з %.1f\\nБатарея: %s • %s • %s\\nCPU: %d логічних ядер • навантаження недоступне",(mi.totalMem-mi.availMem)/gb,mi.totalMem/gb,used,disk.getAvailableBytes()/gb,disk.getTotalBytes()/gb,scale>0&&level>=0?(100*level/scale)+"%":"—",temp!=Integer.MIN_VALUE?String.format(Locale.getDefault(),"%.1f °C",temp/10f):"—",volt>0?volt+" мВ":"—",Runtime.getRuntime().availableProcessors()));}
 void refresh(){deviceMetrics();long now=System.currentTimeMillis();UsageStatsManager m=(UsageStatsManager)getSystemService(USAGE_STATS_SERVICE);Map<String,UsageStats> map=Collections.emptyMap();
 AppOpsManager ops=(AppOpsManager)getSystemService(APP_OPS_SERVICE);boolean allowed=ops.checkOpNoThrow("android:get_usage_stats",android.os.Process.myUid(),getPackageName())==AppOpsManager.MODE_ALLOWED;access.setVisibility(allowed?View.GONE:View.VISIBLE);if(allowed){try{map=m.queryAndAggregateUsageStats(now-3600000,now);}catch(SecurityException ignored){allowed=false;access.setVisibility(View.VISIBLE);}}
 items.clear();if(map!=null)for(UsageStats s:map.values())if(s.getLastTimeUsed()>=now-3600000&&!s.getPackageName().equals(getPackageName()))items.add(s);
 count.setText(items.size()+" програм");summary.setText(allowed?"Нещодавня активність • не CPU":"Надайте доступ для статистики програм");
 items.sort(Comparator.comparing(UsageStats::getPackageName));StringBuilder f=new StringBuilder();for(UsageStats s:items)f.append(s.getPackageName()).append("|").append(s.getTotalTimeInForeground()/1000).append("|").append(s.getLastTimeUsed()).append(";");if(!fingerprint.equals(f.toString())||list.getChildCount()==0){fingerprint=f.toString();render();}
 }
 void render(){int y=scroll==null?0:scroll.getScrollY();list.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);
 items.sort((a,b)->Long.compare(sortTime?b.getTotalTimeInForeground():b.getLastTimeUsed(),sortTime?a.getTotalTimeInForeground():a.getLastTimeUsed()));
 long max=1;for(UsageStats s:items)max=Math.max(max,s.getTotalTimeInForeground());
 for(UsageStats s:items){String p=s.getPackageName(),n=name(p);if(!n.toLowerCase(Locale.ROOT).contains(q)&&!p.toLowerCase(Locale.ROOT).contains(q))continue;
 LinearLayout card=column();card.setBackground(bg(CARD,20));pad(card,12);add(list,card,9);
 LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);card.addView(row);
 ImageView icon=new ImageView(this);try{icon.setImageDrawable(getPackageManager().getApplicationIcon(p));}catch(Exception e){icon.setImageResource(android.R.drawable.sym_def_app_icon);}row.addView(icon,new LinearLayout.LayoutParams(d(42),d(42)));
 LinearLayout info=column();LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(0,-2,1);ip.leftMargin=d(12);row.addView(info,ip);info.addView(text(n,16,WHITE,true));info.addView(text(duration(s.getTotalTimeInForeground()),13,MUTED,false));
 Button stop=button("Відомості",BLUE);row.addView(stop,new LinearLayout.LayoutParams(d(96),d(44)));stop.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(n).setMessage("Відкриються системні відомості. Якщо доступно, натисніть «Примусово зупинити».").setNegativeButton("Скасувати",null).setPositiveButton("Відкрити",(a,b)->{try{startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+p)));}catch(Exception e){Toast.makeText(this,"Недоступно",0).show();}}).show());
 ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setProgress((int)(1000.0*s.getTotalTimeInForeground()/max));bar.setProgressTintList(android.content.res.ColorStateList.valueOf(BLUE));add(card,bar,8);
 }
 if(list.getChildCount()==0)add(list,text("Немає даних або збігів пошуку",14,MUTED,false),16);if(scroll!=null)scroll.post(()->scroll.scrollTo(0,y));
 }
}