package vn.gesture.rebuilt;
import android.content.*;import android.widget.Toast;
final class Actions {
 static boolean launch(Context c,Intent i){try{c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return true;}catch(RuntimeException e){Config.log(c,e.getClass().getSimpleName()+": "+i.getAction());return false;}}
 static boolean app(Context c,String pkg){if(pkg.isEmpty())return false;Intent i=c.getPackageManager().getLaunchIntentForPackage(pkg);return i!=null&&launch(c,i);}
 static void run(Context c,String a,String pkg){boolean ok=false;switch(a){case "none":return;case "assistant":ok=launch(c,new Intent(Intent.ACTION_ASSIST));break;case "gemini":ok=app(c,"com.google.android.apps.bard");if(!ok)ok=launch(c,new Intent(Intent.ACTION_ASSIST));break;case "circle":
 ok=launch(c,new Intent(Intent.ACTION_ASSIST).putExtra("invocation_type",5).putExtra("invocation_source",1));break;case "app":ok=app(c,pkg);break;case "voice":ok=launch(c,new Intent(Intent.ACTION_VOICE_COMMAND));break;}
 if(!ok&&Config.b(c,"fallback",false))ok=app(c,Config.s(c,"fallback_pkg",""));Config.log(c,"Action "+a+": "+ok);if(!ok)Toast.makeText(c,"Không thể mở tác vụ. Kiểm tra trợ lý mặc định.",Toast.LENGTH_SHORT).show();}
}
