package com.qiiin.dexbar2;
import android.app.Activity; import android.content.Intent; import android.net.Uri; import android.os.Bundle; import android.provider.Settings; import android.widget.*;
public class MainActivity extends Activity {
  protected void onCreate(Bundle b){ super.onCreate(b);
    LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(48,48,48,48);
    TextView t=new TextView(this); t.setText("DexBar2\nTaskbar ala DeX kanggo layar virtual scrcpy."); t.setTextSize(20); l.addView(t);
    Button start=new Button(this); start.setText("Mulai DexBar"); start.setOnClickListener(v->{
      if(!Settings.canDrawOverlays(this)){ startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()))); }
      else startForegroundService(new Intent(this,BarService.class));
    }); l.addView(start);
    Button stop=new Button(this); stop.setText("Mandheg"); stop.setOnClickListener(v->stopService(new Intent(this,BarService.class))); l.addView(stop);
    setContentView(l);
  }
}
