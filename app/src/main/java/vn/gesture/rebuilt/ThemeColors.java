package vn.gesture.rebuilt;
import android.content.Context;import android.graphics.*;import android.content.res.Configuration;
final class ThemeColors {
 static final String[] NAMES={"Mặc định","Trắng khói","Bạc","Mint","Sky","Lavender","Hồng","Cam","Vàng","Kẹo ngọt","Kỳ lân","Lá phong","Sushi","Tên lửa","Kẹo mút","Đại dương","Cực quang","Hoàng hôn"};
 static final int[] START={0xffd9d9d9,0xfff5f5f5,0xffbdbdbd,0xff69e5c4,0xff79c9ff,0xffb2a1ff,0xffff85b2,0xffff995c,0xffffd363,0xffffa8ca,0xffea64dc,0xffd64c7f,0xffff8079,0xffffcb45,0xffff758d,0xff4de1ec,0xff76f3a7,0xffff9e65};
 static final int[] END={0xffd9d9d9,0xfff5f5f5,0xffbdbdbd,0xff69e5c4,0xff79c9ff,0xffb2a1ff,0xffff85b2,0xffff995c,0xffffd363,0xff36d9ed,0xff9665ed,0xfff0ba42,0xffffc080,0xffa275e8,0xff8c86f0,0xff7c9cff,0xff729fff,0xffee78bc};
 static void draw(Context c,Canvas canvas,Paint p,float x,float y,float w,float h,int alpha){
 int start=Config.n(c,"color",0xffd9d9d9),end=Config.n(c,"theme_end",start);String custom=Config.s(c,"gradient_custom","");
 if(Config.b(c,"adaptive_color",false)){boolean dark=(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;start=end=dark?0xffd9d9d9:0xff353535;}
 String mode=Config.s(c,"clarity","soft");int opacity=Math.max(0,Math.min(255,alpha*255/100));
 p.setShader(null);p.setStyle(Paint.Style.FILL);float radius=h/2f;
 if(!mode.equals("soft")){p.setColor(0xff171717);p.setAlpha(opacity);canvas.drawRoundRect(x,y,x+w,y+h,radius,radius,p);}
 float inset=mode.equals("sharp")?Math.min(h/4f,1.5f):mode.equals("balanced")?Math.min(h/5f,0.8f):0;
 p.setColor(start);if(w>0&&!Config.b(c,"adaptive_color",false)&&!custom.isEmpty()){try{String[] parts=custom.split(",");int[] cs=new int[parts.length];for(int i=0;i<cs.length;i++)cs[i]=Color.parseColor(parts[i].trim());if(cs.length>=2&&cs.length<=5)p.setShader(new LinearGradient(x,y,x+w,y,cs,null,Shader.TileMode.CLAMP));}catch(RuntimeException ignored){}}else if(start!=end&&w>0)p.setShader(new LinearGradient(x,y,x+w,y,start,end,Shader.TileMode.CLAMP));p.setAlpha(opacity);
 canvas.drawRoundRect(x+inset,y+inset,x+w-inset,y+h-inset,Math.max(0,radius-inset),Math.max(0,radius-inset),p);p.setShader(null);
 }
 static void animate(Canvas c,Paint p,float x,float y,float w,float h,long elapsed,String action,int strength){if(w<=0||strength<=0)return;float f=1-elapsed/500f;int[] colors=action.equals("gemini")?new int[]{0xff4285f4,0xffa78bfa,0xffec70bb}:new int[]{0xff4285f4,0xff34a853,0xfffbbc05};p.setShader(new LinearGradient(x,y,x+w,y,colors,null,Shader.TileMode.CLAMP));p.setAlpha(Math.max(0,Math.min(255,(int)(255*f*strength/100f))));c.drawRoundRect(x,y,x+w,y+h,h/2,h/2,p);p.setShader(null);}
}