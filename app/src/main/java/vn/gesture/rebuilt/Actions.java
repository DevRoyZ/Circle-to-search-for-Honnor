package vn.gesture.rebuilt;
import android.content.*;import android.widget.Toast;
final class Actions {
 static boolean launch(Context c,Intent i){try{c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return true;}catch(RuntimeException e){Config.log(c,e.getClass().getSimpleName()+": "+i.getAction());return false;}}
 static boolean app(Context c,String pkg){if(pkg.isEmpty())return false;Intent i=c.getPackageManager().getLaunchIntentForPackage(pkg);return i!=null&&launch(c,i);}
 static void run(Context c,String a,String pkg){boolean ok=false;switch(a){case "none":return;case "assistant":case "gemini":ok=assist(c,a);break;case "gemini_app":ok=app(c,"com.google.android.apps.bard");break;case "translate":case "circle":
 ok=circle(c);if(ok&&a.equals("translate"))Toast.makeText(c,"Chọn Dịch trong Circle to Search",Toast.LENGTH_SHORT).show();if(!ok){Toast.makeText(c,"Circle to Search bị hệ thống từ chối. Xem nhật ký.",Toast.LENGTH_LONG).show();}return;case "app":ok=app(c,pkg);break;case "voice":ok=launch(c,new Intent(Intent.ACTION_VOICE_COMMAND));break;}
 if(!ok&&Config.b(c,"fallback",false))ok=app(c,Config.s(c,"fallback_pkg",""));Config.log(c,"Action "+a+": "+ok);if(!ok)Toast.makeText(c,"Không thể mở tác vụ. Kiểm tra trợ lý mặc định.",Toast.LENGTH_SHORT).show();}

 static String active(Context c){
 for(String key:new String[]{"voice_interaction_service","assistant"}){try{String s=android.provider.Settings.Secure.getString(c.getContentResolver(),key);if(s!=null&&!s.isEmpty()){ComponentName cn=ComponentName.unflattenFromString(s);if(cn!=null)return cn.getPackageName();}}catch(RuntimeException ignored){}}
 return "";
 }
 static String activeLabel(Context c){String p=active(c);if(p.isEmpty())return "Chưa xác định";if(p.equals("com.google.android.googlequicksearchbox"))return "Google / Gemini";if(p.equals("com.openai.chatgpt"))return "ChatGPT";if(p.equals("com.anthropic.claude"))return "Claude";return p;}
 static String target(String a){switch(a){case "gemini":return "com.google.android.googlequicksearchbox";default:return "";}}
 static boolean assist(Context c,String a){
 String p=target(a),current=active(c);Config.log(c,"Assistant "+a+" active="+current);
 if(p.isEmpty()||p.equals(current)){
 
 if(session(c))return true;
 }
 if(a.equals("gemini")&&!Config.b(c,"gemini_fallback",false))return false;
 Intent i=new Intent(Intent.ACTION_ASSIST);if(!p.isEmpty())i.setPackage(p);
 return launch(c,i);
 }
 static boolean session(Context c){
 try{
 org.lsposed.hiddenapibypass.HiddenApiBypass.addHiddenApiExemptions("Landroid/os/ServiceManager;","Lcom/android/internal/app/IVoiceInteractionManagerService");
 Class<?> api=Class.forName("com.android.internal.app.IVoiceInteractionManagerService"),sm=Class.forName("android.os.ServiceManager");
 android.os.IBinder binder=(android.os.IBinder)sm.getMethod("getService",String.class).invoke(null,"voiceinteraction");if(binder==null)return false;
 Object service=Class.forName(api.getName()+"$Stub").getMethod("asInterface",android.os.IBinder.class).invoke(null,binder);
 android.os.Bundle args=new android.os.Bundle();args.putLong("invocation_time_ms",android.os.SystemClock.elapsedRealtime());
 int flags=android.service.voice.VoiceInteractionSession.SHOW_WITH_ASSIST|android.service.voice.VoiceInteractionSession.SHOW_WITH_SCREENSHOT;
 int mode=Config.n(c,"gemini_method",0);args.putInt("invocation_type",1);if(mode==1)return request(c,api,service,args,0);if(mode==2)return request(c,api,service,args,flags|4);return request(c,api,service,args,flags);
 }catch(Throwable e){Config.log(c,"Assistant session: "+e);return false;}
 }
 static boolean request(Context c,Class<?> api,Object service,android.os.Bundle args,int flags){
  for(int count:new int[]{4,3})try{
   Object result=count==4?org.lsposed.hiddenapibypass.HiddenApiBypass.invoke(api,service,"showSessionFromSession",null,args,flags,"hyperOS_home"):org.lsposed.hiddenapibypass.HiddenApiBypass.invoke(api,service,"showSessionFromSession",null,args,flags);
   Config.log(c,"Circle session "+count+" args flags="+flags+": "+result);
   if(Boolean.TRUE.equals(result))return true;
  }catch(Throwable e){Throwable cause=e.getCause();Config.log(c,"Circle session "+count+": "+(cause==null?e:cause));}
  return false;
 }
 static boolean circle(Context c){
  try{
   org.lsposed.hiddenapibypass.HiddenApiBypass.addHiddenApiExemptions("Landroid/os/ServiceManager;","Lcom/android/internal/app/IVoiceInteractionManagerService");
   Class<?> api=Class.forName("com.android.internal.app.IVoiceInteractionManagerService");
   Class<?> sm=Class.forName("android.os.ServiceManager");
   android.os.IBinder binder=(android.os.IBinder)sm.getMethod("getService",String.class).invoke(null,"voiceinteraction");
   if(binder==null){Config.log(c,"No voice interaction service");return false;}
   Object service=Class.forName(api.getName()+"$Stub").getMethod("asInterface",android.os.IBinder.class).invoke(null,binder);
   android.os.Bundle args=new android.os.Bundle();
   args.putLong("invocation_time_ms",android.os.SystemClock.elapsedRealtime());
   args.putInt("omni.entry_point",1);
   if(request(c,api,service,args,7)||request(c,api,service,args,8)||request(c,api,service,args,0))return true;
   args.putInt("invocation_type",7);
   args.putString("invocation_source","POWER_LONG_PRESS");
   args.putBoolean("request_assist_structure",true);
   args.putBoolean("request_assist_screenshot",true);
   return request(c,api,service,args,7);
  }catch(Throwable e){Config.log(c,"Circle API unavailable: "+e);return false;}
 }
}
