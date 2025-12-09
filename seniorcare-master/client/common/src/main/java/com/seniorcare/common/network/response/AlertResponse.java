package com.seniorcare.common.network.response;

import com.seniorcare.common.model.Alert;

import java.util.List;

/**
 * 알림 조회 응답
 */
public class AlertResponse {
    private Alert alert;
    private List<Alert> alerts;

    public Alert getAlert() {
        return alert;
    }

    public void setAlert(Alert alert) {
        this.alert = alert;
    }

    public List<Alert> getAlerts() {
        return alerts;
    }

    public void setAlerts(List<Alert> alerts) {
        this.alerts = alerts;
    }
}
