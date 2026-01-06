package com.haircutsystem.Pojo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
/**
 * @data
 * @description TODO: 订单-服务类定义
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderServe {
    private Integer orderId;
    private Integer storeId;
    private Integer serveId;
    private Integer workId;
}
