package com.example.alarm;

import com.example.alarm.model.Alarm;
import com.example.alarm.model.Reading;
import org.drools.ruleunits.api.DataSource;
import org.drools.ruleunits.api.DataStore;
import org.drools.ruleunits.api.DataStream;
import org.drools.ruleunits.api.RuleUnitData;

public class AlarmUnit implements RuleUnitData {
    private final DataStream<Reading> readings = DataSource.createStream();
    private final DataStore<Alarm> alarms = DataSource.createStore();
    private double threshold = 80.0;

    public DataStream<Reading> getReadings() {
        return readings;
    }

    public DataStore<Alarm> getAlarms() {
        return alarms;
    }

    public double getThreshold() {
        return threshold;
    }

    public void setThreshold(double threshold) {
        this.threshold = threshold;
    }
}
