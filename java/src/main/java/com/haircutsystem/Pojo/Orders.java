package com.haircutsystem.Pojo;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import java.util.Date;

/**
 * @data
 * @description TODO: 订单类定义
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Orders {
    private Integer orderId;
    private Integer storeId;
    private Integer orderPrice;//订单价格

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date beginTime;//订单开始时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date endTime;

    private Integer userId;
    private Integer isPreorder;//是否为预定订单（0否/1是）

    //封装其他数据
    private String storeName;
    private String workName;
    private String serveName;
    private Integer serveId;
    private Integer workId;

    // 添加方法：根据服务时间自动计算结束时间
    public void calculateEndTime(float hoursToAdd) {
        if (this.beginTime == null) return;
        // 转换为 Java 8 日期时间对象
        Instant instant = this.beginTime.toInstant();
        LocalDateTime beginLDT = LocalDateTime.ofInstant(instant, ZoneId.of("GMT+8"));
        // 将小时拆分为整数和小数部分
        int wholeHours = (int) hoursToAdd;
        int minutes = (int) ((hoursToAdd - wholeHours) * 60);
        // 添加时间
        LocalDateTime endLDT = beginLDT
                .plusHours(wholeHours)
                .plusMinutes(minutes);
        // 转换回 Date 类型
        this.endTime = Date.from(endLDT.atZone(ZoneId.of("GMT+8")).toInstant());
    }

}
