package com.cpumonitor.app;
import android.app.*;
import android.app.usage.*;
import android.os.*;
import android.content.*;
import android.net.Uri;
import android.provider.Settings;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
 LinearLayout list; TextView status; Handler h=new Handler(); long previous=0;
 Runnable tick=new Runnable(){public void run(){refresh();h.postDelayed(this,3000);}};
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,72,24,48);setContentView(root);
 TextView title=new TextView(this);title.setText("CPU Monitor");title.setTextSize(28);root.addView(title);
 status=new TextView(this);root.addView(status);
 Button permission=new Button(this);permission.setText("Дозволити доступ до статистики");permission.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));root.addView(permission);
 ScrollView scroll=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));}
 protected void onResume(){super.onResume();h.removeCallbacks(tick);h.post(tick);}
 protected void onPause(){h.removeCallbacks(tick);super.onPause();}
 void refresh(){long now=System.currentTimeMillis();UsageStatsManager m=(UsageStatsManager)getSystemService(USAGE_STATS_SERVICE);Map<String,UsageStats> map=m.queryAndAggregateUsageStats(now-3600000,now);
 long cpu=android.os.Process.getElapsedCpuTime();status.setText("CPU цього застосунку: "+cpu+" мс сумарно\nІнші програми: час на екрані, не CPU. Період: приблизно 1 година.");
 if(map==null||map.isEmpty()){list.removeAllViews();TextView t=new TextView(this);t.setText("Надайте доступ до статистики використання.");list.addView(t);return;}
 ArrayList<UsageStats> items=new ArrayList<>(map.values());items.sort((a,b)->Long.compare(b.getLastTimeUsed(),a.getLastTimeUsed()));list.removeAllViews();
 for(UsageStats s:items){if(s.getLastTimeUsed()<now-3600000)continue;String p=s.getPackageName();String name=p;try{name=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(p,0)).toString();}catch(Exception e){}
 TextView t=new TextView(this);t.setText(name+"\n"+p+"\nНа екрані: "+s.getTotalTimeInForeground()/1000+" с");t.setPadding(0,16,0,4);list.addView(t);
 Button btn=new Button(this);btn.setText("Відомості про програму");btn.setOnClickListener(v->{try{startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+p)));}catch(Exception e){Toast.makeText(this,"Недоступно",0).show();}});list.addView(btn);}
 }
}