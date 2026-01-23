package com.techzone.service;

import com.techzone.dto.JwtResponse;
import com.techzone.dto.LoginRequest;
import com.techzone.dto.RegisterRequest;
import com.techzone.entity.Role;
import com.techzone.entity.Role.RoleName;
import com.techzone.entity.Utilisateur;
import com.techzone.repository.RoleRepository;
import com.techzone.repository.UtilisateurRepository;
import com.techzone.security.JwtUtils;
import com.techzone.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    
    @Autowired
    AuthenticationManager authenticationManager;
    
    @Autowired
    UtilisateurRepository utilisateurRepository;
    
    @Autowired
    RoleRepository roleRepository;
    
    @Autowired
    PasswordEncoder encoder;
    
    @Autowired
    JwtUtils jwtUtils;
    
    @Transactional
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        List<String> roles = userPrincipal.getAuthorities().stream()
                .map(item -> item.getAuthority().replace("ROLE_", ""))
                .collect(Collectors.toList());
        
        Utilisateur utilisateur = utilisateurRepository.findByEmail(userPrincipal.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        logger.info("Utilisateur connecté: {}", utilisateur.getEmail());
        
        return new JwtResponse(
                jwt,
                "Bearer",
                userPrincipal.getId(),
                userPrincipal.getEmail(),
                utilisateur.getNom(),
                utilisateur.getPrenom(),
                roles
        );
    }
    
    @Transactional
    public String registerUser(RegisterRequest registerRequest) {
        
        if (utilisateurRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Erreur: L'email est déjà utilisé!");
        }
        
        
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(registerRequest.getNom());
        utilisateur.setPrenom(registerRequest.getPrenom());
        utilisateur.setEmail(registerRequest.getEmail());
        utilisateur.setPassword(encoder.encode(registerRequest.getPassword()));
        
        
        Set<Role> roles = new HashSet<>();
        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new RuntimeException("Erreur: Le rôle USER n'existe pas."));
        roles.add(userRole);
        utilisateur.setRoles(roles);
        
        utilisateurRepository.save(utilisateur);
        
        logger.info("Nouvel utilisateur enregistré: {}", utilisateur.getEmail());
        
        return "Utilisateur enregistré avec succès!";
    }
}
