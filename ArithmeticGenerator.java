import java.util.*;
import java.io.*;

public class ArithmeticGenerator {
    private static int count = 0;
    private static int grade = 0;
    private static String filename = null;
    private static boolean quizMode = false;
    private static String lang = "zh";

    public static void main(String[] args) throws IOException {
        if (args.length > 0) {
            parseArgs(args);
        }
        
        Scanner mainScanner = new Scanner(System.in);
        
        if (lang.equals("zh")) {
            selectLanguage(mainScanner);
        }
        
        if (count <= 0) {
            while (count <= 0) {
                System.out.print(LanguageManager.getString("enter_count"));
                if (mainScanner.hasNextInt()) {
                    count = mainScanner.nextInt();
                    if (count <= 0) {
                        System.out.println(LanguageManager.getString("positive_integer"));
                    }
                } else {
                    System.out.println(LanguageManager.getString("invalid_integer"));
                    mainScanner.next();
                }
            }
        }
        
        if (grade < 3 || grade > 5) {
            while (grade < 3 || grade > 5) {
                System.out.print(LanguageManager.getString("select_grade"));
                if (mainScanner.hasNextInt()) {
                    grade = mainScanner.nextInt();
                    if (grade < 3 || grade > 5) {
                        System.out.println(LanguageManager.getString("invalid_grade"));
                    }
                } else {
                    System.out.println(LanguageManager.getString("invalid_integer"));
                    mainScanner.next();
                }
            }
        }
        
        if (!quizMode) {
            System.out.print(LanguageManager.getString("enable_quiz"));
            String quizInput = mainScanner.next();
            quizMode = quizInput.equalsIgnoreCase("y") || quizInput.equalsIgnoreCase("yes");
        }

        ArithmeticProblem problemGenerator;
        switch (grade) {
            case 3:
                problemGenerator = new ThirdGradeProblem();
                break;
            case 4:
                problemGenerator = new FourthGradeProblem();
                break;
            case 5:
                problemGenerator = new FifthGradeProblem();
                break;
            default:
                problemGenerator = new ThirdGradeProblem();
        }

        Set<String> uniqueProblems = new HashSet<>();
        List<String> problems = new ArrayList<>();
        while (problems.size() < count) {
            String problem = problemGenerator.generateProblem();
            String expr = extractExpression(problem);
            if (!uniqueProblems.contains(expr)) {
                uniqueProblems.add(expr);
                problems.add(problem);
            }
        }

        if (filename != null) {
            writeProblemsToFile(problems, filename);
            System.out.println(LanguageManager.getString("writing_to_file", filename));
        } else if (!quizMode) {
            System.out.println("\n" + LanguageManager.getString("problems_generated", count));
            for (int i = 0; i < problems.size(); i++) {
                System.out.println((i + 1) + ". " + problems.get(i));
            }
        }

        if (quizMode) {
            startQuiz(problems, mainScanner);
        } else {
            mainScanner.close();
        }
    }
    
    private static void selectLanguage(Scanner scanner) {
        System.out.println(LanguageManager.getString("welcome"));
        System.out.println("Select Language:");
        System.out.println("zh - Chinese");
        System.out.println("en - English");
        System.out.println("ja - Japanese");
        System.out.print("Enter language code: ");
        
        String input = scanner.nextLine().trim().toLowerCase();
        if (input.equals("zh") || input.equals("en") || input.equals("ja")) {
            LanguageManager.loadLanguage(input);
            lang = input;
        } else {
            System.out.println("Invalid language, using Chinese");
            LanguageManager.loadLanguage("zh");
            lang = "zh";
        }
    }

    private static void parseArgs(String[] args) {
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.equals("-n") && i + 1 < args.length) {
                count = Integer.parseInt(args[++i]);
            } else if (arg.equals("-g") && i + 1 < args.length) {
                grade = Integer.parseInt(args[++i]);
            } else if (arg.equals("-f") && i + 1 < args.length) {
                filename = args[++i];
            } else if (arg.equals("-m") && i + 1 < args.length) {
                quizMode = "quiz".equals(args[++i]);
            } else if (arg.equals("-lang") && i + 1 < args.length) {
                lang = args[++i];
                LanguageManager.loadLanguage(lang);
            }
        }
    }

    private static String extractExpression(String problem) {
        String expr = problem.split("=")[0].trim();
        return normalizeExpression(expr);
    }

    private static String normalizeExpression(String expr) {
        expr = expr.replaceAll("\\(", "").replaceAll("\\)", "");
        String[] parts = expr.split(" ");
        
        if (parts.length == 3 && ("+".equals(parts[1]) || "*".equals(parts[1]))) {
            String a = parts[0];
            String b = parts[2];
            return a.compareTo(b) <= 0 ? expr : parts[2] + " " + parts[1] + " " + parts[0];
        }
        return expr;
    }

    private static void startQuiz(List<String> problems, Scanner scanner) {
        int correctCount = 0;
        int totalProblems = problems.size();
        
        System.out.println("\n=== " + LanguageManager.getString("quiz_mode") + " ===");
        System.out.println(LanguageManager.getString("answer_following", totalProblems));
        System.out.println(LanguageManager.getString("enter_answer"));
        System.out.println(LanguageManager.getString("fraction_format"));
        System.out.println(LanguageManager.getString("integer_format"));
        System.out.println(LanguageManager.getString("mixed_format"));
        System.out.println("=====================================\n");
        
        List<String> questions = new ArrayList<>();
        List<String> correctAnswers = new ArrayList<>();
        
        for (String problem : problems) {
            String[] parts = problem.split("=");
            String question = parts[0].trim();
            String correctAnswer = parts[1].trim();
            questions.add(question);
            correctAnswers.add(correctAnswer);
        }
        
        for (int i = 0; i < questions.size(); i++) {
            String question = questions.get(i);
            String correctAnswer = correctAnswers.get(i);
            
            System.out.print((i + 1) + ". " + question + " = ");
            
            if (i == 0) {
                scanner.nextLine();
            }
            String userAnswer = scanner.nextLine().trim();
            
            if (isAnswerCorrect(userAnswer, correctAnswer)) {
                System.out.println("Correct: " + LanguageManager.getString("correct"));
                correctCount++;
            } else {
                System.out.println("Wrong: " + LanguageManager.getString("wrong", correctAnswer));
            }
            System.out.println();
        }
        
        System.out.println("=====================================");
        System.out.println(LanguageManager.getString("quiz_completed"));
        System.out.println(LanguageManager.getString("total_problems", totalProblems));
        System.out.println(LanguageManager.getString("correct_count", correctCount));
        System.out.println(LanguageManager.getString("wrong_count", totalProblems - correctCount));
        System.out.println(LanguageManager.getString("score", correctCount, totalProblems));
        
        double percentage = (double) correctCount / totalProblems * 100;
        System.out.println(LanguageManager.getString("percentage", String.format("%.1f", percentage)));
        
        if (percentage >= 90) {
            System.out.println(LanguageManager.getString("excellent"));
        } else if (percentage >= 70) {
            System.out.println(LanguageManager.getString("good"));
        } else if (percentage >= 50) {
            System.out.println(LanguageManager.getString("average"));
        } else {
            System.out.println(LanguageManager.getString("poor"));
        }
        
        scanner.close();
    }
    
    private static boolean isAnswerCorrect(String userAnswer, String correctAnswer) {
        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            return false;
        }
        
        userAnswer = userAnswer.replaceAll("\\s+", "");
        correctAnswer = correctAnswer.replaceAll("\\s+", "");
        
        if (userAnswer.equals(correctAnswer)) {
            return true;
        }
        
        try {
            Fraction userFraction = parseFraction(userAnswer);
            Fraction correctFraction = parseFraction(correctAnswer);
            return userFraction.equals(correctFraction);
        } catch (Exception e) {
            return false;
        }
    }
    
    private static Fraction parseFraction(String fractionStr) {
        if (fractionStr.matches("\\d+")) {
            return new Fraction(Integer.parseInt(fractionStr));
        }
        
        if (fractionStr.matches("\\d+/\\d+")) {
            String[] parts = fractionStr.split("/");
            int numerator = Integer.parseInt(parts[0]);
            int denominator = Integer.parseInt(parts[1]);
            return new Fraction(numerator, denominator);
        }
        
        if (fractionStr.matches("\\d+_\\d+/\\d+")) {
            String[] mainParts = fractionStr.split("_");
            int whole = Integer.parseInt(mainParts[0]);
            String[] fractionParts = mainParts[1].split("/");
            int numerator = Integer.parseInt(fractionParts[0]);
            int denominator = Integer.parseInt(fractionParts[1]);
            
            Fraction wholeFraction = new Fraction(whole);
            Fraction properFraction = new Fraction(numerator, denominator);
            return wholeFraction.add(properFraction);
        }
        
        throw new IllegalArgumentException("Invalid fraction: " + fractionStr);
    }

    private static void writeProblemsToFile(List<String> problems, String filename) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (String problem : problems) {
                writer.write(problem);
                writer.newLine();
            }
        }
    }
}