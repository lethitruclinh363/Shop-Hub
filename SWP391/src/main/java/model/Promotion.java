package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Promotion {
    private Long id;
    private String code;
    private String name;
    private String type;
    private BigDecimal discountValue;
    private BigDecimal maxDiscount;
    private BigDecimal minOrderValue;
    private Timestamp startDate;
    private Timestamp endDate;
    private Integer usageLimit;
    private Integer usedCount;
    private Integer status;

    // getter & setter
}
