package uz.classlock.app;
import java.time.*;
import java.util.*;

public final class Lesson {
    public final long id; public final String group, title; public final int day, start, end;
    public Lesson(long id, String group, String title, int day, int start, int end) {
        if(day<1 || day>7 || start<0 || end>1440 || start>=end || end-start>180)
            throw new IllegalArgumentException("Урок: от 1 до 180 минут в пределах одного дня");
        this.id=id; this.group=group; this.title=title; this.day=day; this.start=start; this.end=end;
    }
    public static int parse(String s) {
        if (!s.matches("(?:[01]\\d|2[0-3]):[0-5]\\d")) throw new IllegalArgumentException("Время в формате ЧЧ:ММ");
        return Integer.parseInt(s.substring(0,2))*60+Integer.parseInt(s.substring(3));
    }
    public static String time(int m) { return String.format(Locale.ROOT,"%02d:%02d",m/60,m%60); }
    public boolean overlaps(Lesson x) { return group.equalsIgnoreCase(x.group) && day==x.day && start<x.end && x.start<end; }
    public boolean active(ZonedDateTime t) {
        int m=t.getHour()*60+t.getMinute(); return t.getDayOfWeek().getValue()==day && m>=start && m<end;
    }
    public long boundary(LocalDate date, ZoneId zone, int minute) {
        return date.atStartOfDay().plusMinutes(minute).atZone(zone).toInstant().toEpochMilli();
    }
    public long nextStart(ZonedDateTime now) {
        int delta=(day-now.getDayOfWeek().getValue()+7)%7;
        long at=boundary(now.toLocalDate().plusDays(delta),now.getZone(),start);
        return at>now.toInstant().toEpochMilli()?at:boundary(now.toLocalDate().plusDays(delta+7),now.getZone(),start);
    }
}
