package com.haircutsystem.Pojo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * @data
 * @description TODO: 服务类定义
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Serve {
    private Integer serveId;
    private Integer storeId;
    private String serveName;
    private Integer servePrice;//服务价格
    private Integer serveTime;//服务时长(单位为分钟)
}

