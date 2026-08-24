package com.routeflow.controller;

import com.routeflow.dto.*;
import com.routeflow.entity.*;
import com.routeflow.repository.*;
import com.routeflow.service.OrderLifecycleService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/agent") @PreAuthorize("hasRole('DELIVERY_AGENT')")
public class AgentController {
 private final AgentRepository agents; private final UserRepository users; private final OrderRepository orders; private final OrderLifecycleService lifecycle;
 public AgentController(AgentRepository a,UserRepository u,OrderRepository o,OrderLifecycleService l){agents=a;users=u;orders=o;lifecycle=l;}
 private User user(Authentication auth){return users.findByEmail(auth.getName()).orElseThrow();}
 private Agent agent(Authentication auth){return agents.findByUserId(user(auth).getId()).orElseThrow(()->new IllegalStateException("Agent profile not found"));}
 @GetMapping("/orders") public List<DeliveryOrder> orders(Authentication auth){return orders.findByAssignedAgentIdOrderByCreatedAtDesc(agent(auth).getId());}
 @PutMapping("/location") public Agent location(@Valid @RequestBody AgentRequests.Location request,Authentication auth){var a=agent(auth);a.setCurrentLatitude(request.latitude());a.setCurrentLongitude(request.longitude());return agents.save(a);}
 @PutMapping("/availability") public Agent availability(@Valid @RequestBody AgentRequests.Availability request,Authentication auth){var a=agent(auth);a.setAvailabilityStatus(request.status());return agents.save(a);}
 @PutMapping("/orders/{id}/status") public DeliveryOrder status(@PathVariable Long id,@Valid @RequestBody StatusRequest request,Authentication auth){var a=agent(auth);var order=orders.findById(id).orElseThrow();if(order.getAssignedAgent()==null||!order.getAssignedAgent().getId().equals(a.getId()))throw new org.springframework.security.access.AccessDeniedException("Order is not assigned to you");return lifecycle.transition(order,request.status(),user(auth),request.remarks());}
}
