package com.example.wordmemorizer.repository;

import com.example.wordmemorizer.model.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 单词数据访问层
 * 基于Spring Data JPA，提供基础CRUD和自定义查询
 */
@Repository
public interface WordRepository extends JpaRepository<Word, Long> {

    /**
     * 按分类查找单词
     */
    List<Word> findByCategory(String category);

    /**
     * 查找需要复习的单词（下次复习时间已到且未掌握）
     */
    @Query("SELECT w FROM Word w WHERE w.nextReviewTime <= :currentTime AND w.isMastered = false " +
           "ORDER BY w.nextReviewTime ASC")
    List<Word> findWordsForReview(@Param("currentTime") Long currentTime);

    /**
     * 统计已掌握单词数
     */
    Long countByIsMastered(Boolean isMastered);

    /**
     * 模糊搜索（英文或中文）
     */
    @Query("SELECT w FROM Word w WHERE " +
           "LOWER(w.english) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "w.chinese LIKE CONCAT('%', :query, '%')")
    List<Word> searchWords(@Param("query") String query);

    /**
     * 按分类统计单词数量
     */
    @Query("SELECT w.category, COUNT(w) FROM Word w GROUP BY w.category")
    List<Object[]> countByCategory();

    /**
     * 查找今日新增的单词
     */
    @Query("SELECT w FROM Word w WHERE w.createdAt >= :todayStart")
    List<Word> findTodayAdded(@Param("todayStart") Long todayStart);
}
