package com.routeflow.controller;

import com.routeflow.dto.StatusRequest; import com.routeflow.entity.*; import com.routeflow.repository.*; import com.routeflow.service.*; import jakarta.validation.Valid; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/admin/orders") @PreAuthorize("hasRole('ADMIN')") public class AdminOperationsController {
 final OrderRepository orders; final AgentRepository agents; final UserRepository users; final AssignmentService assignment; final OrderLifecycleService lifecycle;
 public AdminOperationsController(OrderRepository o,AgentRepository a,UserRepository u,AssignmentService s,OrderLifecycleService l){orders=o;agents=a;users=u;assignment=s;lifecycle=l;}
 private User actor(Authentication a){return users.findByEmail(a.getName()).orElseThrow();}
 @PutMapping("/{id}/assign") public DeliveryOrder assign(@PathVariable Long id,@RequestParam Long agentId,Authentication auth){var o=orders.findById(id).orElseThrow();assignment.assign(o,agents.findById(agentId).orElseThrow(),actor(auth));return o;}
 @PostMapping("/{id}/auto-assign") public DeliveryOrder auto(@PathVariable Long id,Authentication auth){var o=orders.findById(id).orElseThrow();assignment.assign(o,null,actor(auth));return o;}
 @PutMapping("/{id}/status") public DeliveryOrder overrideStatus(@PathVariable Long id,@Valid @RequestBody StatusRequest request,Authentication auth){return lifecycle.override(orders.findById(id).orElseThrow(),request.status(),actor(auth),request.remarks());}
}
