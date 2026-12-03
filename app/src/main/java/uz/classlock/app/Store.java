package uz.classlock.app;
import android.content.*; import android.database.*; import android.database.sqlite.*; import java.util.*;

final class Store extends SQLiteOpenHelper implements AutoCloseable {
    static final class Student { final long id; final String name, group; Student(long i,String n,String g){id=i;name=n;group=g;} }
    Store(Context c){super(c,"classlock.db",null,1);}
    @Override public void onCreate(SQLiteDatabase db){
        db.execSQL("CREATE TABLE students(id INTEGER PRIMARY KEY, name TEXT NOT NULL, cohort TEXT NOT NULL)");
        db.execSQL("CREATE TABLE lessons(id INTEGER PRIMARY KEY, cohort TEXT NOT NULL, title TEXT NOT NULL, weekday INTEGER NOT NULL, start_min INTEGER NOT NULL, end_min INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE events(id INTEGER PRIMARY KEY, at INTEGER NOT NULL, student_id INTEGER, message TEXT NOT NULL)");
        db.execSQL("INSERT INTO students(name,cohort) VALUES ('Демо: ученик 1','10-А'),('Демо: ученик 2','10-А'),('Демо: ученик 3','11-Б')");
        db.execSQL("INSERT INTO lessons(cohort,title,weekday,start_min,end_min) VALUES ('10-А','Информатика',1,540,580),('10-А','Математика',3,600,640),('11-Б','Информатика',4,540,580)");
    }
    @Override public void onUpgrade(SQLiteDatabase d,int a,int b){throw new IllegalStateException("Migration required");}
    List<Student> students(){List<Student> a=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id,name,cohort FROM students ORDER BY id",null)){while(c.moveToNext())a.add(new Student(c.getLong(0),c.getString(1),c.getString(2)));}return a;}
    Student student(long id){for(Student s:students())if(s.id==id)return s;return null;}
    long addStudent(String name,String group){ContentValues v=new ContentValues();v.put("name",name);v.put("cohort",group);return getWritableDatabase().insertOrThrow("students",null,v);}
    void deleteStudent(long id){getWritableDatabase().delete("students","id=?",new String[]{""+id});}
    List<Lesson> lessons(){List<Lesson> a=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id,cohort,title,weekday,start_min,end_min FROM lessons ORDER BY weekday,start_min",null)){while(c.moveToNext())a.add(new Lesson(c.getLong(0),c.getString(1),c.getString(2),c.getInt(3),c.getInt(4),c.getInt(5)));}return a;}
    List<Lesson> lessons(String group){List<Lesson>a=new ArrayList<>();for(Lesson l:lessons())if(l.group.equalsIgnoreCase(group))a.add(l);return a;}
    void addLesson(Lesson l){for(Lesson x:lessons())if(l.overlaps(x))throw new IllegalArgumentException("Уроки пересекаются");ContentValues v=new ContentValues();v.put("cohort",l.group);v.put("title",l.title);v.put("weekday",l.day);v.put("start_min",l.start);v.put("end_min",l.end);getWritableDatabase().insertOrThrow("lessons",null,v);}
    void deleteLesson(long id){getWritableDatabase().delete("lessons","id=?",new String[]{""+id});}
    void log(long student,String msg){ContentValues v=new ContentValues();v.put("at",System.currentTimeMillis());v.put("student_id",student);v.put("message",msg);getWritableDatabase().insert("events",null,v);}
    List<String> events(){List<String>a=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT at,student_id,message FROM events ORDER BY id DESC LIMIT 30",null)){while(c.moveToNext())a.add(new java.text.SimpleDateFormat("dd.MM HH:mm",Locale.ROOT).format(new Date(c.getLong(0)))+" · #"+c.getLong(1)+" · "+c.getString(2));}return a;}
}
