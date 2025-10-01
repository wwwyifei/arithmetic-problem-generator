import java.util.*;

public class ThirdGradeProblem extends ArithmeticProblem {

    public ThirdGradeProblem() {
        super(1, 100, false);
    }

    @Override
    protected char generateOperator() {
        if (random.nextDouble() < 0.7) {
            return random.nextBoolean() ? '+' : '-';
        } else {
            return '*';
        }
    }

    @Override
    protected Fraction calculate(Object[] nums, char[] ops) {
        // 转换所有数字为Fraction
        Fraction[] fractions = new Fraction[nums.length];
        for (int i = 0; i < nums.length; i++) {
            fractions[i] = new Fraction((Integer) nums[i]);
        }

        // 创建可修改的副本
        List<Fraction> numList = new ArrayList<>();
        List<Character> opList = new ArrayList<>();
        for (Fraction f : fractions) numList.add(f);
        for (char op : ops) opList.add(op);

        // 先处理所有乘除运算（所有年级都应该遵循先乘除后加减）
        int i = 0;
        while (i < opList.size()) {
            char op = opList.get(i);
            if (op == '*' || op == '/') {
                Fraction left = numList.get(i);
                Fraction right = numList.get(i + 1);
                Fraction result;
                
                if (op == '*') {
                    result = left.multiply(right);
                } else {
                    try {
                        result = left.divide(right);
                    } catch (Exception e) {
                        return null; // 除法无效
                    }
                }
                
                // 替换为计算结果
                numList.set(i, result);
                numList.remove(i + 1);
                opList.remove(i);
            } else {
                i++;
            }
        }

        // 处理加减运算
        Fraction result = numList.get(0);
        for (i = 0; i < opList.size(); i++) {
            char op = opList.get(i);
            Fraction nextNum = numList.get(i + 1);
            
            if (op == '+') {
                result = result.add(nextNum);
            } else if (op == '-') {
                result = result.subtract(nextNum);
                if (!result.isNonNegative()) {
                    return null; // 结果为负，无效
                }
            }
        }
        return result;
    }

    @Override
    public String generateProblem() {
        // 三年级生成2个运算符的题目
        int numOperators = 2;
        Object[] nums = new Object[numOperators + 1];
        char[] ops = new char[numOperators];
        
        boolean validOperators = false;
        while (!validOperators) {
            for (int i = 0; i < nums.length; i++) {
                nums[i] = generateNumber();
            }
            for (int i = 0; i < ops.length; i++) {
                ops[i] = generateOperator();
            }

            boolean hasAddSub = false;
            boolean hasMul = false;
            for (char op : ops) {
                if (op == '+' || op == '-') {
                    hasAddSub = true;
                } else if (op == '*') {
                    hasMul = true;
                }
            }
            validOperators = hasAddSub && hasMul;
        }
        
        // 计算结果，如果无效则重新生成
        Fraction result = calculate(nums, ops);
        int attempts = 0;
        while (result == null && attempts < 50) {
            for (int i = 0; i < nums.length; i++) {
                nums[i] = generateNumber();
            }
            for (int i = 0; i < ops.length; i++) {
                ops[i] = generateOperator();
            }
            boolean hasAddSub = false;
            boolean hasMul = false;
            for (char op : ops) {
                if (op == '+' || op == '-') {
                    hasAddSub = true;
                } else if (op == '*') {
                    hasMul = true;
                }
            }
            if (!(hasAddSub && hasMul)) {
                continue;
            }
            result = calculate(nums, ops);
            attempts++;
        }
        
        // 如果还是无效，生成简单题目
        if (result == null) {
            return generateSimpleProblem();
        }
        
        return formatProblem(nums, ops, result);
    }
    
    private String generateSimpleProblem() {
        Object[] nums = new Object[2];
        char[] ops = new char[1];
        
        nums[0] = generateInteger();
        nums[1] = generateInteger();
        ops[0] = random.nextBoolean() ? '+' : '-';
        
        Fraction result = calculate(nums, ops);
        
        // 确保结果有效
        while (result == null) {
            nums[0] = generateInteger();
            nums[1] = generateInteger();
            ops[0] = random.nextBoolean() ? '+' : '-';
            result = calculate(nums, ops);
        }
        
        return formatProblem(nums, ops, result);
    }
}