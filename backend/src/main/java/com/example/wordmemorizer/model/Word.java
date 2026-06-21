package com.example.wordmemorizer.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * 单词实体类 (JPA Entity)
 * 映射到数据库的 words 表
 */
@Entity
@Table(name = "words")
public class Word {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 英文单词 */
    @NotBlank(message = "英文单词不能为空")
    @Column(nullable = false, length = 200)
    private String english;

    /** 中文释义 */
    @NotBlank(message = "中文释义不能为空")
    @Column(nullable = false, length = 500)
    private String chinese;

    /** 音标 */
    @Column(length = 200)
    private String phonetic;

    /** 例句 */
    @Column(length = 1000)
    private String example;

    /** 例句翻译 */
    @Column(length = 500)
    private String exampleTranslation;

    /** 单词分类 */
    @Column(length = 50)
    private String category;

    /** 复习阶段 (0-5) */
    @Column(nullable = false)
    private Integer reviewStage = 0;

    /** 下次复习时间 */
    @Column(nullable = false)
    private Long nextReviewTime = System.currentTimeMillis();

    /** 创建时间 */
    @Column(nullable = false)
    private Long createdAt = System.currentTimeMillis();

    /** 复习次数 */
    @Column(nullable = false)
    private Integer reviewCount = 0;

    /** 正确次数 */
    @Column(nullable = false)
    private Integer correctCount = 0;

    /** 是否已掌握 */
    @Column(nullable = false)
    private Boolean isMastered = false;

    // ==================== Getters and Setters ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEnglish() { return english; }
    public void setEnglish(String english) { this.english = english; }

    public String getChinese() { return chinese; }
    public void setChinese(String chinese) { this.chinese = chinese; }

    public String getPhonetic() { return phonetic; }
    public void setPhonetic(String phonetic) { this.phonetic = phonetic; }

    public String getExample() { return example; }
    public void setExample(String example) { this.example = example; }

    public String getExampleTranslation() { return exampleTranslation; }
    public void setExampleTranslation(String exampleTranslation) { this.exampleTranslation = exampleTranslation; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getReviewStage() { return reviewStage; }
    public void setReviewStage(Integer reviewStage) { this.reviewStage = reviewStage; }

    public Long getNextReviewTime() { return nextReviewTime; }
    public void setNextReviewTime(Long nextReviewTime) { this.nextReviewTime = nextReviewTime; }

    public Long getCreatedAt() { return createdAt; }
    public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }

    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }

    public Integer getCorrectCount() { return correctCount; }
    public void setCorrectCount(Integer correctCount) { this.correctCount = correctCount; }

    public Boolean getIsMastered() { return isMastered; }
    public void setIsMastered(Boolean isMastered) { this.isMastered = isMastered; }
}
