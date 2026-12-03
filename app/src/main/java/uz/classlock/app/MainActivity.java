package uz.classlock.app;

import android.Manifest; import android.app.*; import android.content.*; import android.content.pm.*; import android.graphics.Color; import android.graphics.Typeface; import android.graphics.drawable.GradientDrawable; import android.net.Uri; import android.os.*; import android.provider.Settings; import android.view.*; import android.widget.*; import java.time.*; import java.util.*;

public final class MainActivity extends Activity {
    private final int BG=0xfff0f5f4, INK=0xff142d2b, GREEN=0xff00695c, MUTED=0xff526865, RED=0xffa62b30;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Store db; private LinearLayout root,body; private TextView status,clock; private String tab="home"; private boolean previous; private String lastMinute="";
    private static final String[] DAYS={"Пн","Вт","Ср","Чт","Пт","Сб","Вс"};
    private final Runnable ticker=new Runnable(){public void run(){
        if(Session.recorded(MainActivity.this)&&!Session.running(MainActivity.this))Session.finish(MainActivity.this,"Время истекло");
        boolean active=Session.running(MainActivity.this);
        String minute=ZonedDateTime.now().toLocalDateTime().withSecond(0).withNano(0).toString();
        if(active!=previous){previous=active;render();}else if("home".equals(tab)){if(!active&&!minute.equals(lastMinute)){lastMinute=minute;render();}else updateClock();}
        handler.postDelayed(this,1000);
    }};
    @Override public void onCreate(Bundle b){super.onCreate(b);db=new Store(this);ScheduleReceiver.channel(this);if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);}
    @Override public void onResume(){super.onResume();if(Session.recorded(this)&&!Session.running(this))Session.finish(this,"Время истекло");previous=Session.running(this);lastMinute=ZonedDateTime.now().toLocalDateTime().withSecond(0).withNano(0).toString();render();ScheduleReceiver.plan(this);handler.removeCallbacks(ticker);handler.post(ticker);}
    @Override public void onPause(){handler.removeCallbacks(ticker);super.onPause();}
    @Override public void onDestroy(){handler.removeCallbacks(ticker);db.close();super.onDestroy();}
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private void add(LinearLayout parent,View v,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(top);parent.addView(v,p);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout card(){LinearLayout l=column();l.setBackground(bg(Color.WHITE,16));l.setPadding(dp(16),dp(14),dp(16),dp(14));add(body,l,12);return l;}
    private void line(LinearLayout parent,String s){add(parent,text(s,15,MUTED,false),7);}
    private void button(LinearLayout parent,String label,int color,Runnable action){Button b=new Button(this);b.setAllCaps(false);b.setText(label);b.setTextColor(Color.WHITE);b.setTextSize(15);b.setBackground(bg(color,10));b.setMinHeight(dp(48));b.setPadding(dp(10),dp(8),dp(10),dp(8));b.setOnClickListener(v->{try{action.run();}catch(RuntimeException e){message(e.getMessage()==null?e.toString():e.getMessage());}});add(parent,b,9);}
    private void message(String s){new AlertDialog.Builder(this).setMessage(s).setPositiveButton("OK",null).show();}
    private void render(){
        if(Session.running(this))tab="home";
        root=column();root.setPadding(dp(18),dp(12),dp(18),dp(8));root.setBackgroundColor(BG);setContentView(root);
        add(root,text("CLASSLOCK",13,GREEN,true),0);add(root,text("Учебный режим",29,INK,true),3);
        add(root,text(Session.owner(this)?"Управляемое тестовое устройство":"Личное устройство · учебный режим",13,MUTED,false),2);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));body=column();body.setPadding(0,0,0,dp(14));scroll.addView(body);
        switch(tab){case "students":students();break;case "schedule":schedule();break;case "events":events();break;default:home();}
        if(!Session.running(this)){
            LinearLayout nav=new LinearLayout(this);nav.setOrientation(LinearLayout.HORIZONTAL);
            String[] names={"Главная","Ученики","Уроки","Журнал"},keys={"home","students","schedule","events"};
            for(int i=0;i<keys.length;i++){String key=keys[i];Button b=new Button(this);b.setAllCaps(false);b.setText(names[i]);b.setTextSize(11);b.setPadding(0,0,0,0);b.setTextColor(tab.equals(key)?Color.WHITE:GREEN);b.setBackground(bg(tab.equals(key)?GREEN:BG,8));b.setOnClickListener(v->{tab=key;render();});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(47),1);lp.setMargins(dp(2),0,dp(2),0);nav.addView(b,lp);}add(root,nav,5);
        }
    }
    private void home(){
        Store.Student s=db.student(Session.selected(this));LinearLayout c=card();
        add(c,text(s==null?"Ученик не выбран":s.name+" · "+s.group,17,INK,true),0);
        status=text("",21,GREEN,true);add(c,status,10);clock=text("",38,INK,true);add(c,clock,4);updateClock();
        if(Session.running(this)){
            line(c,Session.p(this).getString("title","Занятие"));line(c,Session.managed(this)?"Действует системный Lock Task. Доступны разрешённые приложения.":(Session.p(this).getBoolean("focus_test",false)?"Добровольный тест: Telegram, YouTube, Instagram и TikTok ограничиваются до конца таймера, пока служба включена.":"Демонстрация: другие приложения Android не ограничены."));
            LinearLayout a=card();add(a,text("Разрешённые приложения",18,INK,true),0);
            String[] labels={"Телефон","SMS","Часы"};for(int i=0;i<3;i++){final int index=i;button(a,labels[i],GREEN,()->openAllowed(index));}
            LinearLayout b=card();button(b,"Завершить сеанс / экстренный выход",RED,()->{Session.finish(this,"Завершено вручную");previous=false;render();});line(b,"При необходимости завершите сеанс и пользуйтесь телефоном без ограничений.");return;
        }
        if(s!=null){Lesson active=null;ZonedDateTime now=ZonedDateTime.now();long next=Long.MAX_VALUE;Lesson upcoming=null;for(Lesson l:db.lessons(s.group)){if(l.active(now))active=l;long at=l.nextStart(now);if(at<next){next=at;upcoming=l;}}
            LinearLayout lcard=card();add(lcard,text("Расписание сегодня",18,INK,true),0);
            if(active!=null){Lesson lesson=active;line(lcard,"Сейчас: "+lesson.title+" до "+Lesson.time(lesson.end));button(lcard,"Начать текущий урок",GREEN,()->{long ms=lesson.boundary(ZonedDateTime.now().toLocalDate(),ZoneId.systemDefault(),lesson.end)-System.currentTimeMillis();startChoice(ms,lesson.title);});}else line(lcard,"Сейчас уроков нет");
            if(upcoming!=null)line(lcard,"Следующий: "+DAYS[upcoming.day-1]+" "+Lesson.time(upcoming.start)+" · "+upcoming.title);
            LinearLayout t=card();add(t,text("Тестирование",18,INK,true),0);line(t,"Укажите длительность вручную. Для показа можно поставить 1 минуту.");button(t,"Начать тест",GREEN,()->testDialog());
        }
        LinearLayout setup=card();add(setup,text("Настройки устройства",18,INK,true),0);line(setup,"Точное расписание: "+(Session.exact(this)?"разрешено":"не разрешено (возможна задержка)"));
        if(!Session.exact(this)&&Build.VERSION.SDK_INT>=31)button(setup,"Разрешить точные напоминания",GREEN,()->startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getPackageName()))));
        line(setup,"Служба учебного режима: "+(focusEnabled()?"включена":"выключена"));
        button(setup,"Настройки учебного режима",GREEN,()->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        line(setup,"Добровольный тест на 60 секунд ограничивает Telegram, YouTube, Instagram и TikTok. Настройки, связь и экстренный выход остаются доступны.");
        button(setup,"Тест ограничения на 1 минуту",GREEN,()->startFocusTest());
        line(setup,"Полная системная блокировка доступна только на специально подготовленном школьном тестовом устройстве.");
    }
    private void updateClock(){if(status==null||clock==null)return;if(Session.running(this)){status.setText(Session.managed(this)?"Ограничение активно":(Session.p(this).getBoolean("focus_test",false)?"Тест ограничения активен":"Демо-сеанс активен"));long sec=(Session.remaining(this)+999)/1000;clock.setText(String.format(Locale.ROOT,"%02d:%02d",sec/60,sec%60));}else{status.setText("Свободный режим");clock.setText(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));}}
    private void openAllowed(int index){Intent i=Session.allowed()[index];ResolveInfo r=getPackageManager().resolveActivity(i,PackageManager.MATCH_DEFAULT_ONLY);if(r==null||r.activityInfo==null||r.activityInfo.packageName.equals("android")){message("Нет выбранного приложения. Установите или назначьте его по умолчанию.");return;}i.setPackage(r.activityInfo.packageName);if(Session.managed(this)&&!Session.dpm(this).isLockTaskPermitted(r.activityInfo.packageName)){message("Приложение не разрешено текущей политикой. Завершите сеанс для доступа.");return;}try{startActivity(i);}catch(RuntimeException e){message("Не удалось открыть приложение. При необходимости завершите сеанс.");}}
    private boolean focusEnabled(){
        android.view.accessibility.AccessibilityManager manager = getSystemService(android.view.accessibility.AccessibilityManager.class);
        if(manager == null) return false;
        for(android.accessibilityservice.AccessibilityServiceInfo info : manager.getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK)){
            ResolveInfo resolved = info.getResolveInfo();
            if(resolved != null && resolved.serviceInfo != null && getPackageName().equals(resolved.serviceInfo.packageName) && FocusService.class.getName().equals(resolved.serviceInfo.name)) return true;
        }
        return false;
    }
    private void startFocusTest(){
        if(!focusEnabled()){
            message("Сначала включите ClassLock в настройках специальных возможностей. Затем вернитесь в приложение.");
            return;
        }
        new AlertDialog.Builder(this).setTitle("Добровольный тест на 60 секунд")
            .setMessage("ClassLock будет возвращать вас на главный экран при открытии Telegram, YouTube, Instagram или TikTok. Можно завершить сеанс в ClassLock или отключить службу в настройках Android в любой момент.")
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Начать",(d,w)->{
                try{
                    if(!focusEnabled()) {message("Служба выключена");return;}
                    Session.begin(this,60000L,"Тест ограничения приложений",false);
                    if(!Session.p(this).edit().putBoolean("focus_test",true).commit()){
                        Session.finish(this,"Ошибка запуска теста");
                        message("Не удалось сохранить режим теста");
                        return;
                    }
                    previous=true;render();
                }catch(RuntimeException ex){message(ex.getMessage()==null?ex.toString():ex.getMessage());}
            }).show();
    }
    private void testDialog(){EditText e=new EditText(this);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);e.setText("1");new AlertDialog.Builder(this).setTitle("Длительность теста, минут (1–180)").setView(e).setNegativeButton("Отмена",null).setPositiveButton("Далее",(d,w)->{try{int m=Integer.parseInt(e.getText().toString());if(m<1||m>180)throw new IllegalArgumentException("Введите от 1 до 180 минут");startChoice(m*60000L,"Тестирование");}catch(RuntimeException ex){message(ex.getMessage());}}).show();}
    private void startChoice(long ms,String title){if(ms<=0){message("Урок уже завершён");return;}AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("Запуск: "+title).setMessage("Демо показывает интерфейс без системных ограничений. Управляемый режим разрешён только на выделенном школьном устройстве; завершить сеанс можно в любой момент.").setNegativeButton("Отмена",null).setNeutralButton("Демо",(d,w)->begin(ms,title,false));if(Session.owner(this))b.setPositiveButton("Lock Task",(d,w)->begin(ms,title,true));b.show();}
    private void begin(long ms,String title,boolean real){try{Session.begin(this,ms,title,real);previous=true;render();if(real)handler.postDelayed(()->{if(Session.managed(this)&&getSystemService(ActivityManager.class).getLockTaskModeState()!=ActivityManager.LOCK_TASK_MODE_LOCKED){Session.finish(this,"Lock Task не активирован");previous=false;render();message("Не удалось активировать системный Lock Task");}},700);}catch(RuntimeException e){message(e.getMessage()==null?e.toString():e.getMessage());}}
    private EditText field(LinearLayout l,String hint,String value){EditText e=new EditText(this);e.setHint(hint);e.setText(value);e.setSingleLine(true);add(l,e,4);return e;}
    private LinearLayout dialogBody(){LinearLayout l=column();l.setPadding(dp(20),dp(8),dp(20),dp(8));return l;}
    private String required(EditText e){String s=e.getText().toString().trim();if(s.isEmpty()||s.length()>80)throw new IllegalArgumentException("Заполните поля (до 80 символов)");return s;}
    private void students(){LinearLayout c=card();add(c,text("База учеников",21,INK,true),0);line(c,"Выберите локальный профиль для расписания. Это не аутентификация и не удалённая панель учителя.");button(c,"Добавить ученика",GREEN,()->studentDialog());for(Store.Student s:db.students()){LinearLayout a=card();add(a,text(s.name,17,INK,true),0);line(a,"#"+s.id+" · "+s.group+(s.id==Session.selected(this)?" · выбран":""));if(s.id!=Session.selected(this))button(a,"Выбрать",GREEN,()->{Session.p(this).edit().putLong("student",s.id).apply();ScheduleReceiver.plan(this);render();});button(a,"Удалить запись",RED,()->confirm("Удалить ученика?",()->{db.deleteStudent(s.id);if(Session.selected(this)==s.id){List<Store.Student> list=db.students();Session.p(this).edit().putLong("student",list.isEmpty()?-1:list.get(0).id).apply();}ScheduleReceiver.plan(this);render();}));}}
    private void studentDialog(){LinearLayout l=dialogBody();EditText name=field(l,"Имя или псевдоним",""),group=field(l,"Класс (например, 10-А)","");new AlertDialog.Builder(this).setTitle("Новый ученик").setView(l).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,w)->{try{long id=db.addStudent(required(name),required(group));Session.p(this).edit().putLong("student",id).apply();ScheduleReceiver.plan(this);render();}catch(RuntimeException e){message(e.getMessage());}}).show();}
    private void schedule(){LinearLayout c=card();add(c,text("Недельное расписание",21,INK,true),0);line(c,"Начало урока вызывает локальное уведомление; системный сеанс запускается после подтверждения.");button(c,"Добавить урок",GREEN,()->lessonDialog());for(Lesson l:db.lessons()){LinearLayout a=card();add(a,text(DAYS[l.day-1]+" · "+Lesson.time(l.start)+"–"+Lesson.time(l.end),16,GREEN,true),0);add(a,text(l.title+" · "+l.group,17,INK,true),5);button(a,"Удалить урок",RED,()->confirm("Удалить урок?",()->{db.deleteLesson(l.id);ScheduleReceiver.plan(this);render();}));}}
    private void lessonDialog(){LinearLayout l=dialogBody();Store.Student s=db.student(Session.selected(this));EditText group=field(l,"Класс",s==null?"":s.group),title=field(l,"Предмет",""),from=field(l,"Начало ЧЧ:ММ","09:00"),to=field(l,"Конец ЧЧ:ММ","09:40");Spinner day=new Spinner(this);ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,DAYS);day.setAdapter(a);day.setSelection(ZonedDateTime.now().getDayOfWeek().getValue()-1);add(l,day,6);new AlertDialog.Builder(this).setTitle("Новый урок").setView(l).setNegativeButton("Отмена",null).setPositiveButton("Сохранить",(d,w)->{try{db.addLesson(new Lesson(0,required(group),required(title),day.getSelectedItemPosition()+1,Lesson.parse(required(from)),Lesson.parse(required(to))));ScheduleReceiver.plan(this);render();}catch(RuntimeException e){message(e.getMessage());}}).show();}
    private void events(){LinearLayout c=card();add(c,text("Журнал сеансов",21,INK,true),0);line(c,"Последние 30 событий на этом устройстве. Содержание звонков и SMS не собирается.");List<String> a=db.events();if(a.isEmpty())line(c,"Событий пока нет");for(String e:a)line(c,e);}
    private void confirm(String s,Runnable r){new AlertDialog.Builder(this).setMessage(s).setNegativeButton("Отмена",null).setPositiveButton("Удалить",(d,w)->r.run()).show();}
    @Override public void onBackPressed(){if(Session.running(this)){new AlertDialog.Builder(this).setMessage("Завершить текущий сеанс?").setNegativeButton("Продолжить",null).setPositiveButton("Завершить",(d,w)->{Session.finish(this,"Завершено вручную");previous=false;render();}).show();}else if(!tab.equals("home")){tab="home";render();}else super.onBackPressed();}
}
