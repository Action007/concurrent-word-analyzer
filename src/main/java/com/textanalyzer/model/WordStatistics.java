package com.textanalyzer.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WordStatistics {
  private final long totalWords;
  private final int uniqueWords;
  private final double averageWordLength;
  private final List<WordFrequency> topWords;
  private final Map<String, Long> wordFrequencies;
  private final List<String> longestWords;

  private WordStatistics(long totalWords, int uniqueWords, double averageWordLength,
      List<WordFrequency> topWords, Map<String, Long> wordFrequencies, List<String> longestWords) {
    this.totalWords = totalWords;
    this.uniqueWords = uniqueWords;
    this.averageWordLength = averageWordLength;
    this.topWords = topWords;
    this.wordFrequencies = wordFrequencies;
    this.longestWords = longestWords;
  }

  public static WordStatistics fromWordStream(Stream<String> words, int topN) {
    Map<String, Long> frequencies =
        words.collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    int effectiveTopN = Math.max(0, topN);

    long totalWords = frequencies.values().stream().mapToLong(Long::longValue).sum();
    int uniqueWords = frequencies.size();

    long totalChars = frequencies.entrySet().stream()
        .mapToLong((entry) -> entry.getKey().length() * entry.getValue()).sum();
    double averageWordLength = (totalWords == 0) ? 0.0 : (double) totalChars / totalWords;

    List<WordFrequency> topWords = frequencies.entrySet().stream()
        .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue())).limit(effectiveTopN)
        .map((entry) -> new WordFrequency(entry.getKey(), entry.getValue()))
        .collect(Collectors.toList());
    Map<String, Long> wordFrequencies = frequencies;

    int maxLength = frequencies.keySet().stream().mapToInt(String::length).max().orElse(0);
    List<String> longestWords = frequencies.keySet().stream()
        .filter((value) -> value.length() == maxLength).collect(Collectors.toList());

    return new WordStatistics(totalWords, uniqueWords, averageWordLength, topWords, wordFrequencies,
        longestWords);
  }

  @Override
  public String toString() {
    // Limit wordFrequencies display to first 5 entries for readability
    String freqSummary = wordFrequencies.size() <= 5 ? wordFrequencies.toString()
        : "size=" + wordFrequencies.size() + ", sample=" + wordFrequencies.entrySet().stream()
            .limit(3).collect(Collectors.toMap(e -> e.getKey(), e -> e.getValue()));

    return String.format(
        "WordStatistics{%n" + "  totalWords=%d,%n" + "  uniqueWords=%d,%n"
            + "  averageWordLength=%.2f,%n" + "  topWords=%s,%n" + "  wordFrequencies=%s,%n"
            + "  longestWords=%s%n}",
        totalWords, uniqueWords, averageWordLength, topWords, freqSummary, longestWords);
  }

  public static void main(String[] args) {
    List<String> stringList = new ArrayList<>();
    stringList.add("hello");
    stringList.add("hello");
    stringList.add("hello");
    stringList.add("hello1");
    stringList.add("hello2");
    stringList.add("hello3");
    stringList.add("hello4");
    stringList.add("hello5");
    stringList.add("hello6");
    stringList.add("hello7");
    stringList.add("hello7");
    stringList.add("hello7");

    WordStatistics wordStatistics = WordStatistics.fromWordStream(stringList.stream(), 3);
    System.err.println(wordStatistics);
  }
}
