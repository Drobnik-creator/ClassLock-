package uz.classlock.app;
import android.app.*; import android.content.*; import android.os.*; import java.time.*;

public final class ScheduleReceiver extends BroadcastReceiver {
    static final String CHANNEL="lessons";
    static void channel(Context c){c.getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel(CHANNEL,"Расписание",NotificationManager.IMPORTANCE_HIGH));}
    static void plan(Context c){
        AlarmManager am=c.getSystemService(AlarmManager.class);PendingIntent pi=PendingIntent.getBroadcast(c,1,new Intent(c,ScheduleReceiver.class).setAction("lesson"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);am.cancel(pi);
        ZonedDateTime now=ZonedDateTime.now();long next=Long.MAX_VALUE;
        try(Store db=new Store(c)){Store.Student s=db.student(Session.selected(c));if(s==null)return;for(Lesson l:db.lessons(s.group))next=Math.min(next,l.nextStart(now));}
        if(next!=Long.MAX_VALUE){if(Session.exact(c)){try{am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,pi);return;}catch(SecurityException ignored){}}am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next,pi);}
    }
    static void notifyLesson(Context c){
        ZonedDateTime now=ZonedDateTime.now();Lesson active=null;try(Store db=new Store(c)){Store.Student s=db.student(Session.selected(c));if(s!=null)for(Lesson l:db.lessons(s.group))if(l.active(now)){active=l;break;}}
        if(active==null || Session.running(c))return;
        channel(c);PendingIntent pi=PendingIntent.getActivity(c,3,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(c,CHANNEL).setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("Начался урок: "+active.title).setContentText("Откройте ClassLock, чтобы начать сеанс").setContentIntent(pi).setAutoCancel(true).build();
        try{c.getSystemService(NotificationManager.class).notify(1,n);}catch(SecurityException ignored){}
    }
    @Override public void onReceive(Context c,Intent i){if("end".equals(i.getAction())){if(Session.recorded(c))Session.finish(c,"Время истекло");}else{notifyLesson(c);plan(c);}}
}
