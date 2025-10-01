public class FifthGradeProblem extends FourthGradeProblem {

    public FifthGradeProblem() {
        super(1, 50, true);
    }

    @Override
    public String generateProblem() {
        return generateMixedProblem();
    }
    
    private String generateMixedProblem() {
        int numOperators = random.nextInt(2) + 2;
        Object[] nums = new Object[numOperators + 1];
        char[] ops = new char[numOperators];
        
        int fractionCount = 0;
        int targetFractionCount = random.nextInt(2) + 1;
        
        for (int i = 0; i < nums.length; i++) {
            if (fractionCount < targetFractionCount && random.nextDouble() < 0.5) {
                nums[i] = generateTrueFraction();
                fractionCount++;
            } else {
                nums[i] = generateInteger();
            }
        }
        
        if (fractionCount == 0) {
            int index = random.nextInt(nums.length);
            nums[index] = generateTrueFraction();
            fractionCount++;
        }
        
        for (int i = 0; i < ops.length; i++) {
            ops[i] = generateOperator();
        }
        
        Fraction result = calculate(nums, ops);
        int attempts = 0;
        while (result == null && attempts < 20) {
            fractionCount = 0;
            targetFractionCount = random.nextInt(2) + 1;
            
            for (int i = 0; i < nums.length; i++) {
                if (fractionCount < targetFractionCount && random.nextDouble() < 0.5) {
                    nums[i] = generateTrueFraction();
                    fractionCount++;
                } else {
                    nums[i] = generateInteger();
                }
            }
            
            if (fractionCount == 0) {
                int index = random.nextInt(nums.length);
                nums[index] = generateTrueFraction();
                fractionCount++;
            }
            
            for (int i = 0; i < ops.length; i++) {
                ops[i] = generateOperator();
            }
            
            result = calculate(nums, ops);
            attempts++;
        }
        
        if (result == null) {
            return generateSimpleMixedProblem();
        }
        
        return formatProblem(nums, ops, result);
    }
    
    private String generateSimpleMixedProblem() {
        Object[] nums = new Object[2];
        char[] ops = new char[1];
        
        if (random.nextBoolean()) {
            nums[0] = generateInteger();
            nums[1] = generateTrueFraction();
        } else {
            nums[0] = generateTrueFraction();
            nums[1] = generateInteger();
        }
        
        char[] simpleOps = {'+', '*', '-'};
        ops[0] = simpleOps[random.nextInt(simpleOps.length)];
        
        Fraction result = calculate(nums, ops);
        
        if (result == null) {
            nums[0] = 2;
            nums[1] = new Fraction(1, 3);
            ops[0] = '+';
            result = new Fraction(2).add(new Fraction(1, 3));
        }
        
        return formatProblem(nums, ops, result);
    }
}