// package com.application.stringapp.config;


// import org.springframework.boot.CommandLineRunner;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Component;
// import com.application.stringapp.repository.UserRepository;
// import com.application.stringapp.entity.UserEntity;
// import com.application.stringapp.entity.Role;

// @Component
// public class AdminSeeder implements CommandLineRunner {

//     private final UserRepository userRepository;
//     private final PasswordEncoder passwordEncoder;

//     public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
//         this.userRepository = userRepository;
//         this.passwordEncoder = passwordEncoder;
//     }

//     @Override
//     public void run(String... args) {
//         if (userRepository.findByUsername("admin").isEmpty()) { //  Check if admin exists
//             UserEntity admin = new UserEntity(
//                 "Admin",
//                 "admin@example.com",
//                 "admin",
//                 passwordEncoder.encode("admin123", //  Change password
//                 "Role":"admin");
            
//             userRepository.save(admin);
//             System.out.println(" Admin account created!");
//         }
//     }
// }
