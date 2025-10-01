import java.util.*;

public class FourthGradeProblem extends ArithmeticProblem {

    public FourthGradeProblem() {
        super(1, 100, true);
    }

    protected FourthGradeProblem(int minNum, int maxNum, boolean useFraction) {
        super(minNum, maxNum, useFraction);
    }

    @Override
    protected char generateOperator() {
        char[] operators = {'+', '-', '*', '/'};
        return operators[random.nextInt(4)];
    }

    @Override
    protected Fraction calculate(Object[] nums, char[] ops) {
        // 转换所有数字为Fraction
        Fraction[] fractions = new Fraction[nums.length];
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] instanceof Integer) {
                fractions[i] = new Fraction((Integer) nums[i]);
            } else {
                fractions[i] = (Fraction) nums[i];
            }
        }

        // 创建可修改的副本
        List<Fraction> numList = new ArrayList<>();
        List<Character> opList = new ArrayList<>();
        for (Fraction f : fractions) numList.add(f);
        for (char op : ops) opList.add(op);

        // 先处理所有乘除运算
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
        int numOperators = random.nextInt(3) + 2;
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

            // 检查是否包含至少两种运算符
            boolean hasAdd = false, hasSub = false, hasMul = false, hasDiv = false;
            for (char op : ops) {
                if (op == '+') hasAdd = true;
                else if (op == '-') hasSub = true;
                else if (op == '*') hasMul = true;
                else if (op == '/') hasDiv = true;
            }
            int kindCount = 0;
            if (hasAdd) kindCount++;
            if (hasSub) kindCount++;
            if (hasMul) kindCount++;
            if (hasDiv) kindCount++;
            validOperators = kindCount >= 2;
        }
        
        // 计算结果，无效则重新生成
        Fraction result = calculate(nums, ops);
        int attempts = 0;
        while (result == null && attempts < 50) {
            for (int i = 0; i < nums.length; i++) {
                nums[i] = generateNumber();
            }
            for (int i = 0; i < ops.length; i++) {
                ops[i] = generateOperator();
            }
            
            boolean hasAdd = false, hasSub = false, hasMul = false, hasDiv = false;
            for (char op : ops) {
                if (op == '+') hasAdd = true;
                else if (op == '-') hasSub = true;
                else if (op == '*') hasMul = true;
                else if (op == '/') hasDiv = true;
            }
            int kindCount = 0;
            if (hasAdd) kindCount++;
            if (hasSub) kindCount++;
            if (hasMul) kindCount++;
            if (hasDiv) kindCount++;
            if (kindCount < 2) continue;
            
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