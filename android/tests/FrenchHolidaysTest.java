package fr.philou.calepinssiap;
import java.time.LocalDate;
import java.util.*;
public final class FrenchHolidaysTest{
    private static void expect(int y,String date,String name){
        List<String> names=FrenchHolidays.forYear(y).get(LocalDate.parse(date));
        if(names==null||!names.contains(name))throw new AssertionError(date+" missing "+name+" : "+names);
    }
    public static void main(String[] args){
        expect(2026,"2026-04-06","Lundi de Pâques");
        expect(2026,"2026-05-14","Ascension");
        expect(2026,"2026-05-25","Lundi de Pentecôte");
        expect(2027,"2027-03-29","Lundi de Pâques");
        expect(2027,"2027-05-06","Ascension");
        expect(2027,"2027-05-17","Lundi de Pentecôte");
        expect(2027,"2027-12-25","Noël");
        expect(2008,"2008-05-01","Ascension");
        expect(2008,"2008-05-01","Fête du Travail");
        for(int y=1900;y<=2100;y++){
            int count=FrenchHolidays.forYear(y).values().stream().mapToInt(List::size).sum();
            if(count!=11)throw new AssertionError("Count "+y+": "+count);
        }
        System.out.println("PASS : jours fériés nationaux 1900–2100, dates mobiles et coïncidences.");
    }
}
