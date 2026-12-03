package uz.classlock.app;
import java.time.*;
public class LessonTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    static void bad(Runnable r){try{r.run();throw new AssertionError("validation missed");}catch(IllegalArgumentException expected){}}
    public static void main(String[] args){
        ZoneId z=ZoneId.of("Asia/Tashkent"); Lesson l=new Lesson(1,"10-A","Python",4,540,580);
        ZonedDateTime t=ZonedDateTime.of(2026,12,3,9,0,0,0,z);
        check(l.active(t));check(!l.active(t.minusMinutes(1)));check(l.active(t.plusMinutes(39)));check(!l.active(t.plusMinutes(40)));check(!l.active(t.plusDays(1)));
        check(l.nextStart(t.minusMinutes(1))==t.toInstant().toEpochMilli());check(l.nextStart(t)==t.plusWeeks(1).toInstant().toEpochMilli());
        check(l.overlaps(new Lesson(2,"10-a","Math",4,560,600)));check(!l.overlaps(new Lesson(2,"10-A","Math",4,580,620)));check(!l.overlaps(new Lesson(2,"11-A","Math",4,560,600)));
        check(Lesson.parse("09:40")==580);bad(()->Lesson.parse("25:00"));bad(()->Lesson.parse("9:00"));bad(()->new Lesson(2,"A","B",4,580,540));bad(()->new Lesson(2,"A","B",4,1,400));
        System.out.println("PASS: 15 checks (time boundaries, weekly recurrence, overlaps, validation)");
    }
}
