package com.example.wordmemorizer.controller;

import com.example.wordmemorizer.model.Word;
import com.example.wordmemorizer.service.WordService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 单词REST API控制器
 * 提供完整的单词管理接口
 */
@RestController
@RequestMapping("/api/words")
@CrossOrigin(origins = "*")  // 允许Android客户端跨域访问
public class WordController {

    private final WordService wordService;

    public WordController(WordService wordService) {
        this.wordService = wordService;
    }

    /** 获取所有单词 */
    @GetMapping
    public ResponseEntity<List<Word>> getAllWords() {
        return ResponseEntity.ok(wordService.getAllWords());
    }

    /** 根据ID获取单词 */
    @GetMapping("/{id}")
    public ResponseEntity<Word> getWordById(@PathVariable Long id) {
        return wordService.getWordById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** 添加单词 */
    @PostMapping
    public ResponseEntity<Word> addWord(@Valid @RequestBody Word word) {
        Word savedWord = wordService.addWord(word);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedWord);
    }

    /** 更新单词 */
    @PutMapping("/{id}")
    public ResponseEntity<Word> updateWord(@PathVariable Long id,
                                           @Valid @RequestBody Word word) {
        try {
            Word updatedWord = wordService.updateWord(id, word);
            return ResponseEntity.ok(updatedWord);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /** 删除单词 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWord(@PathVariable Long id) {
        wordService.deleteWord(id);
        return ResponseEntity.noContent().build();
    }

    /** 搜索单词 */
    @GetMapping("/search")
    public ResponseEntity<List<Word>> searchWords(@RequestParam("q") String query) {
        return ResponseEntity.ok(wordService.searchWords(query));
    }

    /** 获取需要复习的单词 */
    @GetMapping("/review")
    public ResponseEntity<List<Word>> getWordsForReview() {
        return ResponseEntity.ok(wordService.getWordsForReview());
    }

    /** 提交复习结果 */
    @PostMapping("/{id}/review")
    public ResponseEntity<Word> submitReview(@PathVariable Long id,
                                             @RequestParam boolean correct) {
        try {
            Word word = wordService.submitReview(id, correct);
            return ResponseEntity.ok(word);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /** 同步数据 */
    @PostMapping("/sync")
    public ResponseEntity<List<Word>> syncWords(@RequestBody List<Word> words) {
        return ResponseEntity.ok(wordService.syncWords(words));
    }

    /** 获取统计信息 */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalWords", wordService.getTotalCount());
        stats.put("masteredWords", wordService.getMasteredCount());
        stats.put("categoryStats", wordService.getCategoryStats());
        return ResponseEntity.ok(stats);
    }
}
