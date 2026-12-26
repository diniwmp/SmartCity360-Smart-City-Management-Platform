// Mediator : Concrete Colleague
package com.urbantech.smartcity360.service.notification;

import com.urbantech.smartcity360.dao.WasteBinDAO;
import com.urbantech.smartcity360.model.WasteBinEntity;
import com.urbantech.smartcity360.model.enums.AlertType;
import com.urbantech.smartcity360.model.enums.BinStatus;
import com.urbantech.smartcity360.model.enums.SeverityLevel;
import com.urbantech.smartcity360.util.AppConstants;

import java.util.EnumSet;

public class BinOverflowAlertColleague extends AlertColleague implements AlertScanner {

    private final WasteBinDAO binDAO;

    public BinOverflowAlertColleague(NotificationMediator mediator) {
        this(mediator, new WasteBinDAO());
    }

    public BinOverflowAlertColleague(NotificationMediator mediator, WasteBinDAO binDAO) {
        super(mediator);
        this.binDAO = binDAO;
    }

    @Override
    public String sourceName() {
        return "Waste bins";
    }

    @Override
    public int scan() {
        int raised = 0;
        for (WasteBinEntity bin : binDAO.findPage(EnumSet.of(BinStatus.OVERFLOW), null, 0,
                AppConstants.BIN_ALERT_SCAN_LIMIT)) {
            Alert alert = new Alert(AlertType.BIN_OVERFLOW, SeverityLevel.HIGH,
                    "Bin overflowing: " + bin.getBinCode(),
                    String.format("%s (%s) on %s is %d%% full and needs emptying.", bin.getBinCode(),
                            bin.getTemplateName() == null ? "bin" : bin.getTemplateName(),
                            bin.getZone() == null ? "an unknown street" : bin.getZone().getName(),
                            bin.getFillLevelPercent()),
                    bin.getBinCode());
            if (raise(alert)) {
                raised++;
            }
        }
        return raised;
    }
}