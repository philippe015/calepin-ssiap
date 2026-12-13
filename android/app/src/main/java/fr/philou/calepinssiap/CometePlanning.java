package fr.philou.calepinssiap;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Conservative parsing of Comète-style lists. Nothing is saved by this class. */
final class CometePlanning {
    static final String PAGE_BREAK="--- Page suivante ---";
    private static final String DAYS="LU|MA|ME|JE|VE|SA|DI|LUN(?:DI)?|MAR(?:DI)?|MER(?:CREDI)?|JEU(?:DI)?|VEN(?:DREDI)?|SAM(?:EDI)?|DIM(?:ANCHE)?";
    private static final String DAY="(?:(?<weekday>"+DAYS+")\\.?\\s+)?";
    private static final Pattern ISO=Pattern.compile("^"+DAY+"(?<year>20\\d{2}|19\\d{2}|2100)-(?<month>\\d{2})-(?<day>\\d{2})(?![\\w/:])\\s*",Pattern.CASE_INSENSITIVE);
    private static final Pattern NUMERIC=Pattern.compile("^"+DAY+"(?<day>\\d{1,2})[/.](?<month>\\d{1,2})(?:[/.](?<year>\\d{4}|\\d{2}))?(?![\\w/.:])\\s*",Pattern.CASE_INSENSITIVE);
    private static final Pattern SHORT=Pattern.compile("^(?<weekday>"+DAYS+")\\.?\\s+(?<day>\\d{1,2})(?![\\w/.:])\\s*",Pattern.CASE_INSENSITIVE);
    private static final String TIME="([01]?[0-9]|2[0-3]) *[:hH] *([0-5][0-9])";
    private static final Pattern HOURS=Pattern.compile(TIME+" *(?:-|–|—|à|À|[aA][uU]) *"+TIME);
    private static final Pattern CLOCK=Pattern.compile(TIME);
    private static final Pattern OFF=Pattern.compile("(?i)^(?:[|:;,·\\-–—]\\s*)?(?:(?:jour de )?cong[ée]s?(?: pay[ée]s?)?(?:\\s*\\(CP\\))?|CP|Repos)$");
    private static final Pattern SITE=Pattern.compile("(?i)^site\\s*:\\s*(.{1,120})$");
    private static final Pattern ROW_START=Pattern.compile("(?i)^(?:(?:"+DAYS+")\\.?\\s+\\d{1,2}|\\d{1,4}[/.-]\\d{1,2})");
    private static final String[] WEEK={"LU","MA","ME","JE","VE","SA","DI"};

    static final class Entry {
        final LocalDate day;
        final String kind,start,end,site;
        final int pause;
        Entry(LocalDate day,String kind,String start,String end,String site,int pause){
            this.day=day;this.kind=kind;this.start=start;this.end=end;this.site=site;this.pause=pause;
        }
    }
    static final class Parsed {
        final ArrayList<Entry> entries=new ArrayList<>();
        final ArrayList<String> rejected=new ArrayList<>();
    }
    private static final class Row {
        LocalDate day;
        final String dateText;
        final ArrayList<String> lines=new ArrayList<>();
        Row(LocalDate day,String dateText){this.day=day;this.dateText=dateText;}
    }

    static Parsed parse(String text,YearMonth period){
        Parsed out=new Parsed();
        Row row=null;
        for(String raw:text.split("\\r\\n|[\\n\\r\\u0085\\u2028\\u2029]")){
            String line=raw.replace('\u00a0',' ').replace('\u202f',' ').trim();
            if(line.isEmpty())continue;
            if(PAGE_BREAK.equals(line)){finish(row,out);row=null;continue;}
            Matcher m=ISO.matcher(line);
            int layout=0;
            if(!m.find()){m=NUMERIC.matcher(line);layout=1;if(!m.find()){m=SHORT.matcher(line);layout=2;if(!m.find())m=null;}}
            if(m!=null||ROW_START.matcher(line).find()){
                finish(row,out);
                row=new Row(m==null?null:date(m,layout,period),m==null?line:m.group().trim());
                if(m!=null&&!line.substring(m.end()).isEmpty())row.lines.add(line.substring(m.end()));
            }else if(row!=null&&row.lines.size()<8){
                // Keep a small block so a detached header/footer can't supply a date.
                row.lines.add(line);
            }else if(hasClock(line)&&out.rejected.size()<40){
                out.rejected.add("Horaires sans date lisible");
            }
        }
        finish(row,out);
        return out;
    }

    private static LocalDate date(Matcher m,int layout,YearMonth period){
        try{
            String y=layout==2?null:m.group("year");
            int year=y==null?period.getYear():Integer.parseInt(y)+(y.length()==2?2000:0);
            int month=layout==2?period.getMonthValue():Integer.parseInt(m.group("month"));
            // A day/month without year belongs to the confirmed period only.
            if(y==null&&month!=period.getMonthValue())return null;
            LocalDate day=PlanningMath.day(LocalDate.of(year,month,Integer.parseInt(m.group("day"))).toString());
            String weekday=m.group("weekday");
            return weekday==null||weekday.substring(0,2).equalsIgnoreCase(WEEK[day.getDayOfWeek().getValue()-1])?day:null;
        }catch(RuntimeException e){return null;}
    }

    private static void finish(Row row,Parsed out){
        if(row==null)return;
        String start="",end="",site="",kind="";
        int ranges=0,off=0,clockCount=0;
        for(String line:row.lines){
            Matcher label=SITE.matcher(line.replaceFirst("^[|:;,·\\-–—]+\\s*",""));
            if(label.matches()){site=label.group(1).trim();continue;}
            Matcher clocks=CLOCK.matcher(line);while(clocks.find())if(timeBoundary(line,clocks))clockCount++;
            Matcher times=HOURS.matcher(line);
            while(times.find()){
                if(!timeBoundary(line,times))continue;
                ranges++;
                if(ranges==1){start=time(times,1);end=time(times,3);}
            }
            if(OFF.matcher(line).matches()){off++;kind=line.toLowerCase(Locale.ROOT).contains("repos")?"Repos":"Congé";}
        }
        if(row.day==null||ranges>1||off>1||(ranges>0&&off>0)||(ranges==1&&clockCount!=2)||
                (ranges==0&&(off==0||clockCount!=0))||out.entries.size()>=62){
            reject(out,row);return;
        }
        if(ranges==1){
            try{PlanningMath.shift(start,end,0);}catch(RuntimeException e){reject(out,row);return;}
            kind="Vacation";
        }
        out.entries.add(new Entry(row.day,kind,start,end,site,0));
    }

    private static void reject(Parsed out,Row row){
        if(out.rejected.size()<40)out.rejected.add(row.dateText.substring(0,Math.min(row.dateText.length(),32)));
    }

    private static boolean hasClock(String line){
        Matcher clocks=CLOCK.matcher(line);
        while(clocks.find())if(timeBoundary(line,clocks))return true;
        return false;
    }
    private static boolean timeBoundary(String line,Matcher match){
        return (match.start()==0||!clockChar(line.charAt(match.start()-1)))
                &&(match.end()==line.length()||!clockChar(line.charAt(match.end())));
    }
    private static boolean clockChar(char c){return c==':'||(c>='0'&&c<='9');}

    private static String time(Matcher m,int i){
        return String.format(Locale.ROOT,"%02d:%s",Integer.parseInt(m.group(i)),m.group(i+1));
    }
}
