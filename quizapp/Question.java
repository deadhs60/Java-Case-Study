package quizapp;

import java.util.Collections;
import java.util.List;

public class Question {
    private String prompt;
    private List<String> options;
    private int correctOptionIndex; // 1-based index (1..options.size())

    public Question(String prompt, List<String> options, int correctOptionIndex) {
        update(prompt, options, correctOptionIndex);
    }

    public final void update(String prompt, List<String> options, int correctOptionIndex) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Question prompt cannot be blank.");
        }
        if (options == null || options.size() != 4) {
            throw new IllegalArgumentException("Exactly 4 options are required.");
        }
        for (String opt : options) {
            if (opt == null || opt.isBlank()) {
                throw new IllegalArgumentException("All 4 options must be non-empty.");
            }
        }
        if (correctOptionIndex < 1 || correctOptionIndex > options.size()) {
            throw new IllegalArgumentException("Correct option index must be between 1 and 4.");
        }
        this.prompt = prompt.trim();
        this.options = List.copyOf(options);
        this.correctOptionIndex = correctOptionIndex;
    }

    public String getPrompt() {
        return prompt;
    }

    public List<String> getOptions() {
        return Collections.unmodifiableList(options);
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public String getCorrectOptionText() {
        return options.get(correctOptionIndex - 1);
    }

    public boolean isCorrect(int userChoice) {
        return userChoice == correctOptionIndex;
    }

    @Override
    public String toString() {
        return prompt + " [Answer: " + correctOptionIndex + "]";
    }
}