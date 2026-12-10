package com.honorcloudmall.aftersale.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.honorcloudmall.aftersale.client.IdentityNotificationClient;
import com.honorcloudmall.aftersale.client.TradeOrderClient;
import com.honorcloudmall.aftersale.domain.OrderConsultMessage;
import com.honorcloudmall.aftersale.domain.OrderConsultThread;
import com.honorcloudmall.aftersale.dto.OpenOrderConsultRequest;
import com.honorcloudmall.aftersale.dto.OrderConsultDetailDto;
import com.honorcloudmall.aftersale.dto.OrderConsultMessageDto;
import com.honorcloudmall.aftersale.dto.OrderConsultThreadDto;
import com.honorcloudmall.aftersale.mapper.OrderConsultMessageMapper;
import com.honorcloudmall.aftersale.mapper.OrderConsultThreadMapper;
import com.honorcloudmall.common.core.constants.ServiceConstants;
import com.honorcloudmall.common.core.exception.BusinessException;
import com.honorcloudmall.common.core.exception.ErrorCodes;
import com.honorcloudmall.common.core.result.ApiResponse;
import com.honorcloudmall.common.core.result.PageResult;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderConsultService {
  public static final String STATUS_WAITING = "WAITING";
  public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
  public static final String STATUS_RESOLVED = "RESOLVED";
  public static final String STATUS_CLOSED = "CLOSED";

  private final OrderConsultThreadMapper threadMapper;
  private final OrderConsultMessageMapper messageMapper;
  private final TradeOrderClient tradeOrderClient;
  private final IdentityNotificationClient notificationClient;

  public OrderConsultService(
      OrderConsultThreadMapper threadMapper,
      OrderConsultMessageMapper messageMapper,
      TradeOrderClient tradeOrderClient,
      IdentityNotificationClient notificationClient) {
    this.threadMapper = threadMapper;
    this.messageMapper = messageMapper;
    this.tradeOrderClient = tradeOrderClient;
    this.notificationClient = notificationClient;
  }

  @Transactional
  public OrderConsultDetailDto open(Long userId, OpenOrderConsultRequest request) {
    TradeOrderClient.ConsultSnapshot snapshot = requireSnapshot(userId, request.orderId());
    OrderConsultThread thread = threadMapper.selectOne(new LambdaQueryWrapper<OrderConsultThread>()
        .eq(OrderConsultThread::getOrderId, request.orderId())
        .eq(OrderConsultThread::getUserId, userId));
    if (thread == null) {
      thread = new OrderConsultThread();
      thread.setOrderId(request.orderId());
      thread.setOrderNo(snapshot.orderNo());
      thread.setUserId(userId);
      thread.setStatus(STATUS_WAITING);
      thread.setSubject(request.subject() != null && !request.subject().isBlank()
          ? request.subject().trim() : "订单 " + snapshot.orderNo() + " 咨询");
      threadMapper.insert(thread);
    } else if (STATUS_CLOSED.equals(thread.getStatus())) {
      thread.setStatus(STATUS_WAITING);
      threadMapper.updateById(thread);
    }
    if (request.content() != null && !request.content().isBlank()) {
      appendMessage(thread, ServiceConstants.ROLE_BUYER, userId, request.content().trim());
    }
    return detailForUser(userId, thread.getId());
  }

  public List<OrderConsultThreadDto> listMine(Long userId) {
    List<OrderConsultThread> rows = threadMapper.selectList(new LambdaQueryWrapper<OrderConsultThread>()
        .eq(OrderConsultThread::getUserId, userId)
        .orderByDesc(OrderConsultThread::getLastMessageAt)
        .orderByDesc(OrderConsultThread::getId));
    return rows.stream().map(this::toThreadDto).toList();
  }

  public OrderConsultDetailDto detailForUser(Long userId, Long threadId) {
    OrderConsultThread thread = requireUserThread(userId, threadId);
    return buildDetail(thread);
  }

  @Transactional
  public OrderConsultDetailDto buyerMessage(Long userId, Long threadId, String content) {
    OrderConsultThread thread = requireUserThread(userId, threadId);
    if (STATUS_CLOSED.equals(thread.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "会话已关闭，请重新发起咨询");
    }
    appendMessage(thread, ServiceConstants.ROLE_BUYER, userId, content);
    if (STATUS_RESOLVED.equals(thread.getStatus())) {
      thread.setStatus(STATUS_IN_PROGRESS);
      threadMapper.updateById(thread);
    }
    return buildDetail(thread);
  }

  public PageResult<OrderConsultThreadDto> adminList(String status, int page, int size) {
    LambdaQueryWrapper<OrderConsultThread> qw = new LambdaQueryWrapper<OrderConsultThread>()
        .orderByDesc(OrderConsultThread::getLastMessageAt)
        .orderByDesc(OrderConsultThread::getId);
    if (status != null && !status.isBlank()) {
      qw.eq(OrderConsultThread::getStatus, status);
    }
    Page<OrderConsultThread> p = threadMapper.selectPage(new Page<>(page, size), qw);
    List<OrderConsultThreadDto> records = p.getRecords().stream().map(this::toThreadDto).toList();
    return new PageResult<>(p.getTotal(), records);
  }

  public OrderConsultDetailDto adminDetail(Long threadId) {
    OrderConsultThread thread = threadMapper.selectById(threadId);
    if (thread == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "咨询不存在");
    }
    return buildDetail(thread);
  }

  @Transactional
  public OrderConsultDetailDto adminReply(Long adminId, Long threadId, String content) {
    OrderConsultThread thread = threadMapper.selectById(threadId);
    if (thread == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "咨询不存在");
    }
    if (STATUS_CLOSED.equals(thread.getStatus())) {
      throw new BusinessException(ErrorCodes.CONFLICT, "会话已关闭");
    }
    appendMessage(thread, ServiceConstants.ROLE_ADMIN, adminId, content);
    thread.setStatus(STATUS_IN_PROGRESS);
    threadMapper.updateById(thread);
    notifyUser(thread.getUserId(), "客服回复了您的订单咨询",
        "订单 " + thread.getOrderNo() + "：" + trimPreview(content));
    return buildDetail(thread);
  }

  @Transactional
  public void adminStatus(Long threadId, String status) {
    OrderConsultThread thread = threadMapper.selectById(threadId);
    if (thread == null) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "咨询不存在");
    }
    thread.setStatus(status);
    threadMapper.updateById(thread);
    String title = switch (status) {
      case STATUS_RESOLVED -> "订单咨询已标记为已解决";
      case STATUS_CLOSED -> "订单咨询已关闭";
      default -> "订单咨询状态更新";
    };
    notifyUser(thread.getUserId(), title, "订单 " + thread.getOrderNo() + " 当前状态：" + statusLabel(status));
  }

  public OrderConsultThread findByOrder(Long userId, Long orderId) {
    return threadMapper.selectOne(new LambdaQueryWrapper<OrderConsultThread>()
        .eq(OrderConsultThread::getOrderId, orderId)
        .eq(OrderConsultThread::getUserId, userId));
  }

  private OrderConsultDetailDto buildDetail(OrderConsultThread thread) {
    List<OrderConsultMessageDto> messages = messageMapper.selectList(new LambdaQueryWrapper<OrderConsultMessage>()
            .eq(OrderConsultMessage::getThreadId, thread.getId())
            .orderByAsc(OrderConsultMessage::getId))
        .stream()
        .map(m -> new OrderConsultMessageDto(
            m.getId(), m.getSenderRole(), m.getSenderId(), m.getContent(), m.getCreatedAt()))
        .toList();
    TradeOrderClient.ConsultSnapshot ctx = requireSnapshot(thread.getUserId(), thread.getOrderId());
    return new OrderConsultDetailDto(toThreadDto(thread), messages, ctx);
  }

  private void appendMessage(OrderConsultThread thread, String role, Long senderId, String content) {
    OrderConsultMessage msg = new OrderConsultMessage();
    msg.setThreadId(thread.getId());
    msg.setSenderRole(role);
    msg.setSenderId(senderId);
    msg.setContent(content);
    messageMapper.insert(msg);
    thread.setLastMessageAt(LocalDateTime.now());
    if (ServiceConstants.ROLE_BUYER.equals(role) && STATUS_WAITING.equals(thread.getStatus())) {
      thread.setStatus(STATUS_WAITING);
    }
    threadMapper.updateById(thread);
  }

  private OrderConsultThreadDto toThreadDto(OrderConsultThread t) {
    String preview = lastPreview(t.getId());
    return new OrderConsultThreadDto(
        t.getId(), t.getOrderId(), t.getOrderNo(), t.getStatus(), t.getSubject(),
        t.getLastMessageAt(), preview, t.getCreatedAt());
  }

  private String lastPreview(Long threadId) {
    OrderConsultMessage last = messageMapper.selectOne(new LambdaQueryWrapper<OrderConsultMessage>()
        .eq(OrderConsultMessage::getThreadId, threadId)
        .orderByDesc(OrderConsultMessage::getId)
        .last("LIMIT 1"));
    return last != null ? trimPreview(last.getContent()) : "";
  }

  private OrderConsultThread requireUserThread(Long userId, Long threadId) {
    OrderConsultThread thread = threadMapper.selectById(threadId);
    if (thread == null || !userId.equals(thread.getUserId())) {
      throw new BusinessException(ErrorCodes.NOT_FOUND, "咨询不存在");
    }
    return thread;
  }

  private TradeOrderClient.ConsultSnapshot requireSnapshot(Long userId, Long orderId) {
    ApiResponse<TradeOrderClient.ConsultSnapshot> resp = tradeOrderClient.consultSnapshot(orderId, userId);
    if (resp == null || resp.code() != 0 || resp.data() == null) {
      throw new BusinessException(
          resp != null ? resp.code() : ErrorCodes.INTERNAL,
          resp != null && resp.message() != null ? resp.message() : "订单不可用");
    }
    return resp.data();
  }

  private void notifyUser(Long userId, String title, String content) {
    if (userId == null) {
      return;
    }
    Map<String, Object> body = new HashMap<>();
    body.put("userId", userId);
    body.put("title", title);
    body.put("content", content);
    try {
      notificationClient.createNotification(body);
    } catch (RuntimeException ignored) {
      // 通知失败不阻塞主流程
    }
  }

  private static String trimPreview(String content) {
    if (content == null) {
      return "";
    }
    String s = content.replace('\n', ' ').trim();
    return s.length() > 80 ? s.substring(0, 80) + "…" : s;
  }

  static String statusLabel(String status) {
    return switch (status) {
      case STATUS_WAITING -> "待客服回复";
      case STATUS_IN_PROGRESS -> "处理中";
      case STATUS_RESOLVED -> "已解决";
      case STATUS_CLOSED -> "已关闭";
      default -> status;
    };
  }
}