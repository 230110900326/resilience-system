package com.resilience.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 训练记录（清单项打卡） */
@Data
@TableName("training_record")
public class TrainingRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long planItemId;

    private Long userId;

    /** 练习心得 */
    private String content;

    /** 练习前情绪自评 1-5 */
    private Integer moodBefore;

    /** 练习后情绪自评 1-5 */
    private Integer moodAfter;

    /** 用时（分钟） */
    private Integer durationMin;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
