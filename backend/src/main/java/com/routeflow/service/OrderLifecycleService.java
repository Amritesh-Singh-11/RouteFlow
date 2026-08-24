package com.routeflow.service;

import com.routeflow.entity.*;
import com.routeflow.enums.*;
import com.routeflow.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.*;

@Service public class OrderLifecycleService {
 private final OrderRepository orders; private final HistoryRepository history; private final AgentRepository agents; private final NotificationService notifications;
 private static final Map<OrderStatus, EnumSet<OrderStatus>> transitions = new EnumMap<>(OrderStatus.class);
 static { transitions.put(OrderStatus.CREATED,EnumSet.of(OrderStatus.ASSIGNED,OrderStatus.CANCELLED)); transitions.put(OrderStatus.ASSIGNED,EnumSet.of(OrderStatus.PICKED_UP,OrderStatus.CANCELLED)); transitions.put(OrderStatus.PICKED_UP,EnumSet.of(OrderStatus.IN_TRANSIT)); transitions.put(OrderStatus.IN_TRANSIT,EnumSet.of(OrderStatus.OUT_FOR_DELIVERY)); transitions.put(OrderStatus.OUT_FOR_DELIVERY,EnumSet.of(OrderStatus.DELIVERED,OrderStatus.FAILED)); transitions.put(OrderStatus.FAILED,EnumSet.of(OrderStatus.RESCHEDULED)); transitions.put(OrderStatus.RESCHEDULED,EnumSet.of(OrderStatus.ASSIGNED,OrderStatus.CANCELLED)); }
 public OrderLifecycleService(OrderRepository o,HistoryRepository h,AgentRepository a,NotificationService n){orders=o;history=h;agents=a;notifications=n;}
 public boolean isAllowed(OrderStatus from,OrderStatus to){return transitions.getOrDefault(from,EnumSet.noneOf(OrderStatus.class)).contains(to);}
 @Transactional public DeliveryOrder transition(DeliveryOrder order,OrderStatus target,User actor,String remarks){if(!isAllowed(order.getStatus(),target))throw new IllegalStateException("Invalid status transition: "+order.getStatus()+" to "+target);order.setStatus(target);order.setUpdatedAt(Instant.now());orders.save(order);append(order,target,actor,remarks);if((target==OrderStatus.DELIVERED||target==OrderStatus.FAILED)&&order.getAssignedAgent()!=null){var agent=order.getAssignedAgent();agent.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);agents.save(agent);}notifications.statusChanged(order);return order;}
 @Transactional public DeliveryOrder override(DeliveryOrder order,OrderStatus target,User actor,String reason){if(reason==null||reason.isBlank())throw new IllegalArgumentException("An override reason is required");order.setStatus(target);order.setUpdatedAt(Instant.now());orders.save(order);append(order,target,actor,"ADMIN OVERRIDE: "+reason);notifications.statusChanged(order);return order;}
 public void append(DeliveryOrder order,OrderStatus status,User actor,String remarks){var e=new OrderStatusHistory();e.setOrder(order);e.setStatus(status);e.setActor(actor);e.setRemarks(remarks);history.save(e);}
}
