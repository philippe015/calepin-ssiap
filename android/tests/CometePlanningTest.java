package fr.philou.calepinssiap;

import java.time.YearMonth;

public final class CometePlanningTest {
    public static void main(String[] args) {
        YearMonth december=YearMonth.of(2026,12);
        CometePlanning.Parsed list=CometePlanning.parse(
                "Décembre 2026\nJE 03\nSite : Centre test\nSSIAP JOUR\n07:00–19:00\n"+
                "DI 06 19h00 à 07h00\nMA 08 Jour de Congé Payé (CP)\n"+
                "2026-12-09 Repos\n10/12/26 : 08:00 - 20:00",december);
        require(list.entries.size()==5&&list.rejected.isEmpty(),"cinq créneaux attendus");
        CometePlanning.Entry first=list.entries.get(0),night=list.entries.get(1);
        require(first.day.toString().equals("2026-12-03")&&first.site.equals("Centre test")&&first.start.equals("07:00"),"date courte et site");
        require(PlanningMath.shift(night.start,night.end,night.pause).overnight,"vacation de nuit");
        require(list.entries.get(2).kind.equals("Congé")&&list.entries.get(3).kind.equals("Repos"),"congé et repos explicites");
        CometePlanning.Parsed bad=CometePlanning.parse(
                "19:00–07:00\nLU 03 07:00–19:00\n31/02/2026 07:00–19:00\n2026-12-07 08:00–08:00\n"+
                "2026-12-08 07:00–19:00 08:00–20:00\n2026-12-09 07:00\n"+
                "10/11 07:00–19:00\n2026-12-10 07:00–19:00 12:00\n11/12/2026 CP\n",december);
        require(bad.entries.size()==1&&bad.rejected.size()==8,"lignes ambiguës ignorées");
        require(bad.entries.get(0).day.toString().equals("2026-12-11"),"pas de transfert entre jours");
        CometePlanning.Parsed multipage=CometePlanning.parse(
                "03/12/2026\n"+CometePlanning.PAGE_BREAK+"\n07:00 - 19:00\n"+
                "04/12/2026 08:00 - 20:00",december);
        require(multipage.entries.size()==1&&multipage.entries.get(0).day.getDayOfMonth()==4,
                "ne pas associer la date d’une page aux heures de la suivante");
        System.out.println("PASS : formats Comète, mois, nuit, congé, repos et rejet des lectures ambiguës.");
    }
    private static void require(boolean test,String label){if(!test)throw new AssertionError(label);}
}
