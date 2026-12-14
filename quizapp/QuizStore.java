package quizapp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizStore {
    public static final int QUESTIONS_PER_SESSION = 8;

    private final List<Question> questions = new ArrayList<>();

    public QuizStore() {
        seedDefaultQuestions();
    }

    private void seedDefaultQuestions() {
        questions.add(new Question(
                "Which keyword is used to inherit a class in Java?",
                List.of("implements", "extends", "inherits", "super"),
                2
        ));
        questions.add(new Question(
                "Which collection preserves insertion order and allows duplicate elements?",
                List.of("HashSet", "TreeSet", "ArrayList", "HashMap"),
                3
        ));
        questions.add(new Question(
                "What is the default value of an uninitialized int instance variable?",
                List.of("0", "null", "-1", "false"),
                1
        ));
        questions.add(new Question(
                "Which layout manager arranges Swing components in a row or column?",
                List.of("FlowLayout", "BoxLayout", "CardLayout", "GridBagLayout"),
                2
        ));
        questions.add(new Question(
                "Which interface is implemented by classes whose instances can be executed by a thread?",
                List.of("Serializable", "Runnable", "Cloneable", "Comparable"),
                2
        ));
        questions.add(new Question(
                "Which exception is thrown when dividing an integer by zero in Java?",
                List.of("NullPointerException", "NumberFormatException", "ArithmeticException", "IndexOutOfBoundsException"),
                3
        ));
        questions.add(new Question(
                "Which keyword prevents a class from being subclassed?",
                List.of("static", "final", "abstract", "volatile"),
                2
        ));
        questions.add(new Question(
                "Which package contains core classes like String, System, and Math?",
                List.of("java.util", "java.io", "java.lang", "java.net"),
                3
        ));
        questions.add(new Question(
                "Which Map implementation allows one null key and multiple null values?",
                List.of("Hashtable", "ConcurrentHashMap", "HashMap", "TreeMap"),
                3
        ));
        questions.add(new Question(
                "What is the size of a char primitive in Java?",
                List.of("8 bits", "16 bits", "32 bits", "64 bits"),
                2
        ));
        questions.add(new Question(
                "Which method is guaranteed to run on the Event Dispatch Thread for Swing UI updates?",
                List.of("SwingUtilities.invokeLater", "Thread.yield", "System.gc", "Object.notifyAll"),
                1
        ));
        questions.add(new Question(
                "Which access modifier allows visibility within the same package and subclasses?",
                List.of("private", "default", "protected", "public"),
                3
        ));
        questions.add(new Question(
                "Which collection class is synchronized by default in legacy Java?",
                List.of("ArrayList", "HashSet", "Vector", "LinkedList"),
                3
        ));
        questions.add(new Question(
                "Which keyword is used inside a subclass to call a superclass constructor?",
                List.of("this", "parent", "base", "super"),
                4
        ));
        questions.add(new Question(
                "Which interface represents a sequence of elements with strict FIFO ordering?",
                List.of("Set", "Queue", "Map", "Deque"),
                2
        ));
        questions.add(new Question(
                "Which block always executes after try-catch whether an exception occurs or not?",
                List.of("final", "finally", "catch", "throw"),
                2
        ));
        questions.add(new Question(
                "Which method compares two strings lexicographically ignoring case?",
                List.of("equals()", "compareToIgnoreCase()", "contentEquals()", "matches()"),
                2
        ));
        questions.add(new Question(
                "Which annotation indicates that a method overrides a superclass method?",
                List.of("@Inherited", "@Override", "@FunctionalInterface", "@Deprecated"),
                2
        ));
        questions.add(new Question(
                "Which stream type reads or writes raw binary bytes?",
                List.of("FileReader", "BufferedWriter", "FileInputStream", "PrintWriter"),
                3
        ));
        questions.add(new Question(
                "Which keyword declares a constant variable in Java?",
                List.of("const", "static", "final", "immutable"),
                3
        ));
    }

    public String authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        String u = username.trim();
        String p = password.trim();

        if ("admin".equalsIgnoreCase(u) && "admin123".equals(p)) {
            return "ADMIN";
        }
        if ("user".equalsIgnoreCase(u) && "user123".equals(p)) {
            return "USER";
        }
        return null;
    }

    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }

    public List<Question> getRandomSessionQuestions(int limit) {
        List<Question> copy = new ArrayList<>(questions);
        Collections.shuffle(copy);
        int count = Math.min(Math.max(0, limit), copy.size());
        return List.copyOf(copy.subList(0, count));
    }

    public int getCount() {
        return questions.size();
    }

    public void addQuestion(Question q) {
        if (q != null) {
            questions.add(q);
        }
    }

    public void updateQuestion(int index, String prompt, List<String> options, int correctIndex) {
        if (index < 0 || index >= questions.size()) {
            throw new IndexOutOfBoundsException("Invalid question selection.");
        }
        questions.get(index).update(prompt, options, correctIndex);
    }

    public void deleteQuestion(int index) {
        if (index < 0 || index >= questions.size()) {
            throw new IndexOutOfBoundsException("Invalid question selection.");
        }
        questions.remove(index);
    }
}