package com.routeflow.controller;

import com.routeflow.entity.*;
import com.routeflow.enums.*;
import com.routeflow.repository.*;
import com.routeflow.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.*;

@RestController @RequestMapping("/api/orders")
public class RescheduleController {
 final OrderRepository orders; final UserRepository users; final AttemptRepository attempts; final AssignmentService assignment; final OrderLifecycleService lifecycle;
 public RescheduleController(OrderRepository o,UserRepository u,AttemptRepository a,AssignmentService s,OrderLifecycleService l){orders=o;users=u;attempts=a;assignment=s;lifecycle=l;}
 @PostMapping("/{id}/reschedule") public DeliveryOrder reschedule(@PathVariable Long id,@RequestParam LocalDate date,Authentication auth){
  if(date.isBefore(LocalDate.now()))throw new IllegalArgumentException("Reschedule date cannot be in the past");
  var user=users.findByEmail(auth.getName()).orElseThrow(); var o=orders.findById(id).orElseThrow();
  if(!o.getCustomer().getId().equals(user.getId()))throw new org.springframework.security.access.AccessDeniedException("Not your order");
  if(o.getStatus()!=OrderStatus.FAILED)throw new IllegalStateException("Only failed deliveries can be rescheduled");
  var attempt=new DeliveryAttempt();attempt.setOrder(o);attempt.setAgent(o.getAssignedAgent());attempt.setAttemptNumber(attempts.findByOrderIdOrderByAttemptNumberAsc(id).size()+1);attempt.setScheduledDate(date);attempt.setStatus("SCHEDULED");attempts.save(attempt);
  lifecycle.transition(o,OrderStatus.RESCHEDULED,user,"Rescheduled for "+date);
  try{assignment.assign(o,null,user);}catch(IllegalStateException ignored){} // dispatch can assign later when none are available
  return o;
 }
}
