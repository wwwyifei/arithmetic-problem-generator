import java.util.Random;

public abstract class ArithmeticProblem {
    protected int minNum;
    protected int maxNum;
    protected Random random;
    protected char[] operators;
    protected boolean useFraction;

    public ArithmeticProblem(int minNum, int maxNum, boolean useFraction) {
        this.minNum = minNum;
        this.maxNum = maxNum;
        this.random = new Random();
        this.operators = new char[]{'+', '-', '*', '/'};
        this.useFraction = useFraction;
    }

    public ArithmeticProblem(int minNum, int maxNum) {
        this(minNum, maxNum, false);
    }

    protected Object generateNumber() {
        if (useFraction && random.nextDouble() < 0.2) {
            return generateTrueFraction();
        } else {
            return generateInteger();
        }
    }

    protected Fraction generateTrueFraction() {
        int denominator = random.nextInt(maxNum - 1) + 2;
        int numerator = random.nextInt(denominator - 1) + 1;
        return new Fraction(numerator, denominator);
    }

    protected int generateInteger() {
        return random.nextInt(maxNum - minNum + 1) + minNum;
    }

    protected abstract char generateOperator();

    protected abstract Fraction calculate(Object[] nums, char[] ops);

    public abstract String generateProblem();

    protected String formatProblem(Object[] nums, char[] ops, Fraction result) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ops.length; i++) {
            sb.append(formatNumber(nums[i])).append(" ").append(ops[i]).append(" ");
        }
        sb.append(formatNumber(nums[nums.length - 1])).append(" = ").append(result);
        return sb.toString();
    }

    protected String formatNumber(Object num) {
        if (num instanceof Integer) {
            return String.valueOf(num);
        } else if (num instanceof Fraction) {
            return num.toString();
        }
        return String.valueOf(num);
    }

    protected String normalizeExpression(Object[] nums, char[] ops) {
        if (ops.length == 1) {
            if (ops[0] == '+' || ops[0] == '*') {
                String a = formatNumber(nums[0]);
                String b = formatNumber(nums[1]);
                return a.compareTo(b) <= 0 ? a + ops[0] + b : b + ops[0] + a;
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ops.length; i++) {
            sb.append(formatNumber(nums[i])).append(ops[i]);
        }
        sb.append(formatNumber(nums[nums.length - 1]));
        return sb.toString();
    }
}