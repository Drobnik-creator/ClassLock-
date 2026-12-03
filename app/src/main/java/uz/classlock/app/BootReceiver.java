package uz.classlock.app;
import android.content.*;
public final class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i){
        // Fail open after reboot or clock change; never silently re-lock.
        if(Session.recorded(c))Session.finish(c,"Сеанс завершён после перезапуска/изменения времени");
        ScheduleReceiver.plan(c);ScheduleReceiver.notifyLesson(c);
    }
}
