package vn.gesture.rebuilt;
import android.content.*;
final class Config {
 static android.content.SharedPreferences p(Context c){return c.getSharedPreferences("settings",0);}
 static int n(Context c,String k,int d){return p(c).getInt(k,d);}
 static boolean b(Context c,String k,boolean d){return p(c).getBoolean(k,d);}
 static String s(Context c,String k,String d){return p(c).getString(k,d);}
 static int dp(Context c,float n){return Math.max(1,Math.round(n*c.getResources().getDisplayMetrics().density));}
 static void log(Context c,String message){String s=s(c,"log","")+new java.util.Date()+" "+message+"\n";p(c).edit().putString("log",s.substring(Math.max(0,s.length()-12000))).apply();}
}
