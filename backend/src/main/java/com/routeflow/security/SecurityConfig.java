package com.routeflow.security;

import com.routeflow.repository.UserRepository;
import jakarta.servlet.*; import jakarta.servlet.http.*;
import org.springframework.context.annotation.*; import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*; import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Configuration @EnableMethodSecurity
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(); }
 @Bean org.springframework.security.core.userdetails.UserDetailsService userDetailsService(UserRepository users){ return email -> users.findByEmail(email).map(user -> org.springframework.security.core.userdetails.User.withUsername(user.getEmail()).password(user.getPassword()).roles(user.getRole().name()).build()).orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException(email)); }
 @Bean SecurityFilterChain chain(HttpSecurity http, JwtService jwt, UserRepository users) throws Exception {
  var bearerFilter = new OncePerRequestFilter(){
   protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
    String header=request.getHeader("Authorization");
    if(header!=null && header.startsWith("Bearer ")) {
     try { var claims=jwt.parse(header.substring(7)); var user=users.findByEmail(claims.getSubject()).orElseThrow();
      var authorities=java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_"+user.getRole()));
      org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(claims.getSubject(),null,authorities));
     } catch(Exception exception) { response.sendError(HttpStatus.UNAUTHORIZED.value(),"Invalid or expired bearer token"); return; }
    }
    chain.doFilter(request,response);
   }
  };
  http.csrf(c->c.disable()).cors(c->{}).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .exceptionHandling(e->e.authenticationEntryPoint((request,response,exception)->response.sendError(401,"Authentication required")))
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/**","/swagger-ui/**","/v3/api-docs/**","/h2-console/**").permitAll().anyRequest().authenticated())
   .headers(h->h.frameOptions(f->f.disable())).addFilterBefore(bearerFilter,UsernamePasswordAuthenticationFilter.class);
  return http.build();
 }
}
