package com.haircutsystem.Pojo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * @data
 * @description TODO: 职工-服务类定义
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkServe {
    private String workId;
    private Integer serveId;
}
