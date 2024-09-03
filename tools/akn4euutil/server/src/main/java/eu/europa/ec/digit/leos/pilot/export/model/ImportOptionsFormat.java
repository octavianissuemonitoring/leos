package eu.europa.ec.digit.leos.pilot.export.model;

public enum ImportOptionsFormat {
    XML("xml"),
    JSON("json");

    private final String value;

    private ImportOptionsFormat(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }

    @Override
    public String toString() {
        return this.value;
    }

    public static ImportOptionsFormat fromValue(String value, ImportOptionsFormat defaultResult) {
        try {
            return ImportOptionsFormat.fromValue(value);
        } catch(IllegalArgumentException ex) {
            return defaultResult;
        }
    }

    public static ImportOptionsFormat fromValue(String value) throws IllegalArgumentException {
        if (value == null) {
            throw new IllegalArgumentException();
        }
        if (value.equals("xml")) {
            return ImportOptionsFormat.XML;
        }
        if (value.equals("json")) {
            return ImportOptionsFormat.JSON;
        }
        throw new IllegalArgumentException();
    }
}
