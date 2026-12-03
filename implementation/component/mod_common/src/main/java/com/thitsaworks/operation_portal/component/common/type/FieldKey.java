package com.thitsaworks.operation_portal.component.common.type;

public enum FieldKey {
    CURRENCY_FIELD_KEY("currency"),
    NAME_FIELD_KEY("name"),
    DESCRIPTION_FIELD_KEY("description"),
    SCENARIO_ID_FIELD_KEY("scenarioId"),
    SCENARIO_NAME_FIELD_KEY("scenarioName"),
    POLICY_SCHEDULE_ID_FIELD_KEY("policyScheduleId"),
    SPLIT_INFO_LIST_FIELD_KEY("splitInfoList"),
    POLICY_INFO_FIELD_KEY("policyInfo"),
    EFFECTIVE_AT_FIELD_KEY("effectiveAt");

    private final String value;

    FieldKey(String value) {
        this.value = value;
    }

    public String value() {
        return this.value;
    }
}
