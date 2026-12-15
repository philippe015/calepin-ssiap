package fr.philou.calepinssiap;
import java.math.*;
import java.util.*;
/** Dated reference grid; arithmetic only, never a payroll or eligibility decision. */
final class CollectivePay {
    static final String SOURCE="https://www.legifrance.gouv.fr/conv_coll/article/KALIARTI000049067305";
    static final class Row {
        final String category;final int coefficient,cents2025,cents2026;
        Row(String category,int coefficient,int a,int b){this.category=category;this.coefficient=coefficient;this.cents2025=a;this.cents2026=b;}
        String label(){return category+" "+coefficient;}
        BigDecimal amount(int year){if(year!=2025&&year!=2026)throw new IllegalArgumentException("Année non couverte");return BigDecimal.valueOf(year==2025?cents2025:cents2026,2);}
    }
    static final Row[] ROWS={
        new Row("Exploitation",120,183254,188385),new Row("Exploitation",130,185656,190854),new Row("Exploitation",140,191224,196578),
        new Row("Exploitation",150,198378,203933),new Row("Exploitation",160,209347,215209),new Row("Exploitation",175,226366,232704),
        new Row("Exploitation",190,243391,250206),new Row("Exploitation",210,266147,273599),new Row("Exploitation",230,288848,296936),new Row("Exploitation",250,311553,320276),
        new Row("AM",150,217344,223430),new Row("AM",160,229355,235777),new Row("AM",170,241336,248093),
        new Row("AM",185,259367,266629),new Row("AM",200,277354,285120),new Row("AM",215,295346,303616),
        new Row("AM",235,319346,328288),new Row("AM",255,343344,352958),new Row("AM",275,367343,377629),
        new Row("Cadre",300,288762,296847),new Row("Cadre",400,365431,375663),new Row("Cadre",470,419058,430792),
        new Row("Cadre",530,465064,478086),new Row("Cadre",620,534040,548993),new Row("Cadre",800,672031,690848)
    };
    static final String NOTICE="Grille de l’accord du 25/09/2023, valeurs au 1er janvier 2025 et 2026 pour 151,67 h. Vérifier les accords postérieurs, le SMIC et l’emploi réellement occupé. Simulation indicative, hors cotisations, absences, autres majorations et règles de paie.";
    static BigDecimal money(BigDecimal x){return x.setScale(2,RoundingMode.HALF_UP);}
    static BigDecimal value(String s,BigDecimal max){BigDecimal n=new BigDecimal(s.trim().replace(',','.'));if(n.signum()<0||n.compareTo(max)>0||n.scale()>2)throw new IllegalArgumentException("Valeur hors limites");return n;}
    static final class Result {
        final BigDecimal base,seniority,night,sunday,extra,other,gross,meal,mealCount;
        Result(BigDecimal base,BigDecimal seniority,BigDecimal night,BigDecimal sunday,BigDecimal extra,BigDecimal other,BigDecimal gross,BigDecimal meal,BigDecimal mealCount){this.base=base;this.seniority=seniority;this.night=night;this.sunday=sunday;this.extra=extra;this.other=other;this.gross=gross;this.meal=meal;this.mealCount=mealCount;}
    }
    static Result calculate(Row row,int year,BigDecimal base,int seniorityRate,BigDecimal nightHours,BigDecimal sundayHours,BigDecimal extraHours,BigDecimal extraRate,BigDecimal other,BigDecimal meals){
        if(!Arrays.asList(0,2,5,8,10,12).contains(seniorityRate)||("Cadre".equals(row.category)&&seniorityRate!=0))throw new IllegalArgumentException("Ancienneté");
        if(sundayHours.signum()<0||sundayHours.compareTo(new BigDecimal("120"))>0||base.signum()<=0||nightHours.signum()<0||nightHours.compareTo(new BigDecimal("250"))>0||extraHours.signum()<0||extraHours.compareTo(new BigDecimal("150"))>0||extraRate.compareTo(new BigDecimal("10"))<0||extraRate.compareTo(new BigDecimal("100"))>0||other.signum()<0||meals.signum()<0||meals.compareTo(new BigDecimal("31"))>0||meals.stripTrailingZeros().scale()>0)throw new IllegalArgumentException("Saisie invalide");
        BigDecimal minimum=row.amount(year),hundred=new BigDecimal("100"),hours=new BigDecimal("151.67");
        BigDecimal senior=money(minimum.multiply(BigDecimal.valueOf(seniorityRate)).divide(hundred));
        BigDecimal night=money(minimum.multiply(nightHours).multiply(new BigDecimal("0.10")).divide(hours,10,RoundingMode.HALF_UP));
        BigDecimal sunday=money(minimum.multiply(sundayHours).multiply(new BigDecimal("0.10")).divide(hours,10,RoundingMode.HALF_UP));
        BigDecimal extra=money(base.multiply(extraHours).multiply(BigDecimal.ONE.add(extraRate.divide(hundred))).divide(hours,10,RoundingMode.HALF_UP));
        BigDecimal gross=money(base.add(senior).add(night).add(sunday).add(extra).add(other));
        BigDecimal meal=money(meals.multiply(new BigDecimal(year==2026?"4.48":"4.36")));
        return new Result(money(base),senior,night,sunday,extra,money(other),gross,meal,meals);
    }
    /** Plage continue, jour 0 = lundi. Comptage à la minute, hors changement d’heure. */
    static final class Shift {
        final int worked,night,sunday,both;
        Shift(int day,int start,int end){
            if(day<0||day>6||start<0||start>=1440||end<0||end>=1440||start==end)
                throw new IllegalArgumentException("Vérifiez le jour et les heures de début et de fin.");
            worked=(end-start+1440)%1440;
            int n=0,d=0,b=0;
            for(int m=start;m<start+worked;m++){
                int time=m%1440;
                boolean late=time>=21*60||time<6*60;
                boolean sun=(day+m/1440)%7==6;
                if(late)n++;
                if(sun)d++;
                if(late&&sun)b++;
            }
            night=n;sunday=d;both=b;
        }
        static String duration(int minutes){
            return String.format(Locale.FRANCE,"%d h %02d",minutes/60,minutes%60);
        }
        BigDecimal premium(BigDecimal min,int minutes){
            return money(min.multiply(BigDecimal.valueOf(minutes)).divide(new BigDecimal("151.67").multiply(BigDecimal.valueOf(60*10)),12,RoundingMode.HALF_UP));
        }
    }
    static BigDecimal outstanding(BigDecimal balance,BigDecimal planned){
        if(balance.signum()<0||planned.signum()<0)throw new IllegalArgumentException("Solde négatif");
        return balance.subtract(planned);
    }
    static BigDecimal leave(BigDecimal workedMonths,BigDecimal illnessMonths,BigDecimal alreadyTaken){
        if(workedMonths.signum()<0||illnessMonths.signum()<0||workedMonths.add(illnessMonths).compareTo(new BigDecimal("12"))>0||alreadyTaken.signum()<0)throw new IllegalArgumentException("Périodes invalides");
        return workedMonths.multiply(new BigDecimal("2.5")).add(illnessMonths.multiply(new BigDecimal("2"))).setScale(0,RoundingMode.CEILING).subtract(alreadyTaken);
    }
}
