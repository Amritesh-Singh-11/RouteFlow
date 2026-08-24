package com.routeflow.service;

import com.routeflow.entity.*; import com.routeflow.enums.*; import com.routeflow.repository.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.util.*;

@Service
public class AssignmentService {
 private final AgentRepository agents; private final OrderRepository orders; private final HistoryRepository histories;
 public AssignmentService(AgentRepository agents, OrderRepository orders, HistoryRepository histories){this.agents=agents;this.orders=orders;this.histories=histories;}
 @Transactional public Agent assign(DeliveryOrder order, Agent requested, User actor){
  Agent agent=requested==null?choose(order):requested;
  if(agent==null) throw new IllegalStateException("No available agent is currently available");
  if(!agent.isActive()||agent.getAvailabilityStatus()!=AvailabilityStatus.AVAILABLE) throw new IllegalStateException("Agent is not available");
  order.setAssignedAgent(agent); order.setStatus(OrderStatus.ASSIGNED); agent.setAvailabilityStatus(AvailabilityStatus.BUSY); agents.save(agent); orders.save(order); history(order,actor,"Agent assigned: "+agent.getUser().getName()); return agent;
 }
 private Agent choose(DeliveryOrder order){
  var candidates=agents.findByActiveTrueAndAvailabilityStatus(AvailabilityStatus.AVAILABLE); if(candidates.isEmpty()) return null;
  var same=candidates.stream().filter(a->a.getCurrentZone()!=null&&a.getCurrentZone().getId().equals(order.getPickupZone().getId())).toList();
  var pool=same.isEmpty()?candidates:same; return pool.stream().min(Comparator.comparingDouble(a->distance(order.getPickupAddress(),a))).orElse(null);
 }
 private double distance(Address pickup,Agent agent){ if(pickup.getLatitude()==null||pickup.getLongitude()==null||agent.getCurrentLatitude()==null||agent.getCurrentLongitude()==null)return 0; double lat=Math.toRadians(agent.getCurrentLatitude()-pickup.getLatitude()),lon=Math.toRadians(agent.getCurrentLongitude()-pickup.getLongitude()); double x=Math.sin(lat/2)*Math.sin(lat/2)+Math.cos(Math.toRadians(pickup.getLatitude()))*Math.cos(Math.toRadians(agent.getCurrentLatitude()))*Math.sin(lon/2)*Math.sin(lon/2); return 6371*2*Math.atan2(Math.sqrt(x),Math.sqrt(1-x)); }
 public void history(DeliveryOrder order,User actor,String remarks){var h=new OrderStatusHistory();h.setOrder(order);h.setActor(actor);h.setStatus(order.getStatus());h.setRemarks(remarks);histories.save(h);}
}
