package Utils;

import java.util.HashMap;
import java.util.Map;

public class Locators {

    // 🗺️ Public Map - sab locators yahan store honge
    public static final Map<String, String> locators = new HashMap<>();

    static {


        locators.put("machineGridRow", "//table[@id='MachineGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("productMeasurementRow", "//table[@id='ProductMeasurementGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("productKpiRow", "//table[@id='ProductKPI_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("loadBalanceRow", "//table[@id='LoadBalancerGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("calculationServiceRow", "//table[@id='CalculatorGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("receiversRow", "//table[@id='KafkaLagsGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("activeMachinesRow", "//table[@id='ActiveMachinesGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("configuredMachinesRow", "//table[@id='ConfiguredMachinesGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("runningRow", "//table[@id='RunningMachineGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("scheduledRow", "//table[@id='ScheduledMachineGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("planRow", "//table[@id='PlanGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("recalculationHistoryRow", "//table[@id='HistoryTabGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("alarmsRow", "//table[@id='AlarmsGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");
        locators.put("alarmsHistoryRow", "//table[@id='AlarmHistoryGrid_content_table']//tbody/tr[contains(@class,'e-row') and not(contains(@style,'display:none'))]");









    }



    public static String get(String name) {
        return locators.getOrDefault(name, name);
    }
}
