package eu.europa.ec.leos.services.numbering.config;

public class NumberConfigGreek extends NumberConfigAbstract implements NumberConfig {

    public NumberConfigGreek(boolean uppercase, String prefix, String suffix) {
        this.prefix = prefix;
        this.suffix = suffix;
        this.isUpperCase = uppercase;
    }

    public NumberConfigGreek() {
        this(false, "", "");
    }

    @Override
    public String getActualNumberToShow() {
        int count = complexValue;
        if (value < 0) {
            // When numbering start from -1, we do not start complexValue from "a"
            // instead of -1a, -1b, -1c we show -1, -1a, -1b. Shift 1 alpha char to the left.
            count = complexValue - 1;
        }
        String val = "";
        if (value < 0) {
            val = "-";
        }

        return val + getGreekNumber(value) + getGreekNumber(count);
    }

    protected String getGreekNumber(int intValue) {
        if (intValue == 0) {
            return "";
        }
        intValue = Math.abs(intValue);
        String greekNumber = "";
        int offset = this.isUpperCase ? 913 : 945;
        while (intValue != 0) {
            int charPosition = (intValue - 1) % 24; // Greek alphabet has 24 letters
            greekNumber = ((char) (charPosition + offset)) + greekNumber; // Greek alphabet starts at Unicode point 945
            intValue = (intValue - 1) / 24;
        }
        return greekNumber;
    }

    @Override
    public void parseInitialValue(String numAsString){
        int num = stringToInteger(numAsString);
        setInitialValue(num);
    }

    @Override
    public void parseValue(String numAsString) {
        int num = stringToInteger(numAsString);
        setValue(num);
    }

    public int getNumberIndex(String numAsString) {
        return stringToInteger(numAsString.replace(this.prefix, "").replace(this.suffix, ""));
    }

    public String getNumberFromIndex(int index) {
        return this.prefix + index + this.suffix;
    }

    public int stringToInteger(String numAsString) {
        int num;
        try {
            num = Integer.parseInt(numAsString);
        } catch (NumberFormatException e) {
            num = 1;
        }
        return num;
    }

    @Override
    protected String getImplName() {
        return this.getClass().getSimpleName();
    }

}
