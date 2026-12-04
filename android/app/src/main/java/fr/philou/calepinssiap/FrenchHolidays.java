package fr.philou.calepinssiap;

import java.time.LocalDate;
import java.util.*;

/** National legal holidays in France under the rules in force in 2026.
 * Proleptic calculation, not a historical reconstruction. Local exceptions excluded.
 */
public final class FrenchHolidays {
    private FrenchHolidays(){}
    public static Map<LocalDate,List<String>> forYear(int y){
        Map<LocalDate,List<String>> result=new TreeMap<>();
        add(result,LocalDate.of(y,1,1),"Jour de l’An");
        LocalDate easter=easterSunday(y);
        add(result,easter.plusDays(1),"Lundi de Pâques");
        add(result,LocalDate.of(y,5,1),"Fête du Travail");
        add(result,LocalDate.of(y,5,8),"Victoire de 1945");
        add(result,easter.plusDays(39),"Ascension");
        add(result,easter.plusDays(50),"Lundi de Pentecôte");
        add(result,LocalDate.of(y,7,14),"Fête nationale");
        add(result,LocalDate.of(y,8,15),"Assomption");
        add(result,LocalDate.of(y,11,1),"Toussaint");
        add(result,LocalDate.of(y,11,11),"Armistice de 1918");
        add(result,LocalDate.of(y,12,25),"Noël");
        return result;
    }
    private static void add(Map<LocalDate,List<String>> result,LocalDate date,String name){
        result.computeIfAbsent(date,k->new ArrayList<>()).add(name);
    }
    // Gregorian computus (Meeus/Jones/Butcher).
    static LocalDate easterSunday(int y){
        int a=y%19,b=y/100,c=y%100,d=b/4,e=b%4,f=(b+8)/25,g=(b-f+1)/3;
        int h=(19*a+b-d-g+15)%30,i=c/4,k=c%4,l=(32+2*e+2*i-h-k)%7,m=(a+11*h+22*l)/451;
        int n=h+l-7*m+114;
        return LocalDate.of(y,n/31,n%31+1);
    }
}
