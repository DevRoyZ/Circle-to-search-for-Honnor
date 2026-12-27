package vn.gesture.rebuilt;
import android.content.*;import android.provider.Settings;
public class Boot extends BroadcastReceiver {public void onReceive(Context c,Intent i){if(Config.b(c,"boot",false)&&Config.b(c,"enabled",false)&&Settings.canDrawOverlays(c))try{c.startForegroundService(new Intent(c,BarService.class));}catch(RuntimeException e){Config.log(c,"Boot: "+e);}}}
