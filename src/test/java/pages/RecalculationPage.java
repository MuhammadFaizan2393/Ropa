package pages;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



public class RecalculationPage {

    public final Page page;
    public final Locator checkbox;
    public final Locator priorityDropdown;
    public Locator timeIcon;
    public Locator timeOption;
    public Locator addToQueueButton;
    public Locator fetchRecalculationHistoryButton;
    public Locator toastMessage;
    public Locator deleteIcon;



    public RecalculationPage(Page page) {
        this.page = page;
        this.checkbox = page.locator("//input[@type='checkbox' and @class='grid-checkbox']");
        this.priorityDropdown = page.locator("//select[@class='priority-dropdown form-select']");
        this.timeIcon = page.locator(".e-input-group-icon.e-time-icon");
        this.addToQueueButton = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Add in Recalculation Queue"));
        this.toastMessage = page.locator("//div[@class='toast toast-success']");
        this.fetchRecalculationHistoryButton=page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Fetch Recalculation History"));
        this.deleteIcon = page.locator("(//tr[not(contains(@class, 'e-hide')) and not(contains(@style, 'display: none'))]//a[contains(@title, 'Delete')])[1]");
    }


    public void checkAndAssertCheckbox() {
        if (!checkbox.isChecked()) {
            checkbox.check();
        }
    }

    public void setPriority(String priorityValue) {
        priorityDropdown.selectOption(priorityValue);
        page.waitForTimeout(1000);
    }

    public void setRecalculationPlanningDate(String year, String month, String day) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("select")).click();
        page.getByLabel("title").click();
        page.getByLabel("title").click();
        Locator calendarTable = page.locator(".e-calendar-content-table");

        while (calendarTable.getByText(year).count() == 0) {
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("previous month")).click();
        }

        calendarTable.getByText(year).first().click();
        calendarTable.getByText(month).first().click();
        calendarTable.locator("text=\"" + day + "\"").first().click(); // exact match for day
        page.waitForTimeout(2000);
    }

    public void selectDate(String placeholder, String year, String month, String day) {
        String calendarXPath = String.format("//input[@placeholder='%s']/following-sibling::span[contains(@class,'e-date-icon')]", placeholder);
        page.locator(calendarXPath).click();
        page.waitForSelector(".e-calendar");

        Locator calendarHeader = page.locator(".e-calendar .e-title");
        calendarHeader.first().click();
        calendarHeader.first().click();

        Locator calendarTable = page.locator(".e-calendar-content-table");

        while (calendarTable.getByText(year).count() == 0) {
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("previous month")).click();
        }

        calendarTable.getByText(year, new Locator.GetByTextOptions().setExact(true)).first().click();
        page.waitForTimeout(500);
        calendarTable.getByText(month, new Locator.GetByTextOptions().setExact(true)).first().click();
        page.waitForTimeout(500);
        calendarTable.getByText(day, new Locator.GetByTextOptions().setExact(true)).first().click();
        page.waitForSelector(".e-calendar", new Page.WaitForSelectorOptions().setState(WaitForSelectorState.DETACHED));
    }

    public void setRecalculationPlanningTime(String time) {
        timeIcon.click(); // Open dropdown
        timeOption = page.locator("//li[text()='" + time + "']");
        timeOption.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        timeOption.scrollIntoViewIfNeeded();
        timeOption.click();
    }


    public void setTime(String time, String placeholder) {
        String timeIconXPath = String.format("//input[@placeholder='%s']/following-sibling::span[contains(@class,'e-time-icon')]", placeholder);
        Locator timePicker = page.locator(timeIconXPath);
        timePicker.click();

        Locator timeOption = page.locator("//li[normalize-space(text())='" + time + "']");
        timeOption.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        timeOption.scrollIntoViewIfNeeded();
        timeOption.click();
    }

    public void clickAddToQueueAndWaitForToast() {
        addToQueueButton.click();
        toastMessage.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        System.out.println("Confirmation Message: " + toastMessage.textContent());
    }

    public void checkMachineWithTime(String rowXpath, String serialNumber, String time) {
        boolean found = false;

        List<Locator> rows = page.locator(rowXpath).all();
        if (rows.isEmpty()) {
            System.out.println("No rows found using xpath: " + rowXpath);
            return;
        }

        for (Locator row : rows) {
            String rowText = row.innerText().trim();
            if (!rowText.contains(serialNumber)) continue;
            List<Locator> cells = row.locator("td").all();
            for (Locator cell : cells) {
                try {
                    cell.scrollIntoViewIfNeeded();
                } catch (Exception e) {
                    // Ignore if scrolling fails
                }

                String cellText = cell.isVisible() ? cell.innerText().trim() : "";
                if (cellText.isEmpty()) continue;
                if (cellText.equals(time)) {
                    System.out.println("Machine Found → Serial: " + serialNumber + " ---> Machine Scheduled Date & Time: " + time);
                    found = true;
                    break;
                }
            }

            if (found) break;
        }

        if (!found) {
            System.out.println("Machine NOT Found → Serial: " + serialNumber + " | Time: " + time);
        }
    }

    public void selectMachineFromDropdown(String machineSerialNumber) {
        page.getByRole(AriaRole.COMBOBOX, new Page.GetByRoleOptions().setName("dropdownlist")).first().click();
        page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(machineSerialNumber)).click();
        System.out.println("Selected machine: " + machineSerialNumber);

    }

    public void clickFetchRecalculationHistoryButton() {
        fetchRecalculationHistoryButton.click();
    }

    public void clickOnDeleteIconForScheduledMachine() {
        deleteIcon.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        deleteIcon.click();
    }


}
