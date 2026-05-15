package ee.johan.veebipood.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CronService {

    // "sekundid, minutid, tunnid, kuup2ev, kuu, n2dalap2ev"
//    @Scheduled(cron = "* * * * * *")
//    public void runEverySecond() {
//        System.out.println("Cron service is running every second");
//    }
//
//    @Scheduled(cron = "0 * * * * *")
//    public void runEveryMinute1() {
//        System.out.println("Cron service is running every full minute");
//    }
//
//    @Scheduled(cron = "30 * * * * *")
//    public void runEveryMinute2() {
//        System.out.println("Cron service is running every half and full minute");
//    }
//
    @Scheduled(cron = "0 0 17 * * 1-5")
    public void runFiveOClockMonToFri() {
        System.out.println("Cron service is running every day (Mon-Fri) 17:00");
    }
//
//    // LW - last weekday, L - last day
//    @Scheduled(cron = "0 0 17 LW * *")
//    public void runOnLastDayOfMonth() {
//        System.out.println("Cron service is running every day (Mon-Fri) 17:00");
//    }

//    @Scheduled(cron = "1 0 0 F 1 *")
//    public void happyNewYear() {
//        System.out.println("Happy new year");
//    }
}
