package com.honorcloudmall.trade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.honorcloudmall.trade.domain.Order;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OrderMapper extends BaseMapper<Order> {

  Order selectByOrderNo(@Param("orderNo") String orderNo);

  IPage<Order> selectUserPage(
      IPage<Order> page,
      @Param("userId") Long userId,
      @Param("status") String status,
      @Param("keyword") String keyword);

  IPage<Order> selectAdminPage(IPage<Order> page, @Param("status") String status);

  List<Order> selectAdminList(@Param("status") String status, @Param("limit") int limit);

  long countByStatus(@Param("status") String status);

  List<Order> selectByIds(@Param("orderIds") Collection<Long> orderIds);

  IPage<Order> selectPageByIds(
      IPage<Order> page,
      @Param("orderIds") Collection<Long> orderIds,
      @Param("status") String status);

  List<Order> selectListByIdsWithStatusLimit(
      @Param("orderIds") Collection<Long> orderIds,
      @Param("status") String status,
      @Param("limit") int limit);

  List<Order> selectExpiredCreated(@Param("now") LocalDateTime now);

  List<Order> selectStaleShipped(
      @Param("shippedBefore") LocalDateTime shippedBefore, @Param("limit") int limit);

  List<Order> selectRecentForDuplicateCheck(
      @Param("userId") Long userId,
      @Param("statuses") Collection<String> statuses,
      @Param("since") LocalDateTime since,
      @Param("limit") int limit);

  List<Order> selectOpenForDeliveryConflict(
      @Param("userId") Long userId,
      @Param("statuses") Collection<String> statuses,
      @Param("limit") int limit);

  List<Order> selectPurchasedByUser(
      @Param("userId") Long userId,
      @Param("statuses") Collection<String> statuses,
      @Param("limit") int limit);

  List<Order> selectPaidBaskets(
      @Param("statuses") Collection<String> statuses, @Param("limit") int limit);

  long countByUserIdAndIdsAndStatuses(
      @Param("userId") Long userId,
      @Param("orderIds") Collection<Long> orderIds,
      @Param("statuses") Collection<String> statuses);

  /** 并发支付：仅当仍为 fromStatus 时原子改为 toStatus，返回影响行数 */
  int casUpdateStatus(
      @Param("orderId") Long orderId,
      @Param("fromStatus") String fromStatus,
      @Param("toStatus") String toStatus,
      @Param("paidAt") LocalDateTime paidAt);
}