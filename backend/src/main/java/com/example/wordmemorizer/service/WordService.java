package com.example.wordmemorizer.service;

import com.example.wordmemorizer.model.Word;
import com.example.wordmemorizer.repository.WordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 单词业务逻辑层
 * 处理单词相关的业务逻辑，包括复习算法
 */
@Service
@Transactional
public class WordService {

    private final WordRepository wordRepository;

    public WordService(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    /** 艾宾浩斯遗忘曲线各阶段间隔（毫秒） */
    private static final long[] INTERVALS = {
        1 * 24 * 60 * 60 * 1000L,   // 阶段0 → 1天
        2 * 24 * 60 * 60 * 1000L,   // 阶段1 → 2天
        4 * 24 * 60 * 60 * 1000L,   // 阶段2 → 4天
        7 * 24 * 60 * 60 * 1000L,   // 阶段3 → 7天
        15 * 24 * 60 * 60 * 1000L,  // 阶段4 → 15天
        30 * 24 * 60 * 60 * 1000L   // 阶段5 → 30天（已掌握）
    };

    /** 获取所有单词 */
    public List<Word> getAllWords() {
        return wordRepository.findAll();
    }

    /** 根据ID获取单词 */
    public Optional<Word> getWordById(Long id) {
        return wordRepository.findById(id);
    }

    /** 添加单词 */
    public Word addWord(Word word) {
        word.setReviewStage(0);
        word.setNextReviewTime(System.currentTimeMillis());
        word.setReviewCount(0);
        word.setCorrectCount(0);
        word.setIsMastered(false);
        if (word.getCreatedAt() == null) {
            word.setCreatedAt(System.currentTimeMillis());
        }
        return wordRepository.save(word);
    }

    /** 更新单词 */
    public Word updateWord(Long id, Word updatedWord) {
        return wordRepository.findById(id).map(word -> {
            word.setEnglish(updatedWord.getEnglish());
            word.setChinese(updatedWord.getChinese());
            word.setPhonetic(updatedWord.getPhonetic());
            word.setExample(updatedWord.getExample());
            word.setExampleTranslation(updatedWord.getExampleTranslation());
            word.setCategory(updatedWord.getCategory());
            return wordRepository.save(word);
        }).orElseThrow(() -> new RuntimeException("单词不存在: " + id));
    }

    /** 删除单词 */
    public void deleteWord(Long id) {
        wordRepository.deleteById(id);
    }

    /** 搜索单词 */
    public List<Word> searchWords(String query) {
        return wordRepository.searchWords(query);
    }

    /** 获取需要复习的单词 */
    public List<Word> getWordsForReview() {
        return wordRepository.findWordsForReview(System.currentTimeMillis());
    }

    /**
     * 提交复习结果
     * 根据艾宾浩斯算法更新复习阶段
     */
    public Word submitReview(Long id, boolean isCorrect) {
        return wordRepository.findById(id).map(word -> {
            if (isCorrect) {
                // 正确：阶段+1
                int nextStage = Math.min(word.getReviewStage() + 1, 5);
                word.setReviewStage(nextStage);
                word.setNextReviewTime(System.currentTimeMillis() + INTERVALS[nextStage]);
                word.setCorrectCount(word.getCorrectCount() + 1);
                word.setIsMastered(nextStage >= 5);
            } else {
                // 错误：重置到阶段0
                word.setReviewStage(0);
                word.setNextReviewTime(System.currentTimeMillis() + INTERVALS[0]);
            }
            word.setReviewCount(word.getReviewCount() + 1);
            return wordRepository.save(word);
        }).orElseThrow(() -> new RuntimeException("单词不存在: " + id));
    }

    /** 同步数据（批量导入） */
    public List<Word> syncWords(List<Word> words) {
        return wordRepository.saveAll(words);
    }

    /** 获取分类统计 */
    public List<Object[]> getCategoryStats() {
        return wordRepository.countByCategory();
    }

    /** 获取单词总数 */
    public long getTotalCount() {
        return wordRepository.count();
    }

    /** 获取已掌握数量 */
    public long getMasteredCount() {
        return wordRepository.countByIsMastered(true);
    }
}
