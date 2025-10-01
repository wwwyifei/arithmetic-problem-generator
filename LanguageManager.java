import java.util.*;
import java.io.*;
import java.text.MessageFormat;

public class LanguageManager {
    private static Properties currentLanguage = new Properties();
    private static String currentLang = "zh";
    
    static {
        loadLanguage("zh"); // 默认中文
    }
    
    public static void loadLanguage(String langCode) {
        try {
            currentLang = langCode;
            String fileName = "messages_" + langCode + ".properties";
            File file = new File(fileName);
            
            if (file.exists()) {
                InputStream input = new FileInputStream(file);
               // 将 UTF-8 改为系统默认编码（如 GBK）
currentLanguage.load(new InputStreamReader(input, "GBK"));
                input.close();
            } else {
                System.err.println("语言文件未找到: " + fileName + "，使用默认中文");
                loadDefaultMessages();
            }
        } catch (IOException e) {
            System.err.println("加载语言文件错误: " + e.getMessage());
            loadDefaultMessages();
        }
    }
    
    private static void loadDefaultMessages() {
        // 默认中文消息
        currentLanguage.setProperty("welcome", "===== 小学数学题目生成器 =====");
        currentLanguage.setProperty("enter_count", "请输入要生成的题目数量: ");
        currentLanguage.setProperty("invalid_integer", "输入无效，请输入一个整数!");
        currentLanguage.setProperty("positive_integer", "请输入一个正整数!");
        currentLanguage.setProperty("select_grade", "请选择年级(3/4/5): ");
        currentLanguage.setProperty("invalid_grade", "请输入3、4或5!");
        currentLanguage.setProperty("enable_quiz", "是否启用答题模式? (y/n): ");
        currentLanguage.setProperty("problems_generated", "生成的{0}道题目如下:");
        currentLanguage.setProperty("writing_to_file", "题目已写入文件: {0}");
        currentLanguage.setProperty("quiz_mode", "答题模式");
        currentLanguage.setProperty("answer_following", "请回答以下 {0} 道题目:");
        currentLanguage.setProperty("enter_answer", "为每道题输入你的答案。");
        currentLanguage.setProperty("fraction_format", "分数格式：1/2, 3/4 等");
        currentLanguage.setProperty("integer_format", "整数格式：直接输入数字");
        currentLanguage.setProperty("mixed_format", "带分数格式：1_1/2 表示一又二分之一");
        currentLanguage.setProperty("correct", "正确！");
        currentLanguage.setProperty("wrong", "错误！正确答案是: {0}");
        currentLanguage.setProperty("quiz_completed", "答题完成！");
        currentLanguage.setProperty("total_problems", "总题数: {0}");
        currentLanguage.setProperty("correct_count", "答对: {0}");
        currentLanguage.setProperty("wrong_count", "答错: {0}");
        currentLanguage.setProperty("score", "得分: {0}/{1}");
        currentLanguage.setProperty("percentage", "正确率: {0}%");
        currentLanguage.setProperty("excellent", "太棒了！");
        currentLanguage.setProperty("good", "很好！");
        currentLanguage.setProperty("average", "不错，继续加油！");
        currentLanguage.setProperty("poor", "继续练习，你会更棒的！");
    }
    
    public static String getString(String key, Object... params) {
        String message = currentLanguage.getProperty(key, key);
        if (params.length > 0) {
            return MessageFormat.format(message, params);
        }
        return message;
    }
    
    public static String getCurrentLanguage() {
        return currentLang;
    }
}