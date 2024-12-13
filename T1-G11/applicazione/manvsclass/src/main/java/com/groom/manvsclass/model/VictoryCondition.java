package com.groom.manvsclass.model;

public class VictoryCondition {
    private VictoryConditionType type; // Tipo della condizione (es. GAMES_PLAYED)
    private String value; // Valore generico della condizione (es. "10" per numero di partite)

    // Costruttore
    public VictoryCondition(VictoryConditionType type, String value) {
        this.type = type;
        this.value = value;
    }

    // Getter e Setter
    public VictoryConditionType getType() {
        return type;
    }

    public void setType(VictoryConditionType type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "VictoryCondition{" +
                "type=" + type +
                ", value='" + value + '\'' +
                '}';
    }
}
