package uz.classlock.app;
import android.app.*; import android.app.admin.*; import android.content.*; import android.content.pm.*; import android.net.Uri; import android.os.*; import java.util.*;

final class Session {
    static SharedPreferences p(Context c){return c.getSharedPreferences("session",Context.MODE_PRIVATE);}
    static DevicePolicyManager dpm(Context c){return c.getSystemService(DevicePolicyManager.class);}
    static ComponentName admin(Context c){return new ComponentName(c,SchoolAdmin.class);}
    static boolean owner(Context c){return dpm(c).isDeviceOwnerApp(c.getPackageName());}
    static long selected(Context c){return p(c).getLong("student",1);}
    static long remaining(Context c){return Math.max(0,Math.min(p(c).getLong("until",0)-System.currentTimeMillis(),p(c).getLong("elapsedUntil",0)-SystemClock.elapsedRealtime()));}
    static boolean running(Context c){return remaining(c)>0;}
    static boolean recorded(Context c){return p(c).getLong("until",0)>0;}
    static boolean managed(Context c){return p(c).getBoolean("managed",false);}
    static Intent[] allowed(){return new Intent[]{new Intent(Intent.ACTION_DIAL,Uri.parse("tel:")),new Intent(Intent.ACTION_SENDTO,Uri.parse("smsto:")),new Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS)};}
    static String[] packages(Context c){Set<String>s=new LinkedHashSet<>();s.add(c.getPackageName());for(Intent i:allowed()){ResolveInfo r=c.getPackageManager().resolveActivity(i,PackageManager.MATCH_DEFAULT_ONLY);if(r==null || r.activityInfo==null || r.activityInfo.packageName.equals("android"))throw new IllegalStateException("Назначьте системные приложения телефона, SMS и часов по умолчанию");s.add(r.activityInfo.packageName);}return s.toArray(new String[0]);}
    static PendingIntent endIntent(Context c){return PendingIntent.getBroadcast(c,2,new Intent(c,ScheduleReceiver.class).setAction("end"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    static boolean exact(Context c){return Build.VERSION.SDK_INT<31 || c.getSystemService(AlarmManager.class).canScheduleExactAlarms();}
    static void begin(Activity a,long duration,String title,boolean real){
        if(duration<=0 || duration>180*60000L)throw new IllegalArgumentException("От 1 до 180 минут");
        if(recorded(a))throw new IllegalStateException("Сначала завершите предыдущий сеанс");
        if(real && (!owner(a)||!exact(a)))throw new IllegalStateException("Нужны Device Owner и разрешение точных будильников");
        String[] allow=real?packages(a):new String[0];
        if(real && dpm(a).getLockTaskPackages(admin(a)).length!=0)throw new IllegalStateException("Используйте отдельное тестовое устройство без активной политики Lock Task");
        long until=System.currentTimeMillis()+duration, elapsed=SystemClock.elapsedRealtime()+duration;
        if(!p(a).edit().putLong("until",until).putLong("elapsedUntil",elapsed).putBoolean("managed",real).putBoolean("focus_test",false).putString("title",title).commit())throw new IllegalStateException("Не удалось сохранить сеанс");
        try {
            AlarmManager am=a.getSystemService(AlarmManager.class);
            if(exact(a))am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,elapsed,endIntent(a));else am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,elapsed,endIntent(a));
            if(real){dpm(a).setLockTaskPackages(admin(a),allow);a.startLockTask();}
            try(Store db=new Store(a)){db.log(selected(a),(real?"Системный":"Демо")+" старт: "+title);}
        } catch(RuntimeException e){finish(a,"Отмена запуска");throw e;}
    }
    static void finish(Context c,String why){
        boolean had=recorded(c);
        if(managed(c)&&owner(c)){
            if(c instanceof Activity){try{((Activity)c).stopLockTask();}catch(RuntimeException ignored){}}
            // Removing the allowlist ends managed lock task even when another permitted app is visible.
            dpm(c).setLockTaskPackages(admin(c),new String[0]);
        }
        c.getSystemService(AlarmManager.class).cancel(endIntent(c));
        p(c).edit().remove("until").remove("elapsedUntil").remove("managed").remove("focus_test").remove("title").commit();
        if(had)try(Store db=new Store(c)){db.log(selected(c),why);}
    }
}
